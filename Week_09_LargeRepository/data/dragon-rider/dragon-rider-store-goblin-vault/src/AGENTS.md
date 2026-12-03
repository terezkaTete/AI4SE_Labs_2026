# src

`src` is the source root of the `dragon-rider-store-goblin-vault` module, a multi-module Maven Java project. It holds no files directly. Production code is under `main/` and test code and fixtures are under `test/`.

## Files

- None directly in this folder.

## Subfolders

- `main/`: Main source tree. Production Java code is in `main/java/` (`org.dragonrider` store code, including `GoblinVaultConnection` and `GoblinVaultConstants` under `org/dragonrider/goblinvault/`). `main/resources/` contains `dragon-rider-1.4.0.xsd`. Look here for production code. Start with `main/AGENTS.md`.
- `test/`: Test root. Java tests are in `test/java/org/dragonrider/` (GOBLINVAULT tests in `goblinvault/`). Fixtures are in `test/resources/`: `dragon-rider.xml` and `goblin-vault-site.xml`. Look here for tests and test data. Start with `test/AGENTS.md`.

## Gotchas

- Nothing in this folder is compiled or tested directly. Navigate through the subfolders. Read order for production code: `main/AGENTS.md`, then `main/java/AGENTS.md`, `main/java/org/AGENTS.md`, and `main/java/org/dragonrider/AGENTS.md`.
- Both trees use the `org.dragonrider` package layout, so look for matching packages when you move between code and tests.
- GOBLINVAULT tests are `@Ignore`d, so `mvn test` skips them. Running them requires a live instance at host `goblinvault`, port `2181`.
- `test/resources/goblin-vault-site.xml` hard-codes `goblin-vault.zookeeper.quorum` to `192.168.80.166`. Tests that need a live ZooKeeper must override this value.
- `test/resources/dragon-rider.xml` references the XSD by relative path (`../../main/resources/dragon-rider-1.4.0.xsd`). Keep the `test/` and `main/` layout intact, or schema validation breaks.
