package com.hollowbeta.expansion.command;

import com.hollowbeta.HollowBeta;
import com.hollowbeta.expansion.config.ExpansionConfig;
import com.hollowbeta.expansion.network.ExpansionNetwork;
import com.hollowbeta.expansion.world.FieldWorld;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Set;

@Mod.EventBusSubscriber(modid = HollowBeta.MODID)
public final class ExpansionCommands {
    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("hollowexpansion")
                .then(Commands.literal("field").executes(context -> enterField(context.getSource().getPlayerOrException())))
                .then(Commands.literal("return").executes(context -> returnHome(context.getSource().getPlayerOrException())))
                .then(Commands.literal("test")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.argument("event", IntegerArgumentType.integer(0, 15)).executes(context -> {
                            ServerPlayer player = context.getSource().getPlayerOrException();
                            int id = IntegerArgumentType.getInteger(context, "event");
                            if (!ExpansionConfig.SIMULATED_SYSTEM_NOTICES.get() && (id == 0 || id == 8)) {
                                context.getSource().sendFailure(Component.literal("Las notificaciones simuladas estan desactivadas."));
                                return 0;
                            }
                            ExpansionNetwork.sendToPlayer(player, id, 100, "No recuerdas haber visto esto antes.");
                            return 1;
                        }))));
    }

    private static int enterField(ServerPlayer player) {
        ServerLevel destination = player.getServer().getLevel(FieldWorld.FIELD_LEVEL);
        if (destination == null) {
            player.sendSystemMessage(Component.literal("El Campo no esta disponible. Revisa los datos del mundo del mod."));
            return 0;
        }
        if (ExpansionConfig.GENERATE_LANDMARKS.get()) FieldWorld.ensureSpawnLandmarks(destination);
        int y = destination.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, 8, 8);
        player.teleportTo(destination, 8.5D, y + 1.0D, 8.5D, Set.of(), player.getYRot(), player.getXRot());
        player.sendSystemMessage(Component.literal("El Campo no estaba en el mapa la ultima vez."));
        return 1;
    }

    private static int returnHome(ServerPlayer player) {
        ServerLevel destination = player.getServer().getLevel(Level.OVERWORLD);
        if (destination == null) return 0;
        BlockPos spawn = destination.getSharedSpawnPos();
        player.teleportTo(destination, spawn.getX() + 0.5D, spawn.getY() + 1.0D,
                spawn.getZ() + 0.5D, Set.of(), player.getYRot(), player.getXRot());
        player.sendSystemMessage(Component.literal("Has vuelto. No recuerdas el camino."));
        return 1;
    }

    private ExpansionCommands() {}
}