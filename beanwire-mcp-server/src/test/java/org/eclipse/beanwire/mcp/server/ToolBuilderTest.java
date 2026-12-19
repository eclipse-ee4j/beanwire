/*
 * Copyright (c) 2026 Contributors to the Eclipse Foundation
 *
 * This program and the accompanying materials are made available under the
 * terms of the Apache License, Version 2.0 which is available at
 * https://www.apache.org/licenses/LICENSE-2.0.
 *
 * SPDX-License-Identifier: Apache-2.0
 */
package org.eclipse.beanwire.mcp.server;

import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.json.JsonValue;
import jakarta.validation.constraints.Min;
import org.eclipse.beanwire.mcp.server.api.Caller;
import org.eclipse.beanwire.mcp.server.api.McpParam;
import org.eclipse.beanwire.mcp.server.api.McpTool;
import org.eclipse.beanwire.mcp.server.api.McpToolHandler;
import org.eclipse.beanwire.mcp.server.api.ToolCall;
import org.eclipse.beanwire.mcp.server.api.ToolExecutionException;
import org.eclipse.beanwire.mcp.server.api.ToolResult;
import org.eclipse.beanwire.mcp.server.auth.AuthConfig;
import org.eclipse.beanwire.mcp.server.tools.BeanSource;
import org.eclipse.beanwire.mcp.server.tools.ToolScanner;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** {@code McpToolHandler.builder}, {@code ToolCall.builder}, and registering an annotated bean while the application runs. */
class ToolBuilderTest {

    private static final String VERSION = "2026-07-28";

    private final McpConfig         config        = new McpConfig(null, 4096, 0L, "test", "1", null, 0, 20L, 5, 5);
    private final McpNotifications  notifications = new McpNotifications(config);
    private final McpRegistry       registry      = McpRegistry.of(List.of());
    private final McpRequestHandler handler       = new McpRequestHandler(registry, config, AuthConfig.disabled(), header -> Caller.ANONYMOUS, notifications);
    private final McpRegistrations  registrations = new McpRegistrations(registry, notifications, AuthConfig.disabled());


    public record ReportArgs(@McpParam(description = "The year") @Min(2000) int year, Optional<String> region) {
    }

    public record Report(int year, String region, long total) {
    }


    @Test
    void aRecordDescribesTheArguments() {
        McpToolHandler report = reportTool();
        JsonObject schema = report.inputSchema();
        assertEquals("object", schema.getString("type"));
        assertEquals("integer", schema.getJsonObject("properties").getJsonObject("year").getString("type"));
        assertEquals("The year", schema.getJsonObject("properties").getJsonObject("year").getString("description"));
        assertEquals(2000, schema.getJsonObject("properties").getJsonObject("year").getInt("minimum"));
        assertEquals(List.of("year"), schema.getJsonArray("required").getValuesAs(jakarta.json.JsonString.class).stream().map(jakarta.json.JsonString::getString).toList());
        assertFalse(schema.getBoolean("additionalProperties"));
        assertEquals("object", report.outputSchema().getString("type"));
        assertTrue(report.annotations().getBoolean("readOnlyHint"));
        assertEquals("Report", report.title());
    }

    @Test
    void aRecordToolIsCalledThroughTheServer() {
        registrations.addTool(reportTool());
        JsonObject result = result(call("report", Json.createObjectBuilder().add("year", 2026).add("region", "north").build()));
        assertFalse(result.getBoolean("isError"));
        assertEquals(2026, result.getJsonObject("structuredContent").getInt("year"));
        assertEquals("north", result.getJsonObject("structuredContent").getString("region"));

        JsonObject withoutRegion = result(call("report", Json.createObjectBuilder().add("year", 2025).build()));
        assertEquals("all", withoutRegion.getJsonObject("structuredContent").getString("region"));
    }

    @Test
    void invalidArgumentsAreAToolErrorThatNamesTheArgument() {
        registrations.addTool(reportTool());
        JsonObject result = result(call("report", Json.createObjectBuilder().add("year", "soon").build()));
        assertTrue(result.getBoolean("isError"));
        String text = result.getJsonArray("content").getJsonObject(0).getString("text");
        assertTrue(text.contains("year"), text);
    }

    @Test
    void theRecordIsCheckedEvenWhenCalledDirectly() {
        McpToolHandler report = reportTool();
        Exception e = assertThrows(Exception.class, () -> report.call(ToolCall.builder("report").argument("year", "soon").build()));
        assertTrue(e.getMessage().startsWith("Argument 'year' "), e.getMessage());
    }

    @Test
    void aToolExecutionExceptionBecomesAnErrorResult() throws Exception {
        McpToolHandler failing = McpToolHandler.builder("failing").description("Fails.").handle(call -> {
            throw new ToolExecutionException("Nothing to report");
        });
        ToolResult.Complete result = (ToolResult.Complete) failing.call(ToolCall.builder("failing").build());
        assertTrue(result.isError());
        assertEquals("Nothing to report", result.content().getJsonObject(0).getString("text"));
    }

