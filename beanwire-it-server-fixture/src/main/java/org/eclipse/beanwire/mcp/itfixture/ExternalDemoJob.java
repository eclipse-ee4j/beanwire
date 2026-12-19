/*
 * Copyright (c) 2026 Contributors to the Eclipse Foundation
 *
 * This program and the accompanying materials are made available under the
 * terms of the Apache License, Version 2.0 which is available at
 * https://www.apache.org/licenses/LICENSE-2.0.
 *
 * SPDX-License-Identifier: Apache-2.0
 */
package org.eclipse.beanwire.mcp.itfixture;

import org.eclipse.beanwire.mcp.server.api.ExternalJob;
import org.eclipse.beanwire.mcp.server.api.ExternalJobStatus;
import org.eclipse.beanwire.mcp.server.api.ToolResult;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.json.JsonObject;

/** Follows the jobs of {@link ExternalDemoTool}: a job is done when its time stamp has passed. */
@ApplicationScoped
public class ExternalDemoJob implements ExternalJob {

    @Override
    public String tool() {
        return "external_demo";
    }

    @Override
    public ExternalJobStatus poll(String taskId, JsonObject handle) {
        long left = handle.getJsonNumber("readyAt").longValue() - System.currentTimeMillis();
        return left <= 0 ? ExternalJobStatus.completed(ToolResult.text("external job finished")) : ExternalJobStatus.running("about " + (left / 1000 + 1) + " s to go");
    }
}
