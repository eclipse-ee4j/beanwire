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

import jakarta.json.JsonObject;

import java.util.List;
import java.util.Set;

/**
 * A family of resources described by an RFC 6570 URI template. Supported expressions are {@code {name}} (one path segment, no
 * {@code / ? #}) and {@code {+name}} (anything, including slashes). Variable values reach {@link #read} percent-decoded and are
 * client input: a handler that maps them to files must reject path traversal itself.
 */
public interface McpResourceTemplateHandler {

    /** For example {@code greeting://{name}}. Unique across the deployment. */
    String uriTemplate();

    /** A short programmatic name. */
    String name();

    /** A display name for people, or null to show the name. */
    default String title() {
        return null;
    }

    /** What the resources of this template contain, or null. */
    default String description() {
        return null;
    }

    /** The MIME type shared by all resources of this template, or null if it varies or is unknown. */
    default String mimeType() {
        return null;
    }

    /**
     * Resource annotations ({@code audience}, {@code priority}, {@code lastModified}) that apply to every resource of this template, or null.
     */
    default JsonObject annotations() {
        return null;
    }

    /** Icons clients may show next to the name, or an empty list. */
    default List<Icon> icons() {
        return List.of();
    }

    /** Optional {@code _meta} object listed with this template (extensions such as MCP Apps define keys here), or null. */
    default JsonObject meta() {
        return null;
    }

    /**
     * OAuth scopes the caller needs to list this template and read its resources. Requires {@code mcp.auth.enabled=true} when non-empty.
     */
    default Set<String> requiredScopes() {
        return Set.of();
    }

    /** Reads the resource at {@code call.uri()}; the template variables are in {@code call.variables()}. */
    ResourceResult read(ResourceCall call) throws Exception;
}
