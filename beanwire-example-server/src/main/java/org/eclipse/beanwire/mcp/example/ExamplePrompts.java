/*
 * Copyright (c) 2026 Contributors to the Eclipse Foundation
 *
 * This program and the accompanying materials are made available under the
 * terms of the Apache License, Version 2.0 which is available at
 * https://www.apache.org/licenses/LICENSE-2.0.
 *
 * SPDX-License-Identifier: Apache-2.0
 */
package org.eclipse.beanwire.mcp.example;

import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.beanwire.mcp.server.api.McpParam;
import org.eclipse.beanwire.mcp.server.api.McpPrompt;

import java.util.Optional;

/** A prompt by annotation: parameters are the prompt arguments, and a returned String becomes one user message. */
@ApplicationScoped
public class ExamplePrompts {

    @McpPrompt(description = "Asks the model to summarize a text.")
    public String summarize(@McpParam(description = "The text to summarize") String text, @McpParam(description = "Desired style, for example 'bullet points' or 'one sentence'") Optional<String> style) {
        return "Please summarize the following text" + style.map(s -> " as " + s).orElse("") + ":\n\n" + text;
    }
}
