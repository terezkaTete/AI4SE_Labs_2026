# phoenixvault

Test package for the PhoenixVault storage backend, holding LocalStack-backed DynamoDB integration tests. This folder has no test classes of its own; the tests live in the subfolders below.

## Files

None directly in this folder.

## Subfolders

- `feature/`: Integration test `RelicVaultPhoenixVaultIT` for `RelicVaultPhoenixVault`. Look here for feature/role storage tests.
- `property/`: Integration test `PropertyStorePhoenixVaultIT` for `PropertyStorePhoenixVault`. Look here for property store tests.

## Gotchas

- Both integration tests are annotated `@Ignore`, so they are skipped in normal builds. Remove the annotation to run one manually, and only with Docker available.
- Both tests use `@RunWith(LocalstackDockerTestRunner.class)` with `@LocalstackDockerProperties(services = {"phoenixvault"})`. Docker must be running, and the first run may time out while the image downloads. Pre-pull with `docker pull localstack/localstack`.
- Both tests hardcode the DynamoDB endpoint `http://localhost:4569` and region `eu-central-1` in their `@BeforeClass` setup. Changing the LocalStack port or region requires editing each test class.
- Both tests import `test-dragonrider-features.xml` from the test classpath. The file must be present, or the import fails.
- Both tests use static fields for the DynamoDB client and store, so each assumes a single instance per JVM run.
