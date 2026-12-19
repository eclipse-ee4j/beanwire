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

import org.eclipse.beanwire.mcp.server.api.McpToolHandler;
import org.eclipse.beanwire.mcp.server.api.ToolCall;
import org.eclipse.beanwire.mcp.server.api.ToolResult;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.json.Json;
import jakarta.json.JsonObject;

/**
 * "Starts a job somewhere else": the job is nothing but a time stamp in the handle, so the integration tests can follow it without a second
 * system. {@code millis} is how long the job runs (default 1000). The task follows it through {@link ExternalDemoJob}, without a worker thread.
 */
@ApplicationScoped
public class ExternalDemoTool implements McpToolHandler {

    @Override
    public String name() {
        return "external_demo";
    }

    @Override
    public String description() {
        return "A job in another system that the task follows without a worker (for the integration tests)";
    }

    @Override
    public JsonObject inputSchema() {
        return Json.createObjectBuilder().add("type", "object")
                   .add("properties", Json.createObjectBuilder().add("millis", Json.createObjectBuilder().add("type", "integer").add("minimum", 0).add("maximum", 3_600_000)))
                   .add("additionalProperties", false).build();
    }

    @Override
    public ToolResult call(ToolCall call) {
        long millis = call.arguments().containsKey("millis") ? call.arguments().getJsonNumber("millis").longValue() : 1000L;
        return ToolResult.externalTask(taskId -> Json.createObjectBuilder().add("readyAt", System.currentTimeMillis() + millis).build());
    }
}
