# util

Small, dependency-free helpers for detecting the operating system the JVM is running on. Lives in the `dragonrider-heraldhall` module under `org.dragonrider.heraldhall.util`.

## Files

- **OSUtil.java**: Static utility (private constructor, not instantiable) that resolves the current OS.
  - `public static OSSupported getCurrentOS()`: lazily computes and caches the result on first call, from `System.getProperty("os.name")` lowercased. Matching order: contains `win` → `WINDOWS`; `mac` → `OS_X`; `nix`, `nux` or `aix` → `UNIX`; `sunos` → `SOLARIS`.
  - Returns `null` if the OS name matches none of these (no fallback value is set).
- **OSSupported.java**: Public enum of supported platforms: `WINDOWS`, `OS_X`, `UNIX`, `SOLARIS`.
  - Each constant carries a short string key, read via `public String getName()`: `"win"`, `"mac"`, `"unix"`, `"solaris"`.
- **package-info.java**: Package declaration only (license header and Javadoc placeholder, no code).

## Gotchas

- `OSUtil` has no config keys, annotations, or init parameters. Behavior depends solely on the JVM's `os.name` system property, read once in the static initializer.
- `getCurrentOS()` caches into a non-volatile static field without synchronization. Concurrent first calls can race, though every thread computes the same value, so the result stays consistent.
- The `null` return for unrecognized OS names is not documented. Callers must null-check, or the result may cause a `NullPointerException` when used in a switch or with `getName()`.
- Matching is substring-based and order-dependent. For example, `"darwin"` (macOS's `os.name`) does not contain `"mac"`, so it falls through to `null`. Verify this against the JVM's reported name before relying on it.
- Detection is case-insensitive only because the property is lowercased first. Changing `os.name` at runtime after the first call has no effect.
