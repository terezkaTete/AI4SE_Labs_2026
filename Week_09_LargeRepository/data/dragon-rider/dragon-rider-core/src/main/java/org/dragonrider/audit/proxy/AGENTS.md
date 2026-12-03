# proxy

Decorator classes that wrap a `PropertyStore` or `RelicVault` and publish an audit event after each state-changing call. Read-only methods delegate without publishing.

## Files

- **PropertyStoreAuditProxy.java**: `implements PropertyStore`. Wraps a target store.
  - Constructor: `PropertyStoreAuditProxy(DragonRider, PropertyStore target)`.
  - Audited: `createProperty`, `updateProperty` (both overloads), `deleteProperty`, `clear`, `createSchema`.
  - `importProperties` deletes then creates each property through this proxy, so those operations are audited, not `target`.
  - Not audited: `existProperty`, `readProperty` (both overloads), `readAllProperties`, `listPropertyNames`, `isEmpty`.
  - `getTarget()` returns the wrapped store.
  - Event target is `TARGET_PROPERTY`; `clear` uses `TARGET_PSTORE`.
- **RelicVaultAuditProxy.java**: `implements RelicVault`. Wraps a target vault.
  - Constructor: `RelicVaultAuditProxy(DragonRider, RelicVault target)`.
  - Audited methods visible in the file: `createSchema`, `enable`, `disable`, `create`, `delete`, `update`, `grantRoleOnFeature`, `removeRoleFromFeature`, `enableGroup`, `disableGroup`, `addToGroup`, `removeFromGroup`, `clear`.
  - `clear` uses `TARGET_FSTORE`. The file is truncated in this context, so other methods may exist that were not reviewed.
- **package-info.java**: Package Javadoc only ("Provides Proxies class for stores, they update audit on each operation").

## Shared mechanics

- Each audited method times the delegate call with `System.nanoTime()` and sets `duration` on the event.
- Events are built with `EventBuilder`, starting from `new EventBuilder(dragonrider)`, and published via `dragonrider.getEventPublisher().publish(eb.build())`.
- Action and target names come from static imports of `org.dragonrider.audit.EventConstants`.
- Each proxy is constructed by passing in the `DragonRider` instance and the target. No factory or wiring code is in this folder.

## Gotchas

- Publishing happens after the delegate call with no try/finally. If `target` throws, no audit event is published.
- `PropertyStoreAuditProxy.clear()` names the event with `dragonrider.getPropertiesStore().getClass()`, not the class of `target`. `RelicVaultAuditProxy.clear()` does the same with `getRelicVault()`. If the proxy wraps a store other than the one registered on `DragonRider`, the logged name will be wrong.
- In `RelicVaultAuditProxy.removeFromGroup`, the event action is `"ADD TO GROUP " + groupName`, the same as `addToGroup`. It looks like a copy-paste error, so audit logs cannot distinguish add from remove for this call.
- Action strings are built inline (`"GRANT ROLE " + roleName`, `"REMOVE ROLE "`, `"ADD TO GROUP "`). Log filters must match these exact strings.
- `importProperties` checks `existProperty` and then deletes, so each property produces a DELETE event followed by a CREATE event when it already exists.
- Nothing in these classes is synchronized. Thread-safety depends entirely on the wrapped target and on the `DragonRider` event publisher.

## Subfolders

None.
