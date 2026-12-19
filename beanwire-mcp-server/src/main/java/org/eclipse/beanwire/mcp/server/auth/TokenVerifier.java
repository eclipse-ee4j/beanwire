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

import org.eclipse.beanwire.mcp.server.api.Caller;

/** Checks one bearer token and says who it belongs to: locally for a JWT ({@link JwtVerifier}), at the authorization server for an opaque token ({@link IntrospectionVerifier}). */
public interface TokenVerifier {

    /**
     * @param token the token without the {@code Bearer} prefix
     * @throws TokenException if the token must be rejected
     */
    Caller verify(String token) throws TokenException;
}
