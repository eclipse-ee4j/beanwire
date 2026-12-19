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

import jakarta.json.Json;
import jakarta.json.JsonArrayBuilder;
import jakarta.json.JsonObject;
import jakarta.json.JsonObjectBuilder;

import java.util.ArrayList;
import java.util.List;

/** What a {@code subscriptions/listen} stream should report. The server leaves out what it cannot or may not give; {@link McpListener#onSubscribed} says what is left. Not thread-safe while you fill it. */
public final class ListenFilter {

    private       boolean      tools;
    private       boolean      prompts;
    private       boolean      resources;
    private final List<String> resourceUris = new ArrayList<>();
    private final List<String> taskIds      = new ArrayList<>();


    private ListenFilter() {
    }


    /** An empty filter; add what the stream should report. */
    public static ListenFilter create() {
        return new ListenFilter();
    }

    /** Report when the server's tools change. */
    public ListenFilter toolsListChanged() {
        this.tools = true;
        return this;
    }

    /** Report when the server's prompts change. */
    public ListenFilter promptsListChanged() {
        this.prompts = true;
        return this;
    }

    /** Report when the server's resources or resource templates change. */
    public ListenFilter resourcesListChanged() {
        this.resources = true;
        return this;
    }

    /** All three list-changed notifications. */
    public ListenFilter listsChanged() {
        return toolsListChanged().promptsListChanged().resourcesListChanged();
    }

    /** Reports {@code resources/updated} for these exact URIs. */
    public ListenFilter resourceUpdates(String... uris) {
        resourceUris.addAll(List.of(uris));
        return this;
    }

    /** Reports the state of these tasks (needs {@link McpClient.Builder#tasks()}); the server watches at most 50 per stream. */
    public ListenFilter tasks(String... ids) {
        taskIds.addAll(List.of(ids));
        return this;
    }

    JsonObject toJson() {
        JsonObjectBuilder json = Json.createObjectBuilder();
        if (tools) {
            json.add("toolsListChanged", true);
        }
        if (prompts) {
            json.add("promptsListChanged", true);
        }
        if (resources) {
            json.add("resourcesListChanged", true);
        }
        if (!resourceUris.isEmpty()) {
            JsonArrayBuilder uris = Json.createArrayBuilder();
            resourceUris.forEach(uris::add);
            json.add("resourceSubscriptions", uris);
        }
        if (!taskIds.isEmpty()) {
            JsonArrayBuilder ids = Json.createArrayBuilder();
            taskIds.forEach(ids::add);
            json.add("taskIds", ids);
        }
        return json.build();
    }
}
