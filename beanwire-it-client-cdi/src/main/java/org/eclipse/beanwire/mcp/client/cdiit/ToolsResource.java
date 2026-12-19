/*
 * Copyright (c) 2026 Contributors to the Eclipse Foundation
 *
 * This program and the accompanying materials are made available under the
 * terms of the Apache License, Version 2.0 which is available at
 * https://www.apache.org/licenses/LICENSE-2.0.
 *
 * SPDX-License-Identifier: Apache-2.0
 */
package org.eclipse.beanwire.mcp.client.cdiit;

import org.eclipse.beanwire.mcp.client.McpClient;
import org.eclipse.beanwire.mcp.client.cdi.McpConnection;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

import java.util.List;

/** GET /api/tools: the tool names the injected client sees, one per line, and "same=true" if a second injection point got the same instance. */
@Path("/tools")
@RequestScoped
public class ToolsResource {

    @Inject
    @McpConnection("example")
    private McpClient client;

    @Inject
    @McpConnection("example")
    private McpClient again;

    @Inject
    private ClientSetup setup;


    @GET
    @Produces(MediaType.TEXT_PLAIN)
    public String tools() {
        List<String> names = client.tools().stream().map(tool -> tool.name()).toList();
        return String.join("\n", names) + "\nsame=" + (client == again) + "\ncustomized=" + String.join(",", setup.customized()) + "\n";
    }
}
