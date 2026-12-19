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

/** One argument of a prompt. Prompt arguments are always strings. */
public record PromptArgument(String name, String title, String description, boolean required) {

    /** A required argument. */
    public static PromptArgument required(String name, String description) {
        return new PromptArgument(name, null, description, true);
    }

    /** An optional argument. */
    public static PromptArgument optional(String name, String description) {
        return new PromptArgument(name, null, description, false);
    }
}
