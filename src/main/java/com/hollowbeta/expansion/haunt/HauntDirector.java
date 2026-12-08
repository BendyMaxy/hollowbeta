package com.hollowbeta.expansion.haunt;

import com.hollowbeta.expansion.config.ExpansionConfig;
import com.hollowbeta.expansion.entity.ExpansionEntities;
import com.hollowbeta.expansion.network.ExpansionNetwork;
import com.hollowbeta.expansion.world.FieldWorld;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** Director de los 16 nuevos sucesos. Todos los efectos del sistema se simulan dentro del juego. */
public final class HauntDirector {
    private static final String ROOT = "HollowBetaExpansion";
    private static final String[] LINES = {
            "El mundo guardo un recuerdo.",
            "No mires el pasillo demasiado tiempo.",
            "Hay alguien en la habitacion contigua.",
            "No has colocado esa antorcha.",
            "El silencio tambien hace ruido.",
            "Tu reflejo llego tarde.",
            "Se ha actualizado algo que no existe.",
            "No estabas solo al entrar.",
            "La salida no estaba ahi antes.",
            "Alguien acaba de dejar de caminar."
    };

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
        if (player.tickCount % 20 != 0 || player.isSpectator() || !ExpansionConfig.ENABLE_EVENTS.get()) return;

        CompoundTag root = player.getPersistentData();
        CompoundTag data = root.getCompound(ROOT);
        boolean inField = player.level().dimension().equals(FieldWorld.FIELD_LEVEL);
        boolean dark = player.level().getMaxLocalRawBrightness(player.blockPosition()) < 7;

        if (inField && ExpansionConfig.GENERATE_LANDMARKS.get())
            FieldWorld.ensureSpawnLandmarks((ServerLevel) player.level());

        float dread = data.getFloat("dread");
        if (inField) dread = Math.min(100.0F, dread + 0.28F);
        else if (dark || !player.level().isDay()) dread = Math.min(100.0F, dread + 0.11F);
        else dread = Math.max(0.0F, dread - 0.07F);
        data.putFloat("dread", dread);

        int cooldown = Math.max(0, data.getInt("cooldownSeconds") - 1);
        data.putInt("cooldownSeconds", cooldown);

        if (inField && ExpansionConfig.ENABLE_FIELD_ENTITIES.get()
                && player.getRandom().nextInt(900) == 0) {
            spawnDistantPresence((ServerLevel) player.level(), player);
        }

        if (cooldown == 0) {
            double intensity = ExpansionConfig.INTENSITY.get();
            double chance = Math.min(0.42D, (0.055D + dread * 0.0022D) * intensity);
            if (player.getRandom().nextDouble() < chance) {
                int next = player.getRandom().nextInt(16);
                if (!ExpansionConfig.SIMULATED_SYSTEM_NOTICES.get() && (next == 0 || next == 8))
                    next = (next + 5) % 16;
                if (next == data.getInt("lastEvent"))
                    next = (next + 1 + player.getRandom().nextInt(15)) % 16;

                int min = ExpansionConfig.MIN_INTERVAL_SECONDS.get();
                int max = Math.max(min, ExpansionConfig.MAX_INTERVAL_SECONDS.get());
                data.putInt("cooldownSeconds", min + player.getRandom().nextInt(max - min + 1));
                data.putInt("lastEvent", next);

                String line = LINES[player.getRandom().nextInt(LINES.length)];
                ExpansionNetwork.sendToPlayer(player, next, 60 + player.getRandom().nextInt(80), line);

                if (next == 5 || next == 9 || next == 13) {
                    ((ServerLevel) player.level()).playSound(null, player.blockPosition(),
                            SoundEvents.AMBIENT_CAVE.value(), SoundSource.AMBIENT,
                            0.65F, 0.55F + player.getRandom().nextFloat() * 0.35F);
                }
            }
        }
        root.put(ROOT, data);
    }

    private static void spawnDistantPresence(ServerLevel level, ServerPlayer player) {
        int angle = player.getRandom().nextInt(360);
        double radians = Math.toRadians(angle);
        int distance = 18 + player.getRandom().nextInt(12);
        int x = player.blockPosition().getX() + (int) (Math.cos(radians) * distance);
        int z = player.blockPosition().getZ() + (int) (Math.sin(radians) * distance);
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);

        int roll = player.getRandom().nextInt(10);
        EntityType<? extends Mob> type = roll < 4 ? ExpansionEntities.WATCHER.get()
                : roll < 9 ? ExpansionEntities.EYE.get() : ExpansionEntities.LEGION.get();
        Mob mob = type.create(level);
        if (mob == null) return;

        mob.moveTo(x + 0.5D, y + (type == ExpansionEntities.EYE.get() ? 2.0D : 0.0D),
                z + 0.5D, player.getRandom().nextFloat() * 360.0F, 0.0F);
        mob.setPersistenceRequired();
        level.addFreshEntity(mob);
    }
}