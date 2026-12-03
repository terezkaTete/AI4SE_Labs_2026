# utils

Test sources for the `org.dragonrider.utils` package in `dragon-rider-utils-json`. This folder has no test classes of its own; its only content is the `json` subfolder.

## Files

None directly in this folder.

## Subfolders

- `json/`: JUnit 4 tests for the JSON parsers and serializers in `org.dragonrider.utils.json` (`EventJsonParser`, `FeatureJsonParser`, `PropertyJsonParser`, and `DragonRiderCustomObjectMapper`). Look there when changing JSON parsing, serialization, or null/invalid-input handling. See `json/AGENTS.md` for test-resource requirements such as `test-dragonrider-parser.xml`.
