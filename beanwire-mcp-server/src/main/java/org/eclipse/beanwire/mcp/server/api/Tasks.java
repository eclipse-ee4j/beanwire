/*
 * Copyright (c) 2026 Contributors to the Eclipse Foundation
 *
 * This program and the accompanying materials are made available under the
 * terms of the Apache License, Version 2.0 which is available at
 * https://www.apache.org/licenses/LICENSE-2.0.
 *
 * SPDX-License-Identifier: Apache-2.0
 */
package org.eclipse.beanwire.mcp.server.api;

import jakarta.json.JsonObject;

/** The Tasks extension ({@code io.modelcontextprotocol/tasks}). */
public final class Tasks {

    /** The identifier of the Tasks extension. */
    public static final String EXTENSION_ID = "io.modelcontextprotocol/tasks";


    private Tasks() {
    }


    /** True if the client declared the Tasks extension on this request. */
    public static boolean clientSupports(JsonObject clientCapabilities) {
        return Extensions.clientSettings(clientCapabilities, EXTENSION_ID).isPresent();
    }
}
