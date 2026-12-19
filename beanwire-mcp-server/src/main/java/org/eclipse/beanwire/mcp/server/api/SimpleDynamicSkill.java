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

import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

/** The skill built by {@link McpSkill#dynamic}. {@code @Vetoed}: the archive uses bean discovery mode all. */
@Vetoed
record SimpleDynamicSkill(String name, Supplier<Map<String, String>> source) implements McpSkill {

    @Override
    public Map<String, byte[]> files() {
        Map<String, byte[]> files = new LinkedHashMap<>();
        source.get().forEach((path, text) -> files.put(path, text.getBytes(StandardCharsets.UTF_8)));
        return files;
    }

    @Override
    public boolean dynamic() {
        return true;
    }
}
