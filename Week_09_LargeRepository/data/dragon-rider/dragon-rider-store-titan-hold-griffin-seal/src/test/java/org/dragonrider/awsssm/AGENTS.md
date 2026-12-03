# awsssm

This folder groups the tests for the AWS Parameter Store-backed property store. The tests themselves live in the `store` subfolder. This level has no test classes of its own.

## Files

- None directly in this folder.

## Subfolders

- `store/`: Tests for `PropertyStoreTitanHoldGRIFFINSEAL`, the AWS Parameter Store `PropertyStore` implementation. Look here for the `PropertyStoreTitanHoldGRIFFINSEALIT` and `PropertyStoreTitanHoldGRIFFINSEALTest` classes, which extend `PropertyStoreTestSupport`.

## Gotchas

- Both test classes in `store/` are annotated `@Ignore` and run against a live AWS account. Remove or override the annotation and configure AWS access before running them.
- The class under test is in the main sources, not in this folder.
- Credentials and region come from the AWS SDK for Java v1 default provider chain. Do not put credentials in test code.
- The path constructor rejects paths that do not start with `/` or that end with `/`, throwing `IllegalArgumentException`.
- `setUp` creates properties `a` and `b`, and `tearDown` calls `clear()`. Running the tests against a shared path deletes existing properties under that path.
- All stored values are Strings. `PropertyLogLevel` values read back as their enum name, such as `"ERROR"`.
- Fixed values are not supported. `updateKOInvalidValue` is skipped for this reason.
- Whether `*IT` classes run is controlled by the enclosing build configuration, which is not in this folder.
