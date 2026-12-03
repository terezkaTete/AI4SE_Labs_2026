# dragonrider

This folder is the test root for the `org.dragonrider` package in the `dragon-rider-store-titan-hold-griffin-seal` module. It contains no classes itself and only groups feature-specific test packages.

## Files

- None directly in this folder.

## Subfolders

- `awsssm/`: Tests for the AWS Parameter Store-backed `PropertyStore`. Look here when working on AWS Parameter Store property storage. Its `store/` subfolder holds the test classes.

## Gotchas

- This folder has no test classes, so there is nothing to run directly here. Work from the subfolder that matches the feature.
- The tests under `awsssm/store/` are annotated `@Ignore` and run against a live AWS account. Remove or override the annotation and configure AWS access before running them.
- Do not put AWS credentials in test code. Credentials and region come from the AWS SDK for Java v1 default provider chain.
- The class under test, `PropertyStoreTitanHoldGRIFFINSEAL`, is in the main sources, not in the test tree.
- Running the awsssm tests against a shared path deletes existing properties under that path, because `tearDown` calls `clear()`.
