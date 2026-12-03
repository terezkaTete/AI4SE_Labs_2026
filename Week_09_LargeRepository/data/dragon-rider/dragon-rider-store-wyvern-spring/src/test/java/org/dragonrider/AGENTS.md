# dragonrider

Test sources for the `org.dragonrider` package in the `dragon-rider-store-wyvern-spring` module. This folder has no test classes of its own. Its only content is the `wyvernspring` subtree, which holds the WyvernSpring store tests and their embedded Elasticsearch setup.

## Files

None directly in this folder.

## Subfolders

- `wyvernspring/`: Test sources for the `wyvernspring` store module (`org.dragonrider.wyvernspring`). Read its AGENTS.md for the classes, configuration, and gotchas. Start here when working on any WyvernSpring store test.
  - `configuration/`: Test-scope Spring `@Configuration` (`ESConfigurationTest`) that defines the `TransportClient` and `ElasticsearchTemplate` beans. Look here when Elasticsearch beans or the `elasticsearch.host` and `elasticsearch.ports` properties fail in tests.
  - `server/`: `EmbeddedWyvernSpringServer` builder that starts a local-only Elasticsearch `Node` for tests. Look here when changing the cluster name, data directory, or node startup.
  - `store/`: Integration tests for the event repository, property store, and relic vault (`*WyvernSpringTest`), all `@Ignore`d by default. Look here when running or enabling the store tests.

## Gotchas

- Everything under this folder is test scope and is not part of the main application context.
- The `store/` test classes are `@Ignore`d and are skipped until the annotation is removed.
- The store tests connect to a hard-coded `http://localhost:9200`, not to the embedded node's settings. Keep the two in sync by hand.
- Each store test class starts its own embedded node with its own cluster name and `TemporaryFolder`. Do not point two classes at the same data path.
- Nothing here is thread-safe. Each test class manages its node lifecycle in `@BeforeClass` and `@AfterClass`.
