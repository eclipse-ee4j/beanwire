/*
 * Copyright (c) 2026 Contributors to the Eclipse Foundation
 *
 * This program and the accompanying materials are made available under the
 * terms of the Apache License, Version 2.0 which is available at
 * https://www.apache.org/licenses/LICENSE-2.0.
 *
 * SPDX-License-Identifier: Apache-2.0
 */
package org.eclipse.beanwire.mcp.client;

/**
 * One {@code notifications/progress} event of a running request.
 *
 * @param progress the work done so far; it increases with every event
 * @param total    the total work, or null if the server does not know it
 * @param message  a human-readable status, or null
 */
public record Progress(double progress, Double total, String message) {
}
