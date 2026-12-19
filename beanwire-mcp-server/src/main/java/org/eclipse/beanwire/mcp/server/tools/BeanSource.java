/*
 * Copyright (c) 2026 Contributors to the Eclipse Foundation
 *
 * This program and the accompanying materials are made available under the
 * terms of the Apache License, Version 2.0 which is available at
 * https://www.apache.org/licenses/LICENSE-2.0.
 *
 * SPDX-License-Identifier: Apache-2.0
 */
package org.eclipse.beanwire.mcp.server.tools;

/** Gives a tool method the object to run on, for exactly one call. CDI supplies contextual references; tests supply a plain object. */
@FunctionalInterface
public interface BeanSource {

    /** Gets the instance for one call. The caller closes the lease when the call is over, also when it failed. */
    Lease acquire();

    /** A source that always hands out this object and releases nothing; for tests and for objects the application manages itself. */
    static BeanSource of(Object instance) {
        return () -> new Lease() {
            @Override
            public Object instance() {
                return instance;
            }

            @Override
            public void close() {
            }
        };
    }


    /** An acquired instance; closing it releases whatever the container created for the call. */
    interface Lease extends AutoCloseable {

        /** The object the method is called on. */
        Object instance();

        @Override
        void close();
    }
}
