/*
 * Copyright (c) 2026 Contributors to the Eclipse Foundation
 *
 * This program and the accompanying materials are made available under the
 * terms of the Apache License, Version 2.0 which is available at
 * https://www.apache.org/licenses/LICENSE-2.0.
 *
 * SPDX-License-Identifier: Apache-2.0
 */
package org.eclipse.beanwire.mcp.client.cdi;

import org.eclipse.beanwire.mcp.client.McpClient;
import jakarta.annotation.PreDestroy;
import jakarta.annotation.Priority;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Instance;
import jakarta.enterprise.context.Dependent;
import jakarta.enterprise.inject.Produces;
import jakarta.enterprise.inject.spi.InjectionPoint;
import jakarta.inject.Inject;

import java.net.URI;
import java.time.Duration;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/** Builds one {@code McpClient} per connection name and hands the same instance to every injection point with that name. */
@ApplicationScoped
public class McpClientProducer {

    private final Map<String, McpClient> clients  = new ConcurrentHashMap<>();
    private final Settings                settings = new Settings();

    @Inject
    Instance<McpClientCustomizer> customizers;


    /**
     * Produces the client for the {@code @McpConnection} name of the injection point. One client per name is created, shared by all
     * injection points with that name, and closed when the application stops.
     */
    @Produces
    @Dependent
    @McpConnection
    public McpClient client(InjectionPoint point) {
        McpConnection qualifier = point.getQualifiers().stream().filter(McpConnection.class::isInstance).map(McpConnection.class::cast).findFirst().orElseThrow(() -> new IllegalStateException("@McpConnection is missing at " + point));
        return clients.computeIfAbsent(qualifier.value(), this::create);
    }

    private McpClient create(String name) {
        String prefix = name.isEmpty() ? "mcp.client." : "mcp.client." + name + ".";
        String url    = settings.get(prefix + "url").orElseThrow(() -> new IllegalStateException("Set " + prefix + "url to use @McpConnection(\"" + name + "\")"));
        McpClient.Builder builder = McpClient.builder(URI.create(url));
        settings.get(prefix + "timeout-seconds").ifPresent(seconds -> builder.timeout(Duration.ofSeconds(Long.parseLong(seconds))));
        Optional<String> clientId = settings.get(prefix + "client-id");
        if (clientId.isPresent()) {
            String   secret = settings.get(prefix + "client-secret").orElseThrow(() -> new IllegalStateException("Set " + prefix + "client-secret"));
            String[] scopes = settings.get(prefix + "scopes").map(text -> text.trim().split("\\s+")).orElse(new String[0]);
            builder.oauthClientCredentials(clientId.get(), secret, scopes);
            settings.get(prefix + "token-endpoint").ifPresent(endpoint -> builder.oauthTokenEndpoint(URI.create(endpoint)));
        } else {
            settings.get(prefix + "bearer-token").ifPresent(token -> builder.bearerToken(() -> token));
        }
        for (McpClientCustomizer customizer : ordered()) {
            customizer.customize(name, builder);
        }
        return builder.build();
    }

    private List<McpClientCustomizer> ordered() {
        if (customizers == null) {
            return List.of();
        }
        return customizers.stream().sorted(Comparator.comparingInt(McpClientProducer::priority)).toList();
    }

    private static int priority(McpClientCustomizer customizer) {
        for (Class<?> type = customizer.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            Priority priority = type.getAnnotation(Priority.class);
            if (priority != null) {
                return priority.value();
            }
        }
        return 0;
    }

    /** Closes every client this producer made (their subscriptions and HTTP clients) when the application stops. */
    @PreDestroy
    void closeAll() {
        for (McpClient client : clients.values()) {
            try {
                client.close();
            } catch (RuntimeException e) {
                System.getLogger(McpClientProducer.class.getName()).log(System.Logger.Level.WARNING, "Closing an MCP client failed", e);
            }
        }
        clients.clear();
    }
}
