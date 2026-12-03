# store

Tests for `PropertyStoreTitanHoldGRIFFINSEAL`, the AWS Parameter Store-backed `PropertyStore` implementation. Both test classes are disabled with `@Ignore` and run against a live AWS account, so they are not part of the normal unit test run.

## Files

- `PropertyStoreTitanHoldGRIFFINSEALIT.java`: Integration test (`*IT` suffix) extending `PropertyStoreTestSupport`. Uses the store path `/Dev/dragonrider`. Adds `loadXML` and `loadXMLNotExist`, which call `loadFromXMLFile("dragonrider-properties.xml")` and `loadFromXMLFile("sponge-bob.xml")`. Overrides `readOKFixed`, `updateOK`, `clear` and `updateKOInvalidValue`/`updateOKProperties` (the last two are `@Ignore`d).
- `PropertyStoreTitanHoldGRIFFINSEALTest.java`: Near-duplicate of the IT class, also `@Ignore`d at class level, without the XML-load tests. Same `initPropertyStore()` path and the same overrides.
- Both classes depend on `org.dragonrider.test.propertystore.PropertyStoreTestSupport` (provides `testedStore`, `READ_OK_FIXED`, `UPDATE_OK`, and the base test methods), `org.dragonrider.property.EstateScroll`, `PropertyLogLevel` and `org.dragonrider.property.store.PropertyStore`.
- The class under test, `PropertyStoreTitanHoldGRIFFINSEAL`, is in main sources, not in this folder.

## Behavior the tests rely on

- `new PropertyStoreTitanHoldGRIFFINSEAL(path)` throws `IllegalArgumentException` when the path does not start with `/` (for example `"Toto"`) or ends with `/` (for example `"/Toto/"`).
- `loadFromXMLFile(name)` throws `IllegalArgumentException` when the file is missing.
- Fixed values are not supported: `updateKOInvalidValue` is skipped with the note that fixed values are ignored.
- All stored properties are Strings: `updateOKProperties` is skipped for this reason. `PropertyLogLevel` values are read back as their enum name, for example `"ERROR"`.
- `clear()` must empty `readAllProperties()`.

## Gotchas

- Credentials and region come from the standard AWS SDK for Java v1 default provider chain, as described in the class Javadoc. Do not put credentials in the test code.
- `setUp` creates properties `a` and `b`, and `tearDown` calls `clear()`. Running the tests against a shared path will delete any existing properties under that path.
- To run these tests, remove or override the `@Ignore` annotation and configure AWS access first. The enclosing build may also control whether `*IT` classes run; that configuration is not in this folder.
