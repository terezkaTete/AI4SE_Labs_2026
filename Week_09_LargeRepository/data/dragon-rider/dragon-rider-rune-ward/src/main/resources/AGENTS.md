# resources

This folder holds classpath resources for the dragon-rider module, currently the XML schema `springns-tags-1.4.xsd` that defines the `springns` custom Spring XML namespace. Spring reads these resources from the packaged jar, so changes here affect consumers of the built artifact.

## Files

- `springns-tags-1.4.xsd`: XSD for the namespace `http://www.dragon-rider.org/schema/springns` (`targetNamespace`, prefix `xsd`). Imports the Spring `beans` namespace, so `beans` attributes are usable alongside these tags.
  - Element `dragon-rider`: optional attributes `id`, `autocreate` (xsd:boolean), `fileName`, `authManager`, `storeProperty`, `storeFeature`, `auditRepository` (all xsd:string). Its comment says "Connection-factory Tag Definition", which does not match the element name.
  - Element `property-placeholder`: declared with no `complexType` and no attributes, so it accepts no attributes or child elements under this schema.
  - Both elements use `elementFormDefault="qualified"` and `attributeFormDefault="unqualified"`, so child elements must be in the namespace and attributes are unqualified.

## Subfolders

- `META-INF/`: Spring metadata (`spring.handlers`, `spring.schemas`) that maps this namespace and its XSD to Spring's XML support. Look there when XML namespace resolution or schema validation fails. See `META-INF/AGENTS.md`.

## Gotchas

- The schema file name carries a version (`1.4`). If the version changes, update the matching `spring.schemas` entry in `META-INF/` and every XML file that references the old location.
- The XSD is only used by Spring XML parsing and validation. Java code, annotations, and Spring Boot auto-configuration do not read it.
- Because `property-placeholder` declares no attributes, any attribute added to it in XML will fail validation. Add attributes to the XSD first.
- Attributes on `dragon-rider` are all optional, so a missing value fails at XSD validation only if it is required elsewhere. Check the code that consumes these attributes (not in this folder) for defaults.
- Schema validation errors appear at runtime when the context loads, not at build time.
