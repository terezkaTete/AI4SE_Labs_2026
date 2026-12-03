# org

This folder is the top-level package container for the `dragon-rider-core` test sources under `org/`. It holds no test classes or helpers of its own, so the actual test code lives in the subfolder below.

## Files

None. This folder contains no source or config files directly.

## Subfolders

- `dragonrider/`: Package container for the `org.dragonrider` test sources, with no source files of its own. Read `dragonrider/AGENTS.md` and its subfolders (`lab/`, `test/`) for the actual tests and helpers, such as `ConditionalProperty`, `PropertyEvaluationStrategy`, `AbstractDragonRiderTest`, and `AssertDragonRider`.

## Notes

- Nothing in this folder is instantiated, configured, or run directly. Any test classes are in the subfolders.
- Add new test packages under `dragonrider/` rather than directly here, so they follow the existing `org.dragonrider` layout.
