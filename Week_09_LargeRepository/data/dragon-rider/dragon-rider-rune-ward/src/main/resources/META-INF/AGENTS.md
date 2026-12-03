# META-INF

This folder holds Spring Framework metadata for XML namespace resolution: `spring.handlers` and `spring.schemas`. Spring reads these files from the classpath at startup, so they apply to the built artifact and not only to source code.

## Files

- `spring.handlers`: Maps custom XML namespace URIs to `NamespaceHandler` implementation classes. Format is `namespaceUri=fully.qualified.HandlerClass`, with `:` and `=` escaped as `\:` and `\=` in the key. Spring loads it through `DefaultNamespaceHandlerResolver`.
- `spring.schemas`: Maps schema system IDs or public URLs to XSD resource paths on the classpath. Format is `schemaUrl=classpath/path/to/file.xsd`. Spring loads it through `PluggableSchemaResolver`, which lets XML validation run offline.

The file contents were not provided with this request, so the exact entries, class names, and XSD paths are not described here. Open the files to confirm them.

## Gotchas

- Both files are read from the classpath, so they must sit under `src/main/resources/META-INF/` to be packaged at the jar root as `META-INF/spring.handlers` and `META-INF/spring.schemas`. Moving or renaming them breaks XML namespace resolution silently for consumers.
- A namespace URI in `spring.handlers` must match the `xmlns` value used in Spring XML configuration exactly, including the trailing path and any `\:` escaping.
- Each `spring.schemas` entry must point to an XSD that exists under `src/main/resources` (or another classpath location) in the same module or a dependency. A wrong path usually causes validation failures at runtime, not at build time.
- If a module provides both entries and another jar on the classpath registers the same namespace, the resolution order depends on classpath order. Check for duplicate namespace URIs across modules.
- These files are only read by Spring's XML support. They have no effect on Java code, annotations, or Spring Boot auto-configuration.
