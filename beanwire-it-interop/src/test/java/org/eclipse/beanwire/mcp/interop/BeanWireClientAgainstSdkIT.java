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

import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.json.JsonValue;
import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import org.eclipse.beanwire.mcp.client.Elicitation;
import org.eclipse.beanwire.mcp.client.ListenFilter;
import org.eclipse.beanwire.mcp.client.McpClient;
import org.eclipse.beanwire.mcp.client.McpClientException;
import org.eclipse.beanwire.mcp.client.McpListener;
import org.eclipse.beanwire.mcp.client.Subscription;
import org.eclipse.beanwire.mcp.client.ToolResult;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.GenericContainer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The BeanWire client against a server built with the MCP Java SDK's stateless API ({@link SdkServer}, packaged by this module). First run
 * by hand on 2026-11-29 with SDK 2.2.0: everything passed.
 */
class BeanWireClientAgainstSdkIT {

    private static GenericContainer<?> server;
    private static String              endpoint;
    private static McpClient           client;


    @BeforeAll
    static void start() {
        Assumptions.assumeTrue(PayaraFixture.dockerAvailable(), "Docker is not available: skipping the interop tests");
        server   = PayaraFixture.start("mcp.interop.war", "target/mcp-interop-sdk-server.war");
        endpoint = PayaraFixture.endpoint(server);
        client   = McpClient.builder(URI.create(endpoint))
                            .elicitation(request -> Elicitation.Response.accept(Json.createObjectBuilder().add("name", "Han").build()), Elicitation.Mode.FORM)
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
        JsonObject result = client.discover();
        assertEquals("2026-07-28", result.getJsonArray("supportedVersions").getString(0));
    }

    @Test
    void listTools() {
        List<String> names = client.tools().stream().map(t -> t.name()).toList();
        assertEquals(List.of("add", "echo", "countdown", "greet", "refresh_tools"), names);
    }

    @Test
    void callWithStructuredContent() {
        ToolResult result = client.callTool("add", Json.createObjectBuilder().add("a", 2).add("b", 3).build());
        assertFalse(result.isError(), result.raw().toString());
        assertEquals(5.0, result.structuredContent().getJsonNumber("sum").doubleValue());
    }

    @Test
    void unicodeSurvivesTheRoundTrip() {
        ToolResult result = client.callTool("echo", Json.createObjectBuilder().add("message", "hi ü 😀").build());
        assertTrue(result.content().toString().contains("hi ü 😀"), result.content().toString());
    }

    @Test
    void progressArrivesOverSse() {
        AtomicInteger events = new AtomicInteger();
        ToolResult result = client.callTool("countdown", Json.createObjectBuilder().add("steps", 3).build(), progress -> events.incrementAndGet());
        assertTrue(events.get() >= 3, "progress events: " + events.get());
        assertTrue(result.content().toString().contains("Counted down 3 steps"));
    }

    @Test
    void multiRoundTripElicitationAccepted() {
        ToolResult result = client.callTool("greet", JsonValue.EMPTY_JSON_OBJECT);
        assertTrue(result.content().toString().contains("Hello, Han!"), result.raw().toString());
    }

    @Test
    void multiRoundTripElicitationDeclined() {
        McpClient declining = McpClient.builder(URI.create(endpoint)).elicitation(request -> Elicitation.Response.decline(), Elicitation.Mode.FORM).build();
        assertTrue(declining.callTool("greet", JsonValue.EMPTY_JSON_OBJECT).isError());
    }

    @Test
    void invalidArgumentsAreAnIsErrorResult() {
        ToolResult result = client.callTool("add", Json.createObjectBuilder().add("a", 2).build());
        assertTrue(result.isError(), result.raw().toString());
    }

    @Test
    void anUnknownToolIsAJsonRpcError() {
        McpClientException e = assertThrows(McpClientException.class, () -> client.callTool("no_such_tool", JsonValue.EMPTY_JSON_OBJECT));
        assertEquals(-32602, e.code());
    }

    @Test
    void resources() {
        assertEquals("config://server/info", client.resources().get(0).uri());
        assertTrue(client.readResource("config://server/info").raw().toString().contains("sdk"));
        assertEquals("greeting://{name}", client.resourceTemplates().get(0).uriTemplate());
        assertTrue(client.readResource("greeting://Han").text().contains("Hello, Han!"));
    }

    @Test
    void promptsAndCompletion() {
        assertEquals("summarize", client.prompts().get(0).name());
        assertEquals(1, client.getPrompt("summarize", Map.of("text", "Long text", "style", "one sentence")).messages().size());
        assertEquals(List.of("one sentence"), client.completePrompt("summarize", "style", "one", Map.of()).values());
    }

    @Test
    void listenSeesToolsListChanged() throws Exception {
        CountDownLatch subscribed = new CountDownLatch(1);
        CountDownLatch changed = new CountDownLatch(1);
        List<String> events = new CopyOnWriteArrayList<>();
        Subscription subscription = client.listen(ListenFilter.create().toolsListChanged(), new McpListener() {
            @Override
            public void onSubscribed(JsonObject honored) {
                events.add("subscribed");
                subscribed.countDown();
            }

            @Override
            public void onToolsListChanged() {
                events.add("toolsListChanged");
                changed.countDown();
            }

            @Override
            public void onDisconnected(Throwable cause, boolean willRetry) {
                events.add("disconnected " + cause);
            }
        });
        try {
            assertTrue(subscribed.await(10, TimeUnit.SECONDS), "events: " + events);
            client.callTool("refresh_tools", JsonValue.EMPTY_JSON_OBJECT);
            assertTrue(changed.await(10, TimeUnit.SECONDS), "events: " + events);
        } finally {
            subscription.close();
        }
    }
}
