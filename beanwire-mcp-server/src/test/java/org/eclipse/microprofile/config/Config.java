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

import java.util.Optional;

/** A stand-in for the MicroProfile Config API, so that the unit tests can show how {@code Settings} finds it by name. Test class path only. */
public interface Config {

    <T> Optional<T> getOptionalValue(String name, Class<T> type);
}
