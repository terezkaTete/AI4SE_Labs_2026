# java

Root of the test source tree for the `dragon-rider-store-titan-hold-griffin-seal` module. This folder holds no test classes itself. Its only content is the `org/` package path, which leads to the `org.dragonrider` tests.

## Files

- None directly in this folder.

## Subfolders

- `org/`: Package path root (`org`) with no classes. It leads to the `org.dragonrider` tests. Read `org/AGENTS.md` before working in `org/dragonrider/`.

## Gotchas

- Nothing runs from this folder. The AWS Parameter Store tests are under `org/dragonrider/awsssm/store/`.
- Those tests are annotated `@Ignore` and call a live AWS account. Remove or override the annotation and configure AWS access before running them.
- Credentials and region come from the AWS SDK for Java v1 default provider chain. Do not hard-code them in test code.
- The class under test, `PropertyStoreTitanHoldGRIFFINSEAL`, is in the main sources, not in this test tree.
- `tearDown` calls `clear()`, so running the tests against a shared path deletes the properties stored under that path.
