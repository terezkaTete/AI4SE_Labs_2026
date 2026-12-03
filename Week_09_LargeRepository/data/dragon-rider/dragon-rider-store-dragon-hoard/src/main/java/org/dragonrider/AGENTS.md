# dragonrider

This folder is the root package `org.dragonrider` of the dragon-rider module. It contains no classes of its own. Its only content is the `dragonhoard` subpackage, which holds the DragonHoard database integration.

## Files

- None directly in this folder. All Java classes are in subfolders.

## Subfolders

- `dragonhoard/`: Package `org.dragonrider.dragonhoard`. Contains the DragonHoard (CouchDB-compatible) connection wrapper, the `DragonHoardConstants` type names and defaults, and the Ektorp view repositories. Look here for database connection setup, design document names, or type discriminators. Its AGENTS.md also covers its own `document/` and `store/` subfolders.

## Gotchas

- Nothing in this folder is instantiated or configured directly. Connection setup, constants, and views are in `dragonhoard/`.
- Do not add new classes at this level without a clear reason. The existing code is organized by subpackage.
