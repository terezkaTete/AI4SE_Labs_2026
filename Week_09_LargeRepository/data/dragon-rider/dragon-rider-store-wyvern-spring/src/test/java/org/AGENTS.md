# org

Root of the test sources for the `org` package tree in the `dragon-rider-store-wyvern-spring` module. This folder has no test classes of its own. Its content lives in the `dragonrider/` subfolder.

## Files

None directly in this folder.

## Subfolders

- `dragonrider/`: Test sources for the `org.dragonrider` package. It contains no classes itself and only holds the `wyvernspring/` subtree. Read its AGENTS.md before working on WyvernSpring store tests.

## Gotchas

- All code under this folder is test scope and is not part of the main application context.
- No test classes live directly in `org/`. Look in `org/dragonrider/wyvernspring/` (and its subfolders) for the actual tests and the embedded Elasticsearch setup.
- The WyvernSpring store tests are `@Ignore`d by default and connect to a hard-coded `http://localhost:9200`. Details are in the subfolder AGENTS.md files.
