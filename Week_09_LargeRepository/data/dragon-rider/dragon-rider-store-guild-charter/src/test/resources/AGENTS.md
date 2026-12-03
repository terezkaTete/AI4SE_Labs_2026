# resources

Test resource files for `dragon-rider-store-guild-charter`. They hold sample property and XML configuration used by tests, with the same keys and values in both formats.

## Files

- `application.properties`: Flat key/value test properties: `a=AMER`, `b=12`, `c=12.5`, `d=true`, `e=hello`, `f=12,13,14`, `g=DEBUG`. Keys match the `name` attributes in `dragon-rider-properties.xml`.
- `dragon-rider-configuration.xml`: Sample `<dragon-rider>` config using the `http://www.dragon-rider.org/schema/dragon-rider` namespace. Defines typed properties (`propInt`, `propLong`, `propShort`, `propString`, `propBool`, `propBool2`, `propDouble`, `propFloat`, `propBigInt`, `propBigDec`, `propByte`), list properties (`propList=a,b,c`, `propEmptyList=""`), and `name=Connor`.
- `dragon-rider-properties.xml`: Sample `<dragon-rider>` config with the same keys as `application.properties`. Property `a` has a `<fixedValues>` list (`AMER`, `EAST`, `EAST`, `EAST`). Property `e` has `description="comment"`. Property `g` has `type="org.dragon-rider.property.PropertyLogLevel"`. A commented-out example for a multi-value property `h` is included.

## Gotchas

- Both XML files reference the schema as `../../main/resources/dragon-rider-1.4.0.xsd` using a relative path. The schema is only resolved correctly when the file is read from this folder layout.
- The XML headers name the module `dragon-rider-core`, while `application.properties` names `dragon-rider-ember-ledger`. Check the license headers before copying any file elsewhere.
- `application.properties` says that properties cannot reflect the whole XML file. Only the keys shared with `dragon-rider-properties.xml` are covered there.
- The `fixedValues` list in `dragon-rider-properties.xml` contains `EAST` three times. Tests that check allowed values for `a` should expect this duplicate.
- `propByte` is `123`, which is within the byte range. `propEmptyList` is an empty string and tests list parsing against it.
- This folder has no Java classes. The loader that reads these files is not in this folder, so look for it in the `dragon-rider-core` module.
