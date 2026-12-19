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

import jakarta.json.Json;
import jakarta.json.JsonObject;
import org.eclipse.beanwire.mcp.server.api.Icon;
import org.eclipse.beanwire.mcp.server.api.McpToolHandler;
import org.eclipse.beanwire.mcp.server.api.TaskSupport;
import org.eclipse.beanwire.mcp.server.api.ToolCall;
import org.eclipse.beanwire.mcp.server.api.ToolExecutionException;
import org.eclipse.beanwire.mcp.server.api.ToolResult;

import java.lang.reflect.Type;
import java.util.List;
import java.util.Set;

/**
 * A tool made by {@code McpToolHandler.builder}: a function plus a descriptor, with the arguments converted and the result mapped as for an
 * {@code @McpTool} method.
 *
 * <p><b>Internal.</b> Not part of the stable API: this class is public only because other packages of this library use it,
 * and it can change in any release. Applications should not call it; they use {@code McpToolHandler.builder(name)}.
 */
public final class BuiltToolHandler implements McpToolHandler {

    private static final JsonObject NO_ARGUMENTS = Json.createObjectBuilder().add("type", "object").add("additionalProperties", false).build();

    private final Descriptor descriptor;
    private final JsonObject inputSchema;
    private final JsonObject outputSchema;
    private final Body       body;


    private BuiltToolHandler(Descriptor descriptor, JsonObject inputSchema, Body body) {
        this.descriptor   = descriptor;
        this.inputSchema  = inputSchema;
        this.body         = body;
        this.outputSchema = outputSchema(descriptor);
    }


    /** A tool whose arguments are converted into the record before the body runs. */
    public static BuiltToolHandler forRecord(Descriptor descriptor, Class<? extends Record> arguments, RecordBody body) {
        JsonObject schema;
        try {
            schema = SchemaGenerator.argumentsSchema(arguments);
        } catch (IllegalStateException e) {
            throw new IllegalStateException("Tool '" + descriptor.name() + "', arguments " + arguments.getName() + ": " + e.getMessage(), e);
        }
        return new BuiltToolHandler(descriptor, schema, call -> body.apply(JsonConverter.arguments(call.arguments(), arguments), call));
    }

    /** A tool that reads the call itself; a null schema means no arguments. */
    public static BuiltToolHandler forCall(Descriptor descriptor, JsonObject inputSchema, Body body) {
        return new BuiltToolHandler(descriptor, inputSchema == null ? NO_ARGUMENTS : inputSchema, body);
    }

    private static JsonObject outputSchema(Descriptor descriptor) {
        if (descriptor.outputType() == null) {
            return null;
        }
        Class<?> raw = SchemaGenerator.rawClass(descriptor.outputType());
        if (!ResultMapper.hasOutputSchema(raw)) {
            throw new IllegalStateException("Tool '" + descriptor.name() + "': outputType " + descriptor.outputType().getTypeName() + " has no output schema; use a record or a bean with getters");
        }
        return SchemaGenerator.schemaForResult(descriptor.outputType());
    }


    @Override
    public String name() {
        return descriptor.name();
    }

    @Override
    public String title() {
        return descriptor.title();
    }

    @Override
    public String description() {
        return descriptor.description();
    }

    @Override
    public JsonObject inputSchema() {
        return inputSchema;
    }

    @Override
    public JsonObject outputSchema() {
        return outputSchema;
    }

    @Override
    public JsonObject annotations() {
        return descriptor.annotations();
    }

    @Override
    public TaskSupport taskSupport() {
        return descriptor.taskSupport();
    }

    @Override
    public List<Icon> icons() {
        return descriptor.icons();
    }

    @Override
    public JsonObject meta() {
        return descriptor.meta();
    }

    @Override
    public Set<String> requiredScopes() {
        return descriptor.scopes();
    }

    @Override
    public ToolResult call(ToolCall call) throws Exception {
        try {
            return ResultMapper.toResult(body.apply(call));
        } catch (ToolExecutionException failure) {
            return ToolResult.error(failure.getMessage());
        }
    }


    /** What the builder collected about the tool. */
    public record Descriptor(String name, String title, String description, Set<String> scopes, JsonObject annotations, List<Icon> icons, JsonObject meta, TaskSupport taskSupport, Type outputType) {
    }


    /** The body of a tool that reads the call. */
    @FunctionalInterface
    public interface Body {

        Object apply(ToolCall call) throws Exception;
    }


    /** The body of a tool with a converted record. */
    @FunctionalInterface
    public interface RecordBody {

        Object apply(Object arguments, ToolCall call) throws Exception;
    }
}
