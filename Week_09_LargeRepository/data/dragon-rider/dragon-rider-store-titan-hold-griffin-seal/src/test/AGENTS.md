# test

Test sources and test resources for the `dragon-rider-store-titan-hold-griffin-seal` module. This folder has no files of its own. The test classes live under `java/` and the sample configuration lives under `resources/`.

## Files

- None directly in this folder.

## Subfolders

- `java/`: Test source tree with the `org.dragonrider` tests, including the AWS Parameter Store tests under `org/dragonrider/awsssm/store/`. Read `java/AGENTS.md` and `java/org/AGENTS.md` before working there.
- `resources/`: Holds `dragon-rider-properties.xml`, a sample `<dragon-rider>` file with typed property entries. Read `resources/AGENTS.md` before changing it or the tests that load it.

## Gotchas

- The AWS Parameter Store tests are annotated `@Ignore` and call a live AWS account. Remove or override the annotation and configure AWS access before running them.
- AWS credentials and region come from the AWS SDK for Java v1 default provider chain. Do not hard-code them in test code.
- The class under test, `PropertyStoreTitanHoldGRIFFINSEAL`, is in the main sources, not in this tree.
- `tearDown` calls `clear()`, so running the tests against a shared path deletes the properties stored under that path.
- Values in `resources/dragon-rider-properties.xml` are plain strings. Conversion to numbers, booleans, lists, or enums happens in the code that reads the file.
- Entry `g` names `org.dragon-rider.property.PropertyLogLevel` in its `type` attribute. That class is not defined in this tree, so it must be on the test classpath.
- The `xsi:schemaLocation` path in the XML is relative to the file's location in `resources/`. Moving the file may break schema validation.
