/*
 * Copyright (c) 2026 Contributors to the Eclipse Foundation
 *
 * This program and the accompanying materials are made available under the
 * terms of the Apache License, Version 2.0 which is available at
 * https://www.apache.org/licenses/LICENSE-2.0.
 *
 * SPDX-License-Identifier: Apache-2.0
 */
package org.eclipse.beanwire.mcp.apps;

import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.beanwire.mcp.server.api.Apps;
import org.eclipse.beanwire.mcp.server.api.McpResourceHandler;
import org.eclipse.beanwire.mcp.server.api.ResourceCall;
import org.eclipse.beanwire.mcp.server.api.ResourceResult;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * The page behind {@link ClockTool} ({@code clock.html} next to this class). It is one self-contained file with no external
 * origins, so the {@code _meta} declares none and a client applies its default Content-Security-Policy. It speaks the MCP Apps host
 * protocol (JSON-RPC over {@code postMessage}): it shows the structured result of the tool call and calls {@link RefreshClockTool}.
 */
@ApplicationScoped
public class ClockPage implements McpResourceHandler {

    static final String URI = "ui://clock/app.html";

    private static final String HTML = load();


    private static String load() {
        try (InputStream in = ClockPage.class.getResourceAsStream("clock.html")) {
            if (in == null) {
                throw new IllegalStateException("clock.html is missing from the WAR");
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("clock.html could not be read", e);
        }
    }


    @Override
    public String uri() {
        return URI;
    }

    @Override
    public String name() {
        return "clock-page";
    }

    @Override
    public String title() {
        return "Clock";
    }

    @Override
    public String mimeType() {
        return Apps.MIME_TYPE;
    }

    @Override
    public ResourceResult read(ResourceCall call) {
        return ResourceResult.of(Apps.html(URI, HTML, Apps.resourceMeta().prefersBorder(false).build()));
    }
}
