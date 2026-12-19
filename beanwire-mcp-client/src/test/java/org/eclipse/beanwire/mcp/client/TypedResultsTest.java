/*
 * Copyright (c) 2026 Contributors to the Eclipse Foundation
 *
 * This program and the accompanying materials are made available under the
 * terms of the Apache License, Version 2.0 which is available at
 * https://www.apache.org/licenses/LICENSE-2.0.
 *
 * SPDX-License-Identifier: Apache-2.0
 */
package org.eclipse.beanwire.mcp.client;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import jakarta.json.Json;
import jakarta.json.JsonObject;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.StringReader;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The typed list entries and results, arguments as a map, {@code ToolResult.text()} and {@code close()}. */
class TypedResultsTest {

    private static final String TOOLS = """
            {"tools":[
              {"name":"add","title":"Add","description":"Adds.","inputSchema":{"type":"object","properties":{"a":{"type":"number"}}},
               "outputSchema":{"type":"object"},"annotations":{"readOnlyHint":true},"_meta":{"x":1}},
              {"name":"wipe","inputSchema":{"type":"object"}}]}""";
    private static final String PROMPTS = """
            {"prompts":[{"name":"triage","description":"Triage a ticket","arguments":[{"name":"ticketId","required":true},{"name":"tone","description":"How"}]}]}""";
    private static final String RESOURCES = """
            {"resources":[{"uri":"config://info","name":"info","mimeType":"application/json","size":42}]}""";
    private static final String TEMPLATES = """
            {"resourceTemplates":[{"uriTemplate":"ticket://{id}","name":"ticket","title":"A ticket"}]}""";

    private final List<JsonObject> calls = new CopyOnWriteArrayList<>();
    private       HttpServer       server;
    private       URI              endpoint;


