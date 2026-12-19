/*
 * Copyright (c) 2026 Contributors to the Eclipse Foundation
 *
 * This program and the accompanying materials are made available under the
 * terms of the Apache License, Version 2.0 which is available at
 * https://www.apache.org/licenses/LICENSE-2.0.
 *
 * SPDX-License-Identifier: Apache-2.0
 */
package org.eclipse.beanwire.mcp.itfixture;

import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.beanwire.mcp.server.api.McpParam;
import org.eclipse.beanwire.mcp.server.api.McpTool;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/** A tool that returns a plain bean with getters, as legacy services and JAX-RS resources do. */
@ApplicationScoped
public class BeanTools {

    public static class Pond {
        private final String name;

        public Pond(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }
    }

    public static final class Duck {
        public String getName() {
            return "Donald";
        }

        @McpParam(description = "Day of the first swim")
        public LocalDate getFirstSwim() {
            return LocalDate.of(2026, 11, 24);
        }

        public boolean isHungry() {
            return true;
        }

        public int getAge() {
            return 7;
        }

        public String getNickname() {
            return null;
        }

        public Optional<String> getOwner() {
            return Optional.empty();
        }

        public Pond getPond() {
            return new Pond("Duckburg Pond");
        }

        public List<Pond> getVisited() {
            return List.of(new Pond("A"), new Pond("B"));
        }
    }


    @McpTool(description = "Returns a duck as a plain bean")
    public Duck bean_duck() {
        return new Duck();
    }
}
