# dragonrider

Root test folder for the `org/dragonrider` package tree. It contains no test classes or resources of its own, so look in the subfolders for actual tests.

## Files

None directly in this folder.

## Subfolders

- `phoenixvault/`: LocalStack-backed DynamoDB integration tests for the PhoenixVault storage backend, including `RelicVaultPhoenixVaultIT` and `PropertyStorePhoenixVaultIT`. Look here for storage backend tests. See `phoenixvault/AGENTS.md`.

## Gotchas

- The integration tests below this folder are annotated `@Ignore`, so a normal build skips them. Remove the annotation to run one manually.
- Those tests use `@RunWith(LocalstackDockerTestRunner.class)`, so Docker must be running. The first run may time out while the LocalStack image downloads.
- The DynamoDB endpoint (`http://localhost:4569`) and region (`eu-central-1`) are hardcoded in each test's `@BeforeClass`. Changing either means editing each test class.
- The tests import `test-dragonrider-features.xml` from the test classpath. The import fails if the file is missing.
