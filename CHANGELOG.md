<!--
    Copyright (c) 2026 Contributors to the Eclipse Foundation

    This program and the accompanying materials are made available under the
    terms of the Apache License, Version 2.0 which is available at
    https://www.apache.org/licenses/LICENSE-2.0.

    SPDX-License-Identifier: Apache-2.0
-->

# Changelog

## 1.0.0 (unreleased)

First release of Eclipse BeanWire. It starts from `jakarta-mcp-server` 1.1.0 and `jakarta-mcp-client` 0.3.0 (see [docs/history](docs/history) for their change logs and run reports), so it is a new project with new coordinates, not an upgrade of either.

### Changed (compared with the projects it starts from)
- **Coordinates:** groupId `org.eclipse.beanwire`; artifacts `beanwire-mcp-server`, `beanwire-mcp-server-tasks-jdbc`, `beanwire-mcp-server-bridge-jms`, `beanwire-mcp-client`, `beanwire-mcp-client-cdi`, and the new `beanwire-bom`. The table in the [README](README.md#where-this-comes-from) lists the old names.
- **Packages:** `org.eclipse.beanwire.mcp.server` (the runtime), `org.eclipse.beanwire.mcp.server.{api,auth,protocol,rest,tasks,tools,bridge}` and `org.eclipse.beanwire.mcp.client`. Behaviour, annotations and the `mcp.*` settings keys are unchanged.
- **Default server name** is `beanwire-mcp-server` (it was `jakarta-mcp-server`); the client identifies itself as `beanwire-mcp-client`. Set `mcp.server.name` or the client builder's name to keep the old values.
- **One repository, one reactor, one version** for server and client. The CDI module of the client and the example and test WARs moved into the same build.
- **Client:** dependency and plugin versions follow the parent POM (JUnit and the Maven plugins are the server's versions). The client example and test WARs build against the Jakarta EE 11 APIs (they used EE 10), and `beanwire-mcp-client-cdi` ships a version 4.1 `beans.xml`, like the server. The baseline is described in [docs/design/ee10-baseline.md](docs/design/ee10-baseline.md).
- **Licence headers:** every Java file carries the Eclipse Foundation Apache-2.0 header with an SPDX identifier.
- **Invalid tool arguments are now a tool result, not a JSON-RPC error.** Arguments that fail the input schema (including the Bean Validation constraints written into it) or cannot be converted to the parameter type are answered with `isError: true` and a message naming the argument, on HTTP 200, and the tool is not called. Before, they were a JSON-RPC `-32602` error. The specification 2026-07-28 (server/tools, "Error Handling") lists input validation errors as tool execution errors, so the model can correct the call. An unknown tool, malformed parameters, a bad cursor or a tampered `requestState` stay JSON-RPC errors. Clients that looked for `-32602` after a bad call should read `isError` instead.
- **The JAX-RS endpoint class is `McpEndpoint`** (`org.eclipse.beanwire.mcp.server.rest`); it was `McpResource`, which had the same simple name as the `@McpResource` annotation. An `Application` that lists classes in `getClasses()` names `McpEndpoint.class`.
- **The `Application` class needs no registration.** The endpoint is found by the server's own JAX-RS scan, so an application whose `Application` does not override `getClasses()` gets `/mcp` without listing anything (tested on Payara, WildFly and Open Liberty by `QuickstartIT`). Listing it in `getClasses()` still works.
- **Client: typed results.** `tools()`, `prompts()`, `resources()` and `resourceTemplates()` return `Tool`, `Prompt`, `Resource` and `ResourceTemplate` records instead of `JsonObject`; `getPrompt` returns `PromptResult` and `readResource` returns `ResourceResult` (with `ResourceContents` entries). Each keeps the server's JSON in `raw()`. `listTools()` and `discover()` still return the raw JSON.
- **Client: `callTool(name, null)` no longer compiles** (it is ambiguous next to the new map overload); call `callTool(name)` for a tool without arguments.
- **Classes not meant for extension are `final`:** `InMemoryTaskStore`, `TokenException`, `RequestCancelledException` and the client's `McpClientException`. `ToolExecutionException` stays open, so applications can subclass it for their own tool errors.
- **`beanwire-mcp-client-cdi` keeps JSON Processing out of the WAR:** it no longer brings `jakarta.json-api` and Parsson along, because the container provides them. Unit tests that run outside a container need Parsson (or another JSON-P implementation) as a test dependency.
- **Continuous integration** is one GitHub Actions workflow for the whole repository (`.github/workflows/ci.yml`): unit tests on JDK 21 and 25, the release build, the server and client integration tests on Payara, WildFly and Open Liberty, and the conformance suite. The two earlier workflows and the client's bundle-only release workflow were not carried over.

### Added (since `jakarta-mcp-server` 1.1.0, never released under the old name)
- **Experimental TomEE 11 server tests** run in a non-blocking CI job. Select TomEE locally with `scripts/it.sh --servers tomee` or `-Dmcp.server=tomee`. See [Supported servers](beanwire-mcp-server/README.md#supported-servers) for known failures.
- **JSON-B annotations in results and record parameters:** `@JsonbProperty` renames a property (on a getter, a field or a record component), `@JsonbTransient` leaves a bean property out, and `@JsonbPropertyOrder` orders the properties of a bean. The schema follows. `@JsonbDateFormat` and `@JsonbNillable` are ignored. The annotations are found by name; JSON-B stays optional.
- **CDI events for tool calls:** `ToolCalled` before and `ToolCompleted` after a tool runs, for `@Observes` and `@ObservesAsync`, with call id, tool, subject, duration, outcome (`SUCCESS`, `ERROR`, `INPUT_REQUIRED`, `TASK`, `CANCELLED`) and the exception class name; never arguments, results or messages. A failing observer is logged and does not stop the call.
- **New:** `beanwire-bom`.
- **Quickstart** (`beanwire-example-quickstart`): the smallest application with a tool, one POM and two classes, and a README that goes from nothing to a tool call in five steps. `QuickstartIT` deploys it on all three servers.
- **Getting started** (`GETTING-STARTED.md`): one walk-through from an empty project to a server with a tool and a Java client that calls it, with links to the next topics.
- **`McpToolHandler.builder(name)`** (`ToolBuilder`): a tool from a function instead of a class, for tools registered while the application runs. With a record as the arguments type, the input schema is generated and the arguments are converted and checked as for an `@McpTool` method; `outputType(...)` publishes an output schema.
- **`ToolCall.builder(name)`** for unit tests of tools, without a server.
- **Client conveniences:** `callTool(name, Map)` with plain Java values, `callTool(name)`, `ToolResult.text()` (the text blocks joined), `tool(name)`, and `McpClient` is `AutoCloseable` (closes its subscriptions and the HTTP client it created).
- **CDI client customizer:** a bean implementing `McpClientCustomizer` adjusts the builder of each injected client (elicitation handler, tasks, HTTP client), which the settings cannot express. The producer closes its clients when the application stops.
- **Security annotations fail the deployment instead of being ignored:** a bean with MCP methods, an `@McpTool`, `@McpResource`, `@McpPrompt` or `@McpComplete` method, or a handler bean that carries `@RolesAllowed`, `@DenyAll` or `@PermitAll` stops the deployment with a message naming the class and method. The library does not evaluate these annotations (its token check does not set the container's security context), so before, such a tool was silently callable by every client. Use `@McpTool(scopes = ...)` or `Caller`; an application that enforces the annotations with its own interceptor sets `mcp.security-annotations.check=false`.
- **Client reports its real version:** `clientInfo.version` is the library version (it was a fixed `0.1.0`), read from a file the build writes. `clientInfo(name, version)` still overrides it.
- **CI hygiene:** Dependabot for Maven and GitHub Actions, a CodeQL workflow, and `scripts/pin-actions.sh`, which pins the actions of every workflow to commit SHAs.
- **Javadoc for the whole stable API:** every public declaration in the packages listed under "Stable API and internals" and in the client now has a doc comment.
- **Docs: metrics and tracing** from the `ToolCalled` and `ToolCompleted` events (README "Audit, policy gates and rate limits"), with an OpenTelemetry example and its limits (the client's trace context is not on the events).
- **Interoperability tests with the official MCP Java SDK** (module `beanwire-it-interop`, opt-in with `-Pinterop`, SDK pinned to 2.2.0): the BeanWire client against an SDK server and the SDK client against the example server. Not in the default build and not published; a weekly and on-demand workflow (`interop.yml`) runs it. See [docs/design/interop-mcp-java-sdk.md](docs/design/interop-mcp-java-sdk.md).

### Known gaps
- The tree passed all local runs (2026-11-27 and 2026-12-01: build, server integration tests and client integration tests including Keycloak on Payara, WildFly and Open Liberty, conformance suite, release check). The first CI run of this repository is still to come.
- The client and its CDI module were `0.x` (the last release is 0.3.0); their API is covered by semantic versioning from 1.0.0 on, and 1.0.0 may contain changes against 0.3.0 that the old change log does not list, because the client had no change log.
