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

import java.util.List;

/**
 * The result of {@code prompts/get}. Applications create none of these and should not rely on the record components beyond the accessors;
 * more may be added in minor releases.
 *
 * @param description the description of the filled-in prompt, or null
 * @param messages    the messages, never null; empty for a result that is not {@link #complete()}
 * @param raw         the complete result object as sent by the server
 */
public record PromptResult(String description, List<Message> messages, JsonObject raw) {

    /** Copies the messages. */
    public PromptResult {
        messages = List.copyOf(messages);
    }

    static PromptResult of(JsonObject json) {
        List<Message> messages = Values.objects(json, "messages").stream().map(message -> new Message(message.getString("role", ""), Values.object(message, "content", true))).toList();
        return new PromptResult(Values.string(json, "description"), messages, json);
    }

    /** True if the server answered with the messages; false if it wants more input (only seen when the client has no elicitation handler). */
    public boolean complete() {
        return "complete".equals(raw.getString("resultType", "complete"));
    }

    /** The opaque state the server sent with an {@code input_required} result, or null. */
    public String requestState() {
        return raw.getString("requestState", null);
    }

    /** The {@code inputRequests} of an {@code input_required} result, or null. */
    public JsonObject inputRequests() {
        return Values.object(raw, "inputRequests", false);
    }

    /** The text of all text messages, joined by a line break, or null if there is none. Handy for a prompt that is one user message. */
    public String text() {
        return Values.text(messages.stream().map(Message::content).toList());
    }


    /**
     * One message of a prompt.
     *
     * @param role    {@code user} or {@code assistant}
     * @param content one content block ({@code text}, {@code image}, {@code audio}, {@code resource}, {@code resource_link})
     */
    public record Message(String role, JsonObject content) {

        /** The content block's type, for example {@code text}. */
        public String type() {
            return content.getString("type", "");
        }

        /** The text of a {@code text} block, or null for any other type. */
        public String text() {
            return "text".equals(type()) ? Values.string(content, "text") : null;
        }
    }
}
