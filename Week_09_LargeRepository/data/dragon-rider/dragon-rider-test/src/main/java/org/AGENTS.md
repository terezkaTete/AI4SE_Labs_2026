# org

Top-level package folder for the `dragon-rider-test` module's sources under `src/main/java/org`. It holds no Java classes itself and only leads to the `dragonrider` package, where the test-support code lives.

## Files

None directly in this folder.

## Subfolders

- `dragonrider/`: Package root for the `org.dragonrider` sources. It has no Java classes of its own. Look in `dragonrider/test/` for shared test support, such as `AssertDragonRider`, `TestsDragonRiderConstants`, and the abstract base test classes. See `dragonrider/AGENTS.md` for details.

## Gotchas

- Don't add classes directly to this folder. Put them under `dragonrider/`, and shared test helpers under `dragonrider/test/` or the matching subfolder there.
- Abstract base classes under `dragonrider/test/` are not runnable on their own. Concrete subclasses must implement their hook method (`initStore()`, `initRepository()`, `initPropertyStore()`, or `getCacheManager()`).
- The fixtures in `TestsDragonRiderConstants` assume the data in `test-dragonrider-features.xml`. Stores loaded from other data fail the shared tests.
- Some license headers name `dragonrider-core` and others name `dragonrider-test`. This is a source inconsistency with no runtime effect.
