/*
 * Copyright (c) 2026 Contributors to the Eclipse Foundation
 *
 * This program and the accompanying materials are made available under the
 * terms of the Apache License, Version 2.0 which is available at
 * https://www.apache.org/licenses/LICENSE-2.0.
 *
 * SPDX-License-Identifier: Apache-2.0
 */
package org.eclipse.beanwire.mcp.server.tools;

import org.eclipse.beanwire.mcp.server.protocol.ErrorCodes;
import org.eclipse.beanwire.mcp.server.protocol.McpProtocolException;

/**
 * The arguments of a tool call do not fit the tool's parameters (a missing required argument, a wrong type, a value outside a
 * constraint). The specification counts these as tool execution errors, so the request handler reports them as a tool result with
 * {@code isError: true} that the model can read and correct, not as a JSON-RPC error. It extends {@link McpProtocolException} so that
 * code which already catches that type keeps working; outside a tool call it is still a -32602 error on HTTP 200.
 *
 * <p><b>Internal.</b> Not part of the stable API: thrown by {@link JsonConverter} and handled by {@code McpRequestHandler}. It can
 * change in any release.
 */
public final class InvalidArgumentsException extends McpProtocolException {

    private static final long serialVersionUID = 1L;


    /**
     * An argument problem with a message that names the argument but never repeats the value the client sent.
     *
     * @param message the message, for example {@code Argument 'times' must be at most 5}
     */
    public InvalidArgumentsException(String message) {
        super(200, ErrorCodes.INVALID_PARAMS, message, null);
    }
}
