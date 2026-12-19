/*
 * Copyright (c) 2026 Contributors to the Eclipse Foundation
 *
 * This program and the accompanying materials are made available under the
 * terms of the Apache License, Version 2.0 which is available at
 * https://www.apache.org/licenses/LICENSE-2.0.
 *
 * SPDX-License-Identifier: Apache-2.0
 */
package org.eclipse.beanwire.mcp.tickets;

import org.eclipse.beanwire.mcp.server.api.McpParam;

import java.util.List;

/** One page of search results. */
public record SearchResult(
        @McpParam(description = "The tickets on this page, newest first") List<TicketView> tickets,
        @McpParam(description = "How many tickets match in total") long total,
        @McpParam(description = "The offset to pass to get the next page, absent on the last page") java.util.Optional<Integer> nextOffset) {
}
