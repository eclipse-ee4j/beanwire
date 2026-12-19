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

import jakarta.json.JsonObject;

/**
 * A resource template as {@code resources/templates/list} describes it: fill in the variables of {@code uriTemplate} (RFC 6570) and pass the
 * result to {@link McpClient#readResource}. {@link McpClient#completeResource} suggests values. Applications create none of these and should not
 * rely on the record components beyond the accessors; more may be added in minor releases.
 *
 * @param uriTemplate the URI template, for example {@code ticket://{id}}
 * @param name        the name
 * @param title       a human-readable title, or null
 * @param description a description, or null
 * @param mimeType    the MIME type of the resources it serves, or null
 * @param raw         the complete entry as sent by the server
 */
public record ResourceTemplate(String uriTemplate, String name, String title, String description, String mimeType, JsonObject raw) {

    static ResourceTemplate of(JsonObject json) {
        return new ResourceTemplate(json.getString("uriTemplate", ""), json.getString("name", ""), Values.string(json, "title"), Values.string(json, "description"), Values.string(json, "mimeType"), json);
    }
}
