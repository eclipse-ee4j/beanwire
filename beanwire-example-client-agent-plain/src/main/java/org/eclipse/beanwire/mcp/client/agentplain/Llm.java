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


/** One request to a language model. Messages and content blocks use the shape of the Anthropic Messages API. */
public interface Llm {

    /**
     * @param tools    the tool definitions ({@code name}, {@code description}, {@code input_schema}); may be empty
     * @param messages the conversation so far: {@code role} and {@code content} (a string or an array of blocks)
     * @return the content blocks of the model's reply: {@code text} and {@code tool_use} blocks
     */
    JsonArray complete(JsonArray tools, JsonArray messages);
}
