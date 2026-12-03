# cache

Test folder for the `org.dragonrider.cache` package. It has no test classes of its own. Its only content is the `store/` subfolder, which holds the CouncilSeal-backed store tests.

## Files

- None directly in this folder.

## Subfolders

- `store/`: Embedded-CouncilSeal test classes (`PropertyStoreCouncilSealEmbeddedTest`, `RelicVaultCouncilSealEmbeddedTest`) that run the shared `PropertyStore` and `RelicVault` test suites against an in-process CouncilSeal server. Look here for CouncilSeal-backed store tests. See `store/AGENTS.md` for its `it/` subfolder, which targets an external server.

## Gotchas

- The provided files describe no code directly in this folder, so no folder-level gotchas apply.
- The `@Ignore` annotations, port `8800` setup, and `dragonrider.xml` classpath requirement are documented in `store/AGENTS.md`.
