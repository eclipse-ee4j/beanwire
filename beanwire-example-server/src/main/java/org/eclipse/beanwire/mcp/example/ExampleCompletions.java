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
import org.eclipse.beanwire.mcp.server.api.CompletionResult;
import org.eclipse.beanwire.mcp.server.api.McpComplete;

import java.util.List;

/** Completion sources by annotation: suggestions for the {@code style} argument of the summarize prompt and the {@code name} variable of the greeting template. */
@ApplicationScoped
public class ExampleCompletions {

    private static final List<String> STYLES = List.of("bullet points", "one sentence", "formal", "for a five-year-old");
    private static final List<String> NAMES  = List.of("Ada", "Alan", "Grace", "Linus");


    @McpComplete(prompt = "summarize", argument = "style")
    public CompletionResult styles(String typed) {
        return CompletionResult.matching(STYLES, typed);
    }

    @McpComplete(resourceTemplate = "greeting://{name}", argument = "name")
    public CompletionResult names(String typed) {
        return CompletionResult.matching(NAMES, typed);
    }
}
