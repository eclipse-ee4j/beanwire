<!--
    Copyright (c) 2026 Contributors to the Eclipse Foundation

    This program and the accompanying materials are made available under the
    terms of the Apache License, Version 2.0 which is available at
    https://www.apache.org/licenses/LICENSE-2.0.

    SPDX-License-Identifier: Apache-2.0
-->

# Contributing

Thank you for helping. This file holds the rules that keep the 1.x API stable. Build and test commands are in the [README](README.md) and, for the server, in [its README](beanwire-mcp-server/README.md) ("Build and run", "Integration tests and Docker troubleshooting").

## Eclipse Foundation requirements

- Sign the [Eclipse Contributor Agreement](https://www.eclipse.org/legal/ECA.php) with the e-mail address you commit with, and add a `Signed-off-by:` line to every commit (`git commit -s`). A pull request is not merged without them.
- Every new source file starts with the license header used in the existing files (Apache-2.0, `SPDX-License-Identifier`).
- A new third-party dependency needs a license check by the Foundation before it is released; name it in the pull request.

<!-- TODO before 1.0.0: check these rules against the project's own contribution guide on the project page. -->


## Before you start

- Open an issue for anything beyond a small fix, so the idea can be checked against the non-goals (README "Non-goals") and the backlog (`docs/design/backlog-post-1.0.md`).
- Build with Maven 3.9 or newer and JDK 25 (the bytecode is Java 21). Always use `mvn clean verify`: stale classes in `target/` end up in a WAR and break the deployment.
- `scripts/it.sh` runs the server integration tests on Payara, WildFly and Open Liberty and `scripts/it-client.sh` the client integration tests; both need Docker. `scripts/release-check.sh` builds sources and Javadoc jars the way a release does; a Javadoc error fails it.
- Run `scripts/it.sh --servers tomee` to include TomEE 11 in a separate run. Its [known limits](beanwire-mcp-server/README.md#supported-servers) make this CI job informational. The default server list stays the same.
- `mvn -Pinterop verify -pl beanwire-it-interop` runs the opt-in interoperability tests with the official MCP Java SDK (Docker). Run them for any change to the wire protocol or to the client. What they cover, why the SDK version is pinned and how to bump it: [docs/design/interop-mcp-java-sdk.md](docs/design/interop-mcp-java-sdk.md).

## The API rules

What is stable is listed in the README under "Stable API and internals". From 1.0.0 on:

1. **No incompatible change to a stable class before 2.0.** That covers public and protected signatures, the `mcp.*` settings keys, and the HTTP behaviour of the endpoint.
2. **Records in `api`:** when you add a component, keep the old canonical constructor as an overload (as `ToolCall` did twice), so code that creates the record keeps compiling.
3. **Sealed types** (`ToolResult`, `PromptResult`, `ResourceResult`, `ExternalJobStatus`): applications create and return them but do not `switch` over them, so a variant can be added in a minor release. Say so in the Javadoc of any new one.
4. **Provisional SPI** (`TaskStore`, `TaskRecord`): may change in a minor release if the changelog says so.
5. **New internals** get an "Internal" paragraph in the class Javadoc, as the existing ones have, and are not added to the stable list.
6. **Settings:** a new setting needs a default that keeps the old behaviour, a line in the README "Configuration" table, and a failure at startup (not at the first request) if its value is unusable.
7. **Protocol:** 1.x supports the specification 2026-07-28 only. A change that depends on another revision is a design discussion first.

## A change is done when

- It has tests: a unit test for the logic, and an integration test (`beanwire-it-server`) if it changes what a client sees. Wait for observable state in tests, never for time (`awaitRuns(n)`, not `sleep`).
- Public declarations have Javadoc that says what the caller gets, not how it works.
- `CHANGELOG.md` has an entry under "Unreleased" (Added, Changed or Fixed). A breaking change to a provisional type says "Breaking for ..." and names who is affected.
- The README is changed where it describes the behaviour.
- `mvn clean verify` and `scripts/release-check.sh` pass; for anything near the transport or authentication, `scripts/it.sh --servers payara,wildfly,liberty` as well, and for anything a client sees on the wire, the interop module (`-Pinterop`).

## CI and dependencies

- Workflows live in `.github/workflows` (`ci.yml` on every push and pull request, `interop.yml` weekly, `codeql.yml` for static analysis). Dependabot (`.github/dependabot.yml`) proposes dependency and action updates weekly, grouped.
- **Actions are pinned to commit SHAs**, with the version as a comment (`uses: actions/checkout@<sha> # v6.0.1`), because a tag can be moved by the action's owner. `scripts/pin-actions.sh` pins any reference that is still a tag; `scripts/pin-actions.sh --check` lists them. A new or changed `uses:` line in a pull request is pinned the same way.
- A new dependency, also a test or plugin dependency, needs the Foundation's license check (see above). Prefer stable releases: no alpha, beta or milestone versions outside the opt-in interop module.

## Style

Follow the code around your change (aligned field declarations, blank lines between groups of members) and do not reformat lines you did not change.

## Security

Do not report vulnerabilities in a public issue. See `SECURITY.md`.
