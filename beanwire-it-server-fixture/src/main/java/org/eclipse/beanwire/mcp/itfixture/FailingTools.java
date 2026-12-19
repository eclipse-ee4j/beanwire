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

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.NotFoundException;
import org.eclipse.beanwire.mcp.server.api.McpParam;
import org.eclipse.beanwire.mcp.server.api.McpTool;

/** Tools that throw: what the model is told depends on the exception and on {@link FixtureFailureMapper}. */
@ApplicationScoped
public class FailingTools {

    @McpTool(description = "Fails with a JAX-RS NotFoundException")
    public String fail_not_found(@McpParam(description = "Name of the duck") String name) {
        throw new NotFoundException("No duck named " + name);
    }

    @McpTool(description = "Fails with an exception that the fixture mapper explains")
    public String fail_business(@McpParam(description = "Name of the duck") String name) {
        throw new IllegalArgumentException("Duck " + name + " is not bookable today");
    }

    @McpTool(description = "Fails with an exception that nobody explains")
    public String fail_secret(@McpParam(description = "Name of the duck") String name) {
        throw new IllegalStateException("jdbc:postgresql://db.internal/ducks password=hunter2");
    }
}
