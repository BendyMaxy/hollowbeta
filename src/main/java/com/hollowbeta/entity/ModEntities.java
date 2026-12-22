package com.hollowbeta.entity;

import com.hollowbeta.HollowBeta;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod.EventBusSubscriber(modid = HollowBeta.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, HollowBeta.MODID);

    public static final RegistryObject<EntityType<DoubleEntity>> THE_DOUBLE = ENTITIES.register("the_double",
            () -> EntityType.Builder.of(DoubleEntity::new, MobCategory.MISC)
                    .sized(0.6F, 1.8F)
                    .clientTrackingRange(10)
                    .fireImmune()
                    .build("the_double"));

    public static final RegistryObject<EntityType<WatcherEntity>> WATCHER = ENTITIES.register("watcher",
            () -> EntityType.Builder.of(WatcherEntity::new, MobCategory.MISC)
                    .sized(0.6F, 2.9F)
                    .clientTrackingRange(16)
                    .fireImmune()
                    .build("watcher"));

    public static final RegistryObject<EntityType<EyesEntity>> EYES = ENTITIES.register("eyes",
            () -> EntityType.Builder.of(EyesEntity::new, MobCategory.MISC)
                    .sized(0.5F, 0.3F)
                    .clientTrackingRange(12)
                    .fireImmune()
                    .build("eyes"));

    public static final RegistryObject<EntityType<ShadeEntity>> SHADE = ENTITIES.register("shade",
            () -> EntityType.Builder.of(ShadeEntity::new, MobCategory.MISC)
                    .sized(0.6F, 1.8F)
                    .clientTrackingRange(12)
                    .fireImmune()
                    .build("shade"));

    public static final RegistryObject<EntityType<CrawlerEntity>> CRAWLER = ENTITIES.register("crawler",
            () -> EntityType.Builder.of(CrawlerEntity::new, MobCategory.MISC)
                    .sized(0.9F, 0.7F)
                    .clientTrackingRange(14)
                    .fireImmune()
                    .build("crawler"));

    public static final RegistryObject<EntityType<HostEntity>> HOST = ENTITIES.register("host",
            () -> EntityType.Builder.of(HostEntity::new, MobCategory.MISC)
                    .sized(0.6F, 2.6F)
                    .clientTrackingRange(14)
                    .fireImmune()
                    .build("host"));

    public static final RegistryObject<EntityType<LittleEntity>> LITTLE = ENTITIES.register("little",
            () -> EntityType.Builder.of(LittleEntity::new, MobCategory.MISC)
                    .sized(0.5F, 1.3F)
                    .clientTrackingRange(14)
                    .fireImmune()
                    .build("little"));

    public static final RegistryObject<EntityType<ChoirEntity>> CHOIR = ENTITIES.register("choir",
            () -> EntityType.Builder.of(ChoirEntity::new, MobCategory.MISC)
                    .sized(0.6F, 2.0F)
                    .clientTrackingRange(14)
                    .fireImmune()
                    .build("choir"));

    public static final RegistryObject<EntityType<BrideEntity>> BRIDE = ENTITIES.register("bride",
            () -> EntityType.Builder.of(BrideEntity::new, MobCategory.MISC)
                    .sized(0.6F, 2.3F)
                    .clientTrackingRange(14)
                    .fireImmune()
                    .build("bride"));

    public static final RegistryObject<EntityType<HandsEntity>> HANDS = ENTITIES.register("hands",
            () -> EntityType.Builder.of(HandsEntity::new, MobCategory.MISC)
                    .sized(0.5F, 1.2F)
                    .clientTrackingRange(14)
                    .fireImmune()
                    .build("hands"));

    public static final RegistryObject<EntityType<PreacherEntity>> PREACHER = ENTITIES.register("preacher",
            () -> EntityType.Builder.of(PreacherEntity::new, MobCategory.MISC)
                    .sized(0.6F, 2.7F)
                    .clientTrackingRange(14)
                    .fireImmune()
                    .build("preacher"));

    public static final RegistryObject<EntityType<ScreenEntity>> SCREEN = ENTITIES.register("screen",
            () -> EntityType.Builder.of(ScreenEntity::new, MobCategory.MISC)
                    .sized(0.8F, 2.3F)
                    .clientTrackingRange(14)
                    .fireImmune()
                    .build("screen"));

    @SubscribeEvent
    public static void attributes(EntityAttributeCreationEvent event) {
        event.put(THE_DOUBLE.get(), DoubleEntity.createAttributes().build());
        event.put(WATCHER.get(), GhostEntity.createAttributes().build());
        event.put(EYES.get(), GhostEntity.createAttributes().build());
        event.put(SHADE.get(), GhostEntity.createAttributes().build());
        event.put(CRAWLER.get(), GhostEntity.createAttributes().build());
        event.put(HOST.get(), GhostEntity.createAttributes().build());
        event.put(LITTLE.get(), GhostEntity.createAttributes().build());
        event.put(CHOIR.get(), GhostEntity.createAttributes().build());
        event.put(BRIDE.get(), GhostEntity.createAttributes().build());
        event.put(HANDS.get(), GhostEntity.createAttributes().build());
        event.put(PREACHER.get(), GhostEntity.createAttributes().build());
        event.put(SCREEN.get(), GhostEntity.createAttributes().build());
    }

    private ModEntities() {}
}
