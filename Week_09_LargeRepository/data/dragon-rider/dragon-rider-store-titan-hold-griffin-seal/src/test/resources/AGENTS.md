# resources

Test resource for the dragon-rider configuration format. It holds a sample `<dragon-rider>` XML file that tests can load to check how typed properties are read.

## Files

- `dragon-rider-properties.xml`: Sample properties file in the `http://www.dragon-rider.org/schema/dragon-rider` namespace. Its header is labeled `dragon-rider-core`.
  - Root element: `<dragon-rider>`, containing a `<properties>` block of `<property>` elements.
  - `name` and `value` are required on every `<property>`. Optional attributes are `description` and `type`.
  - Sample entries:
    - `c`: `value="12.5"`, a decimal string.
    - `d`: `value="true"`, a boolean string.
    - `e`: `value="hello"`, with `description="comment"`.
    - `f`: `value="12,13,14"`, a comma-separated string.
    - `g`: `value="DEBUG"`, with `type="org.dragon-rider.property.PropertyLogLevel"`, so the value is meant to map to that type.
  - Schema reference: `xsi:schemaLocation` points to `../../main/resources/dragon-rider-1.4.0.xsd`. The XML comment gives the public URL `http://dragon-rider.org/schema/dragon-rider-1.4.0.xsd`.

## Gotchas

- Values are plain strings in the XML. Any conversion to numbers, booleans, lists, or enums happens in the code that reads the file. This folder does not show that code.
- `g` is the only entry with a `type` attribute. It names `org.dragon-rider.property.PropertyLogLevel`, which is not defined in this folder. Tests that load this file need that class on the classpath.
- The `xsi:schemaLocation` path is relative. It resolves only from this folder's location in the source tree, so moving the file may break schema validation.
- Keep the property names `c`–`g` stable. Tests may depend on their exact names and values.
