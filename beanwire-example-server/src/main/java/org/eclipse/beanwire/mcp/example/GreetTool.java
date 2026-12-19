/*
 * Copyright (c) 2026 Contributors to the Eclipse Foundation
 *
 * This program and the accompanying materials are made available under the
 * terms of the Apache License, Version 2.0 which is available at
 * https://www.apache.org/licenses/LICENSE-2.0.
 *
 * SPDX-License-Identifier: Apache-2.0
 */
package org.eclipse.beanwire.mcp.example;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.json.Json;
import jakarta.json.JsonObject;
import org.eclipse.beanwire.mcp.server.api.Elicitation;
import org.eclipse.beanwire.mcp.server.api.InputRequests;
import org.eclipse.beanwire.mcp.server.api.McpToolHandler;
import org.eclipse.beanwire.mcp.server.api.ToolCall;
import org.eclipse.beanwire.mcp.server.api.ToolResult;
import org.eclipse.beanwire.mcp.server.protocol.McpProtocolException;

import java.util.Optional;

/**
 * Demonstrates Multi Round-Trip Requests with the handler interface. Without a name argument the tool asks the client to elicit one
 * from the user (resultType "input_required"); the client then retries the same call with the answer in inputResponses. The server
 * keeps nothing between the two requests.
 */
@ApplicationScoped
public class GreetTool implements McpToolHandler {

    private static final String     INPUT_KEY = "name";
    private static final JsonObject SCHEMA    = Json.createObjectBuilder().add("type", "object")
            .add("properties", Json.createObjectBuilder().add("name", Json.createObjectBuilder().add("type", "string").add("description", "Who to greet; omit to be asked")))
            .add("additionalProperties", false).build();


    @Override
    public String name() {
        return "greet";
    }

    @Override
    public String description() {
        return "Greets someone. If no name is given, asks the user for one (requires the client's elicitation capability).";
    }

    @Override
    public JsonObject inputSchema() {
        return SCHEMA;
    }

    @Override
    public ToolResult call(ToolCall call) {
        Optional<String> given = call.stringArgument("name");
        if (given.isPresent()) {
            return ToolResult.text("Hello, " + given.get() + "!");
        }
        Optional<Elicitation.Answer> answer = Elicitation.answer(call.inputResponses(), INPUT_KEY);
        if (answer.isPresent()) {
            Optional<String> name = answer.get().accepted() ? answer.get().string("name").filter(text -> !text.isBlank()) : Optional.empty();
            return name.map(text -> ToolResult.text("Hello, " + text + "!")).orElseGet(() -> ToolResult.error("No name was provided."));
        }
        if (!call.clientSupportsElicitation(Elicitation.Mode.FORM)) {
            throw McpProtocolException.missingClientCapability("elicitation");
        }
        Elicitation.Form form = Elicitation.form("Who should I greet?").string("name", property -> property.title("Name").required());
        return ToolResult.ask(InputRequests.of(INPUT_KEY, form), null);
    }
}
