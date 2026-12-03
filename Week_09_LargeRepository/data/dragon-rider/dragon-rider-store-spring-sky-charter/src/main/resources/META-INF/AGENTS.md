# META-INF

This folder holds Spring Boot/Spring Framework metadata. Its only listed file is `spring.factories`, which Spring's `SpringFactoriesLoader` reads to register extension classes.

## Important files

- `spring.factories`: 163 bytes, listed as binary, so its contents were not reviewed. Open it to see which keys (for example `org.springframework.boot.autoconfigure.EnableAutoConfiguration`) and implementation classes it registers. Confirm the keys and class names there before relying on them.

## Gotchas

- Spring reads this file from the classpath at startup. Changes take effect only after the module is rebuilt and the application restarts.
- Each listed class must exist in a module on the runtime classpath. A missing or misspelled class name fails at startup or is silently ignored, depending on the key.
- Because the file is listed as binary, check its encoding before editing. `spring.factories` is normally UTF-8 `key=value` text with comma-continued lines.
