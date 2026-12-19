/*
 * Copyright (c) 2026 Contributors to the Eclipse Foundation
 *
 * This program and the accompanying materials are made available under the
 * terms of the Apache License, Version 2.0 which is available at
 * https://www.apache.org/licenses/LICENSE-2.0.
 *
 * SPDX-License-Identifier: Apache-2.0
 */
package org.eclipse.beanwire.mcp.itfixture;

import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.beanwire.mcp.server.api.ToolCall;
import org.eclipse.beanwire.mcp.server.api.ToolExceptionMapper;

import java.util.Optional;

/** Explains {@code IllegalArgumentException} to the model and leaves everything else to the library. */
@ApplicationScoped
public class FixtureFailureMapper implements ToolExceptionMapper {

    @Override
    public Optional<String> message(Throwable failure, ToolCall call) {
        if (failure instanceof IllegalArgumentException) {
            return Optional.of(failure.getMessage());
        }
        return Optional.empty();
    }
}
