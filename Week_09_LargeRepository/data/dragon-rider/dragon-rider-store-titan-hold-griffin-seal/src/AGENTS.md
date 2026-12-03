# src

This folder is the `src` root of the `dragon-rider-store-titan-hold-griffin-seal` module in the dragon-rider Maven project. It holds the production sources in `main/` and the tests and sample resources in `test/`. It has no files of its own.

## Files

- None directly in this folder.

## Subfolders

- `main/`: Production sources. Code lives under `main/java/org/dragonrider/`, including the AWS Parameter Store code in `awsssm/`. Read `main/AGENTS.md` before changing production code.
- `test/`: Test sources under `test/java/` and the sample configuration under `test/resources/`. Read `test/AGENTS.md` before writing or running tests.

## Gotchas

- Maven's default layout applies. `main/java` is the production source root, as described in `main/AGENTS.md`.
- The class under test, `PropertyStoreTitanHoldGRIFFINSEAL`, is in `main/`, not in `test/`.
- The SSM property store path must start with `/` and must not end with `/`. Otherwise its constructor throws `IllegalArgumentException`. See `main/java/org/dragonrider/awsssm/AGENTS.md`.
- `deleteProperty` and `existProperty` handle `PropertyNotFoundException` differently. Check `main/java/org/dragonrider/awsssm/AGENTS.md` before changing error handling.
- The AWS Parameter Store tests are `@Ignore`d and call a live AWS account. Configure AWS access before enabling them.
- AWS credentials and region come from the AWS SDK for Java v1 default provider chain. Do not hard-code them.
- `tearDown` calls `clear()`, so running the tests against a shared path deletes the properties stored under that path.
- Entry `g` in `test/resources/dragon-rider-properties.xml` names `org.dragon-rider.property.PropertyLogLevel`. That class is not defined in this tree, so it must be on the test classpath.
