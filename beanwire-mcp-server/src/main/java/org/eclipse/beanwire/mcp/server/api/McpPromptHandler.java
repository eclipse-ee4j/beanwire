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
import java.util.Set;

/**
 * A prompt template that users pick explicitly (typically as a slash command). Implement it in a CDI bean, or use
 * {@link McpPrompt} on a method. Handlers must not keep state between calls.
 */
public interface McpPromptHandler {

    /** Unique name, 1-128 characters from {@code A-Z a-z 0-9 _ - .} (it travels in the Mcp-Name header). */
    String name();

    /** A display name for people, or null to show the name. */
    default String title() {
        return null;
    }

    /** What the prompt does, for people and models choosing it, or null. */
    default String description() {
        return null;
    }

    /** The arguments the prompt takes, in the order clients should ask for them, or an empty list. */
    default List<PromptArgument> arguments() {
        return List.of();
    }

    /** Icons clients may show next to the name, or an empty list. */
    default List<Icon> icons() {
        return List.of();
    }

    /** Optional {@code _meta} object listed with this prompt (extensions such as MCP Apps define keys here), or null. */
    default JsonObject meta() {
        return null;
    }

    /** OAuth scopes the caller needs to list and get this prompt. Requires {@code mcp.auth.enabled=true} when non-empty. */
    default Set<String> requiredScopes() {
        return Set.of();
    }

    /**
     * Fills in the prompt with the arguments of the call. Throw {@link org.eclipse.beanwire.mcp.server.protocol.McpProtocolException} for
     * protocol errors (for example a missing required argument); any other exception is logged and reported as an internal error.
     */
    PromptResult get(PromptCall call) throws Exception;
}
