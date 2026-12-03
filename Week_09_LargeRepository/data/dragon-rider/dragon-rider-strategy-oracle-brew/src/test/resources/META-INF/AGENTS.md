# META-INF

This folder holds the Drools/KIE module descriptor for the test classpath of `dragon-rider-strategy-oracle-brew`. It defines the KIE base and session that tests use to load the strategy rules.

## Files

- `kmodule.xml`: KIE module descriptor (namespace `http://jboss.org/kie/6.0.0/kmodule`).
  - `<kbase name="SampleDRAGONRIDEROracleBrewtrategy" packages="">`: the knowledge base. `packages` is empty, so this file adds no package filter.
  - `<ksession name="dragon-riderOracleBrewStrategy"/>`: the stateful session nested under the kbase. Tests look it up by this name.

## Gotchas

- The file is read from `META-INF/kmodule.xml` on the classpath. It is in `src/test/resources`, so it applies to tests only, not to the main build.
- Session lookup is by name. Calling a session name that does not match `dragon-riderOracleBrewStrategy` exactly will fail to resolve. The kbase and ksession names are separate and must be referenced correctly.
- `packages=""` means the kbase does not restrict which rule packages it loads. Any rule files on the test classpath can be picked up. Rules placed elsewhere in the repository may therefore affect tests unexpectedly.
- The file's header is a license block from the `#%L`/`#L%` template. Keep it intact when editing, since the build tooling uses these markers.
- The XML declares no `<kbase>` `default` attribute and no `<ksession>` type or model options, so the defaults of the KIE version in use apply.
