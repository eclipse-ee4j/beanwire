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

import java.util.concurrent.CompletableFuture;

/** A tool call that is running. {@link #cancel()} closes the connection, which is how the protocol cancels a request. */
public final class ToolCallHandle {

    private final CompletableFuture<ToolResult> result;
    private final Runnable                      canceller;


    ToolCallHandle(CompletableFuture<ToolResult> result, Runnable canceller) {
        this.result    = result;
        this.canceller = canceller;
    }


    /** Completes with the result, exceptionally with {@link McpClientException}, or as cancelled after {@link #cancel()}. */
    public CompletableFuture<ToolResult> result() {
        return result;
    }

    /** Drops the connection and completes {@link #result()} as cancelled. The server learns of it by the closed stream; there is no cancel message. Safe to call more than once or after completion. */
    public void cancel() {
        canceller.run();
    }
}
