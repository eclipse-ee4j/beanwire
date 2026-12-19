/*
 * Copyright (c) 2026 Contributors to the Eclipse Foundation
 *
 * This program and the accompanying materials are made available under the
 * terms of the Apache License, Version 2.0 which is available at
 * https://www.apache.org/licenses/LICENSE-2.0.
 *
 * SPDX-License-Identifier: Apache-2.0
 */
package org.eclipse.beanwire.mcp.server;

/** Internal signal from deep inside request handling that the answer must be a 403 insufficient_scope challenge. */
final class AuthChallengeException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final String scope;


    AuthChallengeException(String message, String scope) {
        super(message, null, false, false);
        this.scope = scope;
    }


    String scope() {
        return scope;
    }
}
