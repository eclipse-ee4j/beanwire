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

import org.eclipse.beanwire.mcp.server.api.McpComplete;
import org.eclipse.beanwire.mcp.server.api.McpCompletionHandler;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/** Finds {@link McpComplete} methods. */
public final class CompletionScanner {

    private CompletionScanner() {
    }


    /** True if the class declares completion methods. */
    public static boolean hasCompletions(Class<?> beanClass) {
        return MethodFinder.hasAnnotated(beanClass, McpComplete.class);
    }

    /** The completion handlers of the annotated methods of the class; each call uses the bean the source supplies. */
    public static List<McpCompletionHandler> scan(Class<?> beanClass, BeanSource source) {
        List<McpCompletionHandler> handlers = new ArrayList<>();
        for (Method method : MethodFinder.annotated(beanClass, McpComplete.class)) {
            handlers.add(new AnnotatedCompletionHandler(method, source));
        }
        return handlers;
    }
}
