/*
 * Copyright (c) 2026 Contributors to the Eclipse Foundation
 *
 * This program and the accompanying materials are made available under the
 * terms of the Apache License, Version 2.0 which is available at
 * https://www.apache.org/licenses/LICENSE-2.0.
 *
 * SPDX-License-Identifier: Apache-2.0
 */
package org.eclipse.beanwire.mcp.client.agentic;

import jakarta.json.Json;
import jakarta.json.JsonArray;
import jakarta.json.JsonObject;


/** A tool backend with one tool, {@code add}, and no server. */
final class StubBackend implements ToolBackend {

    @Override public JsonArray tools() {
        return Json.createArrayBuilder().add(Json.createObjectBuilder().add("name", "add").add("description", "Adds two numbers").add("input_schema", Json.createObjectBuilder().add("type", "object"))).build();
    }

    @Override public Outcome call(final String name, final JsonObject arguments) {
        return new Outcome("{\"sum\":" + (arguments.getJsonNumber("a").doubleValue() + arguments.getJsonNumber("b").doubleValue()) + "}", false);
    }
}
