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

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Exposes a public method of a CDI bean as an MCP prompt.
 *
 * <pre>{@code
 * @McpPrompt(description = "Asks for a code review")
 * public String codeReview(@McpParam(description = "The code to review") String code, Optional<String> language) {
 *     return "Please review this " + language.orElse("") + " code:\n" + code;
 * }
 * }</pre>
 *
 * <p>Parameters become prompt arguments, which the protocol defines as strings: use {@code String} (required) or
 * {@code Optional<String>} / {@code @McpParam(required = false) String} (optional); {@link PromptCall} and {@link Caller} are
 * injected. Return types: {@code String} (one user message), {@link PromptMessage}, {@code List<PromptMessage>} or
 * {@link PromptResult}.
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface McpPrompt {

    /** Prompt name; defaults to the method name. */
    String name() default "";

    /** A display name for people; empty to show the name. */
    String title() default "";

    /** What the prompt is for, shown to people and models choosing it; empty for none. */
    String description() default "";

    /** OAuth scopes the caller needs. */
    String[] scopes() default {};

    /** Icon URLs ({@code https}, {@code http} or {@code data:}). Implement the handler interface for icons with a MIME type, sizes or a theme. */
    String[] icons() default {};

    /** The {@code _meta} object as JSON text, for example {@code "{\"com.example/team\":\"billing\"}"}. Empty means none. */
    String meta() default "";

}
