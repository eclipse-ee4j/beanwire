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
 * The outcome of reading a resource: the contents, or a request for more input from the client (multi round-trip).
 *
 * <p><b>Sealed.</b> Applications create these values with the factory methods and return them; they do not switch over them. A minor release
 * can add a variant, which would break an exhaustive {@code switch} in application code.
 */
public sealed interface ResourceResult permits ResourceResult.Complete, ResourceResult.InputRequired {

    /**
     * @param contents   what was read; do not return an empty list for a resource that does not exist (throw instead)
     * @param ttlMs      how long clients may cache this read, or null for 0 (immediately stale)
     * @param cacheScope {@code "public"} or {@code "private"}, or null for the server default ({@code private} when authentication is on)
     */
    record Complete(List<ResourceContent> contents, Long ttlMs, String cacheScope) implements ResourceResult {

        /**
         * Copies the contents and checks the caching hints.
         *
         * @throws IllegalArgumentException if {@code ttlMs} is negative or {@code cacheScope} is not {@code "public"} or {@code "private"}
         */
        public Complete {
            contents = List.copyOf(contents);
            if (ttlMs != null && ttlMs < 0) {
                throw new IllegalArgumentException("ttlMs must not be negative");
            }
            if (cacheScope != null && !cacheScope.equals("public") && !cacheScope.equals("private")) {
                throw new IllegalArgumentException("cacheScope must be \"public\" or \"private\"");
            }
        }


        /** The same contents with explicit caching hints. */
        public Complete withCache(long ttlMs, String cacheScope) {
            return new Complete(contents, ttlMs, cacheScope);
        }
    }


    /** Multi Round-Trip Request, as for tools: the client retries the same read with {@code inputResponses} attached. */
    record InputRequired(JsonObject inputRequests, String requestState) implements ResourceResult {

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

    /** A read without caching hints. */
    static Complete of(ResourceContent... contents) {
        return new Complete(List.of(contents), null, null);
    }

    /** A read without caching hints. */
    static Complete of(List<ResourceContent> contents) {
        return new Complete(contents, null, null);
    }

    /** A read with one text content. */
    static Complete text(String uri, String mimeType, String text) {
        return of(ResourceContent.text(uri, mimeType, text));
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
