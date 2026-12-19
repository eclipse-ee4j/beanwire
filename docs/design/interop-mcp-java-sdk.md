<!--
    Copyright (c) 2026 Contributors to the Eclipse Foundation

    This program and the accompanying materials are made available under the
    terms of the Apache License, Version 2.0 which is available at
    https://www.apache.org/licenses/LICENSE-2.0.

    SPDX-License-Identifier: Apache-2.0
-->

# Interoperability tests with the official MCP Java SDK

Module `beanwire-it-interop`, Maven profile `interop`, CI workflow `.github/workflows/interop.yml`. Added on 2026-11-29.

## What it checks

Two test classes, each against a real server on Payara Micro started with Testcontainers:

| Test class | Client | Server |
| --- | --- | --- |
| `SdkClientAgainstBeanWireIT` | the SDK's stateless client (`io.modelcontextprotocol.modern.client.McpSyncClient`) | `beanwire-example-server` (`mcp-example.war`) |
| `BeanWireClientAgainstSdkIT` | `beanwire-mcp-client` | `SdkServer`, a server written with the SDK's stateless API and packaged by this module as `mcp-interop-sdk-server.war` |

Covered in both directions: `server/discover`, `tools/list`, `tools/call` with `structuredContent`, UTF-8 in arguments and results, progress over SSE, a multi round-trip elicitation (accepted and declined), invalid arguments (an `isError` result on both sides), `resources/list`, `resources/read` (static and template), `resources/templates/list`, `prompts/list`, `prompts/get` and `subscriptions/listen` with `notifications/tools/list_changed`. `completion/complete` only from the BeanWire client. An unknown tool is checked from the BeanWire client only: the SDK client refuses to call a tool that `tools/list` does not show, so that request never reaches the server.

Not covered: OAuth, Tasks (the SDK has no Tasks support in 2.2.0), URL elicitation, pagination, cancellation, WildFly and Open Liberty (interop is about the wire protocol; the server ITs cover the three servers).

## Why it is opt-in

- **Dependencies.** The SDK brings Jackson 3, `json-schema-validator`, Reactor and SLF4J. They must not leak into the default build, into the published modules or into their dependency trees, so the module is listed only in the `interop` profile of the parent POM. It is never published (its WAR is a test fixture).
- **License check.** Even as test-only dependencies these are third-party libraries in an Eclipse repository. The Eclipse dependency license check (**TO CONFIRM** with the Foundation) has to accept them before the module is merged or run in the project's CI. With SDK 2.2.0 the tree is (`mvn -Pinterop dependency:tree -pl beanwire-it-interop`, 2026-11-29): `io.modelcontextprotocol.sdk:mcp`, `mcp-core`, `mcp-json-jackson3` 2.2.0 (MIT); `tools.jackson.core:jackson-databind` and `jackson-core` 3.1.8; `com.fasterxml.jackson.core:jackson-annotations` 2.22; `com.networknt:json-schema-validator` 3.0.8 with `com.ethlo.time:itu` 1.14.0, `tools.jackson.dataformat:jackson-dataformat-yaml` 3.2.1 and `org.snakeyaml:snakeyaml-engine` 3.0.1; `org.jspecify:jspecify` 1.0.0; `io.projectreactor:reactor-core` **3.9.0-RC1** (a release candidate, pulled in by the SDK) with `org.reactivestreams:reactive-streams` 1.0.4. The licences of everything but the SDK are for the check to confirm.
- **Speed and noise.** Two extra containers; a failure here can come from the SDK, which is outside this project.

## Why the SDK version is pinned

`mcp-java-sdk.version` in `beanwire-it-interop/pom.xml` (2.2.0 as of 2026-11-29). A new SDK release is tried on purpose, not picked up by a scheduled run: a red weekly run should mean that something changed on our side (or in the `payara/micro:latest` image), not that the SDK shipped a release. The SDK's stateless API can still change before its 3.0 (MCP Bits, 2026-11-23), so expect `SdkServer` and `SdkClientAgainstBeanWireIT` to need edits when bumping.

## How to run it

```
mvn clean install -DskipITs                         # once, so the example WAR and the client are in the local repository
mvn -Pinterop verify -pl beanwire-it-interop        # needs Docker; skips itself without it
mvn -Pinterop verify -pl beanwire-it-interop -Dit.test=BeanWireClientAgainstSdkIT   # one class
```

`-Dpayara.image=payara/micro:7.2026.11` pins the image. Reports: `beanwire-it-interop/target/failsafe-reports`.

## How to try a new SDK release

1. On a branch, change `mcp-java-sdk.version` in `beanwire-it-interop/pom.xml`.
2. Run the module locally (above), or push the branch and start the `Interop` workflow by hand (Actions, "Run workflow", pick the branch).
3. If it compiles and passes, merge the version change. If the SDK's API moved, fix `SdkServer` and `SdkClientAgainstBeanWireIT`; if a test fails on the wire, find out whose side breaks the specification before changing anything in BeanWire, and record the outcome here.
4. Add the new SDK's dependencies to the license check if they changed.

## CI

`.github/workflows/interop.yml`: weekly (Mondays 03:17 UTC) and by hand (`workflow_dispatch`), not on pushes or pull requests. It builds with `-Pinterop -pl beanwire-it-interop -am` and uploads the Failsafe reports. It is not a required check. Before a release, run it once by hand on the commit to tag (see `docs/releasing.md`).

## History

- 2026-11-29, SDK 2.2.0, run by hand in a cloud sandbox on Payara Micro 7.2026.11: SDK client against BeanWire 15 of 16 checks (the one failure was the SDK client refusing an unlisted tool, which the module now asserts as expected behaviour); BeanWire client against the SDK server 17 of 17. The same run found that BeanWire answered invalid tool arguments with JSON-RPC -32602 while the specification calls them tool execution errors; BeanWire 1.0.0 now answers with an `isError` result.
- 2026-11-29, the module itself (`mvn -Pinterop verify -pl beanwire-it-interop`, payara/micro:7.2026.11, Docker in a cloud sandbox): `SdkClientAgainstBeanWireIT` 12 of 12, `BeanWireClientAgainstSdkIT` 12 of 12.
