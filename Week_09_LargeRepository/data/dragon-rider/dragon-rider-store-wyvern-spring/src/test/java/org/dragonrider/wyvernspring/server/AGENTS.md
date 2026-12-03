# server

Test support for the `wyvernspring` store module. It provides a builder that starts an embedded, local-only Elasticsearch node for use in tests.

## Files

- `EmbeddedWyvernSpringServer.java`: Builder for an embedded Elasticsearch `Node`. The class has a private constructor, so it is created only through `EmbeddedWyvernSpringServer.builder()`.
  - `Builder clusterName(String)`: sets the cluster name. `null` becomes `"wyvernspring"`.
  - `Builder dataDirectory(String)`: sets the `path.data` setting. `null` becomes `"data"`.
  - `Builder health(boolean)`: if `true`, `start()` logs the cluster health response at INFO level via SLF4J.
  - `Node start()`: builds an ES node with `local(true)` and the settings above, calls `node.start()`, and returns the started node.
  - Uses the Elasticsearch 1.x API: `ImmutableSettings`, `NodeBuilder`, `ClusterHealthResponse`.
  - Depends on the Elasticsearch and SLF4J libraries. Other classes in the module use the returned `Node` to get its client.

## Gotchas

- `start()` does not register a shutdown hook and does not return a closeable wrapper. The caller must stop the returned `Node` itself.
- With the defaults, the node writes to a relative `data` directory under the working directory. Set `dataDirectory` to isolate test runs.
- `health(true)` runs a blocking `prepareHealth().get()` call before `start()` returns.
- The `Builder` keeps a single `EmbeddedWyvernSpringServer` instance. Each `start()` call builds a new node from the current builder state.
- Nothing in this folder is thread-safe. Use one builder per thread.
