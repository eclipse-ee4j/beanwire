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
import jakarta.inject.Inject;
import org.eclipse.beanwire.mcp.server.api.McpParam;
import org.eclipse.beanwire.mcp.server.api.McpTool;

/** An {@code @McpTool} method behind a CDI interceptor: the interceptor sees every call and can stop it before the method runs. */
@ApplicationScoped
public class AuditedTool {

    @Inject CallLog log;


    @McpTool(description = "Echoes the message; every call goes through an interceptor")
    @Audited
    public String audited_echo(@McpParam(description = "Text to echo") String message) {
        log.record("ran audited_echo " + message);
        return "echo: " + message;
    }
}
