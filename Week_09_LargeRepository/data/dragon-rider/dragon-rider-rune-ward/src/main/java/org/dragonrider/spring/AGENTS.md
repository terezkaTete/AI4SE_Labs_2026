# spring

This folder groups the Spring integration for DragonRider into three mechanisms: XML namespace parsing, field autowiring on beans, and placeholder resolution in bean definitions. It has no files of its own, so look in the subfolders below.

## Subfolders

- `autowire/`: `BeanPostProcessor` that injects DragonRider properties and features into `@DRAGONRIDERProperty` and `@DRAGONRIDERFeature` fields after bean initialization. Look here for field injection rules and the annotations.
- `namespace/`: Spring XML namespace handler for `<dragonrider:dragonrider>` and `<dragonrider:property-placeholder>`, which create the DragonRider bean and the placeholder configurer. Look here for XML configuration and parsing.
- `placeholder/`: `BeanFactoryPostProcessor` that replaces `@dragonriderProperty{...}` and `@dragonriderFeature{...}` in bean definitions. Look here for placeholder syntax and resolution.

## Cross-cutting gotchas

- The bean id `dragonrider` links the pieces. The namespace placeholder parser references it, the autowiring processor `@Autowired`s a `DragonRider` field, and the placeholder configurer needs a `dragonrider` property. A `DragonRider` bean must exist in the same context.
- `AutowiredDRAGONRIDERBeanPostProcessor` is only registered if component scanning includes `org.dragonrider.spring.autowire`.
- The namespace handler is found through Spring's `spring.handlers` and `spring.schemas` mapping, which is not in this folder.
- `DRAGONRIDERPlaceHolderBeanDefinitionParser` sets `order` = 2 on the configurer.
- Placeholder replacement works on bean definitions before instantiation, through a `BeanFactoryPostProcessor`. Field injection works on bean instances after initialization. Beans created outside the Spring container get neither.
