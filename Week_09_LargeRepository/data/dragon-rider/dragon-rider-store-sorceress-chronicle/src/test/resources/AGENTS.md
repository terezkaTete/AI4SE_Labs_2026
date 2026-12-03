# resources

Test resources for the `dragon-rider-store-sorceress-chronicle` module. It holds a sample feature-configuration XML and a CQL script of ad-hoc Cassandra queries. Nothing here is loaded by name in the files shown, so check the test sources that reference these files before changing them.

## Files

- `dragon-rider.xml`: Sample feature configuration in the `http://www.dragon-rider.org/schema/dragon-rider` namespace, validated against `dragon-rider-1.2.0.xsd`. It covers:
  - `<feature uid enable description>`: a single feature. `AwesomeFeature` and `first` are enabled; `second` and `third` are disabled.
  - `<feature-group name>`: groups `GRP0` and `GRP1` containing features.
  - `<security><role name>`: roles per feature (`USER`, `ADMINISTRATOR`, `BETA-TESTER`).
  - `<flipstrategy class>` with `<param name value>`: on `forth`, `ExpressionFlipStrategy` with `expression` = `third | second`.
  - Header comment says module `dragon-rider-core`.
- `sorceress-chronicle-test-queries.sql`: Manual CQL script (Cassandra/cqlsh) with sample `INSERT`/`UPDATE`/`DELETE`, `CREATE INDEX`, `CREATE TABLE`, `ALTER TABLE`, and `SELECT` statements against `dragon-rider.features`, `users`, `latest_temperatures`, and `audit`. It is not a test fixture with assertions.

## Gotchas

- The SQL script is not runnable as written:
  - `dragon-rider.features` uses an unquoted hyphen in the keyspace name.
  - The column is `FEAT_UID` in some statements and `UID` in others.
  - `CREATE TABLE latest_temperatures` has a trailing comma before `)`.
  - The `latest_temperatures` insert uses typographic quotes (`’ ′`) instead of `'`.
  - `CONSISTENCY ALL;` is a cqlsh shell command, not CQL.
  - `UPDATE features SET ...` and `UPDATE dragon-rider.features ...` target different names.
- In `dragon-rider.xml`, the `flipstrategy` class is written as `org.dragon-rider.strategy.el.ExpressionFlipStrategy`. The hyphen makes it an invalid Java package name, so confirm that the loader resolves this string as intended.
- The XML must conform to the `dragon-rider-1.2.0.xsd` schema referenced in its `xsi:schemaLocation`. Keep the namespace and schema version in sync with the parser.
- Feature `uid` values are used as identifiers, so they should stay unique across `<feature>` elements, including those inside groups.
