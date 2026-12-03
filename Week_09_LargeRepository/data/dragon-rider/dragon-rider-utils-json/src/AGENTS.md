# src

Source tree of the `dragon-rider-utils-json` module. It holds production code under `main/` and test code and fixtures under `test/`. This folder has no files of its own.

## Files

- None directly in this folder.

## Subfolders

- `main/`: Production sources. The Java source root is `main/java/`, which holds the `org/dragonrider/utils/` JSON utilities. Read `main/AGENTS.md` and then `main/java/AGENTS.md`.
- `test/`: Test sources and resources. Look here to add or change tests or fixture data. Read `test/AGENTS.md`, then `test/java/AGENTS.md` for test classes or `test/resources/AGENTS.md` for fixtures.

## Gotchas

- Production and test code stay separate. Production classes go under `main/java/`, and test classes go under `test/java/` in the same package as the class under test.
- Test fixtures go under `test/resources/`, not in the Java source trees.
- Changes to production code under `main/` can break tests under `test/`. Run the tests after changing parsers or mappers.
