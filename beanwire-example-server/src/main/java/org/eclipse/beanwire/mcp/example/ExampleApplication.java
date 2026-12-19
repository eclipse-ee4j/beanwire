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

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;
import org.eclipse.beanwire.mcp.server.rest.McpEndpoint;
import org.eclipse.beanwire.mcp.server.rest.ProtectedResourceMetadataResource;

import java.util.Set;

/**
 * Serves the MCP endpoint at {@code /mcp} of the context root, with the classes listed explicitly. This is the variant for an
 * application that already overrides {@code getClasses()}: then the server stops scanning, so the endpoint, and every REST resource of
 * your own, must be in the set. Without the override nothing needs listing (see the quickstart module).
 */
@ApplicationPath("/")
public class ExampleApplication extends Application {

    @Override
    public Set<Class<?>> getClasses() {
        return Set.of(McpEndpoint.class, ProtectedResourceMetadataResource.class);
    }
}
