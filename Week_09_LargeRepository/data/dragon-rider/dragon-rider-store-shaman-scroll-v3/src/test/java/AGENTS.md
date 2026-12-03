# java

Root of the test sources for the `dragon-rider-store-shaman-scroll-v3` module (`src/test/java`). This folder holds no classes or files directly. All test packages live under `org/`.

## Files

- None directly in this folder.

## Subfolders

- `org/`: Top-level test package folder (`org`), which contains no classes itself. All test code is under `org/dragonrider/`. Look here to find the package path for new tests. See `org/AGENTS.md`.

## Gotchas

- Test sources use JUnit 4 and Fongo (`com.github.fakemongo.junit.FongoRule`), as noted in `org/AGENTS.md`. Check the build setup before adding JUnit 5 tests that depend on JUnit 4 rules.
- Store tests need `test-dragonrider-features.xml` and `dragonrider.xml` on the test classpath, or store setup fails.
