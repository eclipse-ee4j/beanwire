/*
 * Copyright (c) 2026 Contributors to the Eclipse Foundation
 *
 * This program and the accompanying materials are made available under the
 * terms of the Apache License, Version 2.0 which is available at
 * https://www.apache.org/licenses/LICENSE-2.0.
 *
 * SPDX-License-Identifier: Apache-2.0
 */
package org.eclipse.beanwire.mcp.apps;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.json.Json;
import jakarta.json.JsonObject;
import org.eclipse.beanwire.mcp.server.api.Apps;
import org.eclipse.beanwire.mcp.server.api.McpToolHandler;
import org.eclipse.beanwire.mcp.server.api.ToolCall;
import org.eclipse.beanwire.mcp.server.api.ToolResult;

/**
 * The page's own tool: visible to the page ({@code "app"}) but not offered to the model. A client must refuse an app calling a tool
 * without {@code "app"} visibility and must not list a tool without {@code "model"} to the model; the server only declares it.
 */
@ApplicationScoped
public class RefreshClockTool implements McpToolHandler {

    @Override
    public String name() {
        return "refresh_clock";
    }

    @Override
    public String description() {
        return "Returns the current server time for the clock page";
    }

    @Override
    public JsonObject inputSchema() {
        return Json.createObjectBuilder().add("type", "object").add("additionalProperties", false).build();
    }

    @Override
    public JsonObject meta() {
        return Apps.toolMeta(ClockPage.URI, "app");
    }

    @Override
    public ToolResult call(ToolCall call) {
        return Clock.result("Server time: ");
    }
}
