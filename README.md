<!--
    Copyright (c) 2026 Contributors to the Eclipse Foundation

    This program and the accompanying materials are made available under the
    terms of the Apache License, Version 2.0 which is available at
    https://www.apache.org/licenses/LICENSE-2.0.

    SPDX-License-Identifier: Apache-2.0
-->

# Eclipse BeanWire

BeanWire connects Jakarta EE applications to the Model Context Protocol (MCP), spec revision **2026-07-28**. It has two halves that are built, tested and released together:

| Module | What it is | Documentation |
| --- | --- | --- |
| `beanwire-mcp-server` | Library for **servers**: annotated CDI beans become MCP tools, resources and prompts, served by a JAX-RS endpoint. Jakarta EE 11, Java 21 or newer | [README](beanwire-mcp-server/README.md) |
| `beanwire-mcp-server-tasks-jdbc` | Optional: tasks in a relational database | [Tasks](beanwire-mcp-server/README.md#tasks-experimental) |
| `beanwire-mcp-server-bridge-jms` | Optional: change notifications across instances over Jakarta Messaging | [Several instances](beanwire-mcp-server/README.md#several-instances-the-bridge) |
| `beanwire-mcp-client` | Library for **clients**: tools, prompts, resources, elicitation, tasks, subscriptions and OAuth. Plain Java 21 and Jakarta JSON Processing, no CDI | [README](beanwire-mcp-client/README.md) |
| `beanwire-mcp-client-cdi` | Optional: `@Inject @McpConnection("name") McpClient` | [CDI](beanwire-mcp-client/README.md#cdi) |
| `beanwire-bom` | Bill of materials: import it to get matching versions of the modules above | below |

The server needs nothing but the Jakarta EE 11 Web Profile APIs (CDI, JAX-RS, JSON-P). The other Jakarta and MicroProfile specifications (Bean Validation, JSON-B annotations, MicroProfile Config, Messaging) are used when they are present and are never required.

## Use it

**Start here:** [Getting started](GETTING-STARTED.md) takes about ten minutes. You build a server with one tool, run it with one `docker run`, and call the tool from a Java program with the client. The server half is the [quickstart](beanwire-example-quickstart/README.md), a complete application with one POM and two classes. The integration tests deploy it on Payara, WildFly and Open Liberty, so it stays true.

```java
@ApplicationScoped
public class HelloTools {

    @McpTool(description = "Says hello to someone.")
    public String hello(String name) {
        return "Hello, " + name + "!";
    }
}
```

With more than one BeanWire module, import the BOM so their versions match:

```xml
<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>org.eclipse.beanwire</groupId>
            <artifactId>beanwire-bom</artifactId>
            <version>1.0.0</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>

<dependencies>
    <dependency>
        <groupId>org.eclipse.beanwire</groupId>
        <artifactId>beanwire-mcp-server</artifactId>
    </dependency>
</dependencies>
```

Compile with `-parameters` (`<maven.compiler.parameters>true</maven.compiler.parameters>`), because tools are described by their parameter names. The [server README](beanwire-mcp-server/README.md#adding-the-library-to-your-own-application) covers adding the library to an existing application, and the [client README](beanwire-mcp-client/README.md) calling a tool from Java.

## Other modules in this repository

| Directory | Purpose |
| --- | --- |
| `beanwire-example-quickstart` | The smallest application with a tool; copy it to start (see "Use it") |
| `beanwire-example-server*` | Example and fixture WARs for the server: basic, tickets (database and OAuth), tasks, MCP Apps, and the one the conformance suite runs against |
| `beanwire-example-client-agent-*` | Example WARs for the client: two agents that call tools of an MCP server (plain Jakarta EE, and Jakarta Agentic AI) |
| `beanwire-it-*` | Integration tests and test WARs. They start application servers in containers and need Docker |
| `beanwire-it-interop` | Opt-in interoperability tests with the official MCP Java SDK (profile `interop`, not in the default build); see [docs/design/interop-mcp-java-sdk.md](docs/design/interop-mcp-java-sdk.md) |
| `keycloak/`, `scripts/` | Docker Compose files for the OAuth setup, and the scripts that build, start and test everything |
| `docs/` | Design notes (`docs/design`), the release procedure, and the history of the projects BeanWire started from (`docs/history`) |

## Build and test

```
mvn clean verify                              # builds everything, runs the unit tests; the integration tests skip themselves without Docker
scripts/release-check.sh                      # sources and Javadoc jars, as a release builds them
scripts/it.sh --servers payara,wildfly,liberty    # server integration tests and the conformance suite (Docker)
scripts/it.sh --servers tomee                 # experimental server integration tests (Docker)
scripts/it-client.sh --server payara          # client integration tests against the example servers (Docker)
mvn -Pinterop verify -pl beanwire-it-interop  # opt-in: interop with the official MCP Java SDK (Docker, after a mvn install)
```

Maven 3.9 or newer and JDK 21 or newer (the bytecode level is 21). Always build with `clean`: stale classes in `target/` end up in a WAR and break the deployment.

## Where this comes from

BeanWire starts from two projects by the same author, which are no longer developed: `jakarta-mcp-server` (1.0.0 and 1.1.0 on Maven Central under `eu.hansolo.mcp`) and `jakarta-mcp-client` (0.3.0 on Maven Central under the same group). BeanWire 1.0.0 is a new project with new coordinates, not an upgrade: nothing is compatible by version number.

| Before | Now |
| --- | --- |
| groupId `eu.hansolo.mcp` | `org.eclipse.beanwire` |
| `mcp-jakarta` | `beanwire-mcp-server` |
| `mcp-jakarta-tasks-jdbc`, `mcp-jakarta-bridge-jms` | `beanwire-mcp-server-tasks-jdbc`, `beanwire-mcp-server-bridge-jms` |
| `mcp-jakarta-client`, `mcp-jakarta-client-cdi` | `beanwire-mcp-client`, `beanwire-mcp-client-cdi` |
| packages `eu.hansolo.mcp.api`, `.auth`, `.protocol`, `.rest`, `.tasks`, `.tools`, `.bridge` | `org.eclipse.beanwire.mcp.server.api`, `.auth`, `.protocol`, `.rest`, `.tasks`, `.tools`, `.bridge` |
| package `eu.hansolo.mcp.server` | `org.eclipse.beanwire.mcp.server` |
| package `eu.hansolo.mcp.client` | `org.eclipse.beanwire.mcp.client` |

Moving an application over means changing the dependency and the imports. The `mcp.*` settings keys, the HTTP behaviour and the annotations are unchanged. The one visible difference at runtime is the default server name, which is now `beanwire-mcp-server` instead of `jakarta-mcp-server` (set `mcp.server.name` to keep the old one).

## Contributing, security, license

[CONTRIBUTING.md](CONTRIBUTING.md) · [SECURITY.md](SECURITY.md) · [CHANGELOG.md](CHANGELOG.md) · [NOTICE.md](NOTICE.md) · Apache License 2.0, see [LICENSE](LICENSE).

Issues and pull requests: https://github.com/eclipse-ee4j/beanwire
