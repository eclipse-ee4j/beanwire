/*
 * Copyright (c) 2026 Contributors to the Eclipse Foundation
 *
 * This program and the accompanying materials are made available under the
 * terms of the Apache License, Version 2.0 which is available at
 * https://www.apache.org/licenses/LICENSE-2.0.
 *
 * SPDX-License-Identifier: Apache-2.0
 */
package org.eclipse.beanwire.mcp.apps;

import jakarta.json.Json;
import jakarta.json.JsonObject;
import org.eclipse.beanwire.mcp.server.api.Content;
import org.eclipse.beanwire.mcp.server.api.ToolResult;

import java.time.Instant;

/** The result both clock tools return: a text line for everyone and the time as structured content for the page. */
final class Clock {

    private Clock() {
    }


    static ToolResult result(String prefix) {
        String     now  = Instant.now().toString();
        JsonObject data = Json.createObjectBuilder().add("now", now).build();
        return new ToolResult.Complete(Content.array(Content.text(prefix + now)), data, false);
    }
}
