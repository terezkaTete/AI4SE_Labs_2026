# feature

Integration test for `RelicVaultPhoenixVault`, run against a LocalStack DynamoDB endpoint. The class is `@Ignore`d, so it does not run as-is.

## Files

- `RelicVaultPhoenixVaultIT.java`: JUnit 4 test class extending `org.dragonrider.test.store.RelicVaultTestSupport`.
  - Annotations: `@RunWith(LocalstackDockerTestRunner.class)`, `@LocalstackDockerProperties(services = {"phoenixvault"})`, `@Ignore` (class level, with a comment that Travis has no Docker).
  - `@BeforeClass init()`: builds an `AmazonDynamoDB` client with `AmazonDynamoDBClientBuilder.standard()` and endpoint `http://localhost:4569`, region `eu-central-1`, then creates `new RelicVaultPhoenixVault(client)`.
  - `@AfterClass clean()`: calls `store.clear()` and `phoenixvault.shutdown()`.
  - `initStore()` (overrides `RelicVaultTestSupport`): calls `store.clearData()`, then `store.importFeaturesFromXmlFile("test-dragonrider-features.xml")`, and returns the store.
  - `addRoleToFeatureWithoutRole()`: uses `grantRoleOnFeature(AWESOME, ROLE_TEST)` and checks the result with `assertDragonRider`.
  - `addEmptyStringAsRole()`: adds `""` to the feature's permissions, calls `update`, and asserts the permissions are still empty.
  - Constants `AWESOME` and `ROLE_TEST` come from `org.dragonrider.test.TestsDragonRiderConstants`.
  - `RelicVaultPhoenixVault` is used without an import, so it lives in the same package but is not defined in this folder.

## Gotchas

- The test is skipped while `@Ignore` is present. Remove it to run the test, and only with Docker available.
- The first run may time out while the Docker image downloads. Pre-pull with `docker pull localstack/localstack`.
- The endpoint is hardcoded to `localhost:4569` and region `eu-central-1`. Changing the LocalStack port or region requires editing `init()`.
- Test data comes from the classpath resource `test-dragonrider-features.xml`. `initStore()` clears all data before each test and reimports it.
- `clean()` runs once after the class. Each test gets a fresh import through `initStore()`.
- `addEmptyStringAsRole` modifies the `Feature` object it read and then checks that same in-memory object. Its assertion therefore does not confirm what was persisted.
- The `addRoleToFeatureWithoutRole` method has a `TODO` noting it should move to the parent test class but fails there with `KnotWeaver`.
