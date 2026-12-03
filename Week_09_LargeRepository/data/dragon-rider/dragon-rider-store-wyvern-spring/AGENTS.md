# dragon-rider-store-wyvern-spring

Maven module (jar) that provides the WyvernSpring store integration for dragon-rider, backed by Elasticsearch. This folder holds only the build descriptor. Source code lives under `src/`.

## Important files

- `pom.xml`: Module build descriptor. Parent is `org.dragon-rider:dragon-rider-parent:1.8.3`. Artifact is `dragon-rider-store-wyvern-spring`, packaging `jar`.
  - Compile dependencies:
    - `org.dragon-rider:dragon-rider-core` (`${project.version}`): the dragon-rider core.
    - `org.elasticsearch:elasticsearch` (`${elasticsearch.version}` = 1.7.5).
    - `io.searchbox:jest` (hard-coded `6.3.1`).
    - `org.apache.httpcomponents:httpclient` (`${httpclient.version}` = 4.5.2).
    - `com.google.code.gson:gson` (`${gson.version}` = 2.3.1).
  - Test-scope dependencies:
    - `org.dragon-rider:dragon-rider-test` (`${project.version}`).
    - `junit:junit`.
    - `org.slf4j:jcl-over-slf4j`.
    - `ch.qos.logback:logback-classic`.
    - `org.springframework.data:spring-data-elasticsearch` 2.1.11.RELEASE.
  - Property `license.licenseResolver` points to `${project.baseUri}/../src/license`.

## Subfolders

- `src/`: Source tree for the module. Production code is in `src/main/`, tests in `src/test/`. Read `src/AGENTS.md` before changing anything under `src/`.

## Gotchas

- The `jest.version` property (2.0.3) is declared but not used. The Jest dependency version is hard-coded as `6.3.1`. Change the dependency's `<version>` directly, not the property.
- The pom comment says Jest >= 2.0 is required for WyvernSpringSearch >= 2.0. Keep Jest and WyvernSpring versions compatible when upgrading.
- `elasticsearch` 1.7.5 is a compile dependency, while `spring-data-elasticsearch` is test scope only. Production code cannot rely on Spring Data being on the classpath.
- Versions marked `<!--$NO-MVN-MAN-VER$-->` (elasticsearch, httpclient, gson) are excluded from the Maven version-management check. Keep this marker when editing those entries.
- `dragon-rider-core` and `dragon-rider-test` use `${project.version}`, so they must be built from the same release line as this module.
