<!--
    Copyright (c) 2026 Contributors to the Eclipse Foundation

    This program and the accompanying materials are made available under the
    terms of the Apache License, Version 2.0 which is available at
    https://www.apache.org/licenses/LICENSE-2.0.

    SPDX-License-Identifier: Apache-2.0
-->

# Backlog after 1.0.0: make the library feel native to Jakarta EE developers

Basis: the tree from your zip of 2026-11-13, read by me, never compiled. Tags: [Certain] seen in the code, [Likely] inference, [Guessing] gap filling. Trigger: a real user hit `LocalDateTime` in a tool result and got `IllegalStateException: Cannot convert java.time.LocalDateTime to JSON`.

## 0. Ground rules (the uncomfortable part)

1. [Certain] "Everything Jakarta EE users are used to" has no end. Without a rule, the backlog becomes JSON-B, JPA, Bean Validation, Security, Config and Telemetry all at once, and 1.x turns into a second framework. Proposed admission rule: an item goes in only if (a) it is part of a Jakarta EE or MicroProfile standard, (b) it appears in an ordinary DTO or service class, and (c) its mapping to JSON and to a JSON Schema is unambiguous. Fails the rule: Jackson annotations, Spring types, lazy JPA graphs.
2. [Likely] None of this belongs in 1.0.0. Every item below is additive (new types, new optional behaviour), so it fits a minor release under the evolution rules. I would use a different approach than squeezing `java.time` into 1.0.0, because 1.0.0 means freeze and real-host testing. The risk of waiting is that early users meet the error again; the mitigation is the README note and the cookbook (item 12), which cost nothing.
3. [Likely] Release budget: batch the P1 items into one 1.1.0 instead of one release per type. Each release costs several "releases" on Central.
4. Rule for behaviour: unsupported stays loud. Never fall back to `toString()`; the failure at startup or in the result is a feature.

## 1. What exists today (so the gaps are real)

- [Certain] Return mapping (`JsonMapper`, `ResultMapper`): strings, booleans, integers, `BigInteger`, `BigDecimal`, `float`/`double`, enums, `Optional`, `Map`, collections, arrays, records, JSON-P types. Everything else throws `IllegalStateException`. A record becomes `structuredContent` with an `outputSchema`; scalars become text; a `List` or `Map` becomes text containing JSON.
- [Certain] Parameter conversion (`JsonConverter`) and schema generation (`SchemaGenerator`): the same list, with records as the only structured type. Other classes fail with "no converter" / "supported are scalars, enums, List/Set/Collection/arrays, Map<String,V>, records, Optional and the JSON-P types".
- [Certain] Exceptions from a tool: `ToolExecutionException` becomes `ToolResult.error(message)`. Any other exception is rethrown by `AnnotatedToolHandler`; [Certain] the README says it is logged and replaced by a generic message, so agents cannot self-correct (the exact handler path for tools was not opened; prompts show the same pattern: `McpProtocolException.internal("Prompt failed")`).
- [Certain] `Settings` reads system properties and environment variables only.
- [Likely] Nothing in `beanwire-mcp-server` uses Bean Validation, JSON-B annotations, `SecurityContext` or MicroProfile APIs (my grep matched only the example apps, the REST classes and the task service; check each before starting).
- [Certain] CDI interceptors on tool beans work (`InterceptorsIT`); `@RolesAllowed` is not covered.

## 2. Backlog

Priority = onboarding pain divided by cost. Size: S under a day, M a few days, L a week or more.

### P1: first minor release (1.1.0)

