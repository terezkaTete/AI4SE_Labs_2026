# org

Test sources root for the `org` package tree in the `dragon-rider-utils-json` module. This folder has no test classes or resources of its own. All test code is under `dragonrider/`.

## Files

None directly in this folder.

## Subfolders

- `dragonrider/` (see `dragonrider/AGENTS.md`): Test sources for the `org.dragonrider` package tree. It has no test classes of its own and leads to `utils/json/`, which holds the JSON parser and mapper tests.

## Notes

- Put new test classes in the subfolder whose package matches the class under test, not in this folder.
- Keep the test package path aligned with the main sources.
- Tests use JUnit 4 (see `dragonrider/utils/json/AGENTS.md`).
