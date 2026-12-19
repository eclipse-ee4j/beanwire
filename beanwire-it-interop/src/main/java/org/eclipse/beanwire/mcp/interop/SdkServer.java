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

import io.modelcontextprotocol.json.McpJsonDefaults;
import io.modelcontextprotocol.json.McpJsonMapper;
import io.modelcontextprotocol.modern.McpSchema.*;
import io.modelcontextprotocol.modern.server.*;
import io.modelcontextprotocol.modern.server.feature.*;
import io.modelcontextprotocol.modern.server.transport.HttpServletMcpTransport;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.ServletRegistration;
import jakarta.servlet.annotation.WebListener;

import java.util.*;


/**
 * A server built with the MCP Java SDK's stateless API ({@code io.modelcontextprotocol.modern}), with roughly the surface of
 * {@code beanwire-example-server}: tools with structured output, progress over SSE, a multi round-trip elicitation, a tool that
 * broadcasts {@code notifications/tools/list_changed}, a static resource, a resource template and a prompt with completion.
 * {@code BeanWireClientAgainstSdkIT} runs the BeanWire client against it. Test fixture only.
 */
@WebListener
public class SdkServer implements ServletContextListener {

    static final McpJsonMapper M = McpJsonDefaults.getMapper();
    static <T> T as(Object map, Class<T> t) { return M.convertValue(map, t); }
    static CallToolResult text(String s, boolean err) { return as(Map.of("content", List.of(Map.of("type", "text", "text", s)), "isError", err), CallToolResult.class); }
    static Map<String, Object> obj(Object... kv) {
        LinkedHashMap<String, Object> m = new LinkedHashMap<>();
        for (int i = 0; i < kv.length; i += 2) { m.put((String) kv[i], kv[i + 1]); }
        return m;
    }

    final McpChangeFeed feed = new McpChangeFeed();

