<!--
    Copyright (c) 2026 Contributors to the Eclipse Foundation

    This program and the accompanying materials are made available under the
    terms of the Apache License, Version 2.0 which is available at
    https://www.apache.org/licenses/LICENSE-2.0.

    SPDX-License-Identifier: Apache-2.0
-->

# BeanWire MCP Client

A client for the Model Context Protocol, spec **2026-07-28** (Streamable HTTP, stateless), for Java 21 and Jakarta EE. The core depends only on Jakarta JSON Processing and `java.net.http`; it runs in any JVM and has no CDI. It is the counterpart of `beanwire-mcp-server`.

Not supported on purpose: sampling, roots, logging, dynamic client registration, JSON-RPC batching, the old HTTP+SSE transport and earlier protocol versions.

## Use

```java
try (McpClient client = McpClient.builder(URI.create("http://localhost:8080/mcp")).build()) {
    for (Tool tool : client.tools()) {                                   // cached for the server's ttlMs
        System.out.println(tool.name() + ": " + tool.description());
    }
    ToolResult result = client.callTool("search_tickets", Map.of("text", "printer", "limit", 5));
    System.out.println(result.isError() ? "failed: " + result.text() : result.text());

    PromptResult prompt = client.getPrompt("triage", Map.of("ticketId", "1"));
    ResourceResult ticket = client.readResource("ticket://1");
    System.out.println(ticket.text());
}
```

Results are records: `Tool`, `Prompt`, `Resource`, `ResourceTemplate`, `ToolResult`, `PromptResult`, `ResourceResult`. Each keeps the server's JSON in `raw()` for anything newer than this client. Arguments go in as a `Map` of strings, numbers, booleans, lists and maps, or as a `JsonObject`; `callTool(name)` calls a tool without arguments. A client is thread-safe and meant to be shared; `close()` ends its subscriptions and the HTTP client it created (not one you passed to `httpClient(...)`).

| Need | API |
|---|---|
| Per-request protocol headers, `Mcp-Param-*` mirroring from `x-mcp-header` | automatic in `callTool` |
| Progress, cancellation | `callTool(name, args, ProgressListener)`, `startToolCall(...).cancel()` |
| Asking the user (elicitation, form and URL) | `builder.elicitation(handler, modes...)`; the multi round-trip loop is automatic |
| Tasks | `builder.tasks()`, then `getTask`, `updateTask`, `cancelTask`, `awaitTask`, `callToolAndAwait` |
| Argument completion | `completePrompt`, `completeResource` |
| Change notifications | `listen(ListenFilter, McpListener)` (reconnects with backoff); `keepListsFresh()` drops cached lists on `list_changed` |
| OAuth, client credentials | `builder.oauthClientCredentials(id, secret, scopes...)`; discovery, token caching and scope step-up are automatic |
| OAuth, a user signs in (authorization code with PKCE) | `builder.oauthAuthorizationCode(clientId, authorizer, scopes...)`, with `LoopbackAuthorizer.create()` for programs on the user's machine |
| Fixed token | `builder.bearerToken(Supplier<String>)` |

Authorization: the client reads the 401 challenge, finds the authorization server through the protected resource metadata (RFC 9728) and the authorization server metadata, and requests a token with `resource=<endpoint>` (RFC 8707). A 403 `insufficient_scope` is answered once with a token for the larger scope set. http is accepted for localhost only. The authorization code flow (public client registered in advance, PKCE S256 required, `state` and the RFC 9207 issuer checked, refresh token used) is available through an `Authorizer`; dynamic client registration is not.

## CDI

The module `beanwire-mcp-client-cdi` provides `@Inject @McpConnection("tickets") McpClient client;` with the settings (MicroProfile Config where the server has it, otherwise system properties or environment variables) `mcp.client.tickets.url`, `.client-id`, `.client-secret`, `.scopes`, `.token-endpoint`, `.bearer-token`, `.timeout-seconds`. For anything the settings do not cover (an elicitation handler, the tasks extension, a custom `HttpClient`), add a bean that implements `McpClientCustomizer`: it gets the connection name and the builder before each client is built.

```java
@ApplicationScoped
public class TicketsClientSetup implements McpClientCustomizer {

    @Override
    public void customize(String connection, McpClient.Builder builder) {
        if (connection.equals("tickets")) {
            builder.tasks().elicitation(request -> Elicitation.Response.decline());
        }
    }
}
```

The producer closes its clients when the application stops. The module relies on the container's JSON Processing implementation and does not bring one into the WAR. `beanwire-it-client-cdi` is a test WAR (`GET /api/tools`) that checks the injection and a customizer on a real server.

## Build and test

Everything in one terminal: `scripts/it-client.sh` builds the server WARs and the client modules, starts the containers, runs all tests and the CDI check, and stops the containers. `--server payara|wildfly|liberty` picks the application server the WARs run on (default `payara`, or env `MCP_SERVER`; `MCP_IMAGE` overrides the image). `--keep` leaves them running, `--stop` removes them, `--no-build` skips the Maven builds. Logs go to `target/it-logs/`. On Open Liberty the Keycloak and tickets part is left out (the server's tickets example needs a data source there), so `AuthIT`, `AuthCodeIT` and `PromptsResourcesIT` skip themselves. The CDI module reads its settings from MicroProfile Config where the server has it (Payara) and otherwise from system properties and environment variables (WildFly, Open Liberty); the CI workflow runs all three servers as a matrix. The manual way:

```
mvn clean verify
mvn clean verify -Dmcp.fixture.url=... -Dmcp.example.url=... -Dmcp.tasks.url=... -Dmcp.auth.url=...
```

The integration tests skip themselves without their property: `mcp.fixture.url` (the `beanwire-it-server-fixture` WAR), `mcp.example.url` (`beanwire-example-server`), `mcp.tasks.url` (`beanwire-example-server-tasks` with `MCP_TASKS_ENABLED=true`), `mcp.auth.url` (the Keycloak and tickets stack).

## Status

**Part of BeanWire 1.0.0.** The code was written and tested as `jakarta-mcp-client`, last released as 0.3.0 on Maven Central (group `eu.hansolo.mcp`); BeanWire 1.0.0 is its first stable release, and the API is covered by semantic versioning from that release on. The client has been used with far fewer servers than the server has clients, so expect the first minor releases to add more than to change. Tested servers:
- The [BeanWire MCP server](../beanwire-mcp-server/README.md) of this repository, on Payara Micro, WildFly and Open Liberty. This is what the automated tests run against.
- A Quarkus server that uses the framework's MCP support, in an agent-to-agent demo: tool calls with streamed progress, without authentication, no problems seen. Reported by the author; not part of the automated tests, and the exact Quarkus extension and version were not recorded.

Not yet tried against a server written by someone else: tasks, elicitation, `subscriptions/listen` and OAuth. Not implemented: sampling, roots, logging, dynamic client registration, batching and the old SSE transport. Calls other than `subscriptions/listen` are not retried. If something does not work with your server, an issue with the server name and the failing call is the most useful report.


Run reports from before the move to BeanWire: [docs/history/run-reports-jakarta-mcp-client.md](../docs/history/run-reports-jakarta-mcp-client.md). The renamed tree passed the client integration tests on Payara on 2026-11-27 (23 tests, the CDI test WAR and both agent examples); WildFly and Open Liberty follow in CI.
