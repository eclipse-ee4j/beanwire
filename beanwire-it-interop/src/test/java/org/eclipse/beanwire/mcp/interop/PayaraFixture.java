/*
 * Copyright (c) 2026 Contributors to the Eclipse Foundation
 *
 * This program and the accompanying materials are made available under the
 * terms of the Apache License, Version 2.0 which is available at
 * https://www.apache.org/licenses/LICENSE-2.0.
 *
 * SPDX-License-Identifier: Apache-2.0
 */
package org.eclipse.beanwire.mcp.interop;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import org.testcontainers.DockerClientFactory;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.utility.DockerImageName;
import org.testcontainers.utility.MountableFile;

/** Starts a WAR on Payara Micro in a container and waits until its MCP endpoint answers. Interop is about the protocol, so one server is enough. */
final class PayaraFixture {

    private PayaraFixture() {
    }

    static boolean dockerAvailable() {
        try {
            return DockerClientFactory.instance().isDockerAvailable();
        } catch (Throwable t) {
            System.err.println("[mcp-interop] The Docker check failed, the interop tests are skipped. Cause: " + t);
            return false;
        }
    }

    static GenericContainer<?> start(String warProperty, String defaultWar) {
        Path war = Path.of(System.getProperty(warProperty, defaultWar)).toAbsolutePath().normalize();
        if (!Files.isRegularFile(war)) {
            throw new IllegalStateException("WAR not found at " + war + ": run the build from the parent project with -Pinterop");
        }
        String image = System.getProperty("payara.image", "");
        GenericContainer<?> container = new GenericContainer<>(DockerImageName.parse(image.isBlank() ? "payara/micro:latest" : image.trim()))
                .withCopyFileToContainer(MountableFile.forHostPath(war), "/opt/payara/deployments/ROOT.war")
                .withExposedPorts(8080)
                .waitingFor(Wait.forListeningPort())
                .withStartupTimeout(Duration.ofMinutes(4));
        container.start();
        awaitEndpoint(endpoint(container));
        return container;
    }

    static String endpoint(GenericContainer<?> container) {
        return "http://" + container.getHost() + ":" + container.getMappedPort(8080) + "/mcp";
    }

    /** The port opens before the deployment is done, so poll server/discover until it answers with JSON. */
    private static void awaitEndpoint(String endpoint) {
        HttpClient http = HttpClient.newHttpClient();
        String body = "{\"jsonrpc\":\"2.0\",\"id\":1,\"method\":\"server/discover\",\"params\":{\"_meta\":{\"io.modelcontextprotocol/protocolVersion\":\"2026-07-28\",\"io.modelcontextprotocol/clientCapabilities\":{}}}}";
        Instant deadline = Instant.now().plus(Duration.ofSeconds(180));
        String last = "no response";
        while (Instant.now().isBefore(deadline)) {
            try {
                HttpResponse<String> response = http.send(HttpRequest.newBuilder(URI.create(endpoint))
                        .header("Content-Type", "application/json").header("Accept", "application/json, text/event-stream")
                        .header("MCP-Protocol-Version", "2026-07-28").header("Mcp-Method", "server/discover")
                        .POST(HttpRequest.BodyPublishers.ofString(body)).build(), HttpResponse.BodyHandlers.ofString());
                if (response.statusCode() == 200 && response.body().stripLeading().startsWith("{")) {
                    return;
                }
                last = "HTTP " + response.statusCode();
            } catch (Exception e) {
                last = e.toString();
            }
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
        throw new IllegalStateException("The MCP endpoint " + endpoint + " did not answer in time: " + last);
    }
}
