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

import jakarta.json.JsonValue;

/** A failure reported by the server (JSON-RPC error or non-JSON HTTP error) or a transport problem. */
public final class McpClientException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /** The HTTP status, or 0. */
    private final int                 httpStatus;
    /** The JSON-RPC error code, or 0. */
    private final int                 code;
    /** The {@code WWW-Authenticate} header of a 401 or 403 response, or null. */
    private final String              wwwAuthenticate;
    private final transient JsonValue data;


    /**
     * A failure the server reported.
     *
     * @param httpStatus      the HTTP status of the response
     * @param code            the JSON-RPC error code, or 0 if the response had none
     * @param message         the error message
     * @param data            the error data, or null
     * @param wwwAuthenticate the {@code WWW-Authenticate} header, or null
     */
    public McpClientException(int httpStatus, int code, String message, JsonValue data, String wwwAuthenticate) {
        super(message);
        this.httpStatus      = httpStatus;
        this.code            = code;
        this.data            = data;
        this.wwwAuthenticate = wwwAuthenticate;
    }

    /** A failure on this side, before or without a response (connection, timeout, a response that cannot be read). */
    public McpClientException(String message, Throwable cause) {
        super(message, cause);
        this.httpStatus      = 0;
        this.code            = 0;
        this.data            = null;
        this.wwwAuthenticate = null;
    }


    /** The HTTP status, or 0 if the failure happened before a response arrived. */
    public int httpStatus() {
        return httpStatus;
    }

    /** The JSON-RPC error code, or 0 if the server sent none. */
    public int code() {
        return code;
    }

    /** The error data (for -32022 it holds the supported versions), or null. */
    public JsonValue data() {
        return data;
    }

    /** The {@code WWW-Authenticate} header of a 401 or 403 answer, or null. */
    public String wwwAuthenticate() {
        return wwwAuthenticate;
    }
}
