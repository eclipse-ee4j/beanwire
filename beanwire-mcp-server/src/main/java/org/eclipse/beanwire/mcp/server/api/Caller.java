/*
 * Copyright (c) 2026 Contributors to the Eclipse Foundation
 *
 * This program and the accompanying materials are made available under the
 * terms of the Apache License, Version 2.0 which is available at
 * https://www.apache.org/licenses/LICENSE-2.0.
 *
 * SPDX-License-Identifier: Apache-2.0
 */
package org.eclipse.beanwire.mcp.server.api;

import jakarta.json.JsonObject;

import java.util.Set;

/**
 * Who is calling, as established from the access token of this one request.
 *
 * @param subject the token's {@code sub} claim, or an empty string
 * @param scopes  the scopes the token grants
 * @param claims  all claims of the verified token (never the raw token itself, which must not be forwarded to other services)
 */
public record Caller(String subject, Set<String> scopes, JsonObject claims) {

    /** The caller when authentication is switched off. */
    public static final Caller ANONYMOUS = new Caller("", Set.of(), JsonObject.EMPTY_JSON_OBJECT);


    /** Copies the scopes, so the caller cannot change later. */
    public Caller {
        scopes = Set.copyOf(scopes);
    }


    /** True if the caller's scopes satisfy this one, see {@link Scopes#satisfies}. */
    public boolean hasScope(String required) {
        return Scopes.satisfies(scopes, required);
    }
}
