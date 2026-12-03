# java

This folder is the `src/main/java` source root of the `dragon-rider-store-titan-hold-griffin-seal` module in the dragon-rider Maven project. It has no source files of its own. All Java code sits under the `org/` package tree.

## Files

- None directly in this folder.

## Subfolders

- `org/`: the `org` package root. It has no source files and leads to `org/dragonrider/`, which holds the code. Start here to navigate to the package tree. See `org/AGENTS.md`.

## Gotchas

- This folder contains no classes, so there is no instantiation, lifecycle, or thread-safety behavior to configure here. Look in the subfolders for those details.
- The SSM property store path must start with `/` and must not end with `/`. Otherwise its constructor throws `IllegalArgumentException`. See `org/dragonrider/awsssm/AGENTS.md`.
- `deleteProperty` and `existProperty` handle `PropertyNotFoundException` differently. Read `org/dragonrider/awsssm/AGENTS.md` before changing error handling.
