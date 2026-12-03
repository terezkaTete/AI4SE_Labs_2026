# store

Contains `PropertyStoreTitanHoldGRIFFINSEAL`, a `PropertyStore` implementation backed by the AWS Systems Manager (SSM) Parameter Store. Each property is stored as a parameter under a configured path prefix.

## Files

- `PropertyStoreTitanHoldGRIFFINSEAL.java`: extends `AbstractPropertyStore` and implements `PropertyStore` over `AWSSimpleSystemsManagement`.
  - Constructors:
    - `PropertyStoreTitanHoldGRIFFINSEAL(String path)` uses `AWSSimpleSystemsManagementClientBuilder.defaultClient()`.
    - `PropertyStoreTitanHoldGRIFFINSEAL(AWSSimpleSystemsManagement client, String path)` takes a custom client for credentials, proxy, or other connection settings.
  - Key methods:
    - `readProperty(name)` calls `getParameter` on `path + "/" + name` and returns an `EstateScroll`.
    - `createProperty(prop)` and `updateProperty(prop)` both delegate to `createOrUpdate(prop, boolean)`, with `false` for create and `true` for update.
    - `deleteProperty(name)` calls `deleteParameter`.
    - `existProperty(name)` returns `false` only when `PropertyNotFoundException` is thrown by `readProperty`.
    - `readAllProperties()` and `listPropertyNames()` fetch all parameters and strip the `path + "/"` prefix from each name.
    - `clear()` gets full names from `listPropertyFullNames()` and calls `deleteParameters` in one batch, if the set is non-empty.
  - Exceptions: `ParameterNotFoundException` and `ParameterVersionNotFoundException` from the SDK are mapped to `org.dragonrider.exception.PropertyNotFoundException`. `PropertyAlreadyExistException` is imported but not used in the visible code.
  - Config: `loadFromXMLFile(String fileName)` and `loadFromXMLFileStream(InputStream)` load configuration from an XML file, which the Javadoc calls "DRAGONRIDER.vml". Their bodies were truncated in the input and are not described here.
  - Collaborators: `org.dragonrider.property.EstateScroll`, `org.dragonrider.property.store.AbstractPropertyStore` and `PropertyStore`, `org.dragonrider.conf.XmlParser`, `org.dragonrider.utils.Util`. The Javadoc author is listed as Jerome VAN DER LINDEN.

## Gotchas

- **Path format:** the path must start with `/` and must not end with `/`. Otherwise the constructor throws `IllegalArgumentException`. Both constructors require non-null `client` and `path`, checked with `Util.assertNotNull`.
- **Instantiation:** the single-argument constructor builds an SSM client through the SDK default builder. Credentials and region come from the SDK's default provider chain. Use the two-argument constructor to supply your own client.
- **Name handling:** `readAllProperties()` and `listPropertyNames()` remove the prefix with `String.replace(path + "/", "")`, which replaces every occurrence, not only the leading one.
- **Inconsistent construction:** `readProperty` builds `EstateScroll(name, value)`, while `readAllProperties` builds `EstateScroll(value)` and keys the map by the stripped name. Check which form is needed when a property's name matters.
- **Exception mapping:** `deleteProperty` maps only `ParameterNotFoundException`. Errors from `createOrUpdate` are not described here.
- **Thread safety:** not addressed in the visible code. The class holds only the `client` and `path` fields.
