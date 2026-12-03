# java

Java source root for the `dragon-rider-test` module's main sources (`src/main/java`). This folder contains no Java files of its own. All code sits under the `org` package.

## Files

None directly in this folder.

## Subfolders

- `org/`: Top-level package folder that contains only the `dragonrider/` package. Look there for the module's Java sources. See `org/AGENTS.md`.

## Gotchas

- Don't add Java files directly to this folder. Place them in the package tree under `org/dragonrider/`, and place shared test helpers under `org/dragonrider/test/`.
- Under `org/dragonrider/test/`, the abstract base test classes can't run on their own. Concrete subclasses must implement their hook method (`initStore()`, `initRepository()`, `initPropertyStore()`, or `getCacheManager()`).
- The fixtures in `TestsDragonRiderConstants` assume the data in `test-dragonrider-features.xml`. Stores loaded with other data fail the shared tests.
- Some license headers name `dragonrider-core` and others name `dragonrider-test`. This is a source inconsistency with no runtime effect.
