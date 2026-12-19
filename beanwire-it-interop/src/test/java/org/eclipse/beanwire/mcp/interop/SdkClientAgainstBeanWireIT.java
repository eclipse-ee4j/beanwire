/*
 * Copyright (c) 2026 Contributors to the Eclipse Foundation
 *
 * This program and the accompanying materials are made available under the
 * terms of the Apache License, Version 2.0 which is available at
 * https://www.apache.org/licenses/LICENSE-2.0.
 *
 * SPDX-License-Identifier: Apache-2.0
 */
package org.eclipse.beanwire.mcp.interop;

import io.modelcontextprotocol.modern.McpSchema.CallToolResult;
import io.modelcontextprotocol.modern.McpSchema.DiscoverResult;
import io.modelcontextprotocol.modern.McpSchema.ElicitResult;
import io.modelcontextprotocol.modern.McpSchema.Implementation;
import io.modelcontextprotocol.modern.McpSchema.Tool;
import io.modelcontextprotocol.modern.client.McpClient;
import io.modelcontextprotocol.modern.client.McpSyncClient;
import io.modelcontextprotocol.modern.client.SubscriptionEvent;
import io.modelcontextprotocol.modern.client.transport.HttpClientMcpTransport;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.GenericContainer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The MCP Java SDK's stateless client ({@code io.modelcontextprotocol.modern.client}) against {@code beanwire-example-server}. First run
 * by hand on 2026-11-29 with SDK 2.2.0: everything passed. The SDK client refuses to call a tool that {@code tools/list} does not show,
 * so an unknown tool never reaches the server from this client; the BeanWire server's own tests cover that case.
 */
class SdkClientAgainstBeanWireIT {

    private static GenericContainer<?> server;
    private static McpSyncClient       client;


    @BeforeAll
    static void start() {
        Assumptions.assumeTrue(PayaraFixture.dockerAvailable(), "Docker is not available: skipping the interop tests");
        server = PayaraFixture.start("mcp.war", "../beanwire-example-server/target/mcp-example.war");
        client = McpClient.sync(HttpClientMcpTransport.builder(PayaraFixture.endpoint(server)).build())
                          .clientInfo(new Implementation("beanwire-interop", null, "1", null, null, null))
                          .formElicitation(request -> ElicitResult.accept(Map.of("name", "Han")))
                          .build();
    }

    @AfterAll
    static void stop() {
        if (server != null) {
            server.stop();
        }
    }


    @Test
    void discover() {
        DiscoverResult result = client.discover();
        assertEquals(List.of("2026-07-28"), result.supportedVersions());
        assertTrue(result.capabilities().tools().listChanged());
    }

    @Test
    void listTools() {
        List<String> names = client.listTools().skipCache().list().tools().stream().map(Tool::name).toList();
        assertTrue(names.containsAll(List.of("add", "countdown", "echo", "greet", "refresh_tools", "repeat")), names.toString());
    }

    @Test
    void callWithStructuredContent() {
        CallToolResult result = client.tool("add").arguments(Map.of("a", 2, "b", 3)).call();
        assertNotEquals(Boolean.TRUE, result.isError());
        assertEquals(Map.of("sum", 5.0), toDoubles(result.structuredContent()));
    }

    @Test
    void unicodeSurvivesTheRoundTrip() {
        CallToolResult result = client.tool("echo").arguments(Map.of("message", "hi ü 😀")).call();
        assertTrue(String.valueOf(result.content()).contains("hi ü 😀"), String.valueOf(result.content()));
    }

    @Test
    void progressArrivesOverSse() {
        AtomicInteger events = new AtomicInteger();
        CallToolResult result = client.tool("countdown").arguments(Map.of("steps", 3, "delayMs", 10)).progress(p -> events.incrementAndGet()).call();
        assertTrue(events.get() >= 3, "progress events: " + events.get());
        assertTrue(String.valueOf(result.content()).contains("Counted down 3 steps"));
    }

    @Test
    void multiRoundTripElicitationAccepted() {
        CallToolResult result = client.tool("greet").arguments(Map.of()).call();
        assertTrue(String.valueOf(result.content()).contains("Hello, Han!"), String.valueOf(result.content()));
    }

    @Test
    void multiRoundTripElicitationDeclined() {
        CallToolResult result = client.tool("greet").arguments(Map.of()).formElicitation(request -> ElicitResult.decline()).call();
        assertEquals(Boolean.TRUE, result.isError());
    }

    @Test
    void invalidArgumentsAreAnIsErrorResult() {
        CallToolResult result = client.tool("add").arguments(Map.of("a", 2)).call();
        assertEquals(Boolean.TRUE, result.isError(), String.valueOf(result));
        assertTrue(String.valueOf(result.content()).contains("Missing required property 'b'"), String.valueOf(result.content()));
    }

    @Test
    void anUnlistedToolIsRefusedByTheSdkClient() {
        assertThrows(RuntimeException.class, () -> client.tool("no_such_tool").arguments(Map.of()).call());
    }

    @Test
    void resources() {
        assertEquals("config://server/info", client.resources().list().resources().get(0).uri());
        assertFalse(client.resource("config://server/info").read().contents().isEmpty());
        assertEquals("greeting://{name}", client.resourceTemplates().list().resourceTemplates().get(0).uriTemplate());
        assertTrue(String.valueOf(client.resource("greeting://Han").read().contents()).contains("Han"));
    }

    @Test
    void prompts() {
        assertEquals("summarize", client.prompts().list().prompts().get(0).name());
        assertFalse(client.prompt("summarize").arguments(Map.of("text", "Long text", "style", "one sentence")).get().messages().isEmpty());
    }

    @Test
    void listenSeesToolsListChanged() throws Exception {
        CountDownLatch changed = new CountDownLatch(1);
        List<String> events = new CopyOnWriteArrayList<>();
        try (McpSyncClient.Listening listening = client.listen().toolsChanged().open(event -> {
            events.add(event.getClass().getSimpleName());
            if (event instanceof SubscriptionEvent.ToolsListChanged) {
                changed.countDown();
            }
        })) {
            Thread.sleep(1000);
            client.tool("refresh_tools").arguments(Map.of()).call();
            assertTrue(changed.await(10, TimeUnit.SECONDS), "events: " + events);
        }
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Double> toDoubles(Object structured) {
        Map<String, Object> map = (Map<String, Object>) structured;
        return Map.of("sum", ((Number) map.get("sum")).doubleValue());
    }
}
