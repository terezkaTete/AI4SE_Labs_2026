# conf

Parses DragonRider XML definition files into an in-memory `XmlConfig` bean holding features and properties. This is the entry point for XML-based framework configuration in `dragonrider-core`.

## Files

- `XmlConfig.java`: Bean holding parse results. Accessors are `getFeatures()`/`setFeatures(Map<String, Feature>)` and `getProperties()`/`setProperties(Map<String, Property<?>>)`. Both maps default to `LinkedHashMap`, so insertion order is kept. No annotations.
- `XmlParser.java`: `public final` class. Main entry point is `public XmlConfig parseConfigurationFile(InputStream in)`. Holds XML tag and attribute constants such as `FEATURES_TAG` ("features"), `FEATURE_TAG` ("feature"), `FEATURE_ATT_UID` ("uid"), `FEATURE_ATT_ENABLE` ("enable"), `FEATUREGROUP_TAG` ("feature-group"), `FLIPSTRATEGY_TAG` ("flipstrategy"), `PROPERTIES_TAG` ("properties"), `PROPERTY_TAG` ("property"), `SECURITY_TAG` ("security"), and `SECURITY_ROLE_TAG` ("role"). Also holds private XML-writing templates (`XML_HEADER`, `XML_FEATURE`, `XML_AUTH`) formatted with `MessageFormat`. Uses W3C DOM via `DocumentBuilderFactory`. Imports `Feature`, `ToggleDoctrine`, `Property`, `EstateScroll`, `MappingUtil` and `java.lang.reflect.Constructor`, but the file is truncated in the provided context, so their usage is not verified here.
- `XmlParserErrorHandler.java`: SAX `ErrorHandler`. `warning` is ignored; `error` and `fatalError` rethrow, so any validation error aborts parsing.
- `package-info.java`: Package Javadoc only ("Provides parsers to initialize the framework with xml definition files").

## Gotchas

- `XmlParser.builder` is a `private static DocumentBuilder` initialized to `null`. `DocumentBuilder` is not thread-safe, and the visible code shows no synchronization around it.
- Target namespace is `http://www.dragonrider.org/schema/dragonrider`, with schemaLocation `dragonrider-1.4.0.xsd`. Documents must match this namespace for the parser to read them.
- `XML_HEADER` is malformed as written: it ends with `xsd">` followed by a second `">\n\n"`, so generated headers contain `">>`.
- The Javadoc on `parseConfigurationFile` documents `@param file`, but the parameter is named `in` (`InputStream`).
- Parsing logic beyond the constants and error handling is not visible in the provided source, so verify behavior in the full `XmlParser.java` before relying on it.
