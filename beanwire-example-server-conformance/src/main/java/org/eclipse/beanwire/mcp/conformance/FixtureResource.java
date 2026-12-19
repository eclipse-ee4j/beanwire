/*
 * Copyright (c) 2026 Contributors to the Eclipse Foundation
 *
 * This program and the accompanying materials are made available under the
 * terms of the Apache License, Version 2.0 which is available at
 * https://www.apache.org/licenses/LICENSE-2.0.
 *
 * SPDX-License-Identifier: Apache-2.0
 */
package org.eclipse.beanwire.mcp.conformance;

import org.eclipse.beanwire.mcp.server.api.McpResourceHandler;
import org.eclipse.beanwire.mcp.server.api.McpResourceTemplateHandler;
import org.eclipse.beanwire.mcp.server.api.ResourceCall;
import org.eclipse.beanwire.mcp.server.api.ResourceResult;

/** Fixed resources and resource templates defined by a function. */
final class FixtureResource {

    @FunctionalInterface
    interface Body {
        ResourceResult read(ResourceCall call) throws Exception;
    }

    private FixtureResource() {
    }


    static McpResourceHandler fixed(String uri, String name, String mimeType, Body body) {
        return new McpResourceHandler() {
            @Override
            public String uri() {
                return uri;
            }

            @Override
            public String name() {
                return name;
            }

            @Override
            public String mimeType() {
                return mimeType;
            }

            @Override
            public ResourceResult read(ResourceCall call) throws Exception {
                return body.read(call);
            }
        };
    }

    static McpResourceTemplateHandler template(String uriTemplate, String name, String mimeType, Body body) {
        return new McpResourceTemplateHandler() {
            @Override
            public String uriTemplate() {
                return uriTemplate;
            }

            @Override
            public String name() {
                return name;
            }

            @Override
            public String mimeType() {
                return mimeType;
            }

            @Override
            public ResourceResult read(ResourceCall call) throws Exception {
                return body.read(call);
            }
        };
    }
}
