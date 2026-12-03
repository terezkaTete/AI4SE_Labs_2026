# org

Test root for the `org` package tree of the `dragon-rider-rune-ward` module's Java tests (JUnit 4 with Spring). This folder has no test classes of its own. The tests live under `org/dragonrider/`.

## Files

- None directly in this folder.

## Subfolders

- `dragonrider/`: Test root for the `org.dragonrider` package tree. Contains `placeholder/` (`@DRAGONRIDERProperty` and `@DRAGONRIDERFeature` injection tests) and `runeward/` (`@Flip` and `DragonRider` feature toggle tests, post-processor tests). Look here for any test under `org.dragonrider`. See `dragonrider/AGENTS.md` for details.

## Dependencies

- Tests use `org.dragonrider.DragonRider`, the `org.dragonrider.spring` annotations, and `org.dragonrider.spring.namespace.DragonRiderNameSpaceConstants`.
- Spring context XML files are loaded via `classpath:` locations and must be under `src/test/resources`, not in this tree.

## Gotchas

- A missing Spring context XML prevents the test context from starting, so affected tests fail before any assertion runs.
- Subfolder-specific gotchas (`@Ignore`d tests in `runeward/`, and the `@ActiveProfiles("cglib")` setting in `cglib/`) are documented in `dragonrider/AGENTS.md` and the AGENTS.md files of its subfolders.
