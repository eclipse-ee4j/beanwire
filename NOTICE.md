# Notices for Eclipse BeanWire

This content is produced and maintained by the Eclipse BeanWire project.

* Project home: https://projects.eclipse.org/projects/ee4j.beanwire  <!-- TODO: confirm once the project page exists (a guess from the ee4j naming) -->

## Trademarks

Eclipse BeanWire is a trademark of the Eclipse Foundation. Jakarta is a trademark of the Eclipse Foundation. Model Context Protocol is a trademark of its owners; this project is not affiliated with them.

## Copyright

All content is the property of the respective authors or their employers. For more information regarding authorship of content, please consult the listed source code repository logs.

## Declared Project Licenses

This program and the accompanying materials are made available under the terms of the Apache License, Version 2.0 which is available at https://www.apache.org/licenses/LICENSE-2.0.

SPDX-License-Identifier: Apache-2.0

## Third-party content

The libraries are built against the Jakarta EE APIs, which are provided by the application server (scope `provided`), and Eclipse Parsson (EPL-2.0 OR GPL-2.0-with-classpath-exception), which is the JSON-P implementation used in tests and at runtime of the client. Test and example code uses JUnit (EPL-2.0), Testcontainers (MIT), Keycloak (Apache-2.0), H2 (MPL-2.0 OR EPL-1.0) and the other dependencies named in the POM files. <!-- TODO: replace with the output of the Eclipse dependency license check before the first release. -->

## Cryptography

The server validates JSON Web Tokens with the cryptography of the JDK (RS256, ES256); the client uses `java.net.http` with the JDK's TLS. No cryptographic code is included in the project itself.
