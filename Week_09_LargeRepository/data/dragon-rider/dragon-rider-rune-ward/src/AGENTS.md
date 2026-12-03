# src

This folder is the `src` root of the `dragon-rider-rune-ward` Maven module. It holds no files of its own and splits the module into production sources (`main/`) and test sources and fixtures (`test/`).

## Files

- None directly in this folder.

## Subfolders

- `main/`: Production code and classpath resources. Holds the `runeward` feature-flipping classes and `spring` XML namespace and injection code under `java/org/dragonrider/`, plus `resources/` with the `springns` XSD and `META-INF/` mappings. Look here for any runtime or configuration change. See `main/AGENTS.md`.
- `test/`: JUnit test sources and Spring test fixtures. Holds test classes under `java/` and XML contexts such as `dragon-rider-test.xml` under `resources/`. Look here when a test or test context fails. See `test/AGENTS.md`.

## Gotchas

- Read the `AGENTS.md` of the subfolder you work in before editing. Module-specific rules are documented there, not here.
- Production and test code are separate trees. Put production classes under `main/java/org/dragonrider/` and test classes under `test/java/`.
- Java code uses the package `org.dragonrider`. The XML files refer to `org.dragon-rider` names, which contain hyphens and are not legal Java identifiers. Confirm that each referenced class exists under its exact Java name.
- Spring contexts need a `DragonRider` bean with id `dragonrider`, and `FeatureAdvisor` needs an `ApplicationContext` bean. Missing beans surface when the context loads, not at build time.
- Maven compiles only `.java` files under `src/test/java`. Whether other test resources are packaged depends on the POM, which was not provided.
