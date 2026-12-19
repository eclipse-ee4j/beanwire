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

/** Receives the progress events of one call. It runs on a client thread, not on the caller's in the asynchronous case: keep it short and do not block. An exception it throws is logged and ignored. */
@FunctionalInterface
public interface ProgressListener {

    /** Receives one progress event. */
    void onProgress(Progress progress);
}
