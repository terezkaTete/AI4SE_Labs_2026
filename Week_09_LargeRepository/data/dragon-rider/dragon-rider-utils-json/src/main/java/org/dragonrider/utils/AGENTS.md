# utils

Root folder for DragonRider's JSON conversion utilities. It has no source files of its own. The code lives in the `json` subfolder (parsers and a configured `ObjectMapper`) and the `mapping` subfolder (store mappers that call those parsers).

## Files

- No files directly in this folder.
- `org.dragonrider.utils.MappingUtil` is imported by `json/FeatureJsonParser.java`, but its source was not provided. Its location and API are not described here.

## Subfolders

- `json/`: Jackson-based parsers for `Event`, `Feature`, and `Property`, plus `DragonRiderCustomObjectMapper`. Look here for JSON key mapping, custom keys, fixed-value validation, or parse errors.
- `mapping/`: `JsonStringEventMapper`, `JsonStringFeatureMapper`, and `JsonStringPropertyMapper`, which convert domain objects to and from JSON strings for storage. Look here when changing how objects are persisted.

## Gotchas

- `mapping/` delegates all parsing to `json/`. `toStore` is null-safe, but `fromStore` passes its input straight to the parser, so null and malformed input behave according to the `json/` parsers.
- The static parsers in `json/` use their own default `ObjectMapper`, not `DragonRiderCustomObjectMapper`. Its settings (single quotes, unquoted field names, `dd/MM/yyyy` dates) do not apply to them.
- Type mismatches in the parsers throw `ClassCastException`. Other parse errors are wrapped in `IllegalArgumentException`.
- `mapping/` assumes `toJson()` exists on `Event`, `Feature`, and `Property`. Changing those APIs breaks both subfolders.
