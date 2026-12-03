# dragonrider

Root test folder for the `org.dragonrider` package tree of the dragonrider-runeward module. It contains no test classes itself. The JUnit 4 tests live in the subfolders listed below.

## Files

- None directly in this folder.

## Subfolders

- `placeholder/`: Spring-driven test for placeholder resolution (`@DRAGONRIDERProperty`, `@DRAGONRIDERFeature`) with `applicationContext-dragonrider-placeholder.xml`. Look here for property and feature injection tests.
- `runeward/`: Spring-backed tests for `@Flip` feature switching and `DragonRider` feature toggles, with the `cglib/`, `tag/`, and `test/` subfolders. Look here for `@Flip` and post-processor tests.

## Dependencies

- Tests in the subfolders use `org.dragonrider.DragonRider`, the `org.dragonrider.spring` annotations, and `org.dragonrider.spring.namespace.DragonRiderNameSpaceConstants`.
- The Spring context XML files are loaded with `classpath:` locations. They are not in this tree and must be on the test classpath (under `src/test/resources`).

## Gotchas

- A missing Spring context XML stops the test context from starting, so the affected tests fail before any assertion runs.
- Each subfolder's AGENTS.md lists its own gotchas, including `@Ignore`d tests in `runeward/` and the `@ActiveProfiles("cglib")` setting in `cglib/`.
