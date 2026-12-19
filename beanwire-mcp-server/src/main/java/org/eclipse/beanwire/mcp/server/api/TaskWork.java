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
 * The work behind a task: runs after the client has been given its task id, on an executor of the server. Return the final result
 * ({@link ToolResult.Complete}); throw {@link org.eclipse.beanwire.mcp.server.protocol.McpProtocolException} to end the task as {@code failed} with
 * that error. Any other exception ends it as {@code completed} with an {@code isError} result, like a failing tool call.
 */
@FunctionalInterface
public interface TaskWork {

    /** Does the work of the task and returns its result. */
    ToolResult run(TaskContext context) throws Exception;
}
