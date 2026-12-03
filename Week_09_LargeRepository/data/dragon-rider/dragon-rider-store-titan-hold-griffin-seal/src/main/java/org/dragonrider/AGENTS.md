# dragonrider

This folder is the `org/dragonrider` package root of the `dragon-rider-store-titan-hold-griffin-seal` module. It contains no source files of its own. Its only direct subpackage is `awsssm`, which holds the AWS Systems Manager Parameter Store integration.

## Files

- None directly in this folder.

## Subfolders

- `awsssm/`: the AWS Systems Manager (SSM) Parameter Store integration. Look here for SSM-backed property storage. Its `store/` subfolder contains `PropertyStoreTitanHoldGRIFFINSEAL`, a `PropertyStore` implementation with read, create, update, delete, list, and clear operations. See `awsssm/AGENTS.md` and its `store/AGENTS.md` for details.

## Gotchas

- This folder has no classes, so there is no instantiation, lifecycle, or thread-safety behavior to configure here. Look in `awsssm/store/` for those.
- The SSM store requires its path to start with `/` and not end with `/`. Otherwise its constructor throws `IllegalArgumentException`. This is described in `awsssm/AGENTS.md`.
- Do not assume a missing property maps to the same exception across the SSM store's methods. `deleteProperty` and `existProperty` handle `PropertyNotFoundException` differently. See `awsssm/AGENTS.md` before changing error handling.
