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

/** An open {@code subscriptions/listen}. Closing it drops the connection, which ends the subscription on the server. */
public final class Subscription implements AutoCloseable {

    private final Runnable closer;


    Subscription(Runnable closer) {
        this.closer = closer;
    }


    @Override
    public void close() {
        closer.run();
    }
}
