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

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.eclipse.beanwire.mcp.server.api.McpTool;

/** Bean Validation constraints on tool parameters: some become schema keywords, one only the container can check. */
@ApplicationScoped
public class ValidatedTools {

    @McpTool(description = "Books a duck; the constraints are in the schema")
    public String validated_book(@NotBlank @Size(max = 10) String duck, @Min(1) @Max(5) int times) {
        return "booked " + duck + " x" + times;
    }

    @McpTool(description = "Needs a confirmation that only the container's method validation can check")
    public String validated_confirm(@AssertTrue boolean confirmed) {
        return "confirmed";
    }
}
