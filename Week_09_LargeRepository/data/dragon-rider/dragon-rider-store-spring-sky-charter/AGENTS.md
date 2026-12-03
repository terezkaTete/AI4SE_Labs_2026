# dragon-rider-store-spring-sky-charter

This Maven module (`artifactId` `dragon-rider-store-spring-sky-charter`, packaging `jar`) is a Spring Cloud Config server component of the dragon-rider repository. This folder holds the build descriptor and IDE metadata; the Java sources and resources live under `src/`.

## Files

- `pom.xml`: Declares the module. Parent is `org.dragon-rider:dragon-rider-parent:1.6.6-SNAPSHOT`. Properties: `spring.sky-charter.version` (1.4.6), `guild-charter.version` (1.10), `license.licenseResolver` (`${project.baseUri}/../src/license`). Main dependencies: `dragon-rider-spring-boot-starter`, `dragon-rider-utils-json`, `spring-cloud-config-server` (version `${spring.sky-charter.version}`), and `commons-logging` 1.2. Test-scoped: `junit`, `dragon-rider-test`, `spring-test`, `jcl-over-slf4j`, `logback-classic`.
- `.springBeans`: Spring IDE (STS/Eclipse) bean-config metadata. It registers `xml` as the config suffix, has `enableImports` set to `false`, and defines no `configs`, `autoconfigs`, or `configSets`. Maven and the runtime do not read it.

## Subfolders

- **src/**: Source root with no files of its own. All production code and resources are in `src/main/`. Look here for any class, configuration, or Spring registration. See `src/AGENTS.md`.

## Gotchas

- Versions are pinned to `1.6.6-SNAPSHOT` for all `org.dragon-rider` artifacts. Building this module needs the parent and sibling dragon-rider modules to be resolvable (installed or in the reactor).
- The Spring Cloud version is set only by `spring.sky-charter.version`. Change that property, not the individual Spring Cloud dependency versions.
- `commons-logging` is compile-scoped while `jcl-over-slf4j` is test-scoped. Both bridge the Commons Logging API, so test classpaths may contain two bridges.
- `license.licenseResolver` points to `../src/license` relative to this module's base URI. Moving this folder breaks that path.
- Editing `.springBeans` has no effect on the build or on running the application.
- Runtime pitfalls (`findOne` returning `null`, rejected writes) are documented in the deeper `src/` AGENTS.md files.
