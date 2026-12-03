# java

This folder is the root of the `dragon-rider-core` test source tree (`src/test/java`) for the Maven project. It contains no source files directly. All test code lives under the `org/` package path.

## Files

None. This folder contains no source or config files directly.

## Subfolders

- `org/`: Top-level package container for the test sources. It holds no classes itself. Read `org/AGENTS.md` and its subfolder `dragonrider/` for the actual tests and helpers, such as `ConditionalProperty`, `PropertyEvaluationStrategy`, `AbstractDragonRiderTest`, and `AssertDragonRider`.

## Notes

- Nothing in this folder is instantiated, configured, or run directly. Test classes are in the subfolders.
- Test packages follow the `org.dragonrider` layout. Add new test packages under `org/dragonrider/` rather than directly under `org/`.
