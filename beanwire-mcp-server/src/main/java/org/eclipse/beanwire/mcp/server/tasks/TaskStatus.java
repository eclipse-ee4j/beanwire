/*
 * Copyright (c) 2026 Contributors to the Eclipse Foundation
 *
 * This program and the accompanying materials are made available under the
 * terms of the Apache License, Version 2.0 which is available at
 * https://www.apache.org/licenses/LICENSE-2.0.
 *
 * SPDX-License-Identifier: Apache-2.0
 */
package org.eclipse.beanwire.mcp.server.tasks;

/** The states of a task. The last three are terminal: once reached, a task does not change any more. */
public enum TaskStatus {

    /** The work is running. */
    WORKING("working"),
    /** The work waits for an answer from the client. */
    INPUT_REQUIRED("input_required"),
    /** The work finished with a result (which may be an {@code isError} result). Terminal. */
    COMPLETED("completed"),
    /** The work ended with a protocol error, or the task was lost. Terminal. */
    FAILED("failed"),
    /** The client cancelled the task. Terminal. */
    CANCELLED("cancelled");


    private final String wire;


    TaskStatus(String wire) {
        this.wire = wire;
    }


    /** The name used in the protocol. */
    public String wire() {
        return wire;
    }

    /** True once the status can no longer change. */
    public boolean isTerminal() {
        return this == COMPLETED || this == FAILED || this == CANCELLED;
    }

    /** The status with this name in the protocol. */
    public static TaskStatus fromWire(String wire) {
        for (TaskStatus status : values()) {
            if (status.wire.equals(wire)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown task status '" + wire + "'");
    }
}
