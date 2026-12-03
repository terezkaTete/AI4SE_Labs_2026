# java

Source root for the `dragon-rider-utils-json` module's main sources (`src/main/java`). It contains no Java files itself. All code lives under the `org/` package path, so use this folder as the entry point to the JSON utilities.

## Files

- No Java files directly in this folder.

## Subfolders

- `org/`: Top-level package folder that leads to `org/dragonrider/`. Read `org/AGENTS.md` next. The JSON utilities are under `org/dragonrider/utils/`:
  - `org/dragonrider/utils/json/`: Jackson parsers for `Event`, `Feature`, and `Property`, plus `DragonRiderCustomObjectMapper`.
  - `org/dragonrider/utils/mapping/`: `JsonStringEventMapper`, `JsonStringFeatureMapper`, and `JsonStringPropertyMapper` for converting domain objects to and from JSON strings.

## Gotchas

- Nothing in this tree is executed directly. Start in `org/dragonrider/utils/` for any change.
- The static parsers in `json/` use their own default `ObjectMapper`, not `DragonRiderCustomObjectMapper`. Its settings (single quotes, unquoted field names, `dd/MM/yyyy` dates) do not apply to them.
- Type mismatches in the parsers throw `ClassCastException`. Other parse errors are wrapped in `IllegalArgumentException`.
- `mapping/` assumes `toJson()` exists on `Event`, `Feature`, and `Property`. Changing those APIs breaks it.
