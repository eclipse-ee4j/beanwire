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

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ScopesTest {

    @Test
    void exactScopeSatisfies() {
        assertTrue(Scopes.satisfies(Set.of("files:read"), "files:read"));
    }

    @Test
    void broaderScopeImpliesNarrowerOnes() {
        assertTrue(Scopes.satisfies(Set.of("files"), "files:read"));
        assertTrue(Scopes.satisfies(Set.of("files"), "files:read:archive"));
    }

    @Test
    void narrowerScopeDoesNotImplyBroaderOnes() {
        assertFalse(Scopes.satisfies(Set.of("files:read"), "files"));
        assertFalse(Scopes.satisfies(Set.of("files:read"), "files:write"));
    }

    @Test
    void prefixWithoutColonBoundaryDoesNotMatch() {
        assertFalse(Scopes.satisfies(Set.of("file"), "files"));
        assertFalse(Scopes.satisfies(Set.of("files"), "filesystem:read"));
    }

    @Test
    void satisfiesAllNeedsEveryScopeAndEmptyRequirementAlwaysPasses() {
        assertTrue(Scopes.satisfiesAll(Set.of(), Set.of()));
        assertTrue(Scopes.satisfiesAll(Set.of("a", "b"), Set.of("a", "b")));
        assertFalse(Scopes.satisfiesAll(Set.of("a"), Set.of("a", "b")));
    }
}
