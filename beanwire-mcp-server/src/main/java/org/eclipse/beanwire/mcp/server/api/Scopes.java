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

import java.util.Set;

/**
 * OAuth scope matching with the one hierarchy this server understands: a broader scope implies the narrower scopes below it,
 * separated by a colon. A token with {@code files} satisfies {@code files:read}; a token with {@code files:read} does not
 * satisfy {@code files}.
 */
public final class Scopes {

    private Scopes() {
    }


    /** True if one of the granted scopes is the required one or a broader one. */
    public static boolean satisfies(Set<String> granted, String required) {
        for (String scope : granted) {
            if (scope.equals(required) || required.startsWith(scope + ":")) {
                return true;
            }
        }
        return false;
    }

    /** True if every required scope is satisfied, see {@link #satisfies}. */
    public static boolean satisfiesAll(Set<String> granted, Set<String> required) {
        return required.stream().allMatch(r -> satisfies(granted, r));
    }
}
