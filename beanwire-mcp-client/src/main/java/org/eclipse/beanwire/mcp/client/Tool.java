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

/**
 * A tool as {@code tools/list} describes it. Applications create none of these and should not rely on the record components beyond the
 * accessors; more may be added in minor releases.
 *
 * @param name         the name to pass to {@link McpClient#callTool}
 * @param title        a human-readable title, or null
 * @param description  the description for the model, or null
 * @param inputSchema  the JSON Schema of the arguments, never null
 * @param outputSchema the JSON Schema of {@code structuredContent}, or null
 * @param annotations  the hints ({@code readOnlyHint}, {@code destructiveHint}, ...), never null; untrusted, as the specification says
 * @param raw          the complete entry as sent by the server ({@code icons}, {@code _meta}, {@code execution} and anything newer)
 */
public record Tool(String name, String title, String description, JsonObject inputSchema, JsonObject outputSchema, JsonObject annotations, JsonObject raw) {

    static Tool of(JsonObject json) {
        return new Tool(json.getString("name", ""), Values.string(json, "title"), Values.string(json, "description"), Values.object(json, "inputSchema", true), Values.object(json, "outputSchema", false), Values.object(json, "annotations", true), json);
    }

    /** The title if there is one, else the name: what a user interface shows. */
    public String displayName() {
        return title != null && !title.isBlank() ? title : name;
    }

    /** True if the server says the tool changes nothing ({@code readOnlyHint}). A hint, not a guarantee. */
    public boolean readOnlyHint() {
        return annotations.getBoolean("readOnlyHint", false);
    }

    /** True if the server says the tool may destroy data ({@code destructiveHint}, which the specification assumes when it is absent on a tool that is not read-only). A hint, not a guarantee. */
    public boolean destructiveHint() {
        return !readOnlyHint() && annotations.getBoolean("destructiveHint", true);
    }
}
