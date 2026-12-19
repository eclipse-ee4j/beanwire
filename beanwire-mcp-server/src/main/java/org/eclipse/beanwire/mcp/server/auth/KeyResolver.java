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

import java.security.PublicKey;
import java.util.List;

/** Finds the public keys that may have signed a token. Implementations must never fetch anything named by the token itself. */
public interface KeyResolver {

    /**
     * @param kid the token header's {@code kid}, or null
     * @param alg the token header's {@code alg} ("RS256" or "ES256")
     * @return the keys worth trying, possibly empty
     */
    List<PublicKey> candidates(String kid, String alg);
}
