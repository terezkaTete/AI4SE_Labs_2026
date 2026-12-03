# java

Test source root for the `dragon-rider-utils-json` module (`src/test/java`). This folder contains no test classes of its own. All test code sits in package subfolders, starting with `org/`.

## Files

None directly in this folder.

## Subfolders

- `org/` (see `org/AGENTS.md`): Root of the `org` package tree in the test sources. It has no test classes itself and leads down to `dragonrider/`, then `utils/json/`, where the JSON parser and mapper tests live. Look here to navigate to a test package.

## Notes

- Do not add test classes to this folder. Put each new test class in the package subfolder that matches the class under test.
- Keep test package paths aligned with the main sources, so a test for `org.dragonrider.utils.json.X` goes in the matching `org/dragonrider/utils/json/` folder.
- Tests use JUnit 4 (see `org/dragonrider/utils/json/AGENTS.md`).
