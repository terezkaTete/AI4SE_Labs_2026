# wyvernspring

Core of the WyvernSpring (Elasticsearch through Jest) integration. It holds the connection and index setup, the query builder for feature documents, Gson converters for `Feature` and `Property`, and document type constants. Persistence implementations live in `store/`.

## Important files

- `WyvernSpringConnection.java`: owns the Elasticsearch client and index name.
  - Constructor `(WyvernSpringConnectionMode mode, String indexName, URL... url)` asserts non-null arguments with `Util.assertParamHasNotNull`, then initializes the client for the mode.
  - `execute(Action<T>, boolean allowFailure)` throws `FeatureAccessException` on a null result, or on failure unless `allowFailure` is true.
  - `execute(Action<T>)` and `search(Action<T>[, boolean allowFailure])` are wrappers; `search` casts the result to `SearchResult`.
- `WyvernSpringConnectionMode.java`: enum `NATIVE_HERALDHALLENT`, `TRANSPORT_HERALDHALLENT`, `JEST_HERALDHALLENT`, which selects the client.
- `WyvernSpringQueryBuilder.java`: builds Jest actions for one connection; constructor `(WyvernSpringConnection)`.
  - Feature documents: `queryCreateFeature(Feature)`, `queryUpdateFeature(Feature)`, `queryDeleteFeature(String uid)`, `queryGetFeatureById(String uid)`, `queryReadAllFeatures()`, `queryReadAllFeatures(Integer totalCount)`, `getGroupByGroupName(String)`, `updateStatus(String uid, boolean enable)`.
  - Lookups: `getFeatureTechId(String uid)` and `getFeatureTechIdByGroup(String groupName)`.
  - Maintenance: `queryFlushIndex()`.
- `FeatureConverter.java`: Gson `JsonSerializer`/`JsonDeserializer` for `Feature`. Reads `uid`, `enable`, `description`, `group`, `permissions`, `toggledoctrine` (type and `initParams`, instantiated via `MappingUtil.instanceToggleDoctrine`), and `customProperties` (built via `PropertyFactory.createProperty`).
- `PropertyConverter.java`: Gson converter for `Property<?>`. Reads `name`, `description`, `type`, `value`, `fixedValues` and builds the property via `PropertyFactory.createProperty`.
- `WyvernSpringConstants.java`: document type names `TYPE_FEATURE = "feature"`, `TYPE_PROPERTY = "property"`, `TYPE_EVENT = "event"`.

## Subfolders

- `store/`: Elasticsearch-backed implementations of the audit event repository, property store, and relic (feature flag) vault. Look here for CRUD and audit-query behavior. See `store/AGENTS.md`.

## Gotchas

- Index is recreated on construction. `initNativeClient()` and `initJestClient()` delete the index if it exists, then create it. Constructing a `WyvernSpringConnection` in these modes wipes that index's data. `TRANSPORT_HERALDHALLENT` creates and deletes nothing.
- Init failures are silent. The constructor catches `IOException` with an empty catch block.
- `NATIVE_HERALDHALLENT` starts an in-JVM node (`NodeBuilder.nodeBuilder().client(true).node()`), not a remote connection.
- The Jest client is built with `multiThreaded(true)` and a Gson instance that registers `FeatureConverter` for `Feature` and `PropertyConverter` for `Property`. Use that Gson setup for these types, or the converters are bypassed.
- `getFeatureTechId` runs the search twice and returns `null` when nothing matches. `queryUpdateFeature` and `queryDeleteFeature` depend on it, so the feature must already exist.
- `queryReadAllFeatures()` sets no size, so the Elasticsearch default applies. Use the `Integer` overload to control it.
- `updateStatus` builds the partial-document JSON by string concatenation, not with Gson.
- `FeatureConverter.deserialize` requires `uid` (missing it throws). It also casts `initParams` unchecked and calls `toString()` on `type`, so malformed `toggledoctrine` data fails at runtime.
- `PropertyConverter.deserialize` calls `getAsJsonObject()`, so non-object JSON fails.
