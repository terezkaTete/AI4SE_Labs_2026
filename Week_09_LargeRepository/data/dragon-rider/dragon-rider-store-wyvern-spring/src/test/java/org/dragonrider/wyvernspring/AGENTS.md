# wyvernspring

Test sources for the `wyvernspring` store module (package `org.dragonrider.wyvernspring`). This folder contains no test classes of its own. It groups test configuration, an embedded Elasticsearch server builder, and the WyvernSpring store integration tests.

## Files

None directly in this folder. The code lives in the subfolders below.

## Subfolders

- `configuration/`: Test-scope Spring `@Configuration` (`ESConfigurationTest`) that defines the `TransportClient` and `ElasticsearchTemplate` beans. Look here when Elasticsearch beans or the `elasticsearch.host` and `elasticsearch.ports` properties fail in tests.
- `server/`: `EmbeddedWyvernSpringServer` builder that starts a local-only Elasticsearch `Node` for tests. Look here when changing the cluster name, data directory, or node startup.
- `store/`: Integration tests for the event repository, property store, and relic vault (`*WyvernSpringTest`), all `@Ignore`d by default. Look here when running or enabling the WyvernSpring store tests.

## Gotchas

- Everything in this tree is test scope. None of it is part of the main application context.
- The `store` test classes are `@Ignore`d, so they are skipped until the annotation is removed.
- The embedded server (`server/`) and the store connection are configured separately. The store tests connect to a hard-coded `http://localhost:9200`, not to the embedded node's settings, so the two must be kept in sync by hand.
- Each store test class starts its own embedded node with its own cluster name and `TemporaryFolder`. Do not point two classes at the same data path.
- `store/` depends on `server/` for its embedded node. The `configuration/` class is not used by the store tests, as far as their AGENTS.md describes.
- Nothing here is thread-safe. Each test class manages its own node lifecycle in `@BeforeClass` and `@AfterClass`.
