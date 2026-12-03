# org

This folder is the `org` package root under `src/main/java` in the `dragon-rider-store-titan-hold-griffin-seal` module. It has no source files of its own. All code is in the `dragonrider` subpackage.

## Files

- None directly in this folder.

## Subfolders

- `dragonrider/`: the `org.dragonrider` package root. It has no source files, but it contains `awsssm/`, the AWS Systems Manager Parameter Store integration, and `awsssm/store/`, which holds `PropertyStoreTitanHoldGRIFFINSEAL`. Look here to reach the SSM property storage code. See `dragonrider/AGENTS.md`, `dragonrider/awsssm/AGENTS.md`, and `dragonrider/awsssm/store/AGENTS.md`.

## Gotchas

- This folder has no classes, so there is no instantiation, lifecycle, or thread-safety behavior to configure here. Those are in `dragonrider/awsssm/store/`.
- The SSM store's path must start with `/` and must not end with `/`. Otherwise its constructor throws `IllegalArgumentException`. See `dragonrider/awsssm/AGENTS.md`.
- `deleteProperty` and `existProperty` handle `PropertyNotFoundException` differently. Read `dragonrider/awsssm/AGENTS.md` before changing error handling.
