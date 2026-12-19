<!--
    Copyright (c) 2026 Contributors to the Eclipse Foundation

    This program and the accompanying materials are made available under the
    terms of the Apache License, Version 2.0 which is available at
    https://www.apache.org/licenses/LICENSE-2.0.

    SPDX-License-Identifier: Apache-2.0
-->

# Baseline: Jakarta EE 11 and Java 21, no Jakarta EE 10 or Java 17

**Decision.** BeanWire 1.0.0 targets Jakarta EE 11 and later, on Java 21 or newer. Jakarta EE 10 and Java 17 are not supported. This is a scope decision, not a measured technical limit.

## Why

- **One tested baseline.** Every integration test, the conformance suite and every example run on Jakarta EE 11 servers (Payara, WildFly, Open Liberty). A second baseline would need a second test matrix; claiming EE 10 support without one would be a claim nobody has checked.
- **Java 21.** The bytecode level is 21, and the asynchronous mode of the server uses virtual threads. Java 17 would need a fallback for that path.
- **A new project.** BeanWire 1.0.0 starts with new coordinates, so it has no existing EE 10 users to keep. Starting on the current platform avoids carrying a compatibility layer from the first release on.
- **Server and client agree.** The client libraries and the client example WARs build against the same Jakarta EE 11 APIs as the server (CDI 4.1, `beans.xml` 4.1). The plain `beanwire-mcp-client` jar needs only Java 21 and JSON-P, and also runs outside an application server.

## What would change the decision

A large part of production Jakarta EE still runs on EE 10 servers. Whether the library could run there has not been measured. The item "R8" in [backlog-post-1.0.md](backlog-post-1.0.md) describes the check: compile the sources against the EE 10 API in a scratch build and list what fails. If only a few APIs turn out to be EE 11-only, a compatibility note or a second build could be worth it after 1.0.0. Until then, the README makes no EE 10 claim.

**First measurement (2026-12-01, compile only).** The main sources of `beanwire-mcp-server`, `beanwire-mcp-server-tasks-jdbc` and `beanwire-mcp-server-bridge-jms` compile with `javac --release 21` against `jakarta.jakartaee-web-api` **10.0.0** (plus `jakarta.jms-api` 3.1.0) with no errors; `beanwire-mcp-client-cdi` too, apart from MicroProfile Config, which was simply missing from that scratch class path. So the code uses no API that is new in EE 11 directly. That says nothing yet about runtime behaviour: the jars ship `beans.xml` version 4.1 (CDI 4.0 servers may refuse or ignore that version), optional APIs are found by reflection, and no test ran on an EE 10 server. Java 21 stays required either way. The next step, after 1.0.0, would be one integration-test run on an EE 10 server that supports Java 21 (for example Payara 6 or WildFly 30 to 34) before any claim.
