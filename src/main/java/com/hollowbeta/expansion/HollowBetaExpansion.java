package com.hollowbeta.expansion;

import com.hollowbeta.HollowBeta;
import com.hollowbeta.expansion.config.ExpansionConfig;
import com.hollowbeta.expansion.entity.ExpansionEntities;
import com.hollowbeta.expansion.entity.EyeEntity;
import com.hollowbeta.expansion.entity.LegionEntity;
import com.hollowbeta.expansion.entity.WatcherEntity;
import com.hollowbeta.expansion.haunt.HauntDirector;
import com.hollowbeta.expansion.network.ExpansionNetwork;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

/**
 * Registra el contenido de la expansion dentro del mod Hollow Beta existente.
 * No lleva @Mod: HollowBeta es la unica entrada del mod.
 */
public final class HollowBetaExpansion {
    public static final String MOD_ID = HollowBeta.MODID;

    public HollowBetaExpansion() {
        var modBus = FMLJavaModLoadingContext.get().getModEventBus();

        ExpansionEntities.ENTITY_TYPES.register(modBus);
        modBus.addListener(this::registerAttributes);
        modBus.addListener(this::registerSpawnPlacements);

        ModLoadingContext.get().registerConfig(
                ModConfig.Type.COMMON,
                ExpansionConfig.SPEC,
                "hollowbeta-expansion-common.toml"
        );

        ExpansionNetwork.register();
        MinecraftForge.EVENT_BUS.register(new HauntDirector());
    }

    private void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(ExpansionEntities.WATCHER.get(), WatcherEntity.createAttributes().build());
        event.put(ExpansionEntities.EYE.get(), EyeEntity.createAttributes().build());
        event.put(ExpansionEntities.LEGION.get(), LegionEntity.createAttributes().build());
    }

    private void registerSpawnPlacements(SpawnPlacementRegisterEvent event) {
        event.register(ExpansionEntities.WATCHER.get(), SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules,
                SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(ExpansionEntities.EYE.get(), SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules,
                SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(ExpansionEntities.LEGION.get(), SpawnPlacements.Type.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Monster::checkMonsterSpawnRules,
                SpawnPlacementRegisterEvent.Operation.REPLACE);
    }
}