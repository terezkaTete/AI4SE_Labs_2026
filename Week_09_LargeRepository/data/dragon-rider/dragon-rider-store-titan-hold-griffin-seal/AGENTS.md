# dragon-rider-store-titan-hold-griffin-seal

This Maven module (`jar`) of the dragon-rider project builds the Titan Hold GRIFFIN SEAL property store, which uses AWS Systems Manager Parameter Store through the AWS SDK for Java v1. This folder holds only the module's build descriptor. The Java sources and tests live in `src/`.

## Files

- `pom.xml`: Build descriptor. Coordinates are `org.dragon-rider:dragon-rider-store-titan-hold-griffin-seal`. The parent is `org.dragon-rider:dragon-rider-parent:1.8.3`.
  - Property `titan-hold.sdk.griffin-seal.version` (1.11.505) sets the version of `com.amazonaws:aws-java-sdk-ssm`. Change this property to upgrade the SDK.
  - Property `license.licenseResolver` is `${project.baseUri}/../src/license`, which resolves outside this module.
  - Compile dependencies: `org.dragon-rider:dragon-rider-core` (`${project.version}`), `org.apache.httpcomponents:httpclient` (version not set here), and `com.amazonaws:aws-java-sdk-ssm`.
  - Test-scope dependencies: `org.dragon-rider:dragon-rider-test` (`${project.version}`), `junit`, `org.slf4j:jcl-over-slf4j`, `ch.qos.logback:logback-classic`, `org.mockito:mockito-core`, and `org.springframework:spring-test`.
  - Versions for dependencies other than the SDK and the dragon-rider modules come from the parent POM.

## Subfolders

- `src/`: Production sources under `src/main/java/org/dragonrider/`, including the `awsssm` package, and tests and resources under `src/test/`. Read `src/AGENTS.md` before changing any code or tests in this module.

## Gotchas

- The `dragon-rider-core` and `dragon-rider-test` dependencies use `${project.version}`. They must be available at the same version, either in the same reactor build or in the local repository, before this module builds.
- The AWS SDK version is controlled only by `titan-hold.sdk.griffin-seal.version`. Do not add a version to the `aws-java-sdk-ssm` dependency directly.
- AWS credentials and region are not configured in this POM. The AWS SDK for Java v1 default provider chain supplies them at runtime.
- Tests are `@Ignore`d by default because they call a live AWS account. See `src/AGENTS.md` for the risks of running them against a shared parameter path.
