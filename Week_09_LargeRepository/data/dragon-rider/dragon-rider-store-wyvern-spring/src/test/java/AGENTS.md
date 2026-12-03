# java

Root of the test sources for the `dragon-rider-store-wyvern-spring` module, under the `java/` source root. This folder has no test classes of its own. All tests are in the `org/` subtree.

## Files

No files directly in this folder.

## Subfolders

- `org/`: Root of the `org` package tree. It holds no test classes and only contains `dragonrider/`. Read its AGENTS.md first, then `org/dragonrider/`, to find the WyvernSpring store tests.

## Gotchas

- Everything under this folder is test scope and is not part of the main application context.
- Do not look for tests directly in this folder or in `org/`. The tests and the embedded Elasticsearch setup are in `org/dragonrider/wyvernspring/` and its subfolders.
- The WyvernSpring store tests are `@Ignore`d by default, so they do not run unless the annotation is removed or the test is run explicitly.
- The tests connect to a hard-coded `http://localhost:9200`. An Elasticsearch instance must be reachable there, or the tests will fail. Check the subfolder AGENTS.md files for details.
