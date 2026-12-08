package com.hollowbeta.expansion.command;

import com.hollowbeta.expansion.config.ExpansionConfig;
import com.hollowbeta.expansion.network.ExpansionNetwork;
import com.hollowbeta.expansion.world.FieldWorld;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.Set;

/** Operaciones de los subcomandos nuevos que se integran bajo /hollow. */
public final class ExpansionCommands {
    public static int enterField(ServerPlayer player) {
        if (player.getServer() == null) return 0;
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

    public static int returnHome(ServerPlayer player) {
        if (player.getServer() == null) return 0;
        ServerLevel destination = player.getServer().getLevel(Level.OVERWORLD);
        if (destination == null) return 0;
        BlockPos spawn = destination.getSharedSpawnPos();
        player.teleportTo(destination, spawn.getX() + 0.5D, spawn.getY() + 1.0D,
                spawn.getZ() + 0.5D, Set.of(), player.getYRot(), player.getXRot());
        player.sendSystemMessage(Component.literal("Has vuelto. No recuerdas el camino."));
        return 1;
    }

    public static int testEvent(ServerPlayer player, int id) {
        if (!ExpansionConfig.SIMULATED_SYSTEM_NOTICES.get() && (id == 0 || id == 8)) {
            player.sendSystemMessage(Component.literal("Los avisos simulados estan desactivados en la configuracion."));
            return 0;
        }
        ExpansionNetwork.sendToPlayer(player, id, 100, "No recuerdas haber visto esto antes.");
        return 1;
    }

    private ExpansionCommands() {}
}
