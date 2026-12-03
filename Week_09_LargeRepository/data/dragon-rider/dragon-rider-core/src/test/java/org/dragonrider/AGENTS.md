# dragonrider

This folder is a package-level container for the `dragonrider-core` test sources under `org/dragonrider`. It has no source files of its own, so look in the subfolders below for the actual tests and helpers.

## Subfolders

- `lab/`: Core abstractions for evaluating conditional properties (feature flipping): `ConditionalProperty`, `PropertyEvaluationStrategy`, and `PropertyExecutionContext`. Read it when changing property evaluation or the `RelicVaultOverPropertyStore` adapter.
- `test/`: Root JUnit 4 test sources (package `org.dragonrider.test`), including the abstract base `AbstractDragonRiderTest`, the `AssertDragonRider` helper, `TestConstantsDragonRider`, and the top-level `DragonRider` and `Feature` tests. Read it when writing or changing shared test fixtures, or the core `DragonRider` tests. Its own subfolders (`audit/`, `cache/`, `parser/`, `property/`, `security/`, `store/`, `strategy/`, `utils/`, `web/`) are documented in `test/AGENTS.md`.