    @BeforeEach
    void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/mcp", this::handle);
        server.start();
        endpoint = URI.create("http://127.0.0.1:" + server.getAddress().getPort() + "/mcp");
    }

    @AfterEach
    void stop() {
        server.stop(0);
    }

    private void handle(HttpExchange exchange) throws IOException {
        JsonObject request = Json.createReader(new StringReader(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8))).readObject();
        String result = switch (request.getString("method")) {
            case "tools/list" -> TOOLS;
            case "prompts/list" -> PROMPTS;
            case "resources/list" -> RESOURCES;
            case "resources/templates/list" -> TEMPLATES;
            case "resources/read" -> "{\"contents\":[{\"uri\":\"a\",\"text\":\"one\"},{\"uri\":\"b\",\"blob\":\"AQID\",\"mimeType\":\"application/octet-stream\"},{\"uri\":\"c\",\"text\":\"two\"}]}";
            default -> {
                calls.add(request.getJsonObject("params"));
                yield "{\"content\":[{\"type\":\"text\",\"text\":\"first\"},{\"type\":\"image\",\"data\":\"AA==\",\"mimeType\":\"image/png\"},{\"type\":\"text\",\"text\":\"second\"}]}";
            }
        };
        byte[] body = ("{\"jsonrpc\":\"2.0\",\"id\":" + request.getInt("id") + ",\"result\":" + result + "}").getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/json");
        exchange.sendResponseHeaders(200, body.length);
        exchange.getResponseBody().write(body);
        exchange.close();
    }


    @Test
    void toolsAreTyped() {
        try (McpClient client = McpClient.builder(endpoint).build()) {
            List<Tool> tools = client.tools();
            assertEquals(2, tools.size());
            Tool add = tools.get(0);
            assertEquals("add", add.name());
            assertEquals("Add", add.displayName());
            assertEquals("Adds.", add.description());
            assertEquals("number", add.inputSchema().getJsonObject("properties").getJsonObject("a").getString("type"));
            assertEquals("object", add.outputSchema().getString("type"));
            assertTrue(add.readOnlyHint());
            assertFalse(add.destructiveHint());
            assertEquals(1, add.raw().getJsonObject("_meta").getInt("x"));

            Tool wipe = client.tool("wipe").orElseThrow();
            assertEquals("wipe", wipe.displayName());
            assertNull(wipe.title());
            assertNull(wipe.outputSchema());
            assertTrue(wipe.annotations().isEmpty());
            assertTrue(wipe.destructiveHint(), "the specification assumes destructive when nothing is said");
            assertTrue(client.tool("missing").isEmpty());
        }
    }

    @Test
    void promptsResourcesAndTemplatesAreTyped() {
        try (McpClient client = McpClient.builder(endpoint).build()) {
            Prompt triage = client.prompts().get(0);
            assertEquals("triage", triage.name());
            assertEquals(2, triage.arguments().size());
            assertTrue(triage.arguments().get(0).required());
            assertFalse(triage.arguments().get(1).required());
            assertEquals("How", triage.arguments().get(1).description());

            Resource info = client.resources().get(0);
            assertEquals("config://info", info.uri());
            assertEquals("application/json", info.mimeType());
            assertEquals(42L, info.size());

            ResourceTemplate ticket = client.resourceTemplates().get(0);
            assertEquals("ticket://{id}", ticket.uriTemplate());
            assertEquals("A ticket", ticket.title());
        }
    }

    @Test
    void resourceContentsAreTextOrBytes() {
        try (McpClient client = McpClient.builder(endpoint).build()) {
            ResourceResult result = client.readResource("a");
            assertEquals(3, result.contents().size());
            assertTrue(result.contents().get(0).isText());
            assertFalse(result.contents().get(1).isText());
            assertArrayEquals(new byte[] { 1, 2, 3 }, result.contents().get(1).bytes());
            assertNull(result.contents().get(0).bytes());
            assertEquals("one\ntwo", result.text());
            assertTrue(result.complete());
        }
    }

    @Test
    void argumentsCanBeAMap() {
        try (McpClient client = McpClient.builder(endpoint).build()) {
            Map<String, Object> arguments = new LinkedHashMap<>();
            arguments.put("text", "hi");
            arguments.put("count", 3);
            arguments.put("ratio", 0.5);
            arguments.put("flag", true);
            arguments.put("none", null);
            arguments.put("tags", List.of("a", "b"));
            arguments.put("nested", Map.of("x", 1L));
            arguments.put("mode", Thread.State.NEW);
            ToolResult result = client.callTool("echo", arguments);
            JsonObject sent = calls.get(0).getJsonObject("arguments");
            assertEquals("hi", sent.getString("text"));
            assertEquals(3, sent.getInt("count"));
            assertEquals(0.5, sent.getJsonNumber("ratio").doubleValue());
            assertTrue(sent.getBoolean("flag"));
            assertTrue(sent.isNull("none"));
            assertEquals("b", sent.getJsonArray("tags").getString(1));
            assertEquals(1, sent.getJsonObject("nested").getInt("x"));
            assertEquals("NEW", sent.getString("mode"));
            assertEquals("first\nsecond", result.text());
        }
    }

    @Test
    void aToolWithoutArgumentsSendsAnEmptyObject() {
        try (McpClient client = McpClient.builder(endpoint).build()) {
            client.callTool("now");
            assertTrue(calls.get(0).getJsonObject("arguments").isEmpty());
        }
    }

    @Test
    void anArgumentWithoutJsonFormFailsLoudly() {
        try (McpClient client = McpClient.builder(endpoint).build()) {
            IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> client.callTool("echo", Map.of("when", new Object())));
            assertTrue(e.getMessage().contains("'when'"), e.getMessage());
            assertTrue(calls.isEmpty());
        }
    }

    @Test
    void closeEndsSubscriptionsButNotASuppliedHttpClient() throws Exception {
        try (HttpClient http = HttpClient.newHttpClient()) {
            McpClient client = McpClient.builder(endpoint).httpClient(http).build();
            Subscription subscription = client.keepListsFresh();
            client.close();
            subscription.close();   // closing twice is harmless
            try (McpClient again = McpClient.builder(endpoint).httpClient(http).build()) {
                assertEquals(2, again.tools().size(), "the supplied HTTP client still works after the first McpClient closed");
            }
        }
    }
}
