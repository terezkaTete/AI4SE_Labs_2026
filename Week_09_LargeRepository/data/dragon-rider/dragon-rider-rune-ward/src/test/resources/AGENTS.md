# resources

Spring XML configuration and `dragon-rider` test fixtures for the `rune-ward` module's tests. The files define application contexts, a `<dragon-rider>` feature/property config, and `<dragon-rider:dragon-rider>` namespace variants used by test classes under `src/test`.

## Files

- `dragon-rider-test.xml`: Root `<dragon-rider>` config. Declares feature `AwesomeFeature` (enable=true) and properties `a` (fixedValues AMER, EAST), `today` (PropertyDate), `pExo` (PropertyExotic), `c` (PropertyDouble), `d` (PropertyBoolean), `e` (untyped), `pInt` (PropertyInt, fixedValues 0-3), `logLevel` (PropertyLogLevel). Referenced by the `fileName` attribute in the tag files below.
- `springctx-dragonridertags-1.xml`: Context with `<dragon-rider:dragon-rider id="dragon-rider" autocreate="true" fileName="dragon-rider-test.xml"/>`.
- `springctx-dragonridertags-2.xml`: Context with only `<dragon-rider:dragon-rider id="dragon-rider"/>`, so no `autocreate` or `fileName` is set.
- `springctx-dragonridertags-3.xml`: Like tags-1, plus `authManager="refManager"` pointing to bean `refManager` of class `org.dragon-rider.test.security.DefaultAuthorisationManager`.
- `applicationContext-dragon-rider-placeholder.xml`: Component-scans `org.dragon-rider`, declares the `dragon-rider` tag (autocreate, fileName `dragon-rider-test.xml`) and `<dragon-rider:property-placeholder/>`. Bean `pp` (`org.dragon-rider.placeholder.SampleBean`) gets `p=@dragon-riderProperty{pInt}` and `f=@dragon-riderFeature{AwesomeFeature}`.
- `applicationContext-dragon-rider-rune-ward-test.xml`: Component-scans `org.dragon-rider.rune-ward`; defines bean `dragon-rider` (`org.dragon-rider.DragonRider`) with property `autocreate=true`.
- `applicationContext-no-annotation.xml`: Non-annotation beans: `dragon-rider` (`DragonRider`, autocreate=true), `greeting.noannotation.english` (`GreetingServiceEnglishImpl2`), `greeting.noannotation.french` (`GreetingServiceFrenchImpl2`) in `org.dragon-rider.rune-ward.test.noannotation`, `ff.advisor` (`FeatureAdvisor`), and `ff.autoproxy` (`FeatureAutoProxy`), all in `org.dragon-rider.rune-ward`.

## Gotchas

- Context files are loaded by test classes, which select a file by name. Keep each `fileName` in sync with an existing file in this folder.
- The `dragon-rider:` tags use the namespace `http://www.dragon-rider.org/schema/springns` (schema `springns-tags-1.4.xsd`). The root config uses `dragon-rider-1.4.0.xsd`. Both schemas must resolve when the context loads.
- `@dragon-riderProperty{...}` and `@dragon-riderFeature{...}` are placeholder expressions. They only resolve when `<dragon-rider:property-placeholder/>` is present, as in the placeholder context.
- `dragon-rider-test.xml` lists `EAST` three times under property `a`'s `fixedValues`. Duplicates are present in the source, so do not treat that list as unique.
- Package names such as `org.dragon-rider` contain hyphens, which are not legal in Java identifiers. Verify that the referenced classes exist under these exact names before relying on them.
- The header comment of `dragon-rider-test.xml` names `dragon-rider-core`, while the other files name `dragon-rider-rune-ward`. Check which module owns the file before editing it.
