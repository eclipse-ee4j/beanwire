/*
 * Copyright (c) 2026 Contributors to the Eclipse Foundation
 *
 * This program and the accompanying materials are made available under the
 * terms of the Apache License, Version 2.0 which is available at
 * https://www.apache.org/licenses/LICENSE-2.0.
 *
 * SPDX-License-Identifier: Apache-2.0
 */
package org.eclipse.beanwire.mcp.quickstart;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;

/**
 * Switches JAX-RS on for the whole application. Nothing else is needed: because this class does not override {@code getClasses()}, the
 * server finds the MCP endpoint in the BeanWire jar by itself and serves it at {@code /mcp}. An application that already has an
 * {@code Application} class without {@code getClasses()} needs no change at all.
 */
@ApplicationPath("/")
public class HelloApplication extends Application {
}
