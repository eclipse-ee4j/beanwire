/*
 * Copyright (c) 2026 Contributors to the Eclipse Foundation
 *
 * This program and the accompanying materials are made available under the
 * terms of the Apache License, Version 2.0 which is available at
 * https://www.apache.org/licenses/LICENSE-2.0.
 *
 * SPDX-License-Identifier: Apache-2.0
 */
package org.eclipse.beanwire.mcp.tickets;

import java.util.Map;

/** Counts for the {@code ticket://stats} resource. */
public record Stats(long open, long closed, Map<String, Long> openByPriority) {
}
