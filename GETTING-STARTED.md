<!--
    Copyright (c) 2026 Contributors to the Eclipse Foundation

    This program and the accompanying materials are made available under the
    terms of the Apache License, Version 2.0 which is available at
    https://www.apache.org/licenses/LICENSE-2.0.

    SPDX-License-Identifier: Apache-2.0
-->

# Getting started with BeanWire

In about ten minutes you build an MCP server with one tool, run it in a container and call the tool from a Java program of your own. Part 1 is the [quickstart module](beanwire-example-quickstart/README.md), which the integration tests deploy on Payara, WildFly and Open Liberty, and part 2 is run against it by the same test (`QuickstartIT`) with the real client, so both parts are tested with every build.

You need JDK 21 or newer, Maven 3.9 or newer and Docker. Docker is only used to run the server: any Jakarta EE 11 server works.

## Part 1: the server

### 1. A WAR project

Make an empty Maven project with this `pom.xml`, or copy [`beanwire-example-quickstart`](beanwire-example-quickstart) as it is:

```xml
<project xmlns="http://maven.apache.org/POM/4.0.0">
    <modelVersion>4.0.0</modelVersion>
    <groupId>com.example</groupId>
    <artifactId>hello-server</artifactId>
    <version>1.0</version>
    <packaging>war</packaging>

    <properties>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
        <maven.compiler.release>21</maven.compiler.release>
        <!-- tools are described by their parameter names, so the compiler must keep them -->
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

    <build>
        <finalName>quickstart</finalName>
    </build>
</project>
```

If you leave out `maven.compiler.parameters`, the deployment fails with a message that names the method: "parameter names are not available; compile with -parameters".

### 2. Switch on JAX-RS

```java
@ApplicationPath("/")
public class HelloApplication extends Application {
}
```

That is the whole class. BeanWire's endpoint is found by the server's own scan, so you register nothing. The one exception is an `Application` that overrides `getClasses()`: it has to add `McpEndpoint.class` itself. If your application already has an `Application` class, skip this step.

### 3. Write a tool

```java
@ApplicationScoped
public class HelloTools {

    @McpTool(description = "Says hello to someone.")
    public String hello(String name) {
        return "Hello, " + name + "!";
    }
}
```

Every public `@McpTool` method on a CDI bean is a tool. The parameters become the input schema the model sees, and the return value becomes the result. A record as the return value becomes structured content with an output schema.

### 4. Build and run

```bash
mvn package
docker run --rm -p 8080:8080 -v "$PWD/target/quickstart.war:/opt/payara/deployments/ROOT.war" payara/micro
```

After about 15 seconds the log shows `MCP server beanwire-mcp-server ... ready with 1 tool(s)`. It also warns that authentication is off: that is the default, so you can try things locally. The endpoint is `http://localhost:8080/mcp`.

### 5. Look at it with MCP Inspector

```bash
npx @modelcontextprotocol/inspector --protocol-era modern
```

Choose "Streamable HTTP", enter `http://localhost:8080/mcp`, connect, open Tools and run `hello`. The [quickstart README](beanwire-example-quickstart/README.md#5-call-the-tool) also has the same call as a `curl` command.

Leave the server running for part 2.

## Part 2: the client

The client is a plain Java library: no application server, no CDI, only `java.net.http` and Jakarta JSON Processing.

### 1. A second project

```xml
<project xmlns="http://maven.apache.org/POM/4.0.0">
    <modelVersion>4.0.0</modelVersion>
    <groupId>com.example</groupId>
    <artifactId>hello-client</artifactId>
    <version>1.0</version>

    <properties>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
        <maven.compiler.release>21</maven.compiler.release>
    </properties>

    <dependencies>
        <dependency>
            <groupId>org.eclipse.beanwire</groupId>
            <artifactId>beanwire-mcp-client</artifactId>
            <version>1.0.0</version>
        </dependency>
    </dependencies>
</project>
```

The client brings the JSON Processing API and its implementation (Parsson) with it.

### 2. Call the tool

`src/main/java/HelloClient.java`:

```java
import org.eclipse.beanwire.mcp.client.McpClient;
import org.eclipse.beanwire.mcp.client.Tool;
import org.eclipse.beanwire.mcp.client.ToolResult;

import java.net.URI;
import java.util.Map;

public class HelloClient {

    public static void main(String[] args) {
        try (McpClient client = McpClient.builder(URI.create("http://localhost:8080/mcp")).build()) {
            for (Tool tool : client.tools()) {
                System.out.println(tool.name() + ": " + tool.description());
            }
            ToolResult result = client.callTool("hello", Map.of("name", "Han"));
            System.out.println(result.isError() ? "failed: " + result.text() : result.text());
        }
    }
}
```

### 3. Run it

```bash
mvn -q compile exec:java -Dexec.mainClass=HelloClient
```

The output:

```
hello: Says hello to someone.
Hello, Han!
```

How the client works:

- `tools()` returns the server's tools as `Tool` records.
- `callTool(name, Map)` sends the arguments. They can be strings, numbers, booleans, enums, lists and maps.
- `text()` joins the text parts of the result.
- A tool that fails returns a result with `isError()` set and the reason in `text()`, not an exception. Arguments the schema refuses also come back this way. This lets a model read the reason and try again.
- `close()`, here through try-with-resources, ends the client's HTTP connections and subscriptions. In a real application, build one client and share it: it is thread-safe.

## Next steps

| You want to | Read |
| --- | --- |
| Put the server online: OAuth with scopes per tool, tried with Keycloak | [Authentication](beanwire-mcp-server/README.md#authentication), [Trying it with Keycloak](beanwire-mcp-server/README.md#trying-it-with-keycloak) |
| Add BeanWire to an existing application | [Adding the library](beanwire-mcp-server/README.md#adding-the-library-to-your-own-application) |
| Records, beans and validation in tools, and what happens when a tool throws | [Writing tools](beanwire-mcp-server/README.md#writing-tools) |
| Offer resources and prompts | [Resources and prompts](beanwire-mcp-server/README.md#resources-and-prompts) |
| Make a tool from a function instead of a method, at runtime or from configuration (`McpToolHandler.builder`) | [Handler interface](beanwire-mcp-server/README.md#handler-interface) |
| Ask the user a question in the middle of a tool call | [Elicitation](beanwire-mcp-server/README.md#elicitation) |
| Inject a client into a Jakarta EE application (`@McpConnection`), and adjust it with `McpClientCustomizer` | [Client CDI](beanwire-mcp-client/README.md#cdi) |
| Use OAuth, progress, tasks or change notifications from the client | [Client README](beanwire-mcp-client/README.md#use) |
| See a larger application: tickets in a database, scopes, Keycloak | [The tickets example](beanwire-mcp-server/README.md#the-tickets-example) |
