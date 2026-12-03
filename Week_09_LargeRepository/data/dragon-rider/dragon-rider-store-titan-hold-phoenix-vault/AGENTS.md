# dragon-rider-store-titan-hold-phoenix-vault

This Maven jar module is the Phoenix Vault store for the dragon-rider project. It depends on the titan-hold DynamoDB SDK and on the core and JSON utility modules. Its code and resources live under `src/`.

## Important files

- `pom.xml`: Module descriptor. Parent is `org.dragon-rider:dragon-rider-parent:1.8.3`, packaging is `jar`, and the module version comes from the parent.
  - Property `titan-hold.sdk.phoenix-vault.version` pins `aws-java-sdk-dynamodb` to `1.11.507`. Change the version here, not on the dependency.
  - Property `license.licenseResolver` points to `${project.baseUri}/../src/license`.
  - Compile dependencies: `dragon-rider-core`, `dragon-rider-utils-json`, `aws-java-sdk-dynamodb`, `httpclient`, `slf4j-api`, and `cloud.localstack:localstack-utils:0.1.18`. `localstack-utils` has no test scope, so it ships on the compile classpath.
  - Test-scope dependencies: `dragon-rider-test`, `junit`, `jcl-over-slf4j`, `logback-classic`, `mockito-core`, and `spring-test`.

## Subfolders

- `src/`: Source root with no files of its own. It contains `main/` (application code and DynamoDB table definitions), `test/` (tests and test properties), and `site/` (Maven site skin). See `src/AGENTS.md`, then the AGENTS.md in the owning subfolder.

## Gotchas

- Change the titan-hold SDK version by editing the `titan-hold.sdk.phoenix-vault.version` property. Editing the `aws-java-sdk-dynamodb` dependency directly bypasses it.
- `localstack-utils` is compile scope. Because it is not declared as test scope, it is available to main code as well as tests.
- Test-scope dependencies such as `mockito-core` and `spring-test` are unavailable to main code.
- `src/AGENTS.md` lists the store classes (`PhoenixVaultClient<T>`, `PhoenixVaultConstants`), the DynamoDB table names in `main/config/`, and the `dragon-rider.store.phoenix-vault.*` test property keys. Read the AGENTS.md files in `src/main/` and `src/test/` for instantiation, configuration, lifecycle, and thread-safety details before changing those classes.
