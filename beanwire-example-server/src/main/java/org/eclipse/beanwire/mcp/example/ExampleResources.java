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
import org.eclipse.beanwire.mcp.server.api.McpResource;
import org.eclipse.beanwire.mcp.server.protocol.McpProtocolException;

import java.util.Map;

/** Resources by annotation: one fixed resource and one template. */
@ApplicationScoped
public class ExampleResources {

    public record ServerInfo(String name, String purpose, String runtime) {
    }


    @McpResource(uri = "config://server/info", name = "server-info", description = "What this example server is and what it runs on.")
    public ServerInfo info() {
        return new ServerInfo("beanwire-mcp-example", "Example MCP server using only Jakarta EE", "Java " + Runtime.version().feature());
    }

    @McpResource(uriTemplate = "greeting://{name}", name = "greeting", description = "A personal greeting for the name in the URI.", mimeType = "text/plain")
    public String greeting(String name) {
        if (name.isBlank() || name.length() > 100) {
            throw McpProtocolException.invalidArguments("The name must be 1 to 100 characters");
        }
        return "Hello, " + name + "!";
    }
}