| # | Item | Why | Design sketch | Size |
| --- | --- | --- | --- | --- |
| 1 | **`java.time` and common value types** in and out: `LocalDate`, `LocalTime`, `LocalDateTime`, `OffsetDateTime`, `ZonedDateTime`, `Instant`, `Duration`, `Period`, `Year`, `YearMonth`, plus `UUID`, `URI`, `URL`, `Locale`, `Currency`, `java.util.Date` and `Calendar` (as `Instant`) | The reported case. JSON-B users expect it. | ISO-8601 strings via the types' own `toString()`/`parse()`. Schema `{"type":"string","format":"date-time"}` (`date`, `time`, `duration`, `uuid`, `uri`). `LocalDateTime` has no zone: document that it is passed through untouched. Parse errors become -32602 with the path and the expected format. `SchemaValidator` already has a `formats` switch ([Certain], the `validate(..., boolean formats)` overload): check that it covers these formats. | M, **done** (class `ValueTypes`, 1.1.0). Not included: `Year`, `MonthDay`, `Calendar`, `URL`. |
| 2 | **Plain JavaBeans and POJOs** as parameters and results (getters/setters, public fields), not only records | Jakarta DTOs and legacy services are rarely records. | Same rules as records, read via getters; setters or a no-arg constructor for input. Explicit exclusion: classes with cycles beyond the depth limit, and JPA proxies (fail with a clear message). Needs a decision, see D1. | L, **partly done** (class `Beans`, 1.1.0): results only, as decided in D1 (getters and public fields, depth 8, cycles and proxies refused). Not done: beans as parameters (setters, constructors). |
| 3 | **Exception mapping**: a `ToolExceptionMapper` extension point, plus defaults for `IllegalArgumentException`, `jakarta.ws.rs.WebApplicationException` (and its subclasses such as `NotFoundException`), `jakarta.validation.ConstraintViolationException` and `EJBException` causes | Today an ordinary exception loses its message; agents need the message to retry. | CDI bean(s) implementing the mapper, ordered by `@Priority`. Default: `ToolResult.error(message)` for a short allow-list; internal errors stay opaque (no stack traces, no secrets). | M, **done** (`ToolExceptionMapper`, class `ToolFailures`, 1.1.0). The allow-list is `ToolExecutionException`, JAX-RS 4xx and `ConstraintViolationException`; `IllegalArgumentException` stays opaque unless a mapper says otherwise, because its message is often internal. |
| 4 | **Bean Validation** on parameters and record components: `@NotNull`, `@Size`, `@Min`, `@Max`, `@Pattern`, `@Email`, `@Positive` and so on | The most familiar way of describing constraints. | Two parts: (a) map to schema keywords (`minLength`, `maximum`, `pattern`, `format`) so the model sees them; (b) validate at call time with the container's `Validator` when it is present (optional dependency), and map violations to -32602 or a tool error. Keep (a) without (b) as the fallback. | M to L, **done** (class `Constraints`, 1.1.0). Part (a) only: the argument validation against the schema is the call-time check, so no `Validator` is called by the library; the container validates CDI bean calls itself, and its `ConstraintViolationException` message is shown (item 3). Not mapped: `@Digits`, `@Past`, `@Future`, `@AssertTrue`, groups, custom constraints. |
| 5 | **Cookbook README section "Coming from REST/JSON-B"**: types table, what to return, how to wrap a REST resource, LocalDateTime example | Zero code, immediate relief. | A table "type, accepted, schema, notes" generated from the code's tests so it stays true. | S, **done** (README "Coming from REST and JSON-B", 1.0.0). |

### P2: next minor (1.2.0)

