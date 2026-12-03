# dragon-rider-rune-ward

This folder is the root of the `dragon-rider-rune-ward` Maven jar module. It holds only the build descriptor (`pom.xml`) and `.gitignore`. The module's Java and resource code lives under `src/`.

## Files

- `pom.xml`: Maven descriptor for artifact `org.dragon-rider:dragon-rider-rune-ward`, packaging `jar`. Inherits from `org.dragon-rider:dragon-rider-parent:1.8.3`, so plugin and dependency versions come from the parent.
  - Overrides property `license.licenseResolver` to `${project.baseUri}/../src/license`, which points outside this module, at the repository-level `src/license`.
  - Compile dependencies: `dragon-rider-core` (version `${project.version}`), `slf4j-api`, `spring-context`.
  - Test-scope dependencies: `spring-test`, `dragon-rider-test` (version `${project.version}`), `spring-aspects`.
- `.gitignore`: ignores `/target/` (Maven build output in this folder).

## Subfolders

- `src/`: Module source root. Holds `main/` (production code, Spring XML namespace, and resources) and `test/` (JUnit tests and Spring test contexts). Look here for any code, configuration, or test change. See `src/AGENTS.md`.

## Gotchas

- `dragon-rider-core` and `dragon-rider-test` use `${project.version}`. Build them at the same version as this module, or the reactor build will fail to resolve them.
- Test code depends on `dragon-rider-test`, `spring-test`, and `spring-aspects` at test scope only. Do not reference these classes from `src/main`.
- The license resolver path is relative to `${project.baseUri}`. Moving this module breaks the license check unless the path is updated.
- Build output goes to `target/`, which is git-ignored. Do not commit it.
- This folder has no Java sources of its own. Make code changes under `src/`, and read `src/AGENTS.md` and its subfolder files first.
