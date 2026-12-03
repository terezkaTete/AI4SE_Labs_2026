# java

Root of the Java test source tree for the `dragon-rider-herald-hall` module (`src/test/java`). This folder contains no test classes itself. It holds the package tree that mirrors `src/main/java`.

## Files

None directly in this folder.

## Subfolders

- `org/`: Test sources for the `org` package tree. Contains no tests itself. Its `dragonrider/` subfolder holds the Herald Hall CLI tests (under `dragonrider/heraldhall/`). Read `org/AGENTS.md`, then `org/dragonrider/AGENTS.md` and `org/dragonrider/heraldhall/AGENTS.md`, when changing or debugging these tests.

## Gotchas

- Test packages mirror production packages. Add new tests at the matching package path under `org/`, one folder per production package, each with its own AGENTS.md.
- Tests under `org/dragonrider/` need the classpath resource `dragonrider-heraldhall-config.xml`.
- Those tests depend on the `dev` environment, `admin`/`admin` credentials, and `first`/`GRP1` feature and group names.
- The base test class sets `System.out` and `System.err` to `null` after each class. Do not rely on console output in tests that run after that point.
- See `org/dragonrider/AGENTS.md` for the full setup details.
