# main

This folder is the `src/main` root of the `dragon-rider-store-titan-hold-griffin-seal` module in the dragon-rider Maven project. It holds the production sources and has no files of its own. All code lives under `java/`.

## Files

- None directly in this folder.

## Subfolders

- `java/`: the `src/main/java` source root. It has no classes of its own and leads to the `org/dragonrider/` package tree. Start here to navigate to the code. See `java/AGENTS.md`.

## Gotchas

- This folder contains no build or runtime configuration. Maven picks up `src/main/java` as the source root by default.
- Config and behavior details are in the subfolders. Read the relevant AGENTS.md before changing code:
  - The SSM property store path must start with `/` and must not end with `/`. Otherwise its constructor throws `IllegalArgumentException`. See `java/org/dragonrider/awsssm/AGENTS.md`.
  - `deleteProperty` and `existProperty` handle `PropertyNotFoundException` differently. Check `java/org/dragonrider/awsssm/AGENTS.md` before changing error handling.
