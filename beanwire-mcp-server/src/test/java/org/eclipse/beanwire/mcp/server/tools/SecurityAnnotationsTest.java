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

import jakarta.annotation.security.DenyAll;
import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
import jakarta.json.JsonObject;
import org.eclipse.beanwire.mcp.server.api.McpPrompt;
import org.eclipse.beanwire.mcp.server.api.McpTool;
import org.eclipse.beanwire.mcp.server.api.McpToolHandler;
import org.eclipse.beanwire.mcp.server.api.ToolCall;
import org.eclipse.beanwire.mcp.server.api.ToolResult;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** R30: the security annotations that this library does not evaluate are found, so the deployment can fail instead of exposing the tool. */
class SecurityAnnotationsTest {

    public static class PlainTools {
        @McpTool(description = "Says hello")
        public String hello(String name) {
            return "Hello " + name;
        }

        @RolesAllowed("admin")
        public String notAnMcpMethod() {
            return "ignored, because MCP never calls it";
        }
    }

    public static class RolesOnMethod {
        @McpTool(description = "Deletes everything")
        @RolesAllowed("admin")
        public String wipe() {
            return "gone";
        }
    }

    @DenyAll
    public static class DenyOnClass {
        @McpPrompt(description = "A prompt")
        public String prompt() {
            return "text";
        }
    }

    public static class InheritsPermitAll extends PermitAllBase {
        @McpTool(description = "Reads")
        public String read() {
            return "data";
        }
    }

    @PermitAll
    public static class PermitAllBase {
    }

    public static class SecuredHandler implements McpToolHandler {
        @Override
        public String name() {
            return "secured";
        }

        @Override
        public String description() {
            return "A handler bean";
        }

        @Override
        public JsonObject inputSchema() {
            return jakarta.json.Json.createObjectBuilder().add("type", "object").build();
        }

        @Override
        @RolesAllowed("admin")
        public ToolResult call(ToolCall call) {
            return ToolResult.text("done");
        }
    }


    @Test
    void aBeanWithoutSecurityAnnotationsOnMcpMethodsPasses() {
        assertEquals(List.of(), SecurityAnnotations.find(PlainTools.class, false));
    }

    @Test
    void rolesAllowedOnAToolMethodIsFound() {
        List<String> found = SecurityAnnotations.find(RolesOnMethod.class, false);
        assertEquals(List.of(RolesOnMethod.class.getName() + ".wipe carries @RolesAllowed"), found);
    }

    @Test
    void denyAllOnTheClassIsFound() {
        assertEquals(List.of(DenyOnClass.class.getName() + " carries @DenyAll"), SecurityAnnotations.find(DenyOnClass.class, false));
    }

    @Test
    void anAnnotationOnASuperclassIsFound() {
        assertEquals(List.of(PermitAllBase.class.getName() + " carries @PermitAll"), SecurityAnnotations.find(InheritsPermitAll.class, false));
    }

    @Test
    void handlerBeansAreCheckedOnAllTheirMethods() {
        assertEquals(List.of(), SecurityAnnotations.find(SecuredHandler.class, false));
        assertEquals(List.of(SecuredHandler.class.getName() + ".call carries @RolesAllowed"), SecurityAnnotations.find(SecuredHandler.class, true));
    }

    @Test
    void theMessageNamesThePlaceTheAlternativesAndTheOptOut() {
        String message = SecurityAnnotations.failureMessage(SecurityAnnotations.find(RolesOnMethod.class, false));
        assertTrue(message.startsWith(RolesOnMethod.class.getName() + ".wipe carries @RolesAllowed"), message);
        assertTrue(message.contains("@McpTool(scopes = ...)"), message);
        assertTrue(message.contains("Caller"), message);
        assertTrue(message.contains("mcp.security-annotations.check=false"), message);
    }

    @Test
    void theCheckIsOnUnlessTheSettingIsExactlyFalse() {
        try {
            System.clearProperty(SecurityAnnotations.SETTING);
            assertTrue(SecurityAnnotations.enabled());
            System.setProperty(SecurityAnnotations.SETTING, "FALSE");
            assertFalse(SecurityAnnotations.enabled());
            System.setProperty(SecurityAnnotations.SETTING, "true");
            assertTrue(SecurityAnnotations.enabled());
            System.setProperty(SecurityAnnotations.SETTING, "flase");
            IllegalStateException e = assertThrows(IllegalStateException.class, SecurityAnnotations::enabled);
            assertTrue(e.getMessage().contains("must be true or false"), e.getMessage());
        } finally {
            System.clearProperty(SecurityAnnotations.SETTING);
        }
    }
}
