<!--
    Copyright (c) 2026 Contributors to the Eclipse Foundation

    This program and the accompanying materials are made available under the
    terms of the Apache License, Version 2.0 which is available at
    https://www.apache.org/licenses/LICENSE-2.0.

    SPDX-License-Identifier: Apache-2.0
-->

# Releasing BeanWire

This document replaces the release checklists of the two projects BeanWire started from (kept in [docs/history](history)). They describe a release by one person through a personal Central Portal account; BeanWire releases through the Eclipse Foundation, and the parts that depend on that are marked **TO CONFIRM**.

## Published artifacts

`beanwire-parent`, `beanwire-bom`, `beanwire-mcp-server`, `beanwire-mcp-server-tasks-jdbc`, `beanwire-mcp-server-bridge-jms`, `beanwire-mcp-client`, `beanwire-mcp-client-cdi`. The example, fixture and integration-test modules are not published.

## A. Before the tag

- [ ] Clean checkout of the commit to tag, on the default branch, CI green: unit tests (JDK 21 and 25), release build, integration tests on Payara, WildFly and Open Liberty, client integration tests, conformance suite.
- [ ] Review the experimental TomEE server test report for new failures. The [known limitations](../beanwire-mcp-server/README.md#supported-servers) do not block a release.
- [ ] The `Interop` workflow (MCP Java SDK interoperability, [docs/design/interop-mcp-java-sdk.md](design/interop-mcp-java-sdk.md)) passes when started by hand on the commit to tag, or `mvn -Pinterop verify -pl beanwire-it-interop` passes locally. Note the SDK version it ran with in the release notes.
- [ ] `scripts/release-check.sh` passes locally (jar, sources and Javadoc for every published module; a Javadoc error fails it).
- [ ] CHANGELOG: rename "unreleased" to the version and date; every entry is new since the previous release.
- [ ] README "Status" sections say what was run on the release commit, not what was run before.
- [ ] Dependency licenses are cleared (**TO CONFIRM**: the Eclipse dependency license check) and `NOTICE.md` is current.
- [ ] Every source file has the Eclipse license header.
- [ ] An outsider has followed only the README to a running tool and to a running client call.

## B. Version

```bash
mvn versions:set -DnewVersion=1.0.0 -DgenerateBackupPoms=false
```

- [ ] Every `pom.xml` says the new version (parent, BOM, all modules); the README snippets say it too.
- [ ] Commit ("Release 1.0.0") and tag `v1.0.0`.

## C. Publish (**TO CONFIRM**)

The `release` profile of the parent POM signs with GPG and uploads to the Central Portal with `central-publishing-maven-plugin`:

```bash
mvn -Prelease clean deploy -pl .,beanwire-bom,beanwire-mcp-server,beanwire-mcp-server-tasks-jdbc,beanwire-mcp-server-bridge-jms,beanwire-mcp-client,beanwire-mcp-client-cdi
```

For `org.eclipse.*` the Foundation normally provides the signing and the upload credentials and may require the release to run on its own build infrastructure; ask the project's release engineering contact which applies, then replace this section and the profile. A Maven Central release cannot be deleted afterwards.

## D. After

- [ ] Push the commit and the tag; create the release page with the CHANGELOG text.
- [ ] Set the next version (`mvn versions:set -DnewVersion=1.0.1-SNAPSHOT -DgenerateBackupPoms=false`), add an empty "unreleased" section to the CHANGELOG, commit.
- [ ] A test application builds against the released version from Central, not from `~/.m2`.
- [ ] Eclipse release record or review, if the project process asks for one (**TO CONFIRM**).

## If something goes wrong

- Validation fails: fix and upload a new bundle; nothing was published.
- A bug shows up after publishing: fix it in a patch release. Do not move the tag.
