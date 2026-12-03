# org

Top-level package folder (`org/`) of the DragonRider module's Java sources. It contains no classes of its own. The code lives in the `org/dragonrider` package tree.

## Files

- None directly in this folder.

## Subfolders

- **dragonrider/**: Root package (`org.dragonrider`) of the DragonRider module. It has no classes of its own, only subpackages. Look here to find which subpackage handles a concern, such as `oraclebrew/` for feature toggles driven by Drools rules. See `dragonrider/AGENTS.md`.

## Gotchas

- The OracleBrew service is a global static singleton. The first initialization wins, so configuration passed to later doctrine constructors or `init` calls is ignored. See `dragonrider/oraclebrew/AGENTS.md` for the configuration keys.
