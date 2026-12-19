/*
 * Copyright (c) 2026 Contributors to the Eclipse Foundation
 *
 * This program and the accompanying materials are made available under the
 * terms of the Apache License, Version 2.0 which is available at
 * https://www.apache.org/licenses/LICENSE-2.0.
 *
 * SPDX-License-Identifier: Apache-2.0
 */
package org.eclipse.beanwire.mcp.client;

/** JSON-RPC and MCP error codes the client reacts to. */
public final class ErrorCodes {

    /** JSON-RPC: the server could not parse the request. */
    public static final int PARSE_ERROR                        = -32700;
    /** JSON-RPC: the request is not a valid request object. */
    public static final int INVALID_REQUEST                    = -32600;
    /** JSON-RPC: the server does not know the method. */
    public static final int METHOD_NOT_FOUND                   = -32601;
    /** JSON-RPC: the parameters are malformed (for example an unknown tool or a bad cursor). */
    public static final int INVALID_PARAMS                     = -32602;
    /** JSON-RPC: the server failed. */
    public static final int INTERNAL_ERROR                     = -32603;
    /** MCP: an HTTP header (for example {@code Mcp-Name}) does not match the body. */
    public static final int HEADER_MISMATCH                    = -32020;
    /** MCP: the request needs a capability this client did not declare. */
    public static final int MISSING_REQUIRED_CLIENT_CAPABILITY = -32021;
    /** MCP: the server does not support the protocol version of this client. */
    public static final int UNSUPPORTED_PROTOCOL_VERSION       = -32022;


    private ErrorCodes() {
    }
}
