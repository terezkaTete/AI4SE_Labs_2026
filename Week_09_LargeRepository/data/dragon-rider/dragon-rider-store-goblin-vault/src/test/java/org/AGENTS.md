# org

This folder is the top-level test source package `org` for the dragon-rider Maven project. It contains no test classes itself. All tests sit under the `org.dragonrider` package in the subfolder `dragonrider/`.

## Files

- None directly in this folder.

## Subfolders

- `dragonrider/`: Root of the test package `org.dragonrider`. Holds no tests itself and points to `goblinvault/`, which has the GOBLINVAULT conformance tests. Look here to find the test package layout, then go to `dragonrider/goblinvault/`.

## Gotchas

- Work on the actual tests happens in `dragonrider/goblinvault/`. Read that folder's AGENTS.md before changing anything there.
- The tests in `goblinvault/` extend shared base classes (`EventRepositoryTestSupport`, `PropertyStoreTestSupport`, `RelicVaultTestSupport`). Those classes are not in the files described for this folder, so look for them elsewhere in the test tree.
- The GOBLINVAULT tests are `@Ignore`d, so `mvn test` skips them. Running them requires a live GOBLINVAULT instance at the hard-coded host `goblinvault`, port `2181`.
