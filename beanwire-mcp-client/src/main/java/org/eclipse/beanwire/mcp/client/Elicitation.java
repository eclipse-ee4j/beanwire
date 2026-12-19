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

import jakarta.json.Json;
import jakarta.json.JsonObject;

/**
 * Asking the user for input in the middle of a request (elicitation). The server answers a call with {@code input_required}; the client
 * passes each request to an {@link Handler}, then repeats the call with the answers. Register a handler with
 * {@link McpClient.Builder#elicitation(Handler, Mode...)}; without one the client declares no elicitation capability.
 */
public final class Elicitation {

    /** The two ways of asking. */
    public enum Mode {
        /** The client shows a form built from a JSON Schema and sends the values back. */
        FORM,
        /** The client sends the user to a web page; what the user enters there does not pass through the client. */
        URL
    }

    /** What the user did. */
    public enum Action {
        /** The user agreed (and, in form mode, filled in the form). */
        ACCEPT,
        /** The user said no. */
        DECLINE,
        /** The user dismissed the request without choosing. */
        CANCEL
    }


    private Elicitation() {
    }


    /**
     * One thing the server wants to know.
     *
     * @param key             the key of the request; the answer is sent back under it
     * @param mode            form or URL
     * @param message         what to tell the user
     * @param requestedSchema form mode: the JSON-Schema subset describing the fields (empty properties means a plain confirmation); null in URL mode
     * @param url             URL mode: the page to send the user to (the data entered there never reaches this client); null in form mode
     * @param raw             the request object as sent by the server
     */
    public record Request(String key, Mode mode, String message, JsonObject requestedSchema, String url, JsonObject raw) {

        /**
         * What is wrong with an answer to this form: missing required values, wrong types, text that is too short, long or badly formatted, numbers out of range, values that are
         * not among the choices. Empty if it fits. The client runs the same check before it sends an answer, so a handler can use this to ask the user again.
         */
        public java.util.List<String> problems(JsonObject content) {
            return org.eclipse.beanwire.mcp.client.internal.FormValidator.problems(requestedSchema, content);
        }
    }


    /**
     * The user's answer. In URL mode {@code accept} only says that the user agreed to open the page, not that the work there is done.
     *
     * @param action  what the user did
     * @param content form mode with {@code accept}: the values by property name; otherwise ignored and may be null
     */
    public record Response(Action action, JsonObject content) {

        /** Accepts a form with these values by property name. */
        public static Response accept(JsonObject content) {
            return new Response(Action.ACCEPT, content);
        }

        /** Accepts a form without fields or a URL request. */
        public static Response accept() {
            return new Response(Action.ACCEPT, Json.createObjectBuilder().build());
        }

        /** The user said no. */
        public static Response decline() {
            return new Response(Action.DECLINE, null);
        }

        /** The user dismissed the request without choosing. */
        public static Response cancel() {
            return new Response(Action.CANCEL, null);
        }
    }


    /** Asks the user. It runs on the thread that makes the call and may block. Returning null counts as {@link Response#cancel()}. */
    @FunctionalInterface
    public interface Handler {

        /** Asks the user and returns the answer, or null to cancel. */
        Response elicit(Request request);
    }
}
