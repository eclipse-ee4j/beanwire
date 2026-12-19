<!--
    Copyright (c) 2026 Contributors to the Eclipse Foundation

    This program and the accompanying materials are made available under the
    terms of the Apache License, Version 2.0 which is available at
    https://www.apache.org/licenses/LICENSE-2.0.

    SPDX-License-Identifier: Apache-2.0
-->

# BeanWire quickstart

The smallest Jakarta EE application that serves an MCP tool: one POM, two classes, no configuration file. Copy this module to start your own; `QuickstartIT` (in `beanwire-it-server`) deploys it on Payara, WildFly and Open Liberty on every build, so the steps below are tested.

You need JDK 21 or newer, Maven 3.9 or newer, and Docker (only to run it; any Jakarta EE 11 server works).

## 1. The POM

[`pom.xml`](pom.xml), the parts that matter:

```xml
<packaging>war</packaging>

<properties>
    <maven.compiler.release>21</maven.compiler.release>
    <!-- tool methods are described by their parameter names, so the compiler must keep them -->
    <maven.compiler.parameters>true</maven.compiler.parameters>
</properties>

<dependencies>
    <dependency>
        <groupId>org.eclipse.beanwire</groupId>
        <artifactId>beanwire-mcp-server</artifactId>
        <version>1.0.0</version>
    </dependency>
    <dependency>
        <groupId>jakarta.platform</groupId>
        <artifactId>jakarta.jakartaee-web-api</artifactId>
        <version>11.0.0</version>
        <scope>provided</scope>
    </dependency>
</dependencies>
```

Forget `maven.compiler.parameters` and the deployment fails with a message that names the method: "parameter names are not available; compile with -parameters".

## 2. Switch on JAX-RS

```java
@ApplicationPath("/")
public class HelloApplication extends Application {
}
```

Skip this step if your application already has an `Application` class. The endpoint is found by the server's own scan, so there is nothing to register, **unless your `Application` overrides `getClasses()`**: then add `McpEndpoint.class` to the set (see the [server README](../beanwire-mcp-server/README.md#adding-the-library-to-your-own-application)).

## 3. Write a tool

```java
@ApplicationScoped
public class HelloTools {

    @McpTool(description = "Says hello to someone.")
    public String hello(String name) {
        return "Hello, " + name + "!";
    }
}
```

Any public method with `@McpTool` on a CDI bean is a tool. Parameters become the input schema (strings, numbers, enums, records, lists, `Optional` for optional ones), and the return value becomes the result (a record becomes structured content with an output schema).

## 4. Build and run

```bash
mvn package
docker run --rm -p 8080:8080 -v "$PWD/target/quickstart.war:/opt/payara/deployments/ROOT.war" payara/micro
```

The server log shows `MCP server beanwire-mcp-server ... ready with 1 tool(s)`, and a warning that authentication is off, which is the default for trying things locally. The endpoint is `http://localhost:8080/mcp`; it answers about 15 seconds after `docker run` (the server starts first, then the application).

## 5. Call the tool

With MCP Inspector (the `modern` protocol era is the 2026-07-28 specification this server speaks):

```bash
npx @modelcontextprotocol/inspector --protocol-era modern
```

Choose "Streamable HTTP", enter `http://localhost:8080/mcp`, connect, open Tools, run `hello`.

Or with curl:

```bash
curl -s http://localhost:8080/mcp \
  -H 'Content-Type: application/json' -H 'Accept: application/json, text/event-stream' \
  -H 'MCP-Protocol-Version: 2026-07-28' -H 'Mcp-Method: tools/call' -H 'Mcp-Name: hello' \
  -d '{"jsonrpc":"2.0","id":1,"method":"tools/call","params":{"name":"hello","arguments":{"name":"Han"},"_meta":{"io.modelcontextprotocol/protocolVersion":"2026-07-28","io.modelcontextprotocol/clientCapabilities":{}}}}'
```

From Java, the BeanWire client does the protocol for you:

```java
try (McpClient client = McpClient.builder(URI.create("http://localhost:8080/mcp")).build()) {
    System.out.println(client.callTool("hello", Map.of("name", "Han")).text());
}
```

## Next

- Call the tool from a Java program of your own: part 2 of [Getting started](../GETTING-STARTED.md#part-2-the-client).
- Before anything leaves your machine, switch on authentication (`mcp.auth.enabled`, see [Authentication](../beanwire-mcp-server/README.md#authentication)).
- More tools, resources, prompts, validation and errors: [Writing tools](../beanwire-mcp-server/README.md#writing-tools).
- WildFly and Open Liberty: deploy the same WAR; `ROOT.war` puts it at the context root on all three.
