# dragon-rider-herald-hall

Maven module that provides the Herald Hall command line interface (`HERALDHALL`) for DRAGONRIDER, so that systems behind SSH or in a DMZ can be reached through a login/password-protected shell. It depends on the `dragon-rider-rune-ward` and `dragon-rider-store-rune-coffer` modules.

## Files

- `pom.xml`: Module descriptor (`artifactId` `dragon-rider-herald-hall`, parent `org.dragon-rider:dragon-rider-parent:1.8.3`). Runtime dependencies: rune-ward and rune-coffer (both `${project.version}`), `jansi` 1.11, `jcl-over-slf4j`, `logback-classic`, `commons-cli`, `commons-lang`. `junit` is test scope. Sets `license.licenseResolver` to `${project.baseUri}/../src/license`.
- `pom.xml` (exec plugin): `exec-maven-plugin` 1.4.0 with `mainClass` `org.dragon-rider.herald-hall.MainHeraldHall` and `src/test/resources` as an `additionalClasspathElement`.
- `README.md`: Usage notes. Start the CLI with `mvn clean compile exec:java`, then connect with `dragon-rider> connect dev -u admin -p admin`.

## Subfolders

- `src/`: All Java code, tests, test resources, and the license template. Read `src/AGENTS.md` first, then the AGENTS.md of the subfolder you work in (`main/`, `test/`, or `license/`).

## Gotchas

- **Main class mismatch:** `pom.xml` sets `mainClass` to `org.dragon-rider.herald-hall.MainHeraldHall`, which is not a valid Java package name because it contains hyphens. `src/AGENTS.md` gives the entry point as `org.dragonrider.heraldhall.MainHeraldHall`. Check the package declaration in `src/main/java` before running `exec:java`.
- **Exec plugin is not bound to the lifecycle:** `exec-maven-plugin` is declared only under `pluginManagement`, not under `plugins`. It runs only when invoked explicitly (for example `mvn exec:java`), not during `mvn package` or `mvn install`.
- **Test resources are on the runtime classpath:** `exec:java` adds `src/test/resources`, so test config and the test credentials (`admin`/`admin`, `clu`/`clu`) are used when the CLI runs from Maven.
- **Logback override is disabled:** The `-Dlogback.configurationFile=src/test/resources/logback.xml` argument is commented out in the `<arguments>` block. Uncomment it to use that file.
- **No packaging config shown:** `README.md` says the project will be available as a "fat jar" or batch, but `pom.xml` defines no assembly or shade configuration. Check the parent POM before relying on that packaging.
- **Store implementation is pluggable:** The README says any store implementation can be added. This module pins `dragon-rider-store-rune-coffer` as its only store dependency.
