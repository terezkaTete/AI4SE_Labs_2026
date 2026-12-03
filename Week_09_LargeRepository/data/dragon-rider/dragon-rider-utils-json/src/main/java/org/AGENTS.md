# org

Top-level `org/` package folder in the `dragon-rider-utils-json` module's main sources. It holds no Java files of its own and only leads into the DragonRider package tree, where the JSON utilities live under `dragonrider/utils/`.

## Files

- No Java files directly in this folder.

## Subfolders

- `dragonrider/`: Package root for DragonRider's Java sources in this module. It contains no classes itself. Read `dragonrider/AGENTS.md`, then the `utils/` AGENTS.md it points to. Look here to find the JSON utilities:
  - `dragonrider/utils/json/`: Jackson parsers for `Event`, `Feature`, and `Property`, plus `DragonRiderCustomObjectMapper`. Look here for key mapping, fixed-value validation, or parse errors.
  - `dragonrider/utils/mapping/`: `JsonStringEventMapper`, `JsonStringFeatureMapper`, and `JsonStringPropertyMapper`, which convert domain objects to and from JSON strings for storage. Look here when changing persistence.

## Gotchas

- Nothing in this folder is executed directly. Start in `dragonrider/utils/` for any change.
- The static parsers in `dragonrider/utils/json/` use their own default `ObjectMapper`, not `DragonRiderCustomObjectMapper`. Its settings (single quotes, unquoted field names, `dd/MM/yyyy` dates) do not apply to them.
- Type mismatches in the parsers throw `ClassCastException`. Other parse errors are wrapped in `IllegalArgumentException`.
- `dragonrider/utils/mapping/` assumes `toJson()` exists on `Event`, `Feature`, and `Property`. Changing those APIs breaks it.
