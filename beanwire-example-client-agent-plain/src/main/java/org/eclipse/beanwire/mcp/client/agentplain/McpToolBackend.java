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

import org.eclipse.beanwire.mcp.client.McpClient;
import org.eclipse.beanwire.mcp.client.McpClientException;
import org.eclipse.beanwire.mcp.client.Tool;
import org.eclipse.beanwire.mcp.client.ToolResult;
import jakarta.json.Json;
import jakarta.json.JsonArray;
import jakarta.json.JsonArrayBuilder;
import jakarta.json.JsonObject;
import jakarta.json.JsonValue;


/** The tools of an MCP server, through an {@link McpClient}. */
public final class McpToolBackend implements ToolBackend {
    private final McpClient client;


    public McpToolBackend(final McpClient client) {
        this.client = client;
    }


    @Override public JsonArray tools() {
        JsonArrayBuilder tools = Json.createArrayBuilder();
        for (Tool tool : client.tools()) {
            JsonObject schema = tool.inputSchema().isEmpty() ? Json.createObjectBuilder().add("type", "object").build() : tool.inputSchema();
            tools.add(Json.createObjectBuilder().add("name", tool.name()).add("description", tool.description() == null ? "" : tool.description()).add("input_schema", schema));
        }
        return tools.build();
    }

    @Override public Outcome call(final String name, final JsonObject arguments) {
        try {
            ToolResult result = client.callTool(name, arguments);
            if (!result.complete()) { return new Outcome("The tool did not finish (resultType " + result.resultType() + "); this example does not handle that.", true); }
            return new Outcome(text(result), result.isError());
        } catch (McpClientException e) {
            return new Outcome("The tool call failed: " + e.getMessage(), true);
        }
    }

    private static String text(final ToolResult result) {
        StringBuilder text = new StringBuilder();
        for (JsonValue block : result.content()) {
            if (block instanceof JsonObject object && "text".equals(object.getString("type", ""))) {
                if (!text.isEmpty()) { text.append('\n'); }
                text.append(object.getString("text", ""));
            }
        }
        if (text.isEmpty() && result.structuredContent() != null) { return result.structuredContent().toString(); }
        return text.toString();
    }
}
