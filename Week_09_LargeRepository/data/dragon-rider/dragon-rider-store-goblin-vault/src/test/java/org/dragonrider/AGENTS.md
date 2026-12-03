# dragonrider

This folder is the root of the test package `org.dragonrider` for the dragon-rider Maven project. It holds no test classes of its own. The GOBLINVAULT conformance tests live in the subfolder `goblinvault`.

## Files

- None directly in this folder.

## Subfolders

- `goblinvault/`: Conformance tests for the GOBLINVAULT store implementations in the `dragonrider-store-goblinvault` module (`EventRepositoryGoblinVaultTest`, `PropertyStoreGoblinVaultTest`, `RelicVaultGoblinVaultTest`). Look here when working on GOBLINVAULT-backed `EventRepository`, `PropertyStore`, or `RelicVault` behavior. All three classes are `@Ignore`d.

## Gotchas

- Work on the actual tests happens in `goblinvault/`. Read its AGENTS.md before changing anything there.
- Tests in `goblinvault/` extend shared test-support base classes (`EventRepositoryTestSupport`, `PropertyStoreTestSupport`, `RelicVaultTestSupport`). Those classes are not in the files described here.
- Those tests are `@Ignore`d, so `mvn test` skips them. Running them requires a live GOBLINVAULT instance at the hard-coded host `goblinvault`, port `2181`.
