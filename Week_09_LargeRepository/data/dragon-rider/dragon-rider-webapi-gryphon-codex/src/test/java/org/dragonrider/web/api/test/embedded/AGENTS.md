# embedded

Embedded Grizzly/Jersey integration-test base for the dragonrider web API. It starts an in-process HTTP server with the sample Jersey 2 application and provides a JAX-RS client for test classes to call endpoints.

## Files

- `AbstractEmbeddedGrizzlyIntegrationTest.java`: Abstract JUnit 4 base class that deploys the API in an embedded Grizzly server.
  - `@BeforeClass initOnce()`: Builds a `WebappContext("Test Context")` with a `jersey-servlet` (`ServletContainer`) mapped to `/*`. Sets these init params:
    - `javax.ws.rs.Application` = `SampleDragonRiderJersey2Application` (canonical name)
    - `com.sun.jersey.spi.container.ContainerRequestFilters` and `ContainerResponseFilters` = `com.sun.jersey.api.container.filter.LoggingFilter`
    - `com.sun.jersey.api.json.POJOMappingFeature` = `true`
  - Creates a static `Client` registering `JacksonJsonProvider` (io.swagger.jaxrs.json) and `DragonRiderJacksonMapper`.
  - Creates one `HttpServer` with a `NetworkListener("grizzly2", "localhost", 3388)` and deploys the context to it.
  - `protected WebTarget target()`: Returns `client.target("http://localhost:3388")`.
  - `@Before start()`: Starts the server. `@After stop()`: calls `shutdownNow()`.
- `DRAGONRIDERIntegrationTest.java`: Concrete test extending the base class.
  - `testDragonRider()`: GETs `/dragonrider` as `application/json`. It makes no assertions on the response.

## Gotchas

- Host and port are hardcoded (`localhost`, `3388`). Two test classes or parallel runs in one JVM or host will collide on the port.
- The server, client, and `WebappContext` are `static` and built once per class in `@BeforeClass`. Each test starts and stops the same `HttpServer` instance. Check that restarting it after `shutdownNow()` works for your Grizzly version.
- Init params mix Jersey 1 keys (`com.sun.jersey.*`) with the Jersey 2 key `javax.ws.rs.Application`. Verify that the `com.sun.jersey.*` filter and feature params take effect under the Jersey version on the classpath.
- The `Client` is never closed.
- To add a test, extend `AbstractEmbeddedGrizzlyIntegrationTest` and call `target()`. Add assertions, because the existing test only checks that the request does not throw.
- `SampleDragonRiderJersey2Application` (package `org.dragonrider.web.api.test`) and `DragonRiderJacksonMapper` (package `org.dragonrider.web.api`) are defined outside this folder.
