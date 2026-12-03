# dragonrider

Test sources root for the `org.dragonrider` package tree in the `dragon-rider-utils-json` module. This folder contains no test classes or files of its own; all test code lives in subfolders.

## Files

None directly in this folder.

## Subfolders

- `utils/`: Test sources for the `org.dragonrider.utils` package. It has no test classes of its own and contains only `json/`. Go here to find the JSON tests.
- `utils/json/` (see `utils/json/AGENTS.md`): JUnit 4 tests for `EventJsonParser`, `FeatureJsonParser`, `PropertyJsonParser`, and `DragonRiderCustomObjectMapper` in `org.dragonrider.utils.json`. Look there when changing JSON parsing, serialization, or null/invalid-input handling. Its AGENTS.md lists required test resources, such as `test-dragonrider-parser.xml`.

## Notes

- Add new test classes in the subfolder whose package matches the class under test, not in this folder. Keep the package path aligned with the main sources.
- Tests use JUnit 4, per `utils/json/`.
