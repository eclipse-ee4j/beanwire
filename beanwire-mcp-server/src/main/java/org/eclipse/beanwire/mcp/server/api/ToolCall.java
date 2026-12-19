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
import jakarta.json.JsonString;
import jakarta.json.JsonValue;

import java.util.Objects;
import java.util.Optional;

/**
 * Everything a tool receives for one call. Nothing here comes from an earlier request.
 *
 * @param name               the tool name
 * @param arguments          validated arguments, never null
 * @param clientCapabilities capabilities the client declared on this request, never null
 * @param clientInfo         self-reported client identity, or null (display and logging only, never a security decision)
 * @param inputResponses     answers to a previous {@code input_required} result (Multi Round-Trip Requests), or null
 * @param requestState       opaque state the tool returned earlier, or null; it is client-controlled, so authenticate it before trusting it
 * @param caller             who is calling, from this request's access token; {@link Caller#ANONYMOUS} when authentication is off
 * @param progress           where progress notifications go; {@link ProgressReporter#NONE} unless the client asked for a streamed response
 * @param trace              the OpenTelemetry trace context of the request, never null ({@link TraceContext#EMPTY} if the client sent none)
 */
public record ToolCall(String name, JsonObject arguments, JsonObject clientCapabilities, JsonObject clientInfo, JsonObject inputResponses, String requestState, Caller caller, ProgressReporter progress, TraceContext trace) {

    /** A missing progress reporter becomes {@link ProgressReporter#NONE} and a missing trace context {@link TraceContext#EMPTY}. */
    public ToolCall {
        progress = progress == null ? ProgressReporter.NONE : progress;
        trace    = trace == null ? TraceContext.EMPTY : trace;
    }

    /** A call without trace context. */
    public ToolCall(String name, JsonObject arguments, JsonObject clientCapabilities, JsonObject clientInfo, JsonObject inputResponses, String requestState, Caller caller, ProgressReporter progress) {
        this(name, arguments, clientCapabilities, clientInfo, inputResponses, requestState, caller, progress, TraceContext.EMPTY);
    }

    /** A call without progress reporting. */
    public ToolCall(String name, JsonObject arguments, JsonObject clientCapabilities, JsonObject clientInfo, JsonObject inputResponses, String requestState, Caller caller) {
        this(name, arguments, clientCapabilities, clientInfo, inputResponses, requestState, caller, ProgressReporter.NONE);
    }

    /**
     * Tells the client how far the call is. A no-op unless the client asked for progress, so it is always safe to call. It is
     * also how a tool notices that the client has gone away: it throws {@link RequestCancelledException}, which should propagate.
     *
     * @param progress increasing with every call
     * @param total    the expected final value, or null
     * @param message  short status text, or null
     */
    public void progress(double progress, Double total, String message) {
        this.progress.report(progress, total, message);
    }

    /**
     * True once the server has noticed that the client closed a streamed call. A tool that does not report progress can poll this in
     * its loops and stop; one that reports progress is told by {@link RequestCancelledException} on the next report. Always false for a
     * call that is not streamed.
     */
    public boolean isCancelled() {
        return progress.isCancelled();
    }

    /** True if the client receives progress notifications, so a tool can skip work that only exists to report. */
    public boolean wantsProgress() {
        return progress.isActive();
    }

    /** True if the client can show this kind of elicitation ({@link Elicitation#supports}). Ask only for modes it declared. */
    public boolean clientSupportsElicitation(Elicitation.Mode mode) {
        return Elicitation.supports(clientCapabilities, mode);
    }

    /** True if the client declared this capability on the request. */
    public boolean clientSupports(String capability) {
        return clientCapabilities.containsKey(capability);
    }

    /** The client's settings for an extension it declared on this request, or empty (then fall back to core behaviour). */
    public Optional<JsonObject> clientExtension(String id) {
        return Extensions.clientSettings(clientCapabilities, id);
    }

    /** True if the client can show MCP Apps pages ({@link Apps#clientSupports}). If not, return a plain text result. */
    public boolean clientSupportsApps() {
        return Apps.clientSupports(clientCapabilities);
    }

    /** True if the client declared the Tasks extension, so {@link ToolResult#task} gives it a task id instead of the finished result. */
    public boolean clientSupportsTasks() {
        return Tasks.clientSupports(clientCapabilities);
    }

    /** Refuses the request (error -32021) unless the client declared this extension. For extensions that are mandatory for this operation. */
    public void requireClientExtension(String id) {
        Extensions.require(clientCapabilities, id);
    }

