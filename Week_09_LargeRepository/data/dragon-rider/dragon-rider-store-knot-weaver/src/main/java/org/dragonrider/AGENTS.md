# dragonrider

Package root `org.dragonrider` for the dragon-rider Java sources. This folder has no Java files of its own. Its code lives in the `knotweaver/` subpackage, which provides the KnotWeaver store implementation.

## Files directly in this folder

None. This folder contains no classes, config keys, annotations, or init-params.

## Subfolders

- `knotweaver/`: Constants, Neo4j labels, relationship types, and Cypher query strings for the KnotWeaver store implementation. Look here for node labels, relationship names, property keys, and query strings. See `knotweaver/AGENTS.md`. Its `store/` and `mapper/` subfolders hold the persistence and node-to-model code.

## Gotchas

- Renaming enum values or key constants in `knotweaver/` changes what the code looks for in the Neo4j graph and can break existing data. See `knotweaver/AGENTS.md`.
- Query parameters use the `{name}` placeholder form, not `$name`. Keep this syntax when editing queries under `knotweaver/`.
