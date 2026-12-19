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

import java.util.Map;

/**
 * Everything a completion handler receives for one {@code completion/complete}. All of it is client input.
 *
 * @param kind             what is being completed
 * @param target           the prompt name or the URI template
 * @param argument         the argument (prompt) or template variable being completed
 * @param value            what the user has typed so far, possibly empty
 * @param contextArguments values the user already chose for the other arguments, possibly empty
 * @param trace            the OpenTelemetry trace context of the request, never null
 */
public record CompletionCall(McpCompletionHandler.Kind kind, String target, String argument, String value, Map<String, String> contextArguments, JsonObject clientCapabilities, JsonObject clientInfo, Caller caller, TraceContext trace) {

    /** Copies the context arguments and replaces a null trace context with {@link TraceContext#EMPTY}. */
    public CompletionCall {
        contextArguments = Map.copyOf(contextArguments);
        trace            = trace == null ? TraceContext.EMPTY : trace;
    }

    /** A call without trace context. */
    public CompletionCall(McpCompletionHandler.Kind kind, String target, String argument, String value, Map<String, String> contextArguments, JsonObject clientCapabilities, JsonObject clientInfo, Caller caller) {
        this(kind, target, argument, value, contextArguments, clientCapabilities, clientInfo, caller, TraceContext.EMPTY);
    }
}
