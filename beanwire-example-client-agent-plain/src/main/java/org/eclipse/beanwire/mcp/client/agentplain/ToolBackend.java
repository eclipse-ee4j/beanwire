/*
 * Copyright (c) 2026 Contributors to the Eclipse Foundation
 *
 * This program and the accompanying materials are made available under the
 * terms of the Apache License, Version 2.0 which is available at
 * https://www.apache.org/licenses/LICENSE-2.0.
 *
 * SPDX-License-Identifier: Apache-2.0
 */
package org.eclipse.beanwire.mcp.client.agentplain;

import jakarta.json.JsonArray;
import jakarta.json.JsonObject;


/** Where the tools come from. The agent loop does not know that they live on an MCP server. */
public interface ToolBackend {

    /** The tool definitions in the shape the Anthropic Messages API wants: {@code name}, {@code description}, {@code input_schema}. */
    JsonArray tools();

    /** Runs one tool. A failure is an outcome with {@code isError} set, so the model can see it and react. */
    Outcome call(String name, JsonObject arguments);


    record Outcome(String text, boolean isError) {}
}
