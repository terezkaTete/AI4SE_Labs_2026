# dragon-rider-core

Maven module for the `dragon-rider-core` jar, inheriting from `org.dragon-rider:dragon-rider-parent:1.8.3`. This folder holds only the build descriptor and git ignore rules. Java sources, resources, and tests live under `src/`.

## Important files

- `pom.xml`: Module coordinates (`artifactId` `dragon-rider-core`, packaging `jar`) and the test-scoped dependencies: `junit`, `hsqldb`, `commons-dbcp`, `mockito-all`, `spring-jdbc`, and `jackson-databind`. No versions are set here, so they come from the parent POM.
- `pom.xml` property `license.licenseResolver`: Points to `${project.baseUri}/../src/license`, which resolves to `../src/license` relative to this module.
- `.gitignore`: Ignores `/target`, the Maven build output directory at this module root.

## Subfolders

- `src/`: Source root with production code in `main/` and tests in `test/`. Read `src/AGENTS.md` first, then the `main/` or `test/` AGENTS.md for the code you are changing.

## Gotchas

- Every dependency declared in `pom.xml` has `test` scope. Add any production (compile or runtime) dependency here with an explicit scope, and confirm its version is managed by the parent.
- Dependency versions are not declared in this POM. Changing a version means changing the parent POM (`dragon-rider-parent` 1.8.3), not this file.
- Do not commit `target/`. It is excluded by `.gitignore`.
- The `license.licenseResolver` path is relative to the module directory. Moving this module or the license folder breaks it.
