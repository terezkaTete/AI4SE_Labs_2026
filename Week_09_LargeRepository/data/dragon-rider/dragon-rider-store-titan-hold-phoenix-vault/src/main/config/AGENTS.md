# config

This folder holds DynamoDB table definitions for the phoenix vault store: JSON request bodies for creating the `dragonridergonriderfeatures` and `dragonridergonriderproperties` tables. Each file uses the DynamoDB CreateTable request shape.

## Files

- `create-feature-phoenix-vault-table.json`: Defines table `dragonridergonriderfeatures`.
  - Partition (HASH) key: `featureUid` (S). No sort key.
  - GSI `dragonridergonriderfeaturesgroup`: HASH key `groupName` (S), projection `ALL`, provisioned 4 read / 4 write units.
  - Table: `BillingMode` `PROVISIONED`, 4 read / 4 write units.
- `create-property-phoenix-vault-table.json`: Defines table `dragonridergonriderproperties`.
  - Partition (HASH) key: `name` (S). No sort key, no GSI.
  - Table: `BillingMode` `PROVISIONED`, 4 read / 4 write units.

## Gotchas

- These files only describe table schemas. They contain no Java classes, and nothing in this folder configures application code. Java access code for these tables lives elsewhere in the module.
- Every attribute used in `KeySchema` or a GSI `KeySchema` must appear in `AttributeDefinitions`. Here `featureUid`, `groupName`, and `name` are all declared as type `S`.
- The GSI has its own `ProvisionedThroughput`, separate from the table's. Changing table capacity does not change the index capacity.
- `PROVISIONED` billing mode requires `ProvisionedThroughput` on the table and on each GSI, as these files set it.
- The GSI `groupName` attribute is not unique. Queries on the index can return multiple items, and the index projects all attributes.
- Changing a key schema or GSI definition after creation generally requires recreating the table. Edit these files only for new tables or migrations.
- Table and index names are hardcoded in these files. Keep any consuming code's names in sync with them.
