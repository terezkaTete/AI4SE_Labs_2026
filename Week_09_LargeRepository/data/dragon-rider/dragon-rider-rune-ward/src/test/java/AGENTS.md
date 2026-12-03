# java

Root of the Java test sources for the `dragon-rider-rune-ward` module. This folder has no Java files of its own. All test classes live under the `org` package tree, and a small `META-INF` folder sits beside it.

## Files

- None directly in this folder.

## Subfolders

- `META-INF/`: Holds a single 36-byte `MANIFEST.MF`. Its contents were not provided, so check the file directly before relying on it. See `META-INF/AGENTS.md`.
- `org/`: Test root for the `org` package tree (JUnit 4 with Spring). It has no test classes of its own. The tests live under `org/dragonrider/`. Look here for any test in the `org` package. See `org/AGENTS.md`.

## Dependencies

- Tests under `org/dragonrider/` use `org.dragonrider.DragonRider`, the `org.dragonrider.spring` annotations, and `org.dragonrider.spring.namespace.DragonRiderNameSpaceConstants`.
- Spring context XML files are loaded through `classpath:` locations and must be placed under `src/test/resources`, not in this source tree.

## Gotchas

- Maven compiles only `.java` files from `src/test/java`. Whether `META-INF/MANIFEST.MF` is packaged into any JAR depends on the POM, which was not provided.
- A missing Spring context XML stops the test context from starting, so affected tests fail before any assertion runs.
- Subfolder-specific gotchas are documented in `org/AGENTS.md` and `org/dragonrider/AGENTS.md`. These include the `@Ignore`d tests in `runeward/` and the `@ActiveProfiles("cglib")` setting in `cglib/`.
