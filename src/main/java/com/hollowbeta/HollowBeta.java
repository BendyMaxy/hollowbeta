package com.hollowbeta;

import com.hollowbeta.entity.ModEntities;
import com.hollowbeta.network.ModNetwork;
import com.hollowbeta.world.FieldGenerator;
import com.hollowbeta.world.HollowGenerator;
import com.hollowbeta.world.RealmGenerator;
import com.mojang.logging.LogUtils;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

/**
 * Hollow Beta - mod de terror psicologico para Minecraft Java 1.20.1 (Forge).
 */
@Mod(HollowBeta.MODID)
public class HollowBeta {
    public static final String MODID = "hollowbeta";
    public static final Logger LOGGER = LogUtils.getLogger();

    public HollowBeta() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModEntities.ENTITIES.register(modBus);
        modBus.addListener(this::commonSetup);
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            // El generador de chunks de la dimension liminal.
            Registry.register(BuiltInRegistries.CHUNK_GENERATOR,
                    new ResourceLocation(MODID, "hollow"), HollowGenerator.CODEC);
            Registry.register(BuiltInRegistries.CHUNK_GENERATOR,
                    new ResourceLocation(MODID, "field"), FieldGenerator.CODEC);
            Registry.register(BuiltInRegistries.CHUNK_GENERATOR,
                    new ResourceLocation(MODID, "realm"), RealmGenerator.CODEC);
            ModNetwork.register();
        });
    }
}
