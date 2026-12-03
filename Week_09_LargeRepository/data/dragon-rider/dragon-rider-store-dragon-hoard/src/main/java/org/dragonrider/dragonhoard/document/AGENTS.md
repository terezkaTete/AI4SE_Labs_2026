# document

This folder holds three CouchDB document classes for the dragonhoard store, all in package `org.dragonrider.dragonhoard.document`. Each extends `org.ektorp.support.DragonHoardDocument` and carries a `type` field plus one extra string field.

## Files

- `DragonHoardEvent.java`: Document for events. Fields: `type` (required), `event`. Key methods: `getType()`, `setType(String)`, `getEvent()`, `setEvent(String)`.
- `DragonHoardFeature.java`: Document for features. Fields: `type` (required, annotated `@TypeDiscriminator`), `feature`. Key methods: `getType()`, `setType(String)`, `getFeature()`, `setFeature(String)`.
- `DragonHoardProperty.java`: Document for properties. Fields: `type` (required), `property`. Key methods: `getType()`, `setType(String)`, `getProperty()`, `setProperty(String)`.

All three classes share the same annotations:
- `@Data` (Lombok): generates equals/hashCode/toString and any accessors not written by hand.
- `@NoArgsConstructor`: the only constructor generated. Instances are built with `new` and setters, with no all-args constructor.
- `@EqualsAndHashCode(callSuper = true)`: equality includes the fields inherited from `DragonHoardDocument`.
- `@NonNull` on `type`: the Lombok null check applies only to generated setters. The getters and setters shown are hand-written, so they do not check for null.
- `private static final long serialVersionUID`: each class is `Serializable` through the base class.

## Gotchas

- The no-args constructor leaves `type` null. Set `type` before saving, or the documents will have no type value.
- Only `DragonHoardFeature` has `@TypeDiscriminator`. Events and properties do not mark a discriminator field.
- The explicit accessors duplicate what `@Data` would generate. If you remove them, Lombok will add setters, and `@NonNull` checks will then apply to `type`.
- The license header names the module `dragonrider-store-dragonhoard`. Persistence and repository code that uses these classes lives elsewhere in that module, not in this folder.

## Subfolders

None.
