/*
 * Copyright (c) 2026 Contributors to the Eclipse Foundation
 *
 * This program and the accompanying materials are made available under the
 * terms of the Apache License, Version 2.0 which is available at
 * https://www.apache.org/licenses/LICENSE-2.0.
 *
 * SPDX-License-Identifier: Apache-2.0
 */
package org.eclipse.beanwire.mcp.example;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.Dependent;
import jakarta.enterprise.inject.Produces;
import jakarta.validation.constraints.Size;
import org.eclipse.beanwire.mcp.server.api.McpParam;
import org.eclipse.beanwire.mcp.server.api.McpToolHandler;

import java.util.Optional;

/**
 * A tool made with {@code McpToolHandler.builder} instead of an annotated method: the input schema comes from the {@code WordCountArgs}
 * record, and the producer method makes it part of the tools found at startup. The same builder call can go to
 * {@code McpRegistrations.addTool} while the application runs.
 */
@ApplicationScoped
public class ExampleBuiltTools {

    public record WordCountArgs(@McpParam(description = "The text to count in") @Size(max = 10000) String text, @McpParam(description = "Count only words at least this long") Optional<Integer> minLength) {
    }

    public record WordCount(int words, int characters) {
    }


    @Produces
    @Dependent
    McpToolHandler wordCount() {
        return McpToolHandler.builder("word_count")
                .description("Counts the words and characters of a text.")
                .readOnlyHint(true)
                .outputType(WordCount.class)
                .handle(WordCountArgs.class, (args, call) -> {
                    int min = args.minLength().orElse(1);
                    String trimmed = args.text().strip();
                    int words = trimmed.isEmpty() ? 0 : (int) java.util.Arrays.stream(trimmed.split("\\s+")).filter(word -> word.length() >= min).count();
                    return new WordCount(words, args.text().length());
                });
    }
}
