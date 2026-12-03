# test

Test sources and test resources for the `dragon-rider-utils-json` module (`src/test`). This folder has no files of its own. It separates test code (`java/`) from test data (`resources/`).

## Files

None directly in this folder.

## Subfolders

- `java/` (see `java/AGENTS.md`): Test source root (`src/test/java`). It has no test classes itself and leads to the JUnit 4 parser and mapper tests under `org/dragonrider/utils/json/`. Look here to add or change tests.
- `resources/` (see `resources/AGENTS.md`): Holds the XML fixture `test-dragon-rider-parser.xml`, with sample features, feature groups, security roles, custom properties and flip strategies. Look here when a test needs or changes sample data.

## Notes

- Keep code and data apart. Java test classes go under `java/`, and XML or other fixtures go under `resources/`.
- Place each test class in the package that matches the class under test, for example `org.dragonrider.utils.json.X` goes in `java/org/dragonrider/utils/json/` (see `java/AGENTS.md`).
- Do not change values in `test-dragon-rider-parser.xml` just to make a test pass. Several values are intentionally unusual. Check the test expectations first (see `resources/AGENTS.md`).