    @Override
    public void contextInitialized(ServletContextEvent e) {
        Map<String, McpSyncTool> tools = new LinkedHashMap<>();
        tools.put("add", McpSyncTool.of(as(obj("name", "add", "description", "Adds two numbers.", "inputSchema", obj("type", "object", "properties", obj("a", obj("type", "number"), "b", obj("type", "number")), "required", List.of("a", "b")), "outputSchema",
            obj("type", "object", "properties", obj("sum", obj("type", "number")), "required", List.of("sum"))), Tool.class), (ctx, req) -> {
            double s = ((Number) req.arguments().get("a")).doubleValue() + ((Number) req.arguments().get("b")).doubleValue();
            return McpSyncResponse.result(as(obj("content", List.of(obj("type", "text", "text", "{\"sum\":" + s + "}")), "structuredContent", obj("sum", s)), CallToolResult.class));
        }));
        tools.put("echo", McpSyncTool.of(as(obj("name", "echo", "description", "Echo", "inputSchema", obj("type", "object", "properties", obj("message", obj("type", "string")), "required", List.of("message"))), Tool.class),
                                         (ctx, req) -> McpSyncResponse.result(text((String) req.arguments().get("message"), false))));
        tools.put("countdown",
                  McpSyncTool.of(as(obj("name", "countdown", "description", "Counts down with progress", "inputSchema", obj("type", "object", "properties", obj("steps", obj("type", "integer")), "required", List.of("steps"))), Tool.class),
                                 (ctx, req) -> {
                                     int n = ((Number) req.arguments().get("steps")).intValue();
                                     return McpSyncResponse.streaming(notifier -> {
                                         for (int i = 1; i <= n; i++) {
                                             notifier.progress(i, (double) n, "step " + i);
                                             try { Thread.sleep(20); } catch (InterruptedException x) { Thread.currentThread().interrupt(); }
                                         }
                                         return text("Counted down " + n + " steps", false);
                                     });
                                 }));
        tools.put("greet", McpSyncTool.of(as(obj("name", "greet", "description", "Greets; asks for a name if none given", "inputSchema", obj("type", "object", "properties", obj("name", obj("type", "string")))), Tool.class), (ctx, req) -> {
            Object name = req.arguments() == null ? null : req.arguments().get("name");
            if (name != null) { return McpSyncResponse.result(text("Hello, " + name + "!", false)); }
            @SuppressWarnings("unchecked") Map<String, Object> ans = InputResponses.get(req.inputResponses(), "who", Map.class, M);
            if (ans == null) {
                ElicitFormRequest form =
                as(obj("mode", "form", "message", "What is your name?", "requestedSchema", obj("type", "object", "properties", obj("name", obj("type", "string")), "required", List.of("name"))), ElicitFormRequest.class);
                return McpSyncResponse.result(InputRequiredResult.builder().elicit("who", form).build());
            }
            if (!"accept".equals(ans.get("action"))) { return McpSyncResponse.result(text("No name was provided.", true)); }
            @SuppressWarnings("unchecked") Map<String, Object> content = (Map<String, Object>) ans.get("content");
            return McpSyncResponse.result(text("Hello, " + content.get("name") + "!", false));
        }));
        tools.put("refresh_tools", McpSyncTool.of(as(obj("name", "refresh_tools", "description", "Broadcasts tools list_changed", "inputSchema", obj("type", "object")), Tool.class), (ctx, req) -> {
            feed.broadcast(new ServerChange.ToolsListChanged());
            return McpSyncResponse.result(text("ok", false));
        }));

        McpSyncToolRepository toolRepo = new McpSyncToolRepository() {
            public ToolsPage list(McpRequestContext ctx, String cursor) { return ToolsPage.of(tools.values().stream().map(McpSyncTool::definition).toList()); }
            public McpSyncTool find(McpRequestContext ctx, String name) { return tools.get(name); }
        };
        McpSyncResourceRepository resRepo = new McpSyncResourceRepository() {
            public ResourcesPage list(McpRequestContext ctx, String cursor) { return ResourcesPage.of(List.of(as(obj("uri", "config://server/info", "name", "server-info", "mimeType", "application/json"), Resource.class))); }
            public ResourceTemplatesPage listTemplates(McpRequestContext ctx, String cursor) {
                return ResourceTemplatesPage.of(List.of(as(obj("uriTemplate", "greeting://{name}", "name", "greeting", "mimeType", "text/plain"), ResourceTemplate.class)));
            }
            public McpSyncResource find(McpRequestContext ctx, String uri) {
                if (uri.equals("config://server/info")) {
                    return McpSyncResource.of(
                    (c, r) -> McpSyncResponse.result(as(obj("contents", List.of(obj("uri", uri, "mimeType", "application/json", "text", "{\"server\":\"sdk-2.2.0\"}")), "ttlMs", 0, "cacheScope", "public"), ReadResourceResult.class)));
                }
                if (uri.startsWith("greeting://")) {
                    return McpSyncResource.of(
                    (c, r) -> McpSyncResponse.result(as(obj("contents", List.of(obj("uri", uri, "mimeType", "text/plain", "text", "Hello, " + uri.substring(11) + "!")), "ttlMs", 0, "cacheScope", "public"), ReadResourceResult.class)));
                }
                return null;
            }
        };
        McpSyncPrompt summarize = McpSyncPrompt.of(as(obj("name", "summarize", "description", "Summarize a text", "arguments", List.of(obj("name", "text", "required", true), obj("name", "style", "required", false))), Prompt.class),
                                                   (ctx, req) -> McpSyncResponse.result(as(
                                                   obj("messages", List.of(obj("role", "user", "content", obj("type", "text", "text", "Summarize (" + req.arguments().getOrDefault("style", "plain") + "): " + req.arguments().get("text"))))),
                                                   GetPromptResult.class)))
                                               .withCompletionHandler(
                                               (ctx, req) -> as(obj("completion", obj("values", List.of("bullet points", "one sentence").stream().filter(v -> v.startsWith(req.argument().value())).toList(), "total", 2, "hasMore", false)),
                                                                CompleteResult.class));
        McpSyncPromptRepository promptRepo = new McpSyncPromptRepository() {
            public PromptsPage list(McpRequestContext ctx, String cursor) { return PromptsPage.of(List.of(summarize.definition())); }
            public McpSyncPrompt find(McpRequestContext ctx, String name) { return "summarize".equals(name) ? summarize : null; }
            public boolean supportsCompletion() { return true; }
        };

        McpServer server = McpServer.builder()
                                    .serverInfo(as(obj("name", "sdk-modern-server", "version", "2.2.0"), Implementation.class))
                                    .features(List.of(ToolsFeature.ofSync(toolRepo), ResourcesFeature.ofSync(resRepo), PromptsFeature.ofSync(promptRepo)))
                                    .subscriptions(feed)
                                    .build();
        ServletRegistration.Dynamic reg = e.getServletContext().addServlet("mcp", HttpServletMcpTransport.builder(server).endpoint("/mcp").build());
        reg.addMapping("/mcp");
        reg.setAsyncSupported(true);
    }
}
