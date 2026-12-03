# configuration

Test-scope Spring configuration that wires an Elasticsearch `TransportClient` and `ElasticsearchTemplate` for the store's integration tests. It lives in `src/test`, so it is not part of the main application context.

## Files

- **ESConfigurationTest.java**: `@Configuration` class that defines the Elasticsearch beans. Annotated with `@EnableElasticsearchRepositories(basePackages = "org/springframework/data/elasticsearch/repositories")`.
  - Config keys (injected with `@Value`):
    - `elasticsearch.host`: hostname string for every transport address.
    - `elasticsearch.ports`: semicolon-separated port list, parsed by the SpEL expression `#{'${elasticsearch.ports}'.split(';')}` into `List<Integer> ports`.
  - `@Bean ElasticsearchOperations elasticsearchTemplate()`: returns `new ElasticsearchTemplate(client())`.
  - `@Bean Client client()`: builds a `TransportClient`, adds one `InetSocketTransportAddress(hostname, port)` per port, and returns it.
  - Works with: Spring Data Elasticsearch (`ElasticsearchTemplate`, repository scanning) and the Elasticsearch Java client (`TransportClient`). Other test classes in the module get these beans by autowiring.

## Gotchas

- Both `elasticsearch.host` and `elasticsearch.ports` must be defined in the test property sources. Without them, context startup fails during `@Value` resolution.
- `elasticsearch.ports` must use `;` as the separator. A comma-separated value produces a single unparseable entry.
- `basePackages` uses slashes (`org/springframework/data/elasticsearch/repositories`), but Spring expects dotted package names. Repository scanning may find nothing, so check this value when repository beans are missing.
- `client()` is called directly from `elasticsearchTemplate()`. Because the class is `@Configuration`, Spring returns the same singleton client rather than creating a second one.
- The client is never closed by this class. Tests sharing the context keep the transport connection open until the context shuts down.

## Subfolders

None.
