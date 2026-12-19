/*
 * Copyright (c) 2026 Contributors to the Eclipse Foundation
 *
 * This program and the accompanying materials are made available under the
 * terms of the Apache License, Version 2.0 which is available at
 * https://www.apache.org/licenses/LICENSE-2.0.
 *
 * SPDX-License-Identifier: Apache-2.0
 */
package org.eclipse.beanwire.mcp.conformance;

import org.eclipse.beanwire.mcp.server.api.McpPromptHandler;
import org.eclipse.beanwire.mcp.server.api.PromptArgument;
import org.eclipse.beanwire.mcp.server.api.PromptCall;
import org.eclipse.beanwire.mcp.server.api.PromptResult;

import java.util.List;

/** A prompt defined by a name, arguments and a function. */
final class FixturePrompt implements McpPromptHandler {

    @FunctionalInterface
    interface Body {
        PromptResult get(PromptCall call) throws Exception;
    }

    private final String                name;
    private final String                description;
    private final List<PromptArgument>  arguments;
    private final Body                  body;


    FixturePrompt(String name, String description, List<PromptArgument> arguments, Body body) {
        this.name        = name;
        this.description = description;
        this.arguments   = arguments;
        this.body        = body;
    }


    @Override
    public String name() {
        return name;
    }

    @Override
    public String description() {
        return description;
    }

    @Override
    public List<PromptArgument> arguments() {
        return arguments;
    }

    @Override
    public PromptResult get(PromptCall call) throws Exception {
        return body.get(call);
    }
}
