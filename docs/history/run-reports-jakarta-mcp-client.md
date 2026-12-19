<!--
    Copyright (c) 2026 Contributors to the Eclipse Foundation

    This program and the accompanying materials are made available under the
    terms of the Apache License, Version 2.0 which is available at
    https://www.apache.org/licenses/LICENSE-2.0.

    SPDX-License-Identifier: Apache-2.0
-->

# Run reports of jakarta-mcp-client before the move to BeanWire

Kept as history. They were written before the 0.x releases (the client was later released as 0.3.0) and refer to the old repository and to `scripts/it.sh` of the client, which is now `scripts/it-client.sh`.

- Runs of 2026-11-16 with `scripts/it-client.sh` on the author's machine (Docker Desktop, Payara Micro 7.2026.10, Keycloak 26.4): 52 unit tests; 23 integration tests (`AuthCodeIT` passed in its own run after a fix to the test's fake browser, the other 22 in the full run); the CDI check (`@McpConnection` injected into a JAX-RS resource on Payara, one shared instance per name) passed.
- Verified against real servers: discovery, tools, routed headers, progress and cancellation, elicitation, tasks, subscriptions, prompts, resources, completion is covered by a fake only in unit tests plus one integration test against the tickets server, OAuth client credentials with scope step-up, the audience rejection by the server, and the authorization code flow with PKCE against Keycloak.
- Not verified: the CDI module on WildFly and Open Liberty; the idle watchdog against a real server's keep-alive; `LoopbackAuthorizer` with a real browser (the integration test fills in the login form by HTTP); dynamic client registration and other grants are not implemented.
- Nothing is published; the API may change before 0.1.0.

- Runs of 2026-11-16 with `scripts/it-client.sh --server ...`: WildFly 42 (`latest-jdk21`): 52 unit tests and all 23 integration tests, including Keycloak and `AuthCodeIT`, CDI check ok. Open Liberty (`full-java21-openj9-ubi-minimal`): 52 unit tests and 15 integration tests, CDI check ok; the 8 tests that need the Keycloak and tickets stack skip themselves there (see above). The GitHub Action matrix has not been run yet.
