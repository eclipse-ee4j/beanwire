/*
 * Copyright (c) 2026 Contributors to the Eclipse Foundation
 *
 * This program and the accompanying materials are made available under the
 * terms of the Apache License, Version 2.0 which is available at
 * https://www.apache.org/licenses/LICENSE-2.0.
 *
 * SPDX-License-Identifier: Apache-2.0
 */
package org.eclipse.beanwire.mcp.itfixture;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.json.Json;
import jakarta.json.JsonObject;
import org.eclipse.beanwire.mcp.server.api.McpToolHandler;
import org.eclipse.beanwire.mcp.server.api.ToolCall;
import org.eclipse.beanwire.mcp.server.api.ToolResult;

/** Refuses the call unless the client declared {@link FixtureExtension#ID}. */
@ApplicationScoped
public class ExtensionRequiredTool implements McpToolHandler {

    @Override
    public String name() {
        return "ext_required";
    }

    @Override
    public String description() {
        return "Needs the it-fixture extension";
    }

    @Override
    public JsonObject inputSchema() {
        return Json.createObjectBuilder().add("type", "object").add("additionalProperties", false).build();
    }

    @Override
    public ToolResult call(ToolCall call) {
        call.requireClientExtension(FixtureExtension.ID);
        return ToolResult.text("extension present");
    }
}
