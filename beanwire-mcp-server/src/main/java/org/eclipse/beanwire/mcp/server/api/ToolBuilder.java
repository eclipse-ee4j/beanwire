/*
 * Copyright (c) 2026 Contributors to the Eclipse Foundation
 *
 * This program and the accompanying materials are made available under the
 * terms of the Apache License, Version 2.0 which is available at
 * https://www.apache.org/licenses/LICENSE-2.0.
 *
 * SPDX-License-Identifier: Apache-2.0
 */
package org.eclipse.beanwire.mcp.server.api;

import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.json.JsonObjectBuilder;
import org.eclipse.beanwire.mcp.server.tools.BuiltToolHandler;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Builds an {@link McpToolHandler} from a function, for tools that are not methods of a CDI bean: tools registered while the application
 * runs ({@code McpRegistrations.addTool}), tools made from configuration, or a producer method. Start with {@link McpToolHandler#builder(String)}.
 *
 * <p>With a record as the arguments type, the input schema is generated from the record and the arguments are converted and checked exactly as
 * for an {@code @McpTool} method whose parameters are the record's components: Bean Validation annotations, {@code @McpParam} descriptions,
 * {@code Optional} for optional arguments, nested records, and invalid arguments reported as a tool error naming the argument. The return value is
 * mapped as an annotated method's is (text, a record or bean as structured content, a {@link ToolResult} as it is), and a
 * {@link ToolExecutionException} becomes an error result with its message.
 *
 * <pre>{@code
 * record ReportArgs(@McpParam(description = "Year, e.g. 2026") int year, Optional<String> region) {
 * }
 *
 * McpToolHandler report = McpToolHandler.builder("report")
 *         .description("Sales report for a year.")
 *         .readOnlyHint(true)
 *         .handle(ReportArgs.class, (args, call) -> reports.build(args.year(), args.region().orElse("all")));
 *
 * registrations.addTool(report);
 * }</pre>
 *
 * A builder is not thread-safe; the tool it builds is, as long as the function is.
 */
public final class ToolBuilder {

    private final String           name;
    private final Set<String>      scopes = new LinkedHashSet<>();
    private final List<Icon>       icons  = new ArrayList<>();
    private final JsonObjectBuilder hints = Json.createObjectBuilder();
    private       boolean          anyHint;
    private       String           title;
    private       String           description;
    private       JsonObject       inputSchema;
    private       Type             outputType;
    private       JsonObject       meta;
    private       TaskSupport      taskSupport;


    ToolBuilder(String name) {
        this.name = Objects.requireNonNull(name, "name");
    }


    /** Human-readable title for user interfaces. */
    public ToolBuilder title(String title) {
        this.title = title;
        return this;
    }

    /** What the tool does, for the model. */
    public ToolBuilder description(String description) {
        this.description = description;
        return this;
    }

    /** OAuth scopes the caller's token must carry (see {@link McpTool#scopes()}). */
    public ToolBuilder scopes(String... scopes) {
        this.scopes.addAll(List.of(scopes));
        return this;
    }

    /** The tool changes nothing. A hint for clients, never enforced. */
    public ToolBuilder readOnlyHint(boolean value) {
        return hint("readOnlyHint", value);
    }

    /** The tool may destroy data. A hint for clients, never enforced. */
    public ToolBuilder destructiveHint(boolean value) {
        return hint("destructiveHint", value);
    }

    /** Calling the tool twice with the same arguments has no further effect. A hint for clients, never enforced. */
    public ToolBuilder idempotentHint(boolean value) {
        return hint("idempotentHint", value);
    }

    /** The tool reaches outside the server (the web, other systems). A hint for clients, never enforced. */
    public ToolBuilder openWorldHint(boolean value) {
        return hint("openWorldHint", value);
    }

    /** Icons clients may show next to the name. */
    public ToolBuilder icons(Icon... icons) {
        this.icons.addAll(List.of(icons));
        return this;
    }

    /** The {@code _meta} object listed with the tool (extensions such as MCP Apps define keys here). */
    public ToolBuilder meta(JsonObject meta) {
        this.meta = meta;
        return this;
    }

    /** Whether the tool may run as a task (see {@link TaskSupport}). */
    public ToolBuilder taskSupport(TaskSupport support) {
        this.taskSupport = support;
        return this;
    }

    /**
     * Publishes an {@code outputSchema} generated from this type (a record or a bean with getters), as an {@code @McpTool} method does for its
     * return type. The function must then return values of this type.
     */
    public ToolBuilder outputType(Type type) {
        this.outputType = type;
        return this;
    }

    /**
     * The input schema for {@link #handle(CallFunction)}, as JSON Schema 2020-12. Without it the tool takes no arguments. Not allowed together
     * with a record as the arguments type, which generates the schema.
     */
    public ToolBuilder inputSchema(JsonObject schema) {
        this.inputSchema = schema;
        return this;
    }

    /**
     * Builds a tool whose arguments are the components of {@code arguments}. The record is created from the client's arguments before the function
     * runs, so the function never sees invalid input.
     *
     * @param <A>       the record type
     * @param arguments the record whose components are the tool's arguments
     * @param function  the tool's body
     * @throws IllegalStateException if the type cannot describe tool arguments (the message says why), or if {@link #inputSchema} was set
     */
    public <A extends Record> McpToolHandler handle(Class<A> arguments, RecordFunction<A> function) {
        Objects.requireNonNull(arguments, "arguments");
        Objects.requireNonNull(function, "function");
        if (inputSchema != null) {
            throw new IllegalStateException("Tool '" + name + "': inputSchema(...) and a record as the arguments type exclude each other; the record generates the schema");
        }
        return BuiltToolHandler.forRecord(descriptor(), arguments, (record, call) -> function.apply(arguments.cast(record), call));
    }

    /** Builds a tool that reads its arguments from the {@link ToolCall} itself, with the schema of {@link #inputSchema} (none: no arguments). */
    public McpToolHandler handle(CallFunction function) {
        Objects.requireNonNull(function, "function");
        return BuiltToolHandler.forCall(descriptor(), inputSchema, function::apply);
    }

    private BuiltToolHandler.Descriptor descriptor() {
        return new BuiltToolHandler.Descriptor(name, title, description, Set.copyOf(scopes), anyHint ? hints.build() : null, List.copyOf(icons), meta, taskSupport, outputType);
    }

    private ToolBuilder hint(String key, boolean value) {
        hints.add(key, value);
        anyHint = true;
        return this;
    }


    /** The body of a tool with a record as its arguments. Returns the result: anything an {@code @McpTool} method may return. */
    @FunctionalInterface
    public interface RecordFunction<A extends Record> {

        /** Runs the tool with the converted and checked arguments. */
        Object apply(A arguments, ToolCall call) throws Exception;
    }


    /** The body of a tool that reads the {@link ToolCall} itself. Returns the result: anything an {@code @McpTool} method may return. */
    @FunctionalInterface
    public interface CallFunction {

        /** Runs the tool; the arguments are in {@link ToolCall#arguments()}. */
        Object apply(ToolCall call) throws Exception;
    }
}
