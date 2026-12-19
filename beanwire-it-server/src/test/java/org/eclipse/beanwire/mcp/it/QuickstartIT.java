/*
 * Copyright (c) 2026 Contributors to the Eclipse Foundation
 *
 * This program and the accompanying materials are made available under the
 * terms of the Apache License, Version 2.0 which is available at
 * https://www.apache.org/licenses/LICENSE-2.0.
 *
 * SPDX-License-Identifier: Apache-2.0
 */
package org.eclipse.beanwire.mcp.it;

import jakarta.json.Json;
import jakarta.json.JsonObject;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.eclipse.beanwire.mcp.client.Tool;
import org.eclipse.beanwire.mcp.client.ToolResult;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.GenericContainer;

import java.net.URI;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * The quickstart module, exactly as the README tells users to write it: an {@code Application} that does not override
 * {@code getClasses()}, so the server must find the endpoint in the BeanWire jar by scanning. If this fails on a server, the quickstart's
 * promise that no registration is needed is wrong there. {@link #theGettingStartedClientCallsTheTool()} is part 2 of
 * {@code GETTING-STARTED.md}: the BeanWire client, used exactly as the guide shows, against the same WAR.
 */
class QuickstartIT {

    private static GenericContainer<?> container;
    private static McpClient           client;


    @BeforeAll
    static void start() {
        Assumptions.assumeTrue(ServerFixture.dockerAvailable(), "Docker is not available: skipping integration tests");
        container = ServerFixture.create(Path.of(System.getProperty("mcp.quickstart.war", "../beanwire-example-quickstart/target/quickstart.war")), Map.of(), false);
        container.start();
        client = new McpClient(container.getHost(), container.getMappedPort(ServerFixture.httpPort()));
        ServerFixture.awaitDeployed(container, client);
    }

    @AfterAll
    static void stop() {
        if (container != null) {
            container.stop();
        }
    }


    @Test
    void theEndpointIsFoundWithoutRegistration() throws Exception {
        McpClient.Reply reply = client.toolsList(null);
        assertEquals(200, reply.status(), reply.body());
        JsonObject tool = reply.json().getJsonObject("result").getJsonArray("tools").getJsonObject(0);
        assertEquals("hello", tool.getString("name"));
        assertEquals("string", tool.getJsonObject("inputSchema").getJsonObject("properties").getJsonObject("name").getString("type"));
    }

    @Test
    void theToolAnswers() throws Exception {
        McpClient.Reply reply = client.toolsCall("hello", Json.createObjectBuilder().add("name", "Han").build(), null);
        assertEquals(200, reply.status(), reply.body());
        JsonObject result = reply.json().getJsonObject("result");
        assertFalse(result.getBoolean("isError", false));
        assertEquals("Hello, Han!", result.getJsonArray("content").getJsonObject(0).getString("text"));
    }

    /** Part 2 of GETTING-STARTED.md, step 2: keep this in step with the {@code HelloClient} listing there. */
    @Test
    void theGettingStartedClientCallsTheTool() {
        URI endpoint = URI.create("http://" + container.getHost() + ":" + container.getMappedPort(ServerFixture.httpPort()) + "/mcp");
        try (org.eclipse.beanwire.mcp.client.McpClient beanwire = org.eclipse.beanwire.mcp.client.McpClient.builder(endpoint).build()) {
            List<Tool> tools = beanwire.tools();
            assertEquals(1, tools.size(), tools.toString());
            assertEquals("hello", tools.get(0).name());
            assertEquals("Says hello to someone.", tools.get(0).description());

            ToolResult result = beanwire.callTool("hello", Map.of("name", "Han"));
            assertFalse(result.isError(), result.text());
            assertEquals("Hello, Han!", result.text());
        }
    }
}
