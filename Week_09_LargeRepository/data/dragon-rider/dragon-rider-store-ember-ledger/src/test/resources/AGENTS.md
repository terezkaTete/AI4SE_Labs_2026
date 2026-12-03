# resources

Test fixtures for the dragon-rider-store-ember-ledger module. These files hold sample property definitions in a plain `.properties` file and two dragon-rider XML formats, used by tests to exercise property loading and typing.

## Files

- `application.properties`: Flat key=value file with keys `a` to `g` (`a=AMER`, `b=12`, `c=12.5`, `d=true`, `e=hello`, `f=12,13,14`, `g=DEBUG`). The header notes that properties cannot express the full XML structure, so only the key names match the XML files.
- `dragon-rider-configuration.xml`: Dragon-rider XML with a `<properties>` block of typed values: `propInt`, `propLong`, `propShort`, `propString`, `propBool`, `propBool2`, `propDouble`, `propFloat`, `propBigInt`, `propBigDec`, `propByte`, `propList` (`a,b,c`), `propEmptyList` (empty), and `name` (`Connor`).
- `dragon-rider-properties.xml`: Dragon-rider XML defining properties `a` through `g`.
  - `a` has a `<fixedValues>` list (`AMER`, `EAST`, `EAST`, `EAST`). `EAST` is repeated.
  - `e` has `description="comment"`.
  - `g` has `type="org.dragon-rider.property.PropertyLogLevel"`.
  - A commented-out `h` example shows the multi-value `PropertyListInt` form, but it is not active.

## Gotchas

- Both XML files point `xsi:schemaLocation` at `../../main/resources/dragon-rider-1.4.0.xsd`. This relative path resolves to `src/main/resources` and only works when the file is read from this location.
- `dragon-rider-properties.xml` is the only file that uses `fixedValues`, `description`, and `type`. Do not assume these attributes exist in `dragon-rider-configuration.xml`.
- Keys in `application.properties` must match the names in the XML files (`a` to `g`) if tests compare the sources.
- `a` lists `EAST` three times, so tests that check fixed-value uniqueness will see a duplicate.
- The value of `propEmptyList` is an empty string, not a missing key. Tests that expect a list will get an empty value.
- This folder has no code. The classes that load these files are not in this folder, so check the module's test sources for how they are read.
