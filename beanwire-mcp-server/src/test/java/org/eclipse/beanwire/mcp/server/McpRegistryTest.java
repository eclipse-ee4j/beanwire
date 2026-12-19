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
import org.eclipse.beanwire.mcp.server.api.McpToolHandler;
import org.eclipse.beanwire.mcp.server.api.ToolCall;
import org.eclipse.beanwire.mcp.server.api.ToolResult;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class McpRegistryTest {

    @Test
    void rejectsDuplicateNames() {
        assertThrows(IllegalStateException.class, () -> McpRegistry.of(List.of(new Named("a"), new Named("a"))));
    }

    @Test
    void rejectsNamesThatAreNotHeaderSafe() {
        assertThrows(IllegalStateException.class, () -> McpRegistry.of(List.of(new Named("has space"))));
        assertThrows(IllegalStateException.class, () -> McpRegistry.of(List.of(new Named(""))));
    }

    @Test
    void listsToolsSortedByName() {
        McpRegistry registry = McpRegistry.of(List.of(new Named("b"), new Named("a"), new Named("c")));
        assertEquals(List.of("a", "b", "c"), registry.all().stream().map(McpToolHandler::name).toList());
    }

    private record Named(String name) implements McpToolHandler {

        @Override
        public String description() {
            return null;
        }

        @Override
        public JsonObject inputSchema() {
            return Json.createObjectBuilder().add("type", "object").build();
        }

        @Override
        public ToolResult call(ToolCall call) {
            return ToolResult.text(name);
        }
    }
}
