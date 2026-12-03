# resources

Test resources for the `dragon-rider-store-titan-hold-phoenix-vault` module. This folder holds a single properties file that configures the Phoenix Vault store's DynamoDB-style table names and billing settings for tests.

## Important files

- `dragon-rider-phoenix-vault.properties` - Test configuration for the Phoenix Vault store. Keys follow the pattern `dragon-rider.store.phoenix-vault.<feature|property>.table.<name|billing|billing.rcu|billing.wcu>`.
  - `dragon-rider.store.phoenix-vault.feature.table.name` = `dragon-rider-features-table` - table name for features.
  - `dragon-rider.store.phoenix-vault.feature.table.billing` = `PROVISIONED` - billing mode for the features table.
  - `dragon-rider.store.phoenix-vault.feature.table.billing.rcu` = `10` - read capacity units for the features table.
  - `dragon-rider.store.phoenix-vault.feature.table.billing.wcu` = `8` - write capacity units for the features table.
  - `dragon-rider.store.phoenix-vault.property.table.name` = `dragon-rider-properties-table` - table name for properties.
  - `dragon-rider.store.phoenix-vault.property.table.billing` = `PROVISIONED` - billing mode for the properties table.
  - `dragon-rider.store.phoenix-vault.property.table.billing.rcu` = `10` - read capacity units for the properties table.
  - `dragon-rider.store.phoenix-vault.property.table.billing.wcu` = `8` - write capacity units for the properties table.

## Gotchas

- Keys are read by the module's test code (for example, a configuration loader in `src/test/java`); this folder holds only the values. Check that loader for the exact key lookup before renaming any key.
- Changing a key name here without updating the code that reads it will silently fall back to defaults or fail at test startup, depending on the loader.
- Billing mode is `PROVISIONED`, so the `.rcu` and `.wcu` values apply; they are ignored if the mode is changed to a pay-per-request mode.
- The file has an Apache 2.0 license header that must be preserved in any edits.

## Subfolders

None.
