/*
 * Copyright (c) 2026 Contributors to the Eclipse Foundation
 *
 * This program and the accompanying materials are made available under the
 * terms of the Apache License, Version 2.0 which is available at
 * https://www.apache.org/licenses/LICENSE-2.0.
 *
 * SPDX-License-Identifier: Apache-2.0
 */
package org.eclipse.beanwire.mcp.client;

import jakarta.json.JsonObject;
import jakarta.json.JsonValue;

import java.util.ArrayList;
import java.util.List;

/**
 * A prompt as {@code prompts/list} describes it. Applications create none of these and should not rely on the record components beyond the
 * accessors; more may be added in minor releases.
 *
 * @param name        the name to pass to {@link McpClient#getPrompt}
 * @param title       a human-readable title, or null
 * @param description a description, or null
 * @param arguments   the arguments the prompt takes, never null
 * @param raw         the complete entry as sent by the server
 */
public record Prompt(String name, String title, String description, List<Argument> arguments, JsonObject raw) {

    /** Copies the arguments. */
    public Prompt {
        arguments = List.copyOf(arguments);
    }

    static Prompt of(JsonObject json) {
        List<Argument> arguments = new ArrayList<>();
        if (json.get("arguments") instanceof jakarta.json.JsonArray array) {
            for (JsonValue value : array) {
                if (value instanceof JsonObject argument) {
                    arguments.add(new Argument(argument.getString("name", ""), Values.string(argument, "title"), Values.string(argument, "description"), argument.getBoolean("required", false)));
                }
            }
        }
        return new Prompt(json.getString("name", ""), Values.string(json, "title"), Values.string(json, "description"), arguments, json);
    }


    /**
     * One argument of a prompt. Prompt arguments are always strings.
     *
     * @param name        the argument's name
     * @param title       a human-readable title, or null
     * @param description a description, or null
     * @param required    true if the prompt cannot be got without it
     */
    public record Argument(String name, String title, String description, boolean required) {
    }
}
