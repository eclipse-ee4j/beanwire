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

import jakarta.json.Json;
import jakarta.json.JsonArrayBuilder;
import jakarta.json.JsonObject;
import jakarta.json.JsonObjectBuilder;
import jakarta.json.JsonValue;

import java.lang.reflect.Array;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Map;

/** Turns tool arguments given as plain Java values into JSON. Unsupported values fail loudly instead of falling back to {@code toString()}. */
final class Arguments {

    private static final int MAX_DEPTH = 32;


    private Arguments() {
    }


    static JsonObject toJson(Map<String, ?> arguments) {
        return arguments == null ? JsonValue.EMPTY_JSON_OBJECT : object(arguments, "", 0);
    }

    private static JsonObject object(Map<?, ?> map, String path, int depth) {
        JsonObjectBuilder builder = Json.createObjectBuilder();
        for (Map.Entry<?, ?> entry : map.entrySet()) {
            if (!(entry.getKey() instanceof String key)) {
                throw new IllegalArgumentException("Argument keys must be strings, found " + entry.getKey() + (path.isEmpty() ? "" : " in '" + path + "'"));
            }
            builder.add(key, value(entry.getValue(), path.isEmpty() ? key : path + "." + key, depth + 1));
        }
        return builder.build();
    }

    private static JsonValue value(Object value, String path, int depth) {
        if (depth > MAX_DEPTH) {
            throw new IllegalArgumentException("Argument '" + path + "' is nested too deeply");
        }
        return switch (value) {
            case null -> JsonValue.NULL;
            case JsonValue json -> json;
            case String text -> Json.createValue(text);
            case Character character -> Json.createValue(character.toString());
            case Boolean bool -> bool ? JsonValue.TRUE : JsonValue.FALSE;
            case Integer number -> Json.createValue(number);
            case Long number -> Json.createValue(number);
            case Short number -> Json.createValue(number.intValue());
            case Byte number -> Json.createValue(number.intValue());
            case Double number -> Json.createValue(number);
            case Float number -> Json.createValue(number.doubleValue());
            case BigDecimal number -> Json.createValue(number);
            case BigInteger number -> Json.createValue(number);
            case Enum<?> constant -> Json.createValue(constant.name());
            case Map<?, ?> map -> object(map, path, depth);
            case Iterable<?> items -> {
                JsonArrayBuilder array = Json.createArrayBuilder();
                int index = 0;
                for (Object item : items) {
                    array.add(value(item, path + "[" + index++ + "]", depth + 1));
                }
                yield array.build();
            }
            default -> {
                if (value.getClass().isArray()) {
                    JsonArrayBuilder array = Json.createArrayBuilder();
                    for (int i = 0; i < Array.getLength(value); i++) {
                        array.add(value(Array.get(value, i), path + "[" + i + "]", depth + 1));
                    }
                    yield array.build();
                }
                throw new IllegalArgumentException("Argument '" + path + "' has the type " + value.getClass().getName() + ", which has no JSON form here: use a string, number, boolean, map, list or a JSON-P value");
            }
        };
    }
}
