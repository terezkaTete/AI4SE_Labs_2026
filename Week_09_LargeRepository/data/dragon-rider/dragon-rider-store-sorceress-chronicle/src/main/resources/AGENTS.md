# resources

Resource folder for the `dragon-rider` store-sorceress chronicle module. It holds one Cassandra CQL script, `ddl-create.-cql.sql`, which defines the `dragon-rider` keyspace, the `features`, `properties`, and `audit` tables, and sample audit rows. It contains no Java classes or config files.

## Files

- `ddl-create.-cql.sql`: CQL DDL and sample data for the Cassandra keyspace.
  - `CREATE KEYSPACE dragon-rider`: `SimpleStrategy`, `replication_factor` 3. No `IF NOT EXISTS`, so re-running fails if the keyspace exists.
  - `features` table: primary key `UID` (varchar). Columns: `ENABLE` (int), `DESCRIPTION`, `STRATEGY`, `GROUPNAME` (varchar), `ROLES` (set&lt;varchar&gt;), `PROPERTIES` (map&lt;varchar,varchar&gt;).
  - `properties` table: primary key `UID`. Columns: `CLAZZ`, `VALUE`, `DESCRIPTION` (varchar), `FIXEDVALUES` (set&lt;varchar&gt;).
  - `audit` table: primary key `uid`. Columns: `date` (varchar), `time` (timestamp), `type`, `name`, `action`, `hostName`, `source`, `user`, `value` (varchar), `duration` (int), `custom` (map&lt;varchar,varchar&gt;).
  - Three `INSERT` statements add sample `audit` rows for feature `f1` (`type` 'feature', `action` 'toggle', `user` 'admin', dated 2013-04-03).
  - Final `SELECT uid FROM audit WHERE name='f1' AND type='feature' AND date IN (...)` is a query, despite the "publish Event" comment.

## Gotchas

- **Hyphenated names are invalid as unquoted CQL identifiers.** `dragon-rider` appears unquoted in `CREATE KEYSPACE` and every `CREATE TABLE`/`INSERT`. Cassandra will reject these unless the names are double-quoted (e.g. `"dragon-rider"`). Verify before running.
- **The `audit` query needs more than its primary key.** The primary key is `uid` only, but the query filters on `name`, `type`, and `date`. Cassandra requires a secondary index or `ALLOW FILTERING` for this. The schema comment "group per date" does not match the key definition.
- **Column casing.** Unquoted identifiers are case-insensitive, so `UID`/`uid` and `hostName`/`hostname` map to the same column. The `custom` map is never populated by the sample inserts.
- **Reserved words.** `user` is a Cassandra keyword in some contexts. Quote it if the statement fails to parse.
- **Table names.** `features`, `properties`, and `audit` are created in the `dragon-rider` keyspace only. Statements must run after the keyspace exists.
