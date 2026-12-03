# src

Source root of the `dragon-rider-store-shaman-scroll-v3` Maven module. It holds no files directly. Production code is under `main/` and tests are under `test/`, following the standard Maven layout.

## Files

- None directly in this folder.

## Subfolders

- `main/`: Production sources and the `org.dragonrider` package tree, including the MongoDB backend in `main/java/org/dragonrider/mongo/`. Look here for any production class. See `main/AGENTS.md`.
- `test/`: JUnit test sources (`test/java/`) and test input XML (`test/resources/`, currently `dragon-rider.xml`). Look here for tests or feature configuration used in tests. See `test/AGENTS.md`.

## Gotchas

- Nothing in this folder is compiled on its own. Add code under `main/java/` or `test/java/` in directories matching the package name.
- Don't place classes or resources directly in `src/`. Maven does not read them from this level.
- Changing the values in `ShamanScrollConstants` (in `main/java/org/dragonrider/mongo/`) changes the MongoDB database, collection, and field names the store uses. See `main/AGENTS.md`.
- Tests need `test-dragonrider-features.xml` and `dragonrider.xml` on the test classpath. Neither is in `test/resources/`, so they must come from elsewhere. See `test/AGENTS.md`.
