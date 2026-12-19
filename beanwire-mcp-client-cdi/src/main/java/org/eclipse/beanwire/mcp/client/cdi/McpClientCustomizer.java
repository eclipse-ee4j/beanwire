/*
 * Copyright (c) 2026 Contributors to the Eclipse Foundation
 *
 * This program and the accompanying materials are made available under the
 * terms of the Apache License, Version 2.0 which is available at
 * https://www.apache.org/licenses/LICENSE-2.0.
 *
 * SPDX-License-Identifier: Apache-2.0
 */
package org.eclipse.beanwire.mcp.client.cdi;

import org.eclipse.beanwire.mcp.client.McpClient;

/**
 * Adjusts the builder of an injected {@link McpClient} before it is built, for what the settings do not cover: an elicitation handler, the
 * tasks extension, a custom {@code HttpClient}, a token supplier. Make it a CDI bean; every customizer is called for every connection, once,
 * when the connection is first injected, after the settings have been applied, so check {@code connection} to pick yours:
 *
 * <pre>{@code
 * @ApplicationScoped
 * public class TicketsClientSetup implements McpClientCustomizer {
 *
 *     public void customize(String connection, McpClient.Builder builder) {
 *         if (connection.equals("tickets")) {
 *             builder.tasks().elicitation(request -> Elicitation.Response.decline());
 *         }
 *     }
 * }
 * }</pre>
 *
 * Customizers run in the order of their {@code jakarta.annotation.Priority} (lower first; none counts as 0). An exception fails the injection.
 */
@FunctionalInterface
public interface McpClientCustomizer {

    /**
     * @param connection the name of the connection, as in {@code @McpConnection("tickets")}; empty for the unnamed one
     * @param builder    the builder with the settings already applied
     */
    void customize(String connection, McpClient.Builder builder);
}
