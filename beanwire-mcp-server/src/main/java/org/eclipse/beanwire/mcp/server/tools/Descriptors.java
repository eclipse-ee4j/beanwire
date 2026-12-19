/*
 * Copyright (c) 2026 Contributors to the Eclipse Foundation
 *
 * This program and the accompanying materials are made available under the
 * terms of the Apache License, Version 2.0 which is available at
 * https://www.apache.org/licenses/LICENSE-2.0.
 *
 * SPDX-License-Identifier: Apache-2.0
 */
package org.eclipse.beanwire.mcp.server.tools;

import jakarta.json.JsonObject;
import org.eclipse.beanwire.mcp.server.api.Icon;
import org.eclipse.beanwire.mcp.server.api.Meta;

import java.util.Arrays;
import java.util.List;

/** Turns the {@code icons} and {@code meta} attributes of the annotations into what the handlers return. */
final class Descriptors {

    private Descriptors() {
    }


    /** One icon per URL; use a handler class for icons that need a MIME type, sizes or a theme. */
    static List<Icon> icons(String[] sources, String where) {
        try {
            return Arrays.stream(sources).map(Icon::of).toList();
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException(where + ": " + e.getMessage(), e);
        }
    }

    static JsonObject meta(String json, String where) {
        try {
            return Meta.parse(json, where);
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException(e.getMessage(), e);
        }
    }
}
