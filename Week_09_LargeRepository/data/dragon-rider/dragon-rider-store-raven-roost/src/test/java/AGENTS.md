# java

This folder is the root of the Java test-source tree for the `dragon-rider-store-raven-roost` module. It has no test classes or resources of its own. All tests live under `org/`.

## Files

- No files directly in this folder.

## Subfolders

- `org/`: Package root for the test sources. Contains no tests itself. Tests are in `org/dragonrider/` and its subfolders. See `org/AGENTS.md`.

## Gotchas

- Do not add test classes directly under `java/` or `org/`. Place them in the matching package subfolder under `org/dragonrider/`.
- Shared test support classes belong in the `org.dragonrider.test` package, not in this folder.
