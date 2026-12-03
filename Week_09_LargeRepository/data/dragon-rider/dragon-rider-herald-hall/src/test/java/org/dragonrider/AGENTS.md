# dragonrider

Test sources for the `org.dragonrider` package tree. This folder has no test classes of its own; all tests sit in subfolders that mirror the production packages.

## Files

None directly in this folder.

## Subfolders

- `heraldhall/`: JUnit tests for `org.dragonrider.heraldhall`. These cover the Herald Hall CLI (`DragonRiderHeraldHallProcessor`), its ANSI/terminal and OS utilities, and its option parsing. Read `heraldhall/AGENTS.md` when changing or debugging these tests.

## Gotchas

- Test classes under `heraldhall/` need the classpath resource `dragonrider-heraldhall-config.xml`. They fail without it.
- The `heraldhall` tests use the `dev` environment, the `admin`/`admin` credentials, and the `first`/`GRP1` feature and group names from that config. Changing those values breaks the tests.
- The base test class replaces `System.out` and `System.err` for each test and sets them to `null` after the class, not to the originals. Tests that run later in the same JVM and print may lose output.
- New test packages added here should follow the same layout, with one folder per production package, and should get their own AGENTS.md.
