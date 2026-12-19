/*
 * Copyright (c) 2026 Contributors to the Eclipse Foundation
 *
 * This program and the accompanying materials are made available under the
 * terms of the Apache License, Version 2.0 which is available at
 * https://www.apache.org/licenses/LICENSE-2.0.
 *
 * SPDX-License-Identifier: Apache-2.0
 */
package org.eclipse.microprofile.config;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/** A stand-in for the MicroProfile Config API (see {@link Config}): the values live in {@link #VALUES}. */
public final class ConfigProvider {

    public static final Map<String, String> VALUES = new ConcurrentHashMap<>();

    private ConfigProvider() {
    }

    public static Config getConfig() {
        return new Config() {
            @Override
            public <T> Optional<T> getOptionalValue(String name, Class<T> type) {
                return Optional.ofNullable(type.cast(VALUES.get(name)));
            }
        };
    }
}
