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

import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.beanwire.mcp.client.McpClient;
import org.eclipse.beanwire.mcp.client.cdi.McpClientCustomizer;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/** A customizer, so the check can see that the producer calls it: it names the client and records each connection it was asked about. */
@ApplicationScoped
public class ClientSetup implements McpClientCustomizer {

    private final Set<String> customized = ConcurrentHashMap.newKeySet();


    @Override
    public void customize(String connection, McpClient.Builder builder) {
        builder.clientInfo("beanwire-it-client-cdi", "1");
        customized.add(connection);
    }

    Set<String> customized() {
        return customized;
    }
}
