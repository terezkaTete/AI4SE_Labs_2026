# test

Test root of the `dragon-rider-store-goblin-vault` module (`src/test`). This folder has no files of its own. The Java test sources and the test fixtures are in the subfolders below.

## Files

- None directly in this folder.

## Subfolders

- `java/`: Java test source root (`src/test/java`). It has no test classes itself. The tests live in the `org.dragonrider` package tree, starting at `java/org/dragonrider/`. Read it to find the package layout, then go to `org/dragonrider/goblinvault/` for the GOBLINVAULT tests.
- `resources/`: Test fixtures. `dragon-rider.xml` is the DragonRider feature/property configuration fixture, and `goblin-vault-site.xml` is the Goblin Vault Hadoop-style configuration fixture. Read it when a test loads these files or when you change their values.

## Gotchas

- Test classes are not in this folder. Look in `java/` for Java tests and in `resources/` for fixtures.
- The GOBLINVAULT tests are annotated `@Ignore`, so `mvn test` skips them. Running them requires a live GOBLINVAULT instance at the hard-coded host `goblinvault`, port `2181`.
- The fixture values in `resources/` are test data, not defaults. Do not change them to match production settings without updating the tests that read them.
- `dragon-rider.xml` references its XSD by a relative path (`../../main/resources/dragon-rider-1.4.0.xsd`). Moving the fixture or the schema breaks schema validation.
- `goblin-vault-site.xml` sets `goblin-vault.zookeeper.quorum` to a fixed IP (`192.168.80.166`). Tests that need a live ZooKeeper must override it.
