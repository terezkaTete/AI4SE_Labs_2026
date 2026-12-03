# test

This folder holds the test sources and test fixtures for the `dragon-rider-rune-ward` module. It has no files of its own. Java test classes are under `java/`, and Spring XML contexts and the `dragon-rider-test.xml` config are under `resources/`.

## Files

- None directly in this folder.

## Subfolders

- `java/`: Root of the JUnit test sources. Contains `org/` (test classes, JUnit 4 with Spring) and `META-INF/`. Look here for any test class. See `java/AGENTS.md`.
- `resources/`: Spring XML application contexts and the `<dragon-rider>` config (`dragon-rider-test.xml`) loaded by tests through `classpath:`. Look here when a test context or fixture fails to load. See `resources/AGENTS.md`.

## Gotchas

- Read the `AGENTS.md` of the subfolder you work in, since it documents the module-specific gotchas (for example, `@Ignore`d tests and profile settings under `java/org/`).
- Test classes in `java/` use the `org.dragonrider` package name (no hyphen). The XML in `resources/` refers to `org.dragon-rider` names, which contain hyphens and are not legal Java identifiers. Verify that each referenced class exists under its exact name before relying on it.
- Test contexts are loaded from `classpath:` locations under `src/test/resources`. A missing XML file stops the context from starting, so the affected tests fail before any assertion runs.
- Maven compiles only `.java` files from `src/test/java`. Whether other files in this tree are packaged depends on the POM, which was not provided.
- Keep each `fileName` attribute in the context XML in sync with an existing file in `resources/`.
