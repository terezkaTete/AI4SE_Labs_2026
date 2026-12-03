# org

Top-level package folder `org` in the dragon-rider Java sources under `src/main/java`. It contains no Java files of its own. All code is in the `dragonrider/` package tree (`org.dragonrider`).

## Files directly in this folder

None. This folder contains no classes, config keys, annotations, or init-params.

## Subfolders

- `dragonrider/`: Package root `org.dragonrider`, which holds the KnotWeaver store implementation under `knotweaver/`. Look here for any class in the `org.dragonrider` package. See `dragonrider/AGENTS.md`.

## Gotchas

- Java package names follow the folder path. A class placed directly in `org/` would belong to package `org`, not `org.dragonrider`.
- Store-specific gotchas are in the deeper AGENTS.md files. Renaming enum values or key constants in `org/dragonrider/knotweaver/` can break existing Neo4j data, and query parameters use the `{name}` placeholder form, not `$name`. See `dragonrider/AGENTS.md` and `dragonrider/knotweaver/AGENTS.md`.
