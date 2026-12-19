/*
 * Copyright (c) 2026 Contributors to the Eclipse Foundation
 *
 * This program and the accompanying materials are made available under the
 * terms of the Apache License, Version 2.0 which is available at
 * https://www.apache.org/licenses/LICENSE-2.0.
 *
 * SPDX-License-Identifier: Apache-2.0
 */
package org.eclipse.beanwire.mcp.server.auth;

/** A bearer token that must be rejected. The message is safe to show to the client (it names the category, never the token or key material). */
public final class TokenException extends Exception {

    private static final long serialVersionUID = 1L;


    /** A token that is not acceptable; the message says why. */
    public TokenException(String message) {
        super(message);
    }
}