| # | Item | Why | Design sketch | Size |
| --- | --- | --- | --- | --- |
| 6 | **JSON-B annotations** honoured when JSON-B is on the classpath: `@JsonbProperty`, `@JsonbTransient`, `@JsonbDateFormat`, `@JsonbNillable`, `@JsonbCreator` | DTOs already carry them. | Read the annotations reflectively inside `JsonMapper`, `JsonConverter` and `SchemaGenerator` (no hard dependency). Do not delegate to a `Jsonb` instance: the schema must match the output, and two serializers drift apart. | M, **done** (class `Jsonb`, 1.2.0). `@JsonbProperty`, `@JsonbTransient` and `@JsonbPropertyOrder` only; `@JsonbDateFormat`, `@JsonbNillable` and `@JsonbCreator` are not honoured (dates stay ISO, creators belong to beans as parameters). |
| 7 | **`jakarta.ws.rs.core.Response` as a return type** (status and entity) | The user's own scenario: tools that wrap REST endpoints. | Map 2xx entity to the normal result, other statuses to `ToolResult.error` with the entity text. | S, **done** (in `ResultMapper`, 1.1.0). A 5xx status is the generic error, not the entity text. |
| 8 | **MicroProfile Config** as an extra source in `Settings` (after system properties and environment, before defaults) | Expected in MP runtimes (Payara, Open Liberty, WildFly). | Optional lookup through `ConfigProvider` when present; keys stay the same. A frozen settings-key list means the order of sources must be documented. | S, **done** (in `Settings`, 1.1.0): system property, environment, MicroProfile Config, default. |
| 9 | **CDI events for tool calls** (`ToolCalled` before, `ToolCompleted` or `ToolFailed` after, with tool name, caller subject, duration, outcome; no arguments by default) | The colleague's audit-event idea, and an observer is more familiar than an interceptor. Also the hook for MicroProfile Telemetry/Metrics. | Fire from the handler path; the event types are new API, so they need the freeze review. | M, **done** (`ToolCalled`, `ToolCompleted`, class `ToolEvents`, 1.2.0). No arguments or messages in the events by design; task work fires no event. |
| 10 | **Security bridging**: `@RolesAllowed` and `isUserInRole` mapped from token claims | Row 7 of the colleague's list; [Certain] not covered today. | The `Caller` already holds scopes and claims; a role-claim setting (`mcp.auth.roles-claim`) plus a CDI interceptor binding for `@RolesAllowed` on tool beans. Needs care: container security is not active on the MCP endpoint, so this is the library's own check, and the docs must say so. Until then, R30 makes the annotations fail loudly instead of being ignored. | M (post-1.0; the 1.0.0 safeguard is R30) |

### P3: investigate, no commitment

| # | Item | Notes | Size |
| --- | --- | --- | --- |
| 11 | **Expose an existing JAX-RS resource method as a tool** (annotation on the resource) | Directly serves "trigger REST endpoints", but the mapping of path/query/body parameters, security context and filters is a design project of its own. [Likely] recommend the pattern "tool bean calls the same service" (as duck-clinic did) and revisit only if users ask. | L |
| 12 | **Async tools** (`CompletionStage`, `@Asynchronous`, `ManagedExecutorService`) | The Tasks extension already covers long-running work; a second async model confuses. | M |
| 13 | **Transactions and Fault Tolerance**: test and document `@Transactional` and the MicroProfile Fault Tolerance annotations (`@Timeout`, `@Retry`) on tool beans | [Likely] both work through the CDI proxy, as other interceptors already do (`InterceptorsIT`). Needs one integration test on Payara, WildFly and Open Liberty before the README promises either. Fault Tolerance is not in the Web Profile, so the test must check it is present and the README must name it as optional (decision D2). Open question for `@Retry`: a retried tool call must not fire `ToolCalled` twice or run a non-idempotent tool twice without the developer knowing; document what the events show. | S |
| 14 | **More collection shapes**: `Map<K,V>` with non-String keys, `Iterable`, `Stream` | Low demand; `Map<String,V>` covers JSON. | S |
| 15 | **Jakarta Agentic AI binding** | The spec is a draft (1.0.0-M1) with no tool-calling support; nothing to bind to yet. | n/a |

## 3. Decisions (answered 2026-11-18)

- **D1 POJOs:** agreed. Support plain beans with getters up to a depth limit; reject proxies and cycles with a clear error; recommend DTO records in the cookbook.
- **D2 Dependencies:** agreed. Other Jakarta and MicroProfile specs stay optional (reflection, `Instance<Validator>`, `Class.forName`); `beanwire-mcp-server` keeps `jakartaee-web-api` as its only provided dependency.
- **D3 Order:** agreed as proposed. Item 5 now (README only), 1.1.0 = items 1, 3, 4, then 1.2.0 = items 2 and 6 to 10 as the P-table says.
- **D4 Timing:** nothing starts before 1.0.0. The 1.0.0 release is not before the beginning of December (Central limit). Only documentation that changes no code and no promise may go in earlier: item 5 (`README-cookbook-section.md`). Every other item waits until 1.0.0 is out.

