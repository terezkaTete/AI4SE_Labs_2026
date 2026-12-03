# dragon-rider (repository root)

This folder is the root of the dragon-rider multi-module Maven project, which implements feature flipping (feature toggles) for Java. Its `pom.xml` is the parent POM (`org.dragon-rider:dragon-rider-parent:1.8.3`, packaging `pom`) that sets shared versions and plugin configuration for every module.

## Important files

- `pom.xml`: Parent POM. Defines coordinates, SCM (tag `1.8.3`), Apache 2 license, and the `<properties>` block. Maven properties hold the versions of dependencies and plugins, and modules reference them. The excerpt provided ends before the `<modules>` and `<dependencyManagement>` sections, so those are not documented here.
- `pom.xml` properties:
  - `maven.compiler.source` and `maven.compiler.target` are `1.8`. `encoding` and `project.build.sourceEncoding` are `UTF-8`.
  - `license.licenseResolver` is `${project.baseUri}src/license`. This has no `/` before `src`, unlike the module POMs, which use `${project.baseUri}/../src/license`.
  - Dependency versions are set as `version.*` properties, for example `version.spring` (4.3.25.RELEASE), `version.junit` (4.12), `version.mockito` (1.9.5), `version.slf4j` (1.7.22), `version.logback` (1.1.11), and `version.httpclient` (4.5.5).
  - Plugin versions are set as `version.maven.plugin.*`, for example `version.maven.plugin.compiler` (3.3), `version.maven.plugin.surefire` (2.7.2), and `version.maven.plugin.failsafe` (2.18.1).
  - `jetty.version` (9.4.18.v20190429), `cucumber.version` (1.2.4), and `assertj.version` (3.2.0) are also set here.
  - `github.login` is an empty property.
- `.java-version`: Contains `1.8.0.162`, a JDK version hint for developers. Maven does not read it. The compiler level comes from the `maven.compiler.*` properties.

## Subfolders

- `src/`: Source root with no Java files of its own. `src/license/` holds license resources. See `src/AGENTS.md`.
- `dragon-rider-core/`: Core library that most other modules depend on. Start here for shared feature-toggle behaviour.
- `dragon-rider-citadel-watch/`: Exposes features as the JMX MBean `org.dragon-rider.citadel-watch:type=DRAGONRIDER`, so they can be toggled and role-restricted at runtime.
- `dragon-rider-herald-hall/`: Command-line interface (`HERALDHALL`) for DRAGONRIDER.
- `dragon-rider-rune-ward/`: Spring-based module with a Spring XML namespace.
- `dragon-rider-security-spring/`: Spring Security authorisation (`SpringSecurityAuthorisationManager`).
- `dragon-rider-store-council-seal/`: Consul-backed store (CouncilSeal).
- `dragon-rider-store-dragon-hoard/`: DragonHoard store, built on Ektorp and LightCouch.
- `dragon-rider-store-ember-forge/`: EmberForge store, built on Apache Ignite.
- `dragon-rider-store-ember-ledger/`: Bridges `PropertyStore` to Netflix Archaius.
- `dragon-rider-store-goblin-vault/`: HBase store (GOBLINVAULT).
- `dragon-rider-store-guild-charter/`: Store built on Apache Commons Configuration 1.x.
- `dragon-rider-store-knot-weaver/`: Neo4j store (KnotWeaver).
- `dragon-rider-store-phoenix-nest/`: Redis store, using Jedis.
- `dragon-rider-store-raven-roost/`: RavenRoost cache and store, built on Ehcache 2.
- `dragon-rider-store-rune-coffer/`: JSR-107 (`javax.cache`) cache and store base, used by other stores.
- `dragon-rider-store-shaman-scroll-v3/`: MongoDB store.
- `dragon-rider-store-sorceress-chronicle/`: Cassandra store.
- `dragon-rider-store-spring-sky-charter/`: Spring Cloud Config server component.
- `dragon-rider-store-storm-forge/`: Hazelcast-backed JCache provider, extending `DragonRiderRuneCofferManager`.
- `dragon-rider-store-titan-hold-griffin-seal/`: Store backed by AWS Systems Manager Parameter Store.
- `dragon-rider-store-titan-hold-phoenix-vault/`: Store backed by DynamoDB.
- `dragon-rider-store-titan-vault/`: Couchbase store for features and properties. The event repository is not implemented.
- `dragon-rider-store-willow-ledger/`: JDBC store, built on Spring JDBC.
- `dragon-rider-store-wyvern-spring/`: Elasticsearch store, using Jest.
- `dragon-rider-strategy-oracle-brew/`: Drools-based (OracleBrew) flipping strategy.
- `dragon-rider-test/`: Shared test module used as a test dependency by other modules.
- `dragon-rider-utils-json/`: JSON utilities built on Jackson, under `org/dragonrider/utils/`.
- `dragon-rider-web/`: Servlet, JSP/JSTL, and Thymeleaf web support.
- `dragon-rider-webapi/`: JAX-RS REST API with Swagger annotations.
- `dragon-rider-webapi-gryphon-codex/`: Web API built on Jersey 2.

## Gotchas

- Build from the repository root so that sibling modules resolve. Many modules depend on `dragon-rider-core`, `dragon-rider-test`, or other modules at `${project.version}`, so all of them must be at the same version (1.8.3 unless noted).
- `dragon-rider-store-spring-sky-charter` declares its parent as `1.6.6-SNAPSHOT`, not `1.8.3`. Check its version before building it with the rest of the project.
- The root `license.licenseResolver` path (`${project.baseUri}src/license`) differs in form from the module paths (`${project.baseUri}/../src/license`). Keep this in mind if you move the license folder.
- Java level is 1.8 everywhere (`maven.compiler.source`/`target`). Do not use newer language features.
- Modules that declare dependencies without a `<version>` rely on the parent's dependency management. The `<dependencyManagement>` block is not in the excerpt, so check the full `pom.xml` before changing a version.
- Version bumps touch the root `<version>`, the `<tag>` in `<scm>`, and each module's parent version. Keep them consistent.
- Do not commit `target/` or `bin/` directories. Several modules' `.gitignore` files exclude them.
