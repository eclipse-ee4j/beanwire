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

import jakarta.json.JsonNumber;
import jakarta.json.JsonObject;

/**
 * A fixed resource as {@code resources/list} describes it. Applications create none of these and should not rely on the record components
 * beyond the accessors; more may be added in minor releases.
 *
 * @param uri         the URI to pass to {@link McpClient#readResource}
 * @param name        the name
 * @param title       a human-readable title, or null
 * @param description a description, or null
 * @param mimeType    the MIME type, or null
 * @param size        the size in bytes, or null if the server did not say
 * @param raw         the complete entry as sent by the server ({@code annotations}, {@code icons}, {@code _meta})
 */
public record Resource(String uri, String name, String title, String description, String mimeType, Long size, JsonObject raw) {

    static Resource of(JsonObject json) {
        Long size = json.get("size") instanceof JsonNumber number ? number.longValue() : null;
        return new Resource(json.getString("uri", ""), json.getString("name", ""), Values.string(json, "title"), Values.string(json, "description"), Values.string(json, "mimeType"), size, json);
    }
}
