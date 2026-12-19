#!/usr/bin/env bash
# Copyright (c) 2026 Contributors to the Eclipse Foundation
#
# This program and the accompanying materials are made available under the
# terms of the Apache License, Version 2.0 which is available at
# https://www.apache.org/licenses/LICENSE-2.0.
#
# SPDX-License-Identifier: Apache-2.0

# Pins every GitHub Action in .github/workflows to the commit SHA its tag points to now, and keeps the version as a comment
# (backlog R24). A tag such as v6 can be moved by the action's owner; a SHA cannot. Dependabot (.github/dependabot.yml) then updates
# the SHA and the comment together.
#
#   scripts/pin-actions.sh           rewrite the workflow files in place (review with git diff before committing)
#   scripts/pin-actions.sh --check   list what would change and exit 1 if anything is not pinned; changes nothing
#
# Needs git and network access to github.com (git ls-remote, no token). Lines already pinned to a 40-character SHA are left alone.
# PIN_ACTIONS_BASE_URL overrides https://github.com (used by the script's own test).
set -euo pipefail

cd "$(dirname "$0")/.."
BASE_URL="${PIN_ACTIONS_BASE_URL:-https://github.com}"
CHECK=false
[ "${1:-}" = "--check" ] && CHECK=true

shopt -s nullglob
files=(.github/workflows/*.yml .github/workflows/*.yaml)
[ ${#files[@]} -gt 0 ] || { echo "no workflow files found" >&2; exit 1; }

# every distinct "owner/repo[/path]@ref" that is not a SHA and not a local or docker action
# (a while-read loop instead of mapfile, so it also runs on the bash 3.2 that macOS ships)
refs=()
while IFS= read -r line; do
    [ -n "$line" ] && refs+=("$line")
done < <(grep -hoE 'uses:[[:space:]]*[A-Za-z0-9_.-]+/[A-Za-z0-9_./-]+@[^[:space:]#]+' "${files[@]}" \
         | sed -E 's/uses:[[:space:]]*//' | grep -vE '@[0-9a-f]{40}$' | sort -u || true)

if [ ${#refs[@]} -eq 0 ]; then
    echo "All actions are pinned to a SHA."
    exit 0
fi

unpinned=0
for ref in "${refs[@]}"; do
    action="${ref%@*}"
    tag="${ref##*@}"
    repo="$(echo "$action" | cut -d/ -f1-2)"
    listing="$(git ls-remote --tags "$BASE_URL/$repo.git")" || { echo "cannot list tags of $repo" >&2; exit 1; }
    # an annotated tag has a peeled line (^{}) with the commit; a lightweight tag points to the commit directly
    sha="$(echo "$listing" | awk -v t="refs/tags/$tag^{}" '$2 == t { print $1 }')"
    [ -n "$sha" ] || sha="$(echo "$listing" | awk -v t="refs/tags/$tag" '$2 == t { print $1 }')"
    [ -n "$sha" ] || { echo "tag $tag not found in $repo" >&2; exit 1; }
    # the most precise version tag on the same commit (v6 -> v6.0.1), so the comment says exactly what is pinned
    exact="$(echo "$listing" | awk -v s="$sha" '$1 == s { sub("refs/tags/", "", $2); sub(/\^\{\}$/, "", $2); print $2 }' \
             | grep -E '^v?[0-9]+(\.[0-9]+)*$' | awk -F. '{ print NF, $0 }' | sort -k1,1nr -k2,2Vr | head -1 | cut -d' ' -f2)"
    [ -n "$exact" ] || exact="$tag"
    unpinned=$((unpinned + 1))
    echo "$action@$tag -> $sha # $exact"
    if ! $CHECK; then
        for f in "${files[@]}"; do
            # replace "uses: action@tag" plus any old trailing comment
            sed -i.bak -E "s#(uses:[[:space:]]*)$(printf '%s' "$action" | sed 's/[.[\*^$/]/\\&/g')@$(printf '%s' "$tag" | sed 's/[.[\*^$/]/\\&/g')([[:space:]]*\#.*)?\$#\1$action@$sha \# $exact#" "$f"
            rm -f "$f.bak"
        done
    fi
done

if $CHECK; then
    echo "$unpinned action reference(s) are not pinned to a SHA."
    exit 1
fi
echo "Pinned $unpinned action reference(s). Review with: git diff .github/workflows"
