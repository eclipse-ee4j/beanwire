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

import org.eclipse.beanwire.mcp.server.Settings;
import org.eclipse.beanwire.mcp.server.api.McpComplete;
import org.eclipse.beanwire.mcp.server.api.McpPrompt;
import org.eclipse.beanwire.mcp.server.api.McpResource;
import org.eclipse.beanwire.mcp.server.api.McpTool;

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Finds the Jakarta Security annotations {@code @RolesAllowed}, {@code @DenyAll} and {@code @PermitAll} on MCP beans. This library
 * does not evaluate them: the MCP endpoint validates its own bearer tokens and does not set the container's security context, so a
 * tool written with {@code @RolesAllowed("admin")} would be callable by anyone. {@link CdiAnnotationScanner} uses this check to fail
 * the deployment instead. The annotations are matched by name, so the check costs nothing when Jakarta Annotations is not present.
 *
 * <p>The check looks at the bean class and its superclasses, and at every method that carries {@code @McpTool}, {@code @McpResource},
 * {@code @McpPrompt} or {@code @McpComplete}. For a bean that implements a handler interface ({@code McpToolHandler} and the others),
 * it looks at the class and at all its methods, because the handler methods carry no MCP annotation.
 *
 * <p><b>Internal.</b> Not part of the stable API: this class is public only because other packages of this library use it, and it can
 * change in any release. Applications should not call it.
 */
public final class SecurityAnnotations {

    /** The setting that switches the check off, for applications that enforce these annotations with their own interceptor. */
    public static final String SETTING = "mcp.security-annotations.check";

    private static final Set<String> NAMES = Set.of("jakarta.annotation.security.RolesAllowed", "jakarta.annotation.security.DenyAll", "jakarta.annotation.security.PermitAll");

    private static final List<Class<? extends Annotation>> MCP_METHOD_ANNOTATIONS = List.of(McpTool.class, McpResource.class, McpPrompt.class, McpComplete.class);


    private SecurityAnnotations() {
    }


    /**
     * Whether the check is on: true unless {@value #SETTING} is {@code false}. Because switching it off by mistake would leave tools
     * open, any value other than {@code true} or {@code false} fails the deployment instead of counting as false.
     *
     * @throws IllegalStateException if the setting has another value
     */
    public static boolean enabled() {
        String value = Settings.get(SETTING);
        if (value == null || value.equalsIgnoreCase("true")) {
            return true;
        }
        if (value.equalsIgnoreCase("false")) {
            return false;
        }
        throw new IllegalStateException(SETTING + " must be true or false, not '" + value + "'");
    }

    /**
     * One line per place where a security annotation was found, empty if there is none.
     *
     * @param beanClass   the bean class
     * @param handlerBean true if the bean implements a handler interface, so all its methods are checked
     */
    public static List<String> find(Class<?> beanClass, boolean handlerBean) {
        List<String> found = new ArrayList<>();
        try {
            for (Class<?> c = beanClass; c != null && c != Object.class; c = c.getSuperclass()) {
                for (Annotation annotation : c.getDeclaredAnnotations()) {
                    if (isSecurityAnnotation(annotation)) {
                        found.add(c.getName() + " carries @" + annotation.annotationType().getSimpleName());
                    }
                }
                for (Method method : c.getDeclaredMethods()) {
                    if (method.isBridge() || method.isSynthetic() || !(handlerBean || isMcpMethod(method))) {
                        continue;
                    }
                    for (Annotation annotation : method.getDeclaredAnnotations()) {
                        if (isSecurityAnnotation(annotation)) {
                            found.add(c.getName() + "." + method.getName() + " carries @" + annotation.annotationType().getSimpleName());
                        }
                    }
                }
            }
        } catch (LinkageError e) {
            // a class whose annotations cannot be loaded is not one we could call either
        }
        return found;
    }

    /** The message of the deployment failure for the places {@link #find} returned. */
    public static String failureMessage(List<String> found) {
        return String.join("; ", found)
               + ". BeanWire does not evaluate @RolesAllowed, @DenyAll or @PermitAll on MCP tools, resources, prompts or completions (the MCP"
               + " endpoint checks its own bearer tokens and does not set the container's security context), so these would be callable by"
               + " every client. Use @McpTool(scopes = ...) (and the same element on the other annotations) with mcp.auth.enabled=true, or check"
               + " Caller in the method. If an interceptor of your own enforces these annotations, set " + SETTING + "=false.";
    }

    private static boolean isSecurityAnnotation(Annotation annotation) {
        return NAMES.contains(annotation.annotationType().getName());
    }

    private static boolean isMcpMethod(Method method) {
        for (Class<? extends Annotation> type : MCP_METHOD_ANNOTATIONS) {
            if (method.isAnnotationPresent(type)) {
                return true;
            }
        }
        return false;
    }
}
