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

import jakarta.enterprise.context.RequestScoped;

/** A request-scoped bean: a tool that reads it fails with ContextNotActiveException when it is called outside a request. */
@RequestScoped
public class RequestTag {

    public String value() {
        return "tagged";
    }
}
