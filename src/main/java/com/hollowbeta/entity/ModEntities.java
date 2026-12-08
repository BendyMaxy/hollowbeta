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

    @SubscribeEvent
    public static void attributes(EntityAttributeCreationEvent event) {
        event.put(THE_DOUBLE.get(), DoubleEntity.createAttributes().build());
    }

    private ModEntities() {}
}
