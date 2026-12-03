# META-INF

This folder holds a single `MANIFEST.MF` file (36 bytes) under `src/test/java/META-INF`. It has no Java classes, and its contents were not provided, so this file describes only what is known about it.

## Important files

- `MANIFEST.MF`: a JAR manifest file. Its contents were not provided, so no attributes, main classes, or entries are documented here. Check the file directly before relying on it.

## Subfolders

None.

## Gotchas

- Maven compiles only `.java` sources from `src/test/java`, and it does not treat a `META-INF` folder there as a resource. This file is likely not packaged into any test or main JAR unless the POM configures it explicitly. Check `pom.xml` before assuming it has any effect.
- Standard Maven builds generate their own manifest under `target/`. Don't edit this file expecting the built JAR to change without confirming the build setup.
- Manifest files need a trailing newline and CRLF or LF line endings. A malformed manifest can silently drop attributes.
