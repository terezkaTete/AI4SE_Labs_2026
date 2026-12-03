# citadelwatch

Spring-managed JMX MBeans that expose DragonRider feature management through CITADELWATCH. The beans in this package wrap the `DragonRider` and `RelicVault` APIs from `org.dragonrider` and `org.dragonrider.core`.

## Files

- `DRAGONRIDERMBean.java`: `@Component`, `@ManagedResource(objectName = "org.dragonrider.citadelwatch:type=DRAGONRIDER")`. Holds an `@Autowired` `DragonRider dragonrider` field, with `getDragonRider()` and `setDragonRider(...)`.
  - `@ManagedAttribute getFeaturesStatus()`: returns a `Map<String, Boolean>` of feature id to `Feature.isEnable()`, from `getFeatures()`. Returns an empty map when there are no features.
  - `enableFeature(String featureId)` and `disableFeature(String featureId)`: delegate to `DragonRider.enable` and `DragonRider.disable`.
  - `getPermissions(String featureId)`: returns `getFeature(featureId).getPermissions()`.
  - `grantRoleOnFeature(String authRole, String featureId)` and `removeAuthRoleFromFeature(String authRole, String featureId)`: delegate to `getRelicVault().grantRoleOnFeature` and `removeRoleFromFeature`.
- `RelicVaultMBeanSpring.java`: `@Component`, `@ManagedResource(objectName = "org.dragonrider.citadelwatch:type=RelicVaultMBeanSpring")`, implements `org.dragonrider.core.RelicVault`. Exposes `enable`, `disable`, `exist`, `create`, and `read` as `@ManagedOperation` and forwards them to `internalStore`. The other `RelicVault` methods are stubs.
- `RelicVaultMBean.java`: empty public class with no annotations or members. It is not a Spring bean and is not exported. Do not confuse it with `RelicVaultMBeanSpring`.
- `package-info.java`: package Javadoc, "Provide MBean to work on features through CITADELWATCH." Its license header names `dragonrider-core`, not this module.

## Subfolders

- `client/`: three empty placeholder classes (`EventRepositoryCitadelWatchClient`, `PropertyStoreCitadelWatchClient`, `RelicVaultCitadelWatchClient`) with no behavior yet. Look here only when working on client declarations for remote stores.

## Gotchas

- **`internalStore` is never assigned.** Its `@Autowired` annotation is commented out and it has no setter. Nothing in this folder sets it, so `enable`, `disable`, `exist`, `create`, and `read` on `RelicVaultMBeanSpring` will throw `NullPointerException` as the code stands.
- **Stub methods in `RelicVaultMBeanSpring`** (marked `TODO`): `readAll`, `delete`, `update`, `grantRoleOnFeature`, `removeRoleFromFeature`, `enableGroup`, `disableGroup`, `addToGroup`, `removeFromGroup`, `clear`, `importFeatures`, and `createSchema` do nothing. `existGroup` returns `false`. `readAll`, `readGroup`, and `readAllGroups` return `null`.
- **`getPermissions` has no null check.** If `getFeature(featureId)` returns `null` for an unknown id, the call fails.
- **Copy-pasted MBean descriptions.** `RelicVaultMBeanSpring.read` is described as "Disable feature from its identifier". The `create` parameter `feature_UID` is described as "Identifier of feature to enable".
- **Exporter configuration is not here.** The `objectName` values are the JMX names. This folder does not show how the MBean exporter is enabled or configured.
- **Lifecycle and threading.** The beans have no scope annotation, so they are Spring singletons. Nothing here is synchronized.
- **Instantiation.** Spring creates both beans through component scanning. Their `DragonRider` and `RelicVault` dependencies come from the application context, and this folder has no init-params or config keys.
