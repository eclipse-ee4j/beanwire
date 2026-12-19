/*
 * Copyright (c) 2026 Contributors to the Eclipse Foundation
 *
 * This program and the accompanying materials are made available under the
 * terms of the Apache License, Version 2.0 which is available at
 * https://www.apache.org/licenses/LICENSE-2.0.
 *
 * SPDX-License-Identifier: Apache-2.0
 */
package org.eclipse.beanwire.mcp.server.api;

import jakarta.json.JsonObject;

import java.util.List;

/**
 * The outcome of resolving a prompt: the messages, or a request for more input from the client (multi round-trip).
 *
 * <p><b>Sealed.</b> Applications create these values with the factory methods and return them; they do not switch over them. A minor release
 * can add a variant, which would break an exhaustive {@code switch} in application code.
 */
public sealed interface PromptResult permits PromptResult.Complete, PromptResult.InputRequired {

    /** @param description optional description of the resolved prompt, or null */
    record Complete(String description, List<PromptMessage> messages) implements PromptResult {

        /** Copies the messages. */
        public Complete {
            messages = List.copyOf(messages);
        }
    }


    /**
     * Multi Round-Trip Request, as for tools: the client retries the same request with {@code inputResponses} attached. At least one field
     * must be non-null.
     *
     * @param inputRequests what the client should ask, or null
     * @param requestState  opaque state the client sends back with the retry, or null; sign it ({@link org.eclipse.beanwire.mcp.server.McpRequestStates})
     */
    record InputRequired(JsonObject inputRequests, String requestState) implements PromptResult {

        /**
         * Checks that the client gets something to work with.
         *
         * @throws IllegalArgumentException if both fields are null
         */
        public InputRequired {
            if (inputRequests == null && requestState == null) {
                throw new IllegalArgumentException("inputRequests or requestState is required");
            }
        }
    }

    /** A filled-in prompt without a description. */
    static Complete of(PromptMessage... messages) {
        return new Complete(null, List.of(messages));
    }

    /** A filled-in prompt with a description. */
    static Complete of(String description, List<PromptMessage> messages) {
        return new Complete(description, messages);
    }

    /** Multi Round-Trip Request with input requests written as JSON. {@link #ask} is the typed form. */
    static InputRequired inputRequired(JsonObject inputRequests, String requestState) {
        return new InputRequired(inputRequests, requestState);
    }

    /** Asks the client for input ({@link Elicitation}) and has it retry the request with the answers. */
    static InputRequired ask(InputRequests requests, String requestState) {
        return new InputRequired(requests.toJson(), requestState);
    }
}
