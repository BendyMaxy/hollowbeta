package com.hollowbeta.expansion.entity;

import com.hollowbeta.expansion.HollowBetaExpansion;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ExpansionEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, HollowBetaExpansion.MOD_ID);

    public static final RegistryObject<EntityType<WatcherEntity>> WATCHER = ENTITY_TYPES.register("watcher",
            () -> EntityType.Builder.of(WatcherEntity::new, MobCategory.MONSTER)
                    .sized(0.62F, 2.85F).clientTrackingRange(10).updateInterval(2).build("watcher"));

    public static final RegistryObject<EntityType<EyeEntity>> EYE = ENTITY_TYPES.register("eye",
            () -> EntityType.Builder.of(EyeEntity::new, MobCategory.MONSTER)
                    .sized(0.75F, 0.75F).clientTrackingRange(12).updateInterval(2).build("eye"));

    public static final RegistryObject<EntityType<LegionEntity>> LEGION = ENTITY_TYPES.register("legion",
            () -> EntityType.Builder.of(LegionEntity::new, MobCategory.MONSTER)
                    .sized(0.95F, 2.25F).clientTrackingRange(10).updateInterval(2).build("legion"));

    private ExpansionEntities() {}
}