# dragonhoard

Test sources for the DragonHoard store integration, under `org.dragonrider.dragonhoard`. This folder has no test classes of its own. Its only content is the `store/` subfolder, and the tests there are currently disabled.

## Files

None directly in this folder.

## Subfolders

- `store/`: Skeleton tests for the DragonHoard-backed stores (`EventStoreDragonHoardTest`, `PropertyStoreDragonHoardTest`, `RelicVaultDragonHoardTest`). Look here when working on DragonHoard store tests. See `store/AGENTS.md` for the class list and the commented-out setup.

## Gotchas

- Nothing in this folder runs DragonHoard-backed tests. Under `store/`, `PropertyStoreDragonHoardTest` is `@Ignore`d at class level, and the setup in the other two classes is inside block comments.
- A passing `mvn test` here does not show that `EventStoreDragonHoard`, `PropertyStoreDragonHoard` or `RelicVaultDragonHoard` work.
- Re-enabling the commented setup needs Testcontainers imports (`GenericContainer`, `Wait`, `WaitingConsumer`, `STDOUT`, `STDERR`). The only imports present are `PropertyStore` and `org.junit.Ignore`.
- The commented setup expects the `dragonhoard:latest` container image on port `5984`, with `DRAGONHOARD_USER` and `DRAGONHOARD_PASSWORD` set to `dragonrider`.
- `RelicVaultDragonHoardTest` expects a `test-dragonrider-features.xml` resource, which is not in this folder tree.
- `EventStoreDragonHoardTest` has `@Ignore`d overrides that only print "Not Supported", so those behaviours are not tested for DragonHoard.
