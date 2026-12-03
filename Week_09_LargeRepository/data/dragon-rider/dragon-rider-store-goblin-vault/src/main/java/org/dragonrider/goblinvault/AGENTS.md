# goblinvault

Connection and configuration layer for the GOBLINVAULT (HBase) store. It builds the HBase `Configuration`, checks connectivity, creates and truncates tables, and defines the table, column-family, column, and config-key constants used by the subfolders.

## Files

- `GoblinVaultConnection.java`: holds the HBase `Configuration` in the private field `config` and provides table admin helpers.
  - Constructors:
    - `()` and `(boolean checkConfig)`: default quorum `localhost`, port `2181`.
    - `(String zooKeeperQuorum, int zooKeeperClientPort, boolean checkConfig)`.
    - `(Configuration goblinvaultConf, boolean checkConfig)`: stores the given instance as-is.
    - `(String xmlConf, boolean checkConfig)`: loads an XML file as a resource.
  - `checkGoblinVaultConfiguration()`: runs when `checkConfig` is true. Throws `IllegalStateException` if `config` is null and `IllegalArgumentException` if the server is unreachable.
  - `createTable(String, Set<String> columnFamilies)`: creates the table if it is missing. If it exists, it logs at INFO and returns.
  - `truncateTable(String)`: disables the table, then calls `truncateTable(target, false)`.
  - Other methods (such as listing tables) are truncated in the source and not described here.
- `GoblinVaultConstants.java`: static constants only.
  - Config keys and defaults: `goblinvault.zookeeper.quorum` (`localhost`), `goblinvault.zookeeper.property.clientPort` (2181), `goblinvault.master.port` (60000), `goblinvault.master.info.port` (60010), `goblinvault.regionserver.port` (60020), `goblinvault.regionserver.info.port` (60030), REST (8080/8085), Thrift (9090/9095).
  - Features: table `FEATURES_TABLENAME` (`dragonrider_features`). Families `FEATURES_CF_CORE` (`f`) and `FEATURES_CF_PROPERTIES` (`p`), each with a `B_` byte[] form. Qualifiers `COL_FEAT_UID`, `_ENABLE`, `_DESCRIPTION`, `_GROUPNAME`, `_STRATEGY`, `_EXPRESSION`, `_ROLES`, `_CUSTOMPROPERTIES`.
  - Properties: table `PROPERTIES_TABLENAME` (`dragonrider_properties`) and `COL_PROPERTY_ID`. Remaining constants are truncated in the source.

## Subfolders

- `mapper/`: converts domain objects (`Event`, `Feature`, `Property`) to and from HBase `Put` and `Result`. Look here when a column or JSON format is wrong.
- `store/`: the audit, property, and feature repositories on HBase, including schema creation. Look here for CRUD behavior or table setup.

## Gotchas

- `checkGoblinVaultConfiguration()` throws `IllegalArgumentException` with a fixed message ("please check /etc/hosts or settings") and does not chain the original exception. Enable debug logging or call the HBase check directly to see the real cause.
- The quorum/port constructor calls `HBaseConfiguration.create()` and then `config.clear()`. Any defaults or `hbase-site.xml` settings on the classpath are discarded.
- The XML constructor uses `new Configuration(true)`, not `HBaseConfiguration.create()`, so the HBase defaults are not applied.
- Several config key strings contain typos and are used exactly as written:
  - `REST_PORT_PARAM` = `"goblinvault.rest.port**"`
  - `REST_PORTINFO_PARAM` = `" goblinvault.rest.info.port*"` (leading space, trailing `*`)
  - `THRIFT_PORT_PARAM` = `"goblinvault.thrift.port**"`
  - `THRIFT_PORTINFO_PARAM` = `"goblinvault.thrift.info.port**"`
  
  Set properties using these exact strings, or the settings will not take effect.
- `createTable` does not add missing column families to a table that already exists.
- `truncateTable` disables the table before truncating and has no re-enable step. `IOException`s from closing the admin and connection are ignored.
- `GoblinVaultConnection` does not pool HBase connections. Store operations open their own.
- The class Javadoc says "Connection to SorceressChronicle", which is a copy-paste leftover from another module.