    /** The string argument with this name, if present and a string. */
    public Optional<String> stringArgument(String key) {
        return arguments.get(key) instanceof JsonString s ? Optional.of(s.getString()) : Optional.empty();
    }

    /** The client's answer to the input request with this key, if the call is a retry that carries one. */
    public Optional<JsonObject> inputResponse(String key) {
        if (inputResponses == null) {
            return Optional.empty();
        }
        JsonValue value = inputResponses.get(key);
        return value instanceof JsonObject o ? Optional.of(o) : Optional.empty();
    }

    /**
     * Starts a call for a unit test of a tool, without a server: arguments, caller and client capabilities default to empty and anonymous.
     *
     * <pre>{@code
     * McpToolHandler add = ToolScanner.scan(Calculator.class, BeanSource.of(new Calculator())).get(0);
     * ToolResult result = add.call(ToolCall.builder("add").argument("a", 1).argument("b", 2).build());
     * }</pre>
     *
     * The arguments are passed as given: the schema check the server makes before a call is not made here.
     */
    public static Builder builder(String name) {
        return new Builder(name);
    }


    /** Builds a {@link ToolCall} for tests. Not thread-safe. */
    public static final class Builder {

        private final String            name;
        private final JsonObjectBuilder arguments          = Json.createObjectBuilder();
        private       JsonObject        clientCapabilities = JsonValue.EMPTY_JSON_OBJECT;
        private       JsonObject        clientInfo         = JsonValue.EMPTY_JSON_OBJECT;
        private       JsonObjectBuilder inputResponses;
        private       String            requestState;
        private       Caller            caller             = Caller.ANONYMOUS;
        private       ProgressReporter  progress           = ProgressReporter.NONE;
        private       TraceContext      trace              = TraceContext.EMPTY;


        private Builder(String name) {
            this.name = Objects.requireNonNull(name, "name");
        }


        /** Adds every member of this object to the arguments. */
        public Builder arguments(JsonObject arguments) {
            arguments.forEach(this.arguments::add);
            return this;
        }

        /** Adds a text argument. */
        public Builder argument(String key, String value) {
            arguments.add(key, value);
            return this;
        }

        /** Adds an integer argument. */
        public Builder argument(String key, long value) {
            arguments.add(key, value);
            return this;
        }

        /** Adds a number argument. */
        public Builder argument(String key, double value) {
            arguments.add(key, value);
            return this;
        }

        /** Adds a boolean argument. */
        public Builder argument(String key, boolean value) {
            arguments.add(key, value);
            return this;
        }

        /** An argument of any JSON shape: an object, an array, null. */
        public Builder argument(String key, JsonValue value) {
            arguments.add(key, value);
            return this;
        }

        /** Who calls; default {@link Caller#ANONYMOUS}. For example {@code new Caller("alice", Set.of("tickets:write"), JsonValue.EMPTY_JSON_OBJECT)}. */
        public Builder caller(Caller caller) {
            this.caller = Objects.requireNonNull(caller, "caller");
            return this;
        }

        /** The client's capabilities, for example {@code {"elicitation":{"form":{}}}}; default none. */
        public Builder clientCapabilities(JsonObject capabilities) {
            this.clientCapabilities = Objects.requireNonNull(capabilities, "capabilities");
            return this;
        }

        /** The name and version this client reports to servers; default {@code beanwire-mcp-client} and the version of this library. */
        public Builder clientInfo(JsonObject clientInfo) {
            this.clientInfo = Objects.requireNonNull(clientInfo, "clientInfo");
            return this;
        }

        /** The client's answer to the input request with this key, as on a multi-round-trip retry. */
        public Builder inputResponse(String key, JsonObject response) {
            if (inputResponses == null) {
                inputResponses = Json.createObjectBuilder();
            }
            inputResponses.add(key, response);
            return this;
        }

        /** The request state the tool handed out in its {@code input_required} result. */
        public Builder requestState(String requestState) {
            this.requestState = requestState;
            return this;
        }

        /** Receives the tool's progress reports; default none. */
        public Builder progress(ProgressReporter progress) {
            this.progress = Objects.requireNonNull(progress, "progress");
            return this;
        }

        /** The trace context of the request; default {@link TraceContext#EMPTY}. */
        public Builder trace(TraceContext trace) {
            this.trace = Objects.requireNonNull(trace, "trace");
            return this;
        }

        /** The call, ready to pass to {@code McpToolHandler.call}. */
        public ToolCall build() {
            return new ToolCall(name, arguments.build(), clientCapabilities, clientInfo, inputResponses == null ? null : inputResponses.build(), requestState, caller, progress, trace);
        }
    }
}
