/*
 * Copyright (c) 2026 Contributors to the Eclipse Foundation
 *
 * This program and the accompanying materials are made available under the
 * terms of the Apache License, Version 2.0 which is available at
 * https://www.apache.org/licenses/LICENSE-2.0.
 *
 * SPDX-License-Identifier: Apache-2.0
 */
package org.eclipse.beanwire.mcp.server.api;

/**
 * Thrown by {@link ProgressReporter#report} when the client has closed the stream. Over Streamable HTTP, closing the stream
 * cancels the request, so the tool should stop working and not catch this exception; the server sends nothing further.
 */
public final class RequestCancelledException extends RuntimeException {

    /**
     * The request was cancelled.
     *
     * @param message what was cancelled
     * @param cause   the interruption or failure that ended it, or null
     */
    public RequestCancelledException(String message, Throwable cause) {
        super(message, cause);
    }
}
