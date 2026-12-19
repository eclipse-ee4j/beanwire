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

import jakarta.json.JsonObject;

/**
 * Receives what a {@code subscriptions/listen} stream reports. Every method does nothing by default. They run on the stream's own thread, one at
 * a time, so a slow one delays the next event: hand long work to another thread. An exception is logged and ignored.
 */
public interface McpListener {

    /** The server accepted the subscription; {@code honored} is the part of the filter it will serve. Also called after every reconnect. */
    default void onSubscribed(JsonObject honored) {
    }

    /** The server's tools changed; list them again. */
    default void onToolsListChanged() {
    }

    /** The server's prompts changed; list them again. */
    default void onPromptsListChanged() {
    }

    /** The server's resources or resource templates changed; list them again. */
    default void onResourcesListChanged() {
    }

    /** The content of a watched resource changed; read it again. */
    default void onResourceUpdated(String uri) {
    }

    /** A watched task changed (also once for its state when the stream opens). */
    default void onTaskUpdated(TaskState task) {
    }

    /**
     * The stream is gone. Events may have been missed meanwhile (there is no resumption), so the client has already dropped its list caches; read
     * the resources and tasks you care about again after the next {@link #onSubscribed}.
     *
     * @param cause     why, or null if the server ended the stream normally (its token expired, say)
     * @param willRetry false if the client gave up (the server refused the request); the subscription is then dead
     */
    default void onDisconnected(Throwable cause, boolean willRetry) {
    }
}
