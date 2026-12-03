# dragonrider

Package root for DragonRider's Java sources in the `dragon-rider-utils-json` module. This folder contains no classes of its own. The JSON utilities live in the `utils/` subfolder.

## Files

- No Java files directly in this folder.

## Subfolders

- `utils/`: Root of DragonRider's JSON conversion utilities. Read `utils/AGENTS.md` for the details of its two subfolders:
  - `json/`: Jackson parsers for `Event`, `Feature`, and `Property`, plus `DragonRiderCustomObjectMapper`. Look here for key mapping, fixed-value validation, or parse errors.
  - `mapping/`: `JsonStringEventMapper`, `JsonStringFeatureMapper`, and `JsonStringPropertyMapper`, which convert domain objects to and from JSON strings for storage. Look here when changing persistence.

## Gotchas

- Nothing in this folder is executed directly. Start in `utils/` for any change.
- The static parsers in `utils/json/` use their own default `ObjectMapper`, not `DragonRiderCustomObjectMapper`, so its settings (single quotes, unquoted field names, `dd/MM/yyyy` dates) do not apply to them.
- Type mismatches in the parsers throw `ClassCastException`. Other parse errors are wrapped in `IllegalArgumentException`.
- `utils/mapping/` assumes `toJson()` exists on `Event`, `Feature`, and `Property`. Changing those APIs breaks it.
