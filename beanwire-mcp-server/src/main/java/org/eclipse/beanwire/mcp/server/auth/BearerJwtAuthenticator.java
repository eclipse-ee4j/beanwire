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

import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import org.eclipse.beanwire.mcp.server.api.Caller;

import java.time.Clock;

/**
 * Default authenticator: {@code Authorization: Bearer <token>}. A JWT is verified locally by {@link JwtVerifier}; if
 * {@code mcp.auth.introspection-uri} is set, every token is instead sent to the authorization server's introspection endpoint
 * (RFC 7662) by {@link IntrospectionVerifier}, which is what opaque access tokens need.
 *
 * <p><b>Internal.</b> Not part of the stable API: this class is public only because other packages of this library use it,
 * and it can change in any release. Applications should not call it.
 */
@Singleton
public class BearerJwtAuthenticator implements McpAuthenticator {

    private final TokenVerifier verifier;


    @Inject
    public BearerJwtAuthenticator(AuthConfig config, KeyResolver keys) {
        this.verifier = config.introspectionUri() != null ? new IntrospectionVerifier(config, Clock.systemUTC()) : new JwtVerifier(config, keys, Clock.systemUTC());
    }


    @Override
    public Caller authenticate(String authorizationHeader) throws TokenException {
        if (authorizationHeader == null || authorizationHeader.isBlank()) {
            throw new TokenException(null);
        }
        String header = authorizationHeader.trim();
        if (header.length() < 8 || !header.regionMatches(true, 0, "Bearer ", 0, 7)) {
            throw new TokenException("Unsupported authorization scheme");
        }
        String token = header.substring(7).trim();
        if (token.isEmpty()) {
            throw new TokenException("Empty bearer token");
        }
        return verifier.verify(token);
    }
}
