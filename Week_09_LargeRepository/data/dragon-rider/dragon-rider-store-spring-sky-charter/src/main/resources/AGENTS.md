# resources

This folder is the classpath root for the `dragon-rider-store-spring-sky-charter` module. Its contents are packaged into the built artifact and read at runtime, so changes here take effect only after a rebuild and restart.

## Important files

- `application.properties`: Spring Boot's main configuration file, loaded from the classpath root at startup. Its contents were not reviewed for this file, so no keys, values, or profiles are listed here. Open it before relying on any property name.

## Subfolders

- `META-INF/`: Spring Framework metadata. Contains `spring.factories`, which `SpringFactoriesLoader` reads to register extension classes. Look here when changing auto-configuration or other registered extensions. See `META-INF/AGENTS.md`.

## Gotchas

- Maven copies this folder to `target/classes`. Editing a file here has no effect on a running application until the module is rebuilt.
- Spring Boot reads `application.properties` from the classpath, so the file must stay in this folder (not in a subfolder) to be picked up by default.
- Before editing `META-INF/spring.factories`, confirm its encoding and class names. Each listed class must exist on the runtime classpath.