## 4. Open facts to verify before work starts

- Whether `SchemaValidator` formats cover `date-time`, `date`, `time`, `uuid`, `uri`, `duration`.
- Whether `Settings` has other callers that would break when a config source is added.
- Which of the three servers (Payara, WildFly, Liberty) expose Bean Validation and MicroProfile Config by default in the IT setup.

## 5. Rounding out the server (beyond the Jakarta onboarding items)

Basis: README "Not implemented yet", "Non-goals" and "Decisions worth a second look", `docs/design/*`, and what we learned in the 0.9.0 and 1.0.0 work. Tags: [Certain] seen in the repo or stated by you, [Likely] inference, [Guessing] gap filling. "When": **pre-1.0** means no code or promise changes (docs, CI, tests, GitHub settings) and may happen now; **post-1.0** waits for the release.

### 5.1 Gates for 1.0.0 (mostly yours; listed so they are not forgotten)

| # | Item | When | Notes |
| --- | --- | --- | --- |
| R1 | Real-host tests with OAuth: MCP Inspector against the Keycloak realm; one skills host; Claude Desktop | pre-1.0 | [Certain] duck-clinic was tested unauthenticated with Inspector and Claude Code; the OAuth path with a real host is untested. |
| R2 | duck-clinic (or another app) on Liberty and WildFly, not only Payara | pre-1.0 | The library's own ITs cover the three servers; an application with a real data layer is a different test. |
| R3 | An outsider reads only the README and gets a tool running | pre-1.0 | The "Adding the library to your own application" section is the target. |
| R4 | Javadoc batch 14 (about 149 undocumented public declarations in the frozen packages, worst first: `Content`, `AuthConfig`, `TaskRecord`, `Elicitation`, `McpProtocolException`, `ToolResult`, `Apps`) | **done before 1.0.0** (2026-12-01): every public declaration in the stable packages and the client has a doc comment (javadoc `-Xdoclint` reports none missing there); the internal classes still have about 80 undocumented members, which is allowed | Doc comments only. |
| R5 | Answer D4 (the protocol policy paragraph) and whether `Apps` / `McpAppsExtension` are provisional like Tasks | **done** (README "Stable API and internals": `Apps` and `McpAppsExtension` are provisional like Tasks, and the protocol paragraph is written) | Both belong in the README "Stable API and internals" section. |
| R6 | CHANGELOG hygiene: check the 0.9.0 date, move entries that were not in 0.9.0 (for example `InterceptorsIT`) to Unreleased | **not applicable** to BeanWire: its CHANGELOG starts at 1.0.0; the 0.9.0 entries are history of `jakarta-mcp-server` (`docs/history`) | |
| R7 | Create the `v0.7.0` GitHub release if it is still missing | **not applicable** to BeanWire (a release of the retired `jakarta-mcp-server` repository; Han decides whether the old repository still needs it) | |
| R30 | **Safeguard for security annotations on tool beans**: fail the deployment at startup when a tool bean or tool method carries `@RolesAllowed`, `@DenyAll` or `@PermitAll`, because the library does not evaluate them (README "Not covered", `SECURITY.md`). At minimum log a warning; failing is preferred. | **done before 1.0.0** (2026-12-01): `SecurityAnnotations`, checked by `CdiAnnotationScanner`; opt-out `mcp.security-annotations.check=false` (any other value than true/false fails); unit test `SecurityAnnotationsTest`; README, SECURITY.md, CHANGELOG | [Certain] today the annotations are silently ignored, so a developer who writes `@RolesAllowed("admin")` gets an unprotected tool. [Certain] the same pattern exists: `McpStartup` already fails startup for declared scopes when `mcp.auth.enabled` is false. Find the annotations by name (they are in the Web Profile, but keep D2's style). The error names the tool and points to `@McpTool(scopes = ...)` and `Caller`. Consider an opt-out setting for developers who enforce the annotations themselves through their own interceptor. Mapping token claims to roles is the follow-up, item 10. Small: no new API, one startup check, one test. |

### 5.2 Compatibility and reach

| # | Item | When | Notes |
| --- | --- | --- | --- |
| R8 | **Jakarta EE 10 and Java 17 baseline: find out whether the library could run there** | investigated 2026-12-01 (compile only): the server modules compile against the EE 10 API without errors, see `ee10-baseline.md`; runtime on an EE 10 server untested, any change post-1.0 | [Guessing] a large part of production Jakarta EE (Payara 6, WildFly 3x, older Liberty, TomEE) is still on EE 10. Today the build is EE 11 (`jakartaee-web-api` 11.0.0, provided), bytecode Java 21, and async mode uses virtual threads. If only a few APIs are EE 11-only, a compatibility note or a second build could be a large adoption win; if many are, say so in the README. Measure first: compile the sources against the EE 10 API in a scratch build, list what fails. |
| R9 | Wider server matrix: GlassFish, TomEE, Quarkus/Helidon (as far as they offer the needed APIs) | post-1.0 | [Certain] today: Payara, WildFly, Liberty. Add to `it.sh` only if cheap; otherwise document "untested". |
| R10 | Host compatibility table in the README: which MCP hosts were tried (Inspector, Claude Code, Claude Desktop, VS Code, others), with the version and what worked | pre-1.0 (README) | [Likely] users ask this first. Fill it from real tests only. |
| R11 | Interop with other implementations: run the Java SDK 3.x client (once it supports 2026-07-28) against our server, and our Jakarta client against other servers | post-1.0 | [Certain] 3.x is planned, not released. The separate client project is the first counterpart. |
| R32 | **stdio transport for the client** (`beanwire-mcp-client` only), so it can start and talk to local MCP servers that are run as a child process | post-1.0 (decided 2026-11-29: not for 1.0.0) | The client core has no CDI, so a transport that starts a process and speaks JSON-RPC over stdin and stdout fits there; the CDI module stays HTTP-only. Not for the server: a Jakarta EE server is never started as a child process by an MCP host, stdio has no HTTP and so no token authentication, and CDI scopes, the JDBC task store and clustering assume a long-running server. Local hosts that only speak stdio can reach the server through a stdio-to-HTTP proxy. Say this in the server README's non-goals when R32 is built. |

### 5.3 Spec tracking

| # | Item | When | Notes |
| --- | --- | --- | --- |
| R12 | A written process for the next spec revision: watch the spec repository, decide how two versions could be served at once, and what stays in `McpVersions` | post-1.0 | Follows from D4: 1.x supports 2026-07-28; a later version arrives in a minor release if the API can carry it, otherwise in 2.0. [Certain] the next revision is planned for 2027-03-30 (SEP-3398, accepted 2026-10-14), then every last Tuesday of March and September; scope freezes about 2.5 months before (mid-January 2027). Roadmap topics most likely to touch BeanWire: a redesigned `tools/call` result shape (`content` vs `structuredContent`), ETags, HTTP over stdio, DPoP. Checked 2026-12-17: draft changelog has only a CIMD reference update and optional `_meta` restored on elicitation, sampling and roots types (no change needed). |
| R13 | Extension tracking: Tasks, Apps and Skills follow their own specifications and are younger than the core | ongoing | Changelog entry per change; re-run `scripts/client-check`. Checked 2026-12-17: Skills published as v0.1.0 (Beta, 2026-11-20), implementation matches except optional prefixed and nested skill paths (README updated); Apps v2.2.0 changes are draft only (R34); Tasks unchanged. Checked 2027-01-02: no new release of Skills or Apps; the Events extension (Beta) was missed before and is now R35. |
| R14 | Conformance: the suite is pinned to 0.2.0 (stable, 2026-12-17); its `tasks-status-notifications` scenario runs no checks | ongoing | Dependabot does not see this version, so look for a new release by hand and change `scripts/it.sh` and `ci.yml` together. Run on Payara on 2027-01-02: 196 passed, 0 failed, the same result per scenario as 0.2.0-alpha.12. Still to run with 0.2.0: WildFly and Open Liberty. The three `sep-2640-skills-*` scenarios are not part of `--requirements 2026-07-28`, and the conformance WAR has no skill. Run by hand against the `beanwire-it-server-fixture` WAR on Payara on 2027-01-02: 43 passed, 0 failed, 2 warnings (the resource name and description of `SKILL.md` should match its frontmatter; the scenario takes them from `resources/list`, where BeanWire does not list skill files). Possible next step: give the conformance WAR a skill and run them in CI. |
| R15 | Tasks for methods other than `tools/call` | post-1.0 | [Certain] listed under "Not implemented yet"; the spec is still open on it. |
| R16 | Further bridge transports (Kafka, a database notification, Redis, HTTP) | post-1.0, on demand | [Certain] only Jakarta Messaging exists; `McpNotificationBridge` is the extension point. Do not build without a user asking, because each is a new artifact on Central. |
| R33 | **Server Cards** (SEP-2127, Final, Extensions Track): serve a static JSON card at `<mcp-url>/server-card` with the server's name, version, description, remote endpoint and supported protocol versions, so clients and registries can discover the server before connecting | post-1.0 (added 2026-12-17, Han) | [Certain] optional and additive; no core message changes. The card must not list tools, resources, prompts, capabilities or extensions, and must stay consistent with `server/discover` (clients prefer the live values). Public, read-only, CORS `*` allowed, cache headers. The normative schema is `schema.ts` in `modelcontextprotocol/experimental-ext-server-card` (graduating to `ext-server-card`); pin the version used. Likely a JAX-RS resource next to `McpEndpoint`, values from the existing settings (`mcp.server.name` etc.), off by default or on with a setting. Not in BeanWire today. |
| R34 | **MCP Apps 2.2 helpers**: `_meta.ui.entrypoints` on tools (`global`, `thread`), `availableDisplayModes` / `preferredDisplayMode` in `_meta.ui` on UI resources, and a note on the page-side `ui/set-view-state` message | post-1.0, once these fields are in a stable Apps spec (added 2026-12-17, Han) | [Certain] ext-apps v2.2.0 (2026-12-16) adds them to the **draft** Apps spec only; the stable 2026-01-26 spec is unchanged. [Certain] `Apps.validateToolMeta` only checks `resourceUri` and `visibility`, so applications can already put the new keys into `_meta.ui` by hand. Work: builder methods on `Apps.toolMeta` / `Apps.ResourceMeta`, validation of the allowed values, an `AppsIT` check, README. `appCapabilities.availableDisplayModes` is deprecated there in favour of the resource field. |
| R35 | **Events extension** (`io.modelcontextprotocol/events`, SEP-3415, Final; the extension is in Beta): clients subscribe to event types of the server (`events/list`) and receive occurrences by polling (`events/poll`), on a stream (`events/stream`) or by webhook (`events/subscribe`, `events/unsubscribe`) | post-1.0 (added 2027-01-02, Han); start once the extension leaves Beta or a user asks | [Certain] optional and additive: a server that does not offer it answers `events/*` with -32601, and no core message changes except an optional `eventsListChanged` filter on `subscriptions/listen`. No delivery mode is mandatory, so it can be built in steps. [Likely] order: (1) `events/list` and `events/poll`, which need no state per client on the server and so fit the stateless design, with an SPI or annotation for the event source (name, input and payload schema, cursor); (2) `events/stream`, close to the existing `subscriptions/listen` code, but heartbeats must be real messages with a cursor, not SSE comments, and the streams must not count against a general request limit; (3) webhooks last, if at all: they need outgoing HTTP with SSRF protection checked at delivery time, endpoint verification, HMAC signatures with secret rotation, retries and subscription storage with a TTL. Also needed: the `Mcp-Name` and `Mcp-Param-*` header checks for these methods and five new error codes (-32023 to -32027). Specification: `modelcontextprotocol/ext-events`, `specification/beta/events/events.mdx`; it has no released version, so note the commit used. The conformance suite 0.2.0 has no Events scenarios. Not in BeanWire today. |

### 5.4 Production readiness

| # | Item | When | Notes |
| --- | --- | --- | --- |
| R17 | **Threat model and security review** written down: Origin and DNS rebinding (the decision is in the README), token audience binding, no token passthrough, SSRF (no remote `$ref`, JWKS fixed by configuration), request-state signing, request and header size limits | **mostly done**: the risk table in `SECURITY.md`; the reporting address waits on the Foundation | [Likely] most of it exists in code and README but is scattered. A `SECURITY.md` with a reporting address belongs to it. Verify the size limits before claiming them. |
| R18 | Signing key handling for request state (`McpRequestStates`): rotation, and the behaviour across several instances | doc **done before 1.0.0** (2026-12-01, README "Request state", paragraph "Keys": one key, rotation, cluster); code (two keys during rotation) post-1.0 | [Guessing] a shared key across instances is required for multi-round-trip tools behind a load balancer; check that the README says so. |
| R19 | Load and soak baseline: many parallel `tools/call` with SSE, many `subscriptions/listen` streams, async mode with virtual threads, keep-alive behaviour behind a proxy | post-1.0 | [Guessing] nobody has measured it yet; even a coarse table helps. The README mentions the Payara 7 and Docker setup, not numbers. |
| R20 | Graceful shutdown: open listen streams and running tasks at undeploy | post-1.0 | Test, then document. |
| R21 | JDBC task store: schema migration. Today it is documented `ALTER TABLE` notes only | post-1.0 | [Certain] decided on 2026-11-11 (no automatic migration). Revisit if the schema changes again. |
| R22 | Health and metrics: MicroProfile Health/Metrics/Telemetry | post-1.0, on demand | No built-in integration and no new dependency planned: the CDI events of item 9 are the hook, and R31 documents how to use them. Revisit only if users ask for a ready-made module; it would be a new artifact on Central. |
| R31 | **Docs: CDI events as the hook for health, metrics and telemetry** | **done before 1.0.0** (2026-12-01): README "Metrics and tracing from the events", with an OpenTelemetry example (compiled against `opentelemetry-api` 1.43.0, not run against a collector) and the trace-context limit | A short README example of an observer on `ToolCalled` / `ToolCompleted` that starts a span (OpenTelemetry API, as MicroProfile Telemetry provides it) or records a metric, written by the application, not the library. [Certain] the library parses W3C trace context (`TraceContext`, with `parentSpanId()`) but starts no spans itself. Say plainly that the events carry the call id, tool, subject, timing and outcome, but never arguments, results or messages, so a span or metric gets the same fields. [Certain] the events do not carry the client's trace context (it is on `ToolCall.trace()`, which the tool sees, not the observer), so an observer's span cannot be parented to the client's trace today. Document that limit; whether to add the trace context to the events is new API and a post-1.0 decision. No code change. |

### 5.5 Project hygiene and community

| # | Item | When | Notes |
| --- | --- | --- | --- |
| R23 | `CONTRIBUTING.md` with the evolution rules (records keep old constructors as overloads, "Internal" paragraph for new internals, sealed types are not switched over) | **done** (`CONTRIBUTING.md` with the API rules; the Eclipse part waits on the Foundation) | The API review (section 4, items 2 and 3) already contains the text. |
| R24 | Dependabot, CodeQL, and a pinned-versions policy for the GitHub Actions | **done before 1.0.0** (2026-12-01): `.github/dependabot.yml`, `.github/workflows/codeql.yml`, `scripts/pin-actions.sh` (run it once with network access, then commit the pinned workflows); `slf4j-simple` is 1.7.36 (stable), no alpha left | Replace the test dependency on an alpha `slf4j-simple` 2.1 with a stable version. |
| R25 | SBOM and signed artifacts check for Central; one release script instead of manual steps | pre-1.0 | The release path ran for 0.9.0; document it in "Releasing to Maven Central" including the Central limits. |
| R26 | Release budget plan: count artifacts per release (parent, `beanwire-mcp-server`, bridge-jms, tasks-jdbc, any BOM) and how many "releases" a 1.x release costs | pre-1.0 | [Certain] limit 7 per month, grace period until 10 December, reset on 1 December. A BOM would add an artifact; decide on the cost first. |
| R27 | Getting-started material (**partly done before 1.0.0**, 2026-12-01: the `beanwire-example-quickstart` module, tested by `QuickstartIT`; still open: a template repository, the duck-clinic write-up, an archetype): a 10-minute tutorial, the duck-clinic integration written up as an example (with the owner's agreement), a Maven archetype or starter project | post-1.0 | [Likely] the biggest onboarding lever after the type fixes in section 2. |
| R28 | Test support for application developers: a documented way to unit-test tool beans without a container (`ToolScanner.scan` with `BeanSource.of(bean)` is the stable path) and perhaps a `ToolCall` test builder | **done before 1.0.0** (2026-12-01): `ToolCall.builder(name)` and the README section "Testing a tool without a server" | [Certain] `TicketsTest` uses the stable path. A test artifact would cost a release slot; start with docs. |
| R29 | The Jakarta MCP client project | separate | Handover is `handover-mcp-client.md`. It also serves as the test counterpart for R11. |

### 5.6 What I would do first

1. [Likely] R8 (the EE 10 question): it decides how many users can try the library at all, and it only costs an afternoon of reading compile errors.
2. R30 (security annotations fail loudly) and R31 (observer example): approved for 1.0.0 on 2026-11-29; R30 is a small code change, R31 docs only.
3. R1 to R3 and R10: real-host evidence before the freeze, not after.
4. R17 and R18 as documentation: they cost nothing and answer the questions a company's security review asks.
5. Everything else in the post-1.0 column stays here until a user asks.

## 6. Adoption review (2026-12-01)

Han decided to take the API-shaping items into 1.0.0, while the project is still in review and nobody uses it. Done in the tree:

| # | Item | Where |
| --- | --- | --- |
| P1 | JAX-RS endpoint renamed `McpResource` → `McpEndpoint` (clashed with the `@McpResource` annotation) | `server.rest` |
| P2 | No `getClasses()` registration needed; quickstart module and `QuickstartIT` on three servers | `beanwire-example-quickstart`, README "Adding the library" |
| P3/A3 | Typed client results: `Tool`, `Prompt`, `Resource`, `ResourceTemplate`, `PromptResult`, `ResourceResult`, `ResourceContents`, each with `raw()` | `beanwire-mcp-client` |
| A1 | `McpToolHandler.builder(name)` / `ToolBuilder`, schema and conversion from a record | `server.api`, `BuiltToolHandler` |
| A2 | `callTool(name, Map)`, `callTool(name)`, `ToolResult.text()`, `tool(name)`, `McpClient` is `AutoCloseable` | `beanwire-mcp-client` |
| A4 | `McpClientCustomizer` for CDI clients; producer closes clients | `beanwire-mcp-client-cdi` |
| A6 | `ToolCall.builder(name)` (R28) | `server.api` |
| P4 | Docs: annotated objects registered at runtime with `ToolScanner.scan` + `addTool` | README "Dynamic registration" |
| P5 | `GreetTool` uses `Elicitation.form` and `InputRequests` | `beanwire-example-server` |
| P6 | `beanwire-mcp-client-cdi` excludes JSON-P API and Parsson from WARs | its `pom.xml` |

Still open from the review: a GitHub template repository (A5, needs the Foundation's repository), a JSON Schema helper (A7, only if users ask).
