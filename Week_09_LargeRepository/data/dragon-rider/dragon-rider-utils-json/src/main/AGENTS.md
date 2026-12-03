# main

Main sources of the `dragon-rider-utils-json` module (`src/main`). This folder has no files of its own. All production code is under `java/`, the Java source root, which holds the JSON utilities.

## Files directly in this folder

- None.

## Subfolders

- `java/`: Java source root (`src/main/java`) with the `org/` package tree. Read `java/AGENTS.md` next. The JSON utilities are under `org/dragonrider/utils/`:
  - `org/dragonrider/utils/json/`: Jackson parsers for `Event`, `Feature`, and `Property`, plus `DragonRiderCustomObjectMapper`.
  - `org/dragonrider/utils/mapping/`: `JsonStringEventMapper`, `JsonStringFeatureMapper`, and `JsonStringPropertyMapper` for converting domain objects to and from JSON strings.

## Gotchas

- Nothing in this tree is executed directly. Start in `java/org/dragonrider/utils/` for any change.
- The static parsers in `json/` use their own default `ObjectMapper`, not `DragonRiderCustomObjectMapper`. Its settings (single quotes, unquoted field names, `dd/MM/yyyy` dates) do not apply to them.
- Type mismatches in the parsers throw `ClassCastException`. Other parse errors are wrapped in `IllegalArgumentException`.
- `mapping/` assumes `toJson()` exists on `Event`, `Feature`, and `Property`. Changing those APIs breaks it.
