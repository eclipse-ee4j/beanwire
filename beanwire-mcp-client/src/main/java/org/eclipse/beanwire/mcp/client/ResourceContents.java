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

import java.util.Base64;

/**
 * One entry of the {@code contents} of a {@code resources/read} result: either text or binary data. Applications create none of these and
 * should not rely on the record components beyond the accessors; more may be added in minor releases.
 *
 * @param uri      the URI of this entry
 * @param mimeType the MIME type, or null
 * @param text     the text, or null for binary data
 * @param blob     the binary data, base64-encoded as on the wire, or null for text; {@link #bytes()} decodes it
 * @param raw      the complete entry as sent by the server ({@code _meta} and anything newer)
 */
public record ResourceContents(String uri, String mimeType, String text, String blob, JsonObject raw) {

    static ResourceContents of(JsonObject json) {
        return new ResourceContents(json.getString("uri", ""), Values.string(json, "mimeType"), Values.string(json, "text"), Values.string(json, "blob"), json);
    }

    /** True if this entry is text. */
    public boolean isText() {
        return text != null;
    }

    /** The binary data decoded, or null for a text entry. Throws {@link IllegalArgumentException} if the server sent invalid base64. */
    public byte[] bytes() {
        return blob == null ? null : Base64.getDecoder().decode(blob);
    }
}
