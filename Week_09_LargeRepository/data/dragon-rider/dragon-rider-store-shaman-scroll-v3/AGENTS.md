# dragon-rider-store-shaman-scroll-v3

Maven module (`jar`) for the dragon-rider store's Shaman Scroll feature, with a MongoDB backend. This folder holds only the build descriptor and ignore rules. The Java sources are in `src/`.

## Files

- `pom.xml`: Module descriptor. `artifactId` and `name` are `dragon-rider-store-shaman-scroll-v3`. Parent is `org.dragon-rider:dragon-rider-parent:1.8.3`. Sets the property `license.licenseResolver` to `${project.baseUri}/../src/license`.
- `.gitignore`: Ignores `/bin` (build output at the module root).

## Dependencies (from `pom.xml`)

- `org.dragon-rider:dragon-rider-core` (version `${project.version}`): compile scope. Core framework this module builds on.
- `org.mongodb:mongo-java-driver:3.2.2`: `provided` scope. The version is deliberately not managed by the parent. The runtime must supply the driver.
- Test scope only:
  - `org.dragon-rider:dragon-rider-test` (version `${project.version}`)
  - `junit:junit`
  - `com.github.fakemongo:fongo:2.0.6`, an in-memory MongoDB stand-in for tests
  - `org.springframework:spring-test`
  - `ch.qos.logback:logback-classic` and `org.slf4j:jcl-over-slf4j`

## Subfolders

- `src/`: Source root. Holds no files itself. Production code is under `src/main/`, tests under `src/test/`. See `src/AGENTS.md` for the package layout, the `ShamanScrollConstants` class, and test resource requirements.

## Gotchas

- Because `mongo-java-driver` is `provided`, it is not packaged in this jar. Anything that runs this module outside a container that supplies the driver will fail at MongoDB access.
- Tests run against Fongo, not a real MongoDB server. Behavior that depends on a real server (for example, driver-specific features outside Fongo's support) may differ from production.
- The parent pins the dependency versions, but the MongoDB driver version is fixed here at `3.2.2`. Upgrading the parent does not change it.
- Tests depend on configuration files that are not in this module. See `src/AGENTS.md` for the details.
