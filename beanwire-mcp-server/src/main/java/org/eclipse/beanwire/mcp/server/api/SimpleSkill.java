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

import jakarta.enterprise.inject.Vetoed;

import java.util.Map;

/** The skill built by {@link McpSkill#of} and {@link McpSkill#fromClasspath}. {@code @Vetoed}: the archive uses bean discovery mode all. */
@Vetoed
record SimpleSkill(String name, Map<String, byte[]> files) implements McpSkill {
}
