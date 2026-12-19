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
import jakarta.json.Json;
import jakarta.json.JsonObject;
import org.eclipse.beanwire.mcp.server.api.McpExtension;

/** An extension announced in {@code server/discover}, so the integration test can see the negotiation work on a real server. */
@ApplicationScoped
public class FixtureExtension implements McpExtension {

    public static final String ID = "com.example/it-fixture";


    @Override
    public String id() {
        return ID;
    }

    @Override
    public JsonObject settings() {
        return Json.createObjectBuilder().add("level", 1).build();
    }
}
