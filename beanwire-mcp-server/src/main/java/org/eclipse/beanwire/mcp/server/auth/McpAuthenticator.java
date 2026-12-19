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

/**
 * Turns the Authorization header of one request into a {@link Caller}. The default implementation validates JWT access tokens
 * locally; provide your own CDI bean (marked {@code @Alternative @Priority}) to validate opaque tokens by introspection.
 */
public interface McpAuthenticator {

    /**
     * @param authorizationHeader the raw Authorization header value, or null when absent
     * @throws TokenException when the credentials are missing, malformed, expired, for another audience, or otherwise unacceptable
     */
    Caller authenticate(String authorizationHeader) throws TokenException;
}
