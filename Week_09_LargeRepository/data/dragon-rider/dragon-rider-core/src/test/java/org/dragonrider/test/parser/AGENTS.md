# parser

Unit tests for the XML configuration parser in `org.dragonrider.conf` (`XmlParser`, `XmlConfig`, `XmlParserErrorHandler`). Tests load fixture XML files from the classpath (test resources) and check parsing of features and properties, validation errors, and export round-trips.

## Files
- `FeatureXmlParserTest.java`: Feature-focused parser tests.
  - `testLoaderXMLFile`: parses `test-featureXmlParserTest-ok.xml`, expects 7 features (`f0`..`f5` plus one more); checks `f0` description, 2 permissions, one toggle-doctrine init param, and group `group3`.
  - `testSaxException`, `testNullFile`, `testLoaderLoadInvalidStream`: expect `IllegalArgumentException` for malformed XML, a null stream, and a closed stream.
  - `testLoaderRequiredUid`, `testLoaderRequiredEnable`: expect `IllegalArgumentException` when a feature lacks a uid or enable element (`test-featureXmlParserTest-ko-*.xml`).
  - `importThenExport`, `importThenExportFeatures2`, `importThenExportALL`: parse, call `XmlParser.exportFeatures(...)` or `exportAll(XmlConfig)`, re-parse, and compare counts.
  - `testPropertiesParsing`: property parsing from the XML config (uses `Property`).
- `ParameterUtilsTest.java`: instantiates `org.dragonrider.utils.MappingUtil` through its private no-arg constructor via reflection (`setAccessible(true)`).
- `XmlParserTest.java`: negative tests. Each calls `XmlParser.parseConfigurationFile` on a `test-property*.xml` or `test-feature-ko*.xml` fixture and expects `IllegalArgumentException`. `testNullValues` checks that `escapeXML(null)` and `exportProperties(empty map)` do not throw.

## Gotchas
- Fixtures are loaded with `getClass().getClassLoader().getResourceAsStream(...)`, so the XML files must be on the test classpath (`src/test/resources`). A missing file yields a null stream, which the parser rejects with `IllegalArgumentException`; `XmlParserTest.parseFile` instead calls `Assert.fail` for a missing file.
- Invalid input is reported as `IllegalArgumentException`, not as SAX exceptions.
- `XmlParser` is created fresh in each test; the tests do not show whether it is thread-safe.
- Each test method parses a new stream, since streams are consumed on read.
