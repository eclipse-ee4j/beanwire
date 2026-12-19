/*
 * Copyright (c) 2026 Contributors to the Eclipse Foundation
 *
 * This program and the accompanying materials are made available under the
 * terms of the Apache License, Version 2.0 which is available at
 * https://www.apache.org/licenses/LICENSE-2.0.
 *
 * SPDX-License-Identifier: Apache-2.0
 */
package org.eclipse.beanwire.mcp.itfixture;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;
import org.eclipse.beanwire.mcp.server.rest.McpEndpoint;
import org.eclipse.beanwire.mcp.server.rest.ProtectedResourceMetadataResource;

import java.util.Set;

/** The MCP endpoint at {@code /mcp} plus the test-only {@link AdminResource} at {@code /admin}. */
@ApplicationPath("/")
public class FixtureApplication extends Application {

    @Override
    public Set<Class<?>> getClasses() {
        return Set.of(McpEndpoint.class, ProtectedResourceMetadataResource.class, AdminResource.class);
    }
}
