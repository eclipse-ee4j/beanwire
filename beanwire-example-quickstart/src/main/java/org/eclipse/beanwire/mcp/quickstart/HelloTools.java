/*
 * Copyright (c) 2026 Contributors to the Eclipse Foundation
 *
 * This program and the accompanying materials are made available under the
 * terms of the Apache License, Version 2.0 which is available at
 * https://www.apache.org/licenses/LICENSE-2.0.
 *
 * SPDX-License-Identifier: Apache-2.0
 */
package org.eclipse.beanwire.mcp.quickstart;

import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.beanwire.mcp.server.api.McpTool;

/** One MCP tool. Every public method with {@code @McpTool} on a CDI bean is a tool; its parameters become the tool's input schema. */
@ApplicationScoped
public class HelloTools {

    @McpTool(description = "Says hello to someone.")
    public String hello(String name) {
        return "Hello, " + name + "!";
    }
}
