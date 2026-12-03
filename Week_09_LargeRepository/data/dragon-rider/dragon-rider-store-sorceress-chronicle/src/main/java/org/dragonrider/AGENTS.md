# dragonrider

This folder is the `org.dragonrider` package root of the dragon-rider Maven project. It contains no classes directly and groups the package subfolders, currently the SorceressChronicle (DataStax driver) backend support.

## Files

None directly in this folder.

## Subfolders

- `sorceresschronicle/`: Connection setup, constants, CQL statement building and row-to-bean mapping for the SorceressChronicle backend. Look here for Cassandra connection, keyspace, schema or query-mapping issues, and read its `AGENTS.md` first. Its `store/` subfolder holds the persistence classes.
