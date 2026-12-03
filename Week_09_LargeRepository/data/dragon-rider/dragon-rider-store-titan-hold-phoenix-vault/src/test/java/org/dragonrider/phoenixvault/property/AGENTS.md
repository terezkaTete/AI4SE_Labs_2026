# property

Contains the integration test for the `PropertyStorePhoenixVault` property store. The test runs against a LocalStack DynamoDB endpoint, so it is skipped by default. Only the single `PropertyStorePhoenixVaultIT` class lives here.

## Files

- `PropertyStorePhoenixVaultIT.java` - JUnit 4 integration test extending `PropertyStoreTestSupport` (from `org.dragonrider.test.propertystore`, a test-support module). It supplies the store through `initPropertyStore()`, which returns a `PropertyStorePhoenixVault` built on an `AmazonDynamoDB` client.
  - Annotations: `@RunWith(LocalstackDockerTestRunner.class)`, `@LocalstackDockerProperties(services = {"phoenixvault"})`, `@Ignore`.
  - `@BeforeClass init()`: creates the DynamoDB client with `AmazonDynamoDBClientBuilder` pointed at `http://localhost:4569` in region `eu-central-1`, constructs `new PropertyStorePhoenixVault(client)`, and calls `importPropertiesFromXmlFile("test-dragonrider-features.xml")`.
  - `@AfterClass clean()`: calls `shutdown()` on the DynamoDB client.
  - Works with: `PropertyStorePhoenixVault` (in `org.dragonrider.phoenixvault.property`, main code), the LocalStack test runner (`cloud.localstack.docker`), and the AWS SDK v1 DynamoDB client.

## Gotchas

- The class is annotated `@Ignore`, so it does not run in normal test builds. Remove the annotation to run it manually.
- It requires Docker. The LocalStack container must expose the DynamoDB endpoint on port 4569, because the hardcoded endpoint `http://localhost:4569` is what the client uses.
- The first run may time out while Docker pulls the image. Run `docker pull localstack/localstack` beforehand.
- The XML file `test-dragonrider-features.xml` must be on the test classpath when `init()` runs, or the import fails.
- The region `eu-central-1` and the endpoint are hardcoded and are not read from configuration.
- Static fields hold the client and store, so the test assumes one class instance per JVM run.
