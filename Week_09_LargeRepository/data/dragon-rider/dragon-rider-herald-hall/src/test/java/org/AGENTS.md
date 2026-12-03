# org

Test sources for the `org` package tree of the `dragon-rider-herald-hall` module. This folder contains no test classes itself. It only groups the test packages that mirror the production code under `org.dragonrider`.

## Files

None directly in this folder.

## Subfolders

- `dragonrider/`: Test sources for `org.dragonrider`. Its `heraldhall/` subfolder holds the JUnit tests for the Herald Hall CLI (`DragonRiderHeraldHallProcessor`), its ANSI/terminal and OS utilities, and its option parsing. Read `dragonrider/AGENTS.md` (and `dragonrider/heraldhall/AGENTS.md`) when changing or debugging these tests.

## Gotchas

- Tests are grouped by production package. Add new test packages under `dragonrider/` (or a sibling of it, matching the production package path), with one folder per production package and an AGENTS.md in each new folder.
- The `dragonrider/` tests have setup requirements that are not obvious from this folder. They need the classpath resource `dragonrider-heraldhall-config.xml`, they depend on the `dev` environment, `admin`/`admin` credentials, and `first`/`GRP1` feature and group names, and the base test class sets `System.out` and `System.err` to `null` after each class. See `dragonrider/AGENTS.md` for details.
