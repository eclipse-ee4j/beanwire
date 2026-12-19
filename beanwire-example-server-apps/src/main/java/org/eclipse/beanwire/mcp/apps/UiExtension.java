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
import org.eclipse.beanwire.mcp.server.api.McpAppsExtension;

/** Announces the MCP Apps extension in {@code server/discover}. Without this bean (or {@code mcp.apps.enabled=true}) it is off. */
@ApplicationScoped
public class UiExtension extends McpAppsExtension {
}
