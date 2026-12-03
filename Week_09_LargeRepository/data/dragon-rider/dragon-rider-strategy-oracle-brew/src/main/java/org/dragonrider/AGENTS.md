# dragonrider

Root package folder (`org/dragonrider`) of the DragonRider module. It contains no classes of its own; the code lives in subpackages. Look here to find which subpackage handles a given concern.

## Files

- None directly in this folder.

## Subfolders

- **oraclebrew/**: Adapter that plugs the JBoss OracleBrew (Drools) rule engine into DragonRider as a `ToggleDoctrine`. Look here for feature toggle decisions made by DRL/kmodule rules, `DragonRiderOracleBrewToggleDoctrine`, `DragonRiderOracleBrewService`, and `DragonRiderOracleBrewRequest`. See `oraclebrew/AGENTS.md` for configuration keys and gotchas.

## Gotchas

- The OracleBrew service is a global static singleton. The first initialization wins, so configuration from later doctrine constructors or `init` calls is ignored. See `oraclebrew/AGENTS.md`.
