/*
 * Copyright (c) 2026 Contributors to the Eclipse Foundation
 *
 * This program and the accompanying materials are made available under the
 * terms of the Apache License, Version 2.0 which is available at
 * https://www.apache.org/licenses/LICENSE-2.0.
 *
 * SPDX-License-Identifier: Apache-2.0
 */
package org.eclipse.beanwire.mcp.client.internal;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class HeaderValuesTest {

    @Test
    void plainAsciiIsUnchanged() {
        assertEquals("echo", HeaderValues.encode("echo"));
    }

    @Test
    void nonAsciiIsBase64WithPadding() {
        assertEquals("=?base64?w7xtbGF1dA==?=", HeaderValues.encode("ümlaut"));
    }

    @Test
    void leadingBlankAndSentinelPrefixAreEncoded() {
        assertEquals("=?base64?IGE=?=", HeaderValues.encode(" a"));
        assertEquals("=?base64?PT9iYXNlNjQ/eA==?=", HeaderValues.encode("=?base64?x"));
    }
}
