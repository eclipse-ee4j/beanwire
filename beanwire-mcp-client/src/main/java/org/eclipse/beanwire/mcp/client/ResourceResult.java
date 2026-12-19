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

import java.util.List;
import java.util.StringJoiner;

/**
 * The result of {@code resources/read}. Applications create none of these and should not rely on the record components beyond the accessors;
 * more may be added in minor releases.
 *
 * @param contents the entries, never null; usually one, a directory-like resource can return several
 * @param raw      the complete result object as sent by the server
 */
public record ResourceResult(List<ResourceContents> contents, JsonObject raw) {

    /** Copies the contents. */
    public ResourceResult {
        contents = List.copyOf(contents);
    }

    static ResourceResult of(JsonObject json) {
        return new ResourceResult(Values.objects(json, "contents").stream().map(ResourceContents::of).toList(), json);
    }

    /** True if the server answered with the contents; false if it wants more input (only seen when the client has no elicitation handler). */
    public boolean complete() {
        return "complete".equals(raw.getString("resultType", "complete"));
    }

    /** The opaque state the server sent with an {@code input_required} result, or null. */
    public String requestState() {
        return raw.getString("requestState", null);
    }

    /** The {@code inputRequests} of an {@code input_required} result, or null. */
    public JsonObject inputRequests() {
        return Values.object(raw, "inputRequests", false);
    }

    /** The text of all text entries, joined by a line break, or null if there is none. */
    public String text() {
        StringJoiner joined = new StringJoiner("\n");
        boolean any = false;
        for (ResourceContents entry : contents) {
            if (entry.isText()) {
                joined.add(entry.text());
                any = true;
            }
        }
        return any ? joined.toString() : null;
    }
}
