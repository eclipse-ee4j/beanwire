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
 * What {@link ExternalJob#poll} found out about a job in another system.
 *
 * <p><b>Sealed.</b> Applications create these values with the factory methods and return them; they do not switch over them. A minor release
 * can add a variant, which would break an exhaustive {@code switch} in application code.
 */
public sealed interface ExternalJobStatus permits ExternalJobStatus.Running, ExternalJobStatus.Completed, ExternalJobStatus.Failed {

    /**
     * The job is still going.
     *
     * @param message      shown as the status message of the task, or null to leave it as it is
     * @param retryAfterMs when to ask again, or null for {@code mcp.tasks.external-poll-ms}
     */
    record Running(String message, Long retryAfterMs) implements ExternalJobStatus {

        /**
         * Checks the retry delay.
         *
         * @throws IllegalArgumentException if {@code retryAfterMs} is not positive
         */
        public Running {
            if (retryAfterMs != null && retryAfterMs <= 0) {
                throw new IllegalArgumentException("retryAfterMs must be positive");
            }
        }
    }

    /** The job is done; the task ends as {@code completed} with this result. */
    record Completed(ToolResult.Complete result) implements ExternalJobStatus {

        /**
         * Checks that there is a result.
         *
         * @throws IllegalArgumentException if {@code result} is null
         */
        public Completed {
            if (result == null) {
                throw new IllegalArgumentException("A completed job needs a result");
            }
        }
    }

    /** The job failed or is gone; the task ends as {@code failed} with this message. */
    record Failed(String message) implements ExternalJobStatus {

        /** Replaces a missing or blank message with "The job failed". */
        public Failed {
            message = message == null || message.isBlank() ? "The job failed" : message;
        }
    }


    /** The job is still going; the task keeps its status message and is asked again after {@code mcp.tasks.external-poll-ms}. */
    static ExternalJobStatus running() {
        return new Running(null, null);
    }

    /** The job is still going, with a new status message for the task. */
    static ExternalJobStatus running(String message) {
        return new Running(message, null);
    }

    /** The job is still going, with a new status message, and should be asked again after {@code retryAfterMs} milliseconds. */
    static ExternalJobStatus running(String message, long retryAfterMs) {
        return new Running(message, retryAfterMs);
    }

    /** The job is done; the task ends as {@code completed} with this result. */
    static ExternalJobStatus completed(ToolResult.Complete result) {
        return new Completed(result);
    }

    /** The job failed or is gone; the task ends as {@code failed} with this message (do not put secrets in it). */
    static ExternalJobStatus failed(String message) {
        return new Failed(message);
    }
}
