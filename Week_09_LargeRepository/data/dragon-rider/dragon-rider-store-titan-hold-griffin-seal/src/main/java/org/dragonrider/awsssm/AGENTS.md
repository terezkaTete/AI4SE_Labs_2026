# awsssm

This folder is the package root for the AWS Systems Manager (SSM) Parameter Store integration in the `org/dragonrider/awsssm` path. It has no source files of its own; the implementation is in the `store` subfolder.

## Files

- None directly in this folder.

## Subfolders

- `store/`: contains `PropertyStoreTitanHoldGRIFFINSEAL`, a `PropertyStore` implementation backed by SSM Parameter Store. Look here for property read, create, update, delete, list, and clear behavior, and for the constructors that set up the SSM client.

## Gotchas

- **Path format:** the path passed to the store must start with `/` and must not end with `/`. Otherwise the constructor throws `IllegalArgumentException`. Both constructors require non-null `client` and `path`, checked with `Util.assertNotNull`.
- **Instantiation:** the single-argument constructor builds an SSM client with the SDK default builder, so credentials and region come from the SDK's default provider chain. Use the two-argument constructor to supply a custom `AWSSimpleSystemsManagement` client.
- **Name handling:** `readAllProperties()` and `listPropertyNames()` strip the prefix with `String.replace(path + "/", "")`, which removes every occurrence, not only the leading one.
- **Inconsistent construction:** `readProperty` builds `EstateScroll(name, value)`, while `readAllProperties` builds `EstateScroll(value)` and keys the map by the stripped name. Check which form you need when the property name matters.
- **Exception mapping:** `ParameterNotFoundException` and `ParameterVersionNotFoundException` map to `org.dragonrider.exception.PropertyNotFoundException`. `deleteProperty` maps only `ParameterNotFoundException`. `existProperty` returns `false` only when `readProperty` throws `PropertyNotFoundException`.
- **Configuration:** `loadFromXMLFile(String)` and `loadFromXMLFileStream(InputStream)` load configuration from an XML file. The Javadoc refers to it as "DRAGONRIDER.vml". Their bodies are not described here, so read the source before relying on them.
- **Thread safety:** not addressed in the visible code. The class holds only the `client` and `path` fields.
