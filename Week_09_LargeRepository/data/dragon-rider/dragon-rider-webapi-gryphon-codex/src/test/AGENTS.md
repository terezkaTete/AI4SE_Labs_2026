# test

Test sources and test configuration for the `dragon-rider-webapi-gryphon-codex` module (`src/test`). This folder has no files of its own. It splits the tests into Java test classes under `java/` and the Spring and feature-flag configuration they use under `resources/`.

## Files

None directly in this folder.

## Subfolders

- `java/`: Root of the test source tree (`src/test/java`). It contains only the `org/` package prefix, which leads to the `org.dragonrider` tests. Look here for any Java test class. See `java/AGENTS.md`.
- `resources/`: Test and sample configuration. It holds the Spring XML contexts (`spring-context.xml`, `test-WebApi-context.xml`) and the feature-flag file `dragon-rider.xml`. Look here for test wiring or feature-flag data. See `resources/AGENTS.md`.

## Gotchas

- Do not add test classes directly to this folder. Place each one under `java/` in the directory that matches its `package` declaration.
- Check the `package` line of a test file before locating a class by its path, because the two can differ (see `java/AGENTS.md`).
- Bean IDs such as `dragon-rider.store` must stay consistent across the XML contexts in `resources/`. `DragonRider` and `RelicVaultResource` both depend on that name.
- Feature definitions in `resources/dragon-rider.xml` are static test data. Changing `enable` or strategy params changes test behavior without any code change.
- Keep the Apache License 2.0 `#%L` header in new test files, as the existing tests do.
