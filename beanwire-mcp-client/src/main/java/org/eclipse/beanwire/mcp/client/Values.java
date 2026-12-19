/*
 * Copyright (c) 2026 Contributors to the Eclipse Foundation
 *
 * This program and the accompanying materials are made available under the
 * terms of the Apache License, Version 2.0 which is available at
 * https://www.apache.org/licenses/LICENSE-2.0.
 *
 * SPDX-License-Identifier: Apache-2.0
 */
package org.eclipse.beanwire.mcp.client;

import jakarta.json.JsonArray;
import jakarta.json.JsonObject;
import jakarta.json.JsonString;
import jakarta.json.JsonValue;

import java.util.ArrayList;
import java.util.List;
import java.util.StringJoiner;

/** Small helpers for reading the server's JSON leniently: a member of the wrong type counts as absent. */
final class Values {

    private Values() {
    }


    static String string(JsonObject json, String key) {
        return json.get(key) instanceof JsonString text ? text.getString() : null;
    }

    static JsonObject object(JsonObject json, String key, boolean emptyIfAbsent) {
        if (json.get(key) instanceof JsonObject object) {
            return object;
        }
        return emptyIfAbsent ? JsonValue.EMPTY_JSON_OBJECT : null;
    }

    static List<JsonObject> objects(JsonObject json, String key) {
        List<JsonObject> result = new ArrayList<>();
        if (json.get(key) instanceof JsonArray array) {
            for (JsonValue value : array) {
                if (value instanceof JsonObject object) {
                    result.add(object);
                }
            }
        }
        return result;
    }

    /** The {@code text} of every content block of type {@code text}, joined by a line break, or null if there is none. */
    static String text(Iterable<? extends JsonValue> blocks) {
        StringJoiner joined = new StringJoiner("\n");
        boolean any = false;
        for (JsonValue value : blocks) {
            if (value instanceof JsonObject block && "text".equals(block.getString("type", "")) && block.get("text") instanceof JsonString text) {
                joined.add(text.getString());
                any = true;
            }
        }
        return any ? joined.toString() : null;
    }
}