    @Test
    void aToolWithoutArgumentsHasAnEmptyObjectSchema() throws Exception {
        McpToolHandler now = McpToolHandler.builder("now").description("The answer.").handle(call -> 42);
        assertEquals(Json.createObjectBuilder().add("type", "object").add("additionalProperties", false).build(), now.inputSchema());
        assertNull(now.outputSchema());
        assertNull(now.annotations());
        assertEquals("42", ((ToolResult.Complete) now.call(ToolCall.builder("now").build())).content().getJsonObject(0).getString("text"));
    }

    @Test
    void aHandWrittenSchemaGoesWithTheCallFunction() throws Exception {
        JsonObject schema = Json.createObjectBuilder().add("type", "object").add("properties", Json.createObjectBuilder().add("name", Json.createObjectBuilder().add("type", "string"))).build();
        McpToolHandler greet = McpToolHandler.builder("greet").inputSchema(schema).scopes("greet").handle(call -> "Hello, " + call.stringArgument("name").orElse("you"));
        assertEquals(schema, greet.inputSchema());
        assertEquals(Set.of("greet"), greet.requiredScopes());
        assertEquals("Hello, Han", ((ToolResult.Complete) greet.call(ToolCall.builder("greet").argument("name", "Han").build())).content().getJsonObject(0).getString("text"));
    }

    @Test
    void aSchemaAndARecordExcludeEachOther() {
        IllegalStateException e = assertThrows(IllegalStateException.class, () -> McpToolHandler.builder("x").inputSchema(JsonValue.EMPTY_JSON_OBJECT).handle(ReportArgs.class, (args, call) -> null));
        assertTrue(e.getMessage().contains("exclude each other"), e.getMessage());
    }

    @Test
    void anOutputTypeWithoutSchemaIsRefused() {
        IllegalStateException e = assertThrows(IllegalStateException.class, () -> McpToolHandler.builder("x").outputType(String.class).handle(call -> "text"));
        assertTrue(e.getMessage().contains("outputType"), e.getMessage());
    }

    @Test
    void anAnnotatedBeanCanBeRegisteredWhileRunning() {
        ToolScanner.scan(Greeter.class, BeanSource.of(new Greeter("Hi"))).forEach(registrations::addTool);
        JsonObject result = result(call("greet_person", Json.createObjectBuilder().add("name", "Han").build()));
        assertEquals("Hi, Han", result.getJsonArray("content").getJsonObject(0).getString("text"));
    }

    @Test
    void toolCallBuilderFillsEveryPart() {
        JsonObject capabilities = Json.createObjectBuilder().add("elicitation", Json.createObjectBuilder().add("form", JsonValue.EMPTY_JSON_OBJECT)).build();
        Caller alice = new Caller("alice", Set.of("tickets:write"), JsonValue.EMPTY_JSON_OBJECT);
        ToolCall call = ToolCall.builder("t").argument("s", "x").argument("n", 2).argument("d", 0.5).argument("b", true).argument("o", JsonValue.NULL)
                .caller(alice).clientCapabilities(capabilities).inputResponse("k", Json.createObjectBuilder().add("action", "accept").build()).requestState("state").build();
        assertEquals("t", call.name());
        assertEquals("x", call.arguments().getString("s"));
        assertEquals(2, call.arguments().getInt("n"));
        assertTrue(call.arguments().getBoolean("b"));
        assertTrue(call.arguments().isNull("o"));
        assertEquals("alice", call.caller().subject());
        assertTrue(call.clientSupports("elicitation"));
        assertEquals("accept", call.inputResponse("k").orElseThrow().getString("action"));
        assertEquals("state", call.requestState());
        assertTrue(ToolCall.builder("t").build().inputResponse("k").isEmpty());
    }


    public static final class Greeter {

        private final String greeting;


        public Greeter(String greeting) {
            this.greeting = greeting;
        }


        @McpTool(name = "greet_person", description = "Greets.")
        public String greet(@McpParam(name = "name") String name) {
            return greeting + ", " + name;
        }
    }


    private static McpToolHandler reportTool() {
        return McpToolHandler.builder("report")
                .title("Report")
                .description("Sales report for a year.")
                .readOnlyHint(true)
                .outputType(Report.class)
                .handle(ReportArgs.class, (args, call) -> new Report(args.year(), args.region().orElse("all"), 1000L));
    }

    private McpHttpResponse call(String name, JsonObject arguments) {
        Map<String, String> headers = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        headers.put("MCP-Protocol-Version", VERSION);
        headers.put("Mcp-Method", "tools/call");
        headers.put("Mcp-Name", name);
        headers.put("Accept", "application/json, text/event-stream");
        JsonObject meta = Json.createObjectBuilder().add("io.modelcontextprotocol/protocolVersion", VERSION).add("io.modelcontextprotocol/clientCapabilities", Json.createObjectBuilder()).build();
        JsonObject params = Json.createObjectBuilder().add("name", name).add("arguments", arguments).add("_meta", meta).build();
        String body = Json.createObjectBuilder().add("jsonrpc", "2.0").add("id", 1).add("method", "tools/call").add("params", params).build().toString();
        return handler.handle(headers::get, new ByteArrayInputStream(body.getBytes(StandardCharsets.UTF_8)));
    }

    private static JsonObject result(McpHttpResponse response) {
        JsonObject json = Json.createReader(new StringReader(response.body())).readObject();
        assertNull(json.get("error"), response.body());
        return json.getJsonObject("result");
    }
}
