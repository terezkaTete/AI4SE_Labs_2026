# org

This folder is the root of the test source tree for the `org` package path in the `dragon-rider-store-titan-hold-griffin-seal` module. It contains no test classes itself and only leads to the `org.dragonrider` tests.

## Files

- None directly in this folder.

## Subfolders

- `dragonrider/`: Test root for the `org.dragonrider` package. It holds no classes and groups feature-specific test packages. Read its `AGENTS.md` before working in `awsssm/`.

## Gotchas

- Nothing runs from this folder. Navigate to `dragonrider/awsssm/store/` to find the AWS Parameter Store tests.
- Those tests are annotated `@Ignore` and call a live AWS account. Remove or override the annotation and configure AWS access before running them.
- Credentials and region come from the AWS SDK for Java v1 default provider chain. Do not hard-code them in test code.
- The class under test, `PropertyStoreTitanHoldGRIFFINSEAL`, lives in the main sources, not in this test tree.
- `tearDown` calls `clear()`, so running the tests against a shared path deletes the properties stored under that path.
