package com.hollowbeta.dread;

import com.hollowbeta.entity.EyesEntity;
import com.hollowbeta.entity.GhostEntity;
import com.hollowbeta.entity.ModEntities;
import com.hollowbeta.network.HauntPacket;
import com.hollowbeta.network.ModNetwork;
import com.hollowbeta.world.HollowDim;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.network.protocol.game.ClientboundGameEventPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.network.protocol.game.ClientboundStopSoundPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.Direction;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;

/** Los sustos nuevos de la version 1.1. Ninguno hace dano ni toca nada fuera del juego sin permiso. */
public final class MoreHaunts {

    // ------------------------------------------------------------------ utilidades

    private static boolean ghostReady(ServerPlayer sp) {
        return DreadManager.data(sp).getInt("ghostCd") <= 0;
    }

    private static void ghostCooldown(ServerPlayer sp, int seconds) {
        DreadManager.data(sp).putInt("ghostCd", seconds);
    }

    private static void repeat(MinecraftServer server, int every, int times, IntConsumer task) {
        for (int i = 0; i < times; i++) {
            final int n = i;
            Scheduler.later(server, i * every, () -> task.accept(n));
        }
    }

    private static void playAs(ServerPlayer sp, SoundEvent ev, SoundSource src, Vec3 pos, float vol, float pitch) {
        sp.connection.send(new ClientboundSoundPacket(Holder.direct(ev), src,
                pos.x, pos.y, pos.z, vol, pitch, sp.getRandom().nextLong()));
    }

    /** Crea una aparicion delante del jugador (o a su alrededor si arc = 180). */
    static GhostEntity place(ServerPlayer sp, EntityType<? extends GhostEntity> type, double dist, double arcDeg,
                             boolean eyeLevel) {
        ServerLevel lvl = (ServerLevel) sp.level();
        RandomSource r = sp.getRandom();
        boolean ours = HollowDim.isOurs(lvl.dimension());
        for (int i = 0; i < 24; i++) {
            double yaw = Math.toRadians(sp.getYRot() + (r.nextDouble() * 2.0D - 1.0D) * arcDeg);
            double d = dist + r.nextDouble() * 3.0D - 1.5D;
            double x = sp.getX() - Math.sin(yaw) * d;
            double z = sp.getZ() + Math.cos(yaw) * d;
            double y;
            if (eyeLevel) {
                BlockPos bp = BlockPos.containing(x, sp.getEyeY() - 0.2D, z);
                if (!lvl.isLoaded(bp) || !lvl.getBlockState(bp).isAir() || !lvl.getBlockState(bp.below()).isAir()) continue;
                if (!ours && lvl.getMaxLocalRawBrightness(bp) > 7) continue;
                y = sp.getEyeY() - 0.45D;
            } else {
                BlockPos stand = Haunts.findStand(lvl, BlockPos.containing(x, sp.getY(), z));
                if (stand == null || Math.abs(stand.getY() - sp.getBlockY()) > 3) continue;
                x = stand.getX() + 0.5D;
                z = stand.getZ() + 0.5D;
                y = stand.getY();
            }
            GhostEntity e = type.create(lvl);
            if (e == null) return null;
            e.moveTo(x, y, z, 0.0F, 0.0F);
            e.bindTo(sp);
            lvl.addFreshEntity(e);
            return e;
        }
        return null;
    }

    // ------------------------------------------------------------------ entidades

    static boolean apparition(ServerPlayer sp, EntityType<? extends GhostEntity> type, double dist, double arc, int count) {
        if (!ghostReady(sp)) return false;
        int made = 0;
        for (int i = 0; i < count; i++) {
            if (place(sp, type, dist, arc, false) != null) made++;
        }
        if (made == 0) return false;
        ghostCooldown(sp, 30);
        Haunts.playTo(sp, SoundEvents.WARDEN_NEARBY_CLOSE, sp.position(), 0.5F, 0.5F);
        return true;
    }

    static boolean watcher(ServerPlayer sp) {
        if (!ghostReady(sp)) return false;
        double dist = HollowDim.isOurs(sp.level().dimension()) ? 11.0D : 17.0D;
        if (place(sp, ModEntities.WATCHER.get(), dist, 30.0D, false) == null) return false;
        ghostCooldown(sp, 90);
        Haunts.playTo(sp, SoundEvents.WARDEN_NEARBY_CLOSE, sp.position(), 0.6F, 0.6F);
        return true;
    }

    static boolean eyes(ServerPlayer sp) {
        ServerLevel lvl = (ServerLevel) sp.level();
        if (!lvl.getEntitiesOfClass(EyesEntity.class, sp.getBoundingBox().inflate(40.0D)).isEmpty()) return false;
        int made = 0;
        int wanted = 1 + sp.getRandom().nextInt(3);
        for (int i = 0; i < wanted; i++) {
            if (place(sp, ModEntities.EYES.get(), 8.0D + i * 2.0D, 75.0D, true) != null) made++;
        }
        return made > 0;
    }

    static boolean congregation(ServerPlayer sp) {
        if (!ghostReady(sp)) return false;
        ServerLevel lvl = (ServerLevel) sp.level();
        RandomSource r = sp.getRandom();
        int n = 6 + r.nextInt(3);
        int made = 0;
        for (int i = 0; i < n; i++) {
            double ang = Math.toRadians(i * 360.0D / n + r.nextDouble() * 20.0D);
            double d = 9.0D + r.nextDouble() * 4.0D;
            BlockPos stand = Haunts.findStand(lvl, BlockPos.containing(
                    sp.getX() + Math.cos(ang) * d, sp.getY(), sp.getZ() + Math.sin(ang) * d));
            if (stand == null || Math.abs(stand.getY() - sp.getBlockY()) > 3) continue;
            GhostEntity e = ModEntities.SHADE.get().create(lvl);
            if (e == null) continue;
            e.moveTo(stand.getX() + 0.5D, stand.getY(), stand.getZ() + 0.5D, 0.0F, 0.0F);
            e.bindTo(sp);
            lvl.addFreshEntity(e);
            made++;
        }
        if (made < 3) return false;
        ghostCooldown(sp, 120);
        Haunts.playTo(sp, SoundEvents.WARDEN_HEARTBEAT, sp.position(), 1.0F, 0.7F);
        return true;
    }

    // ------------------------------------------------------------------ sonido

    private static final SoundEvent[] KNOCKS = {SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR, SoundEvents.WOOD_HIT};

    static boolean knock(ServerPlayer sp) {
        MinecraftServer server = sp.getServer();
        if (server == null) return false;
        Vec3 look = sp.getLookAngle();
        Vec3 side = new Vec3(-look.z, 0.0D, look.x).normalize();
        final Vec3 pos = sp.position().add(look.x * 3.0D, 1.0D, look.z * 3.0D).add(side.scale(sp.getRandom().nextBoolean() ? 2.5D : -2.5D));
        final SoundEvent ev = KNOCKS[sp.getRandom().nextInt(KNOCKS.length)];
        int[] times = {0, 9, 18, 70};
        for (int t : times) {
            Scheduler.later(server, t, () -> {
                if (!sp.isRemoved()) Haunts.playTo(sp, ev, pos, 1.2F, 0.65F);
            });
        }
        return true;
    }

    static boolean musicBox(ServerPlayer sp) {
        MinecraftServer server = sp.getServer();
        if (server == null) return false;
        Vec3 pos = sp.position().add(Haunts.behindOf(sp).scale(13.0D));
        playAs(sp, SoundEvents.MUSIC_DISC_11, SoundSource.RECORDS, pos, 2.5F, 0.8F);
        Scheduler.later(server, 320, () -> {
            if (!sp.isRemoved()) {
                sp.connection.send(new ClientboundStopSoundPacket(SoundEvents.MUSIC_DISC_11.getLocation(), SoundSource.RECORDS));
            }
        });
        return true;
    }

    static boolean silence(ServerPlayer sp) {
        MinecraftServer server = sp.getServer();
        if (server == null) return false;
        sp.connection.send(new ClientboundStopSoundPacket(null, null));
        ModNetwork.sendTo(sp, new HauntPacket(HauntPacket.SILENCE, 200, ""));
        Scheduler.later(server, 205, () -> {
            if (!sp.isRemoved()) Haunts.playTo(sp, SoundEvents.ANVIL_LAND, sp.position().add(Haunts.behindOf(sp).scale(3.0D)), 1.4F, 0.5F);
        });
        return true;
    }

    // ------------------------------------------------------------------ cielo y luz

    static boolean storm(ServerPlayer sp) {
        MinecraftServer server = sp.getServer();
        if (server == null) return false;
        ServerLevel lvl = (ServerLevel) sp.level();
        if (lvl.isRaining()) return false;
        sp.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.START_RAINING, 0.0F));
        sp.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.RAIN_LEVEL_CHANGE, 1.0F));
        sp.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.THUNDER_LEVEL_CHANGE, 1.0F));
        int[] times = {90, 230, 410};
        for (int t : times) {
            Scheduler.later(server, t, () -> {
                if (!sp.isRemoved()) Haunts.playTo(sp, SoundEvents.LIGHTNING_BOLT_THUNDER, sp.position().add(36.0D, 0.0D, -20.0D), 3.0F, 0.6F);
            });
        }
        Scheduler.later(server, 640, () -> {
            if (sp.isRemoved()) return;
            sp.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.STOP_RAINING, 0.0F));
            sp.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.RAIN_LEVEL_CHANGE, 0.0F));
            sp.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.THUNDER_LEVEL_CHANGE, 0.0F));
        });
        return true;
    }

    static boolean eclipse(ServerPlayer sp) {
        ModNetwork.sendTo(sp, new HauntPacket(HauntPacket.ECLIPSE, 20 * 35, ""));
        Haunts.playTo(sp, SoundEvents.WARDEN_NEARBY_CLOSER, sp.position(), 0.8F, 0.5F);
        return true;
    }

    static boolean darkness(ServerPlayer sp) {
        sp.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 220, 0, false, false));
        Haunts.heartbeat(sp);
        return true;
    }

    static boolean vertigo(ServerPlayer sp) {
        sp.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 150, 0, false, false));
        ModNetwork.sendTo(sp, new HauntPacket(HauntPacket.GLITCH, 40, ""));
        return true;
    }

    // ------------------------------------------------------------------ el mundo "te mira"

    static boolean animalsStare(ServerPlayer sp) {
        MinecraftServer server = sp.getServer();
        if (server == null) return false;
        ServerLevel lvl = (ServerLevel) sp.level();
        List<Animal> animals = lvl.getEntitiesOfClass(Animal.class, sp.getBoundingBox().inflate(22.0D), a -> !a.isNoAi());
        if (animals.isEmpty()) return false;
        final List<Animal> frozen = new ArrayList<>(animals);
        for (Animal a : frozen) a.setNoAi(true);
        repeat(server, 4, 70, n -> {
            for (Animal a : frozen) {
                if (a.isRemoved() || sp.isRemoved()) continue;
                double dx = sp.getX() - a.getX();
                double dy = sp.getEyeY() - a.getEyeY();
                double dz = sp.getZ() - a.getZ();
                float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
                float pitch = (float) -Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)));
                a.setYRot(yaw);
                a.setYHeadRot(yaw);
                a.yBodyRot = yaw;
                a.setXRot(pitch);
            }
        });
        Scheduler.later(server, 4 * 70 + 8, () -> {
            for (Animal a : frozen) {
                if (!a.isRemoved()) a.setNoAi(false);
            }
        });
        return true;
    }

    static boolean cross(ServerPlayer sp) {
        MinecraftServer server = sp.getServer();
        if (server == null) return false;
        ServerLevel lvl = (ServerLevel) sp.level();
        RandomSource r = sp.getRandom();
        for (int i = 0; i < 16; i++) {
            double yaw = Math.toRadians(sp.getYRot() + (r.nextDouble() * 2.0D - 1.0D) * 50.0D);
            double d = 14.0D + r.nextDouble() * 8.0D;
            BlockPos stand = Haunts.findStand(lvl, BlockPos.containing(
                    sp.getX() - Math.sin(yaw) * d, sp.getY(), sp.getZ() + Math.cos(yaw) * d));
            if (stand == null || Math.abs(stand.getY() - sp.getBlockY()) > 4) continue;
            boolean alongX = Math.abs(Math.cos(yaw)) > Math.abs(Math.sin(yaw)); // la barra mira hacia ti
            BlockState log = Blocks.SPRUCE_LOG.defaultBlockState();
            BlockState bar = log.setValue(RotatedPillarBlock.AXIS, alongX ? Direction.Axis.X : Direction.Axis.Z);
            final List<BlockPos> placed = new ArrayList<>();
            boolean ok = true;
            for (int y = 0; y < 6 && ok; y++) {
                BlockPos p = stand.above(y);
                if (!lvl.getBlockState(p).isAir()) ok = false;
            }
            if (!ok) continue;
            for (int y = 0; y < 6; y++) {
                BlockPos p = stand.above(y);
                lvl.setBlock(p, log, 3);
                placed.add(p);
            }
            for (int s = -1; s <= 1; s += 2) {
                BlockPos p = stand.above(1).offset(alongX ? s : 0, 0, alongX ? 0 : s);
                if (lvl.getBlockState(p).isAir()) {
                    lvl.setBlock(p, bar, 3);
                    placed.add(p);
                }
            }
            Scheduler.later(server, 20 * 100, () -> {
                for (BlockPos p : placed) {
                    if (lvl.isLoaded(p) && lvl.getBlockState(p).is(Blocks.SPRUCE_LOG)) {
                        lvl.setBlock(p, Blocks.AIR.defaultBlockState(), 3);
                    }
                }
            });
            return true;
        }
        return false;
    }

    static boolean torchRed(ServerPlayer sp) {
        MinecraftServer server = sp.getServer();
        if (server == null) return false;
        ServerLevel lvl = (ServerLevel) sp.level();
        List<BlockPos> found = Haunts.scan(lvl, sp.blockPosition(), 14, s -> s.is(Blocks.TORCH) || s.is(Blocks.WALL_TORCH));
        if (found.isEmpty()) return false;
        final List<BlockPos> changed = new ArrayList<>();
        final List<BlockState> before = new ArrayList<>();
        for (BlockPos p : found) {
            BlockState s = lvl.getBlockState(p);
            BlockState red = s.is(Blocks.WALL_TORCH)
                    ? Blocks.REDSTONE_WALL_TORCH.defaultBlockState().setValue(WallTorchBlock.FACING, s.getValue(WallTorchBlock.FACING))
                    : Blocks.REDSTONE_TORCH.defaultBlockState();
            lvl.setBlock(p, red, 3);
            changed.add(p);
            before.add(s);
        }
        Scheduler.later(server, 20 * 75, () -> {
            for (int i = 0; i < changed.size(); i++) {
                BlockPos p = changed.get(i);
                if (!lvl.isLoaded(p)) continue;
                BlockState now = lvl.getBlockState(p);
                if (now.is(Blocks.REDSTONE_TORCH) || now.is(Blocks.REDSTONE_WALL_TORCH)) {
                    lvl.setBlock(p, before.get(i), 3);
                }
            }
        });
        return true;
    }

    // ------------------------------------------------------------------ tus cosas

    static boolean note(ServerPlayer sp) {
        String n = sp.getGameProfile().getName();
        BlockPos bp = sp.blockPosition();
        LocalTime now = LocalTime.now();
        String hm = String.format("%02d:%02d", now.getHour(), now.getMinute());
        String[][] pages = {
                {"Te vi dormir.\n\nTe vi cavar.\n\nEstás en " + bp.getX() + " " + bp.getY() + " " + bp.getZ() + ".\n\nNo te muevas."},
                {"No la escribí yo.\n\nLa escribiste tú, mañana, a las " + hm + ".\n\nTe pareces mucho a " + n + "."},
                {"Cuenta tus diarios.\n\nCuenta tus puertas.\n\nCuenta quién respira detrás de ti.\n\nUno más de los que crees."},
                {"«Mira, yo estoy a la puerta y llamo; si alguno oye mi voz y abre la puerta, entraré a él.»\n\nApocalipsis 3:20.\n\nYa llamé, " + n + "."}
        };
        String[] pick = pages[sp.getRandom().nextInt(pages.length)];
        ItemStack book = Diaries.bookOf("No la leas", "?", pick);
        return sp.getInventory().add(book);
    }

    static boolean itemSwap(ServerPlayer sp) {
        var inv = sp.getInventory();
        List<Integer> used = new ArrayList<>();
        for (int i = 0; i < 36; i++) {
            if (!inv.getItem(i).isEmpty()) used.add(i);
        }
        if (used.size() < 2) return false;
        RandomSource r = sp.getRandom();
        int a = used.get(r.nextInt(used.size()));
        int b = r.nextInt(36);
        if (a == b) return false;
        ItemStack sa = inv.getItem(a).copy();
        ItemStack sb = inv.getItem(b).copy();
        inv.setItem(a, sb);
        inv.setItem(b, sa);
        sp.containerMenu.broadcastChanges();
        return true;
    }

    static boolean lookBehind(ServerPlayer sp) {
        MinecraftServer server = sp.getServer();
        if (server == null) return false;
        sp.connection.teleport(sp.getX(), sp.getY(), sp.getZ(), sp.getYRot() + 180.0F, sp.getXRot());
        Haunts.playTo(sp, SoundEvents.ENDERMAN_STARE, sp.position(), 0.6F, 0.5F);
        if (sp.getRandom().nextFloat() < 0.6F && ghostReady(sp)) {
            Scheduler.later(server, 4, () -> {
                if (!sp.isRemoved() && place(sp, ModEntities.SHADE.get(), 7.0D, 15.0D, false) != null) {
                    ghostCooldown(sp, 40);
                }
            });
        }
        return true;
    }

    static boolean roomShift(ServerPlayer sp) {
        MinecraftServer server = sp.getServer();
        if (server == null || sp.level().dimension() != HollowDim.LEVEL) return false;
        ModNetwork.sendTo(sp, new HauntPacket(HauntPacket.BLACKOUT, 30, ""));
        Scheduler.later(server, 12, () -> {
            if (!sp.isRemoved() && sp.level().dimension() == HollowDim.LEVEL) DreadManager.shuffleInHollow(sp);
        });
        return true;
    }

    // ------------------------------------------------------------------ fuera del juego (solo con permiso)

    static boolean externalFile(ServerPlayer sp) {
        ModNetwork.sendTo(sp, new HauntPacket(HauntPacket.FILE, sp.getRandom().nextInt(4), ""));
        return true;
    }

    static boolean externalNotify(ServerPlayer sp) {
        ModNetwork.sendTo(sp, new HauntPacket(HauntPacket.NOTIFY, sp.getRandom().nextInt(4), ""));
        return true;
    }

    // ------------------------------------------------------------------ v1.2: imagen, color y sonido

    static final SoundEvent[] SCREAMS = {
            SoundEvents.ENDERMAN_SCREAM, SoundEvents.GHAST_SCREAM, SoundEvents.WARDEN_ROAR,
            SoundEvents.ELDER_GUARDIAN_CURSE, SoundEvents.WARDEN_SONIC_BOOM
    };

    /** Susto fuerte: imagen a pantalla completa con estrobo y un grito deformado. */
    public static void scare(ServerPlayer sp, int image) {
        ModNetwork.sendTo(sp, new HauntPacket(HauntPacket.JUMPSCARE, image, ""));
        Haunts.playTo(sp, SCREAMS[sp.getRandom().nextInt(SCREAMS.length)], sp.position(), 1.6F,
                0.35F + sp.getRandom().nextFloat() * 0.3F);
        DreadManager.setDread(sp, DreadManager.getDread(sp) + 4.0F);
    }

    static boolean jumpscare(ServerPlayer sp) {
        if (!ghostReady(sp)) return false;
        ghostCooldown(sp, 60);
        scare(sp, sp.getRandom().nextInt(8));
        return true;
    }

    /** Fotograma subliminal: una imagen 2 ticks, tan rapido que dudas haberla visto. */
    static boolean subliminal(ServerPlayer sp) {
        ModNetwork.sendTo(sp, new HauntPacket(HauntPacket.SUBLIMINAL, sp.getRandom().nextInt(8), ""));
        return true;
    }

    static boolean invert(ServerPlayer sp) {
        ModNetwork.sendTo(sp, new HauntPacket(HauntPacket.INVERT, 8 + sp.getRandom().nextInt(30), ""));
        Haunts.playTo(sp, SoundEvents.WARDEN_NEARBY_CLOSER, sp.position(), 0.9F, 0.5F);
        return true;
    }

    static boolean redFlood(ServerPlayer sp) {
        ModNetwork.sendTo(sp, new HauntPacket(HauntPacket.REDFLOOD, 20 * 12, ""));
        Haunts.heartbeat(sp);
        return true;
    }

    static boolean swarm(ServerPlayer sp) {
        ModNetwork.sendTo(sp, new HauntPacket(HauntPacket.SWARM, sp.getRandom().nextInt(4), ""));
        return true;
    }

    static boolean shake(ServerPlayer sp) {
        ModNetwork.sendTo(sp, new HauntPacket(HauntPacket.SHAKE, 50, ""));
        Haunts.playTo(sp, SoundEvents.WARDEN_HEARTBEAT, sp.position(), 1.0F, 0.7F);
        return true;
    }

    // ------------------------------------------------------------------ v2.0

    static boolean crawler(ServerPlayer sp) {
        if (!ghostReady(sp)) return false;
        if (place(sp, ModEntities.CRAWLER.get(), 17.0D, 40.0D, false) == null) return false;
        ghostCooldown(sp, 70);
        Haunts.playTo(sp, SoundEvents.SPIDER_AMBIENT, sp.position(), 0.7F, 0.4F);
        return true;
    }

    /** Algo aparece justo donde acabas de mirar (usado cuando te "ve voltear"). */
    public static boolean crawlerWhereYouLook(ServerPlayer sp) {
        return place(sp, sp.getRandom().nextBoolean() ? ModEntities.CRAWLER.get() : ModEntities.SHADE.get(),
                8.0D, 18.0D, false) != null;
    }

    /** No puedes moverte unos segundos... y algo se acerca. */
    static boolean paralysis(ServerPlayer sp) {
        MinecraftServer server = sp.getServer();
        if (server == null || !ghostReady(sp)) return false;
        ghostCooldown(sp, 60);
        sp.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 70, 7, false, false));
        sp.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 90, 0, false, false));
        ModNetwork.sendTo(sp, new HauntPacket(HauntPacket.GLITCH, 60, ""));
        Haunts.heartbeat(sp);
        Scheduler.later(server, 30, () -> {
            if (!sp.isRemoved()) place(sp, ModEntities.CRAWLER.get(), 6.5D, 35.0D, false);
        });
        return true;
    }

    static boolean scan(ServerPlayer sp) {
        ModNetwork.sendTo(sp, new HauntPacket(HauntPacket.SCAN, 0, ""));
        return true;
    }

    static boolean takeover(ServerPlayer sp) {
        ModNetwork.sendTo(sp, new HauntPacket(HauntPacket.TAKEOVER, sp.getRandom().nextInt(8), ""));
        return true;
    }

    static boolean virus(ServerPlayer sp) {
        ModNetwork.sendTo(sp, new HauntPacket(HauntPacket.VIRUS, 0, ""));
        return true;
    }

    private MoreHaunts() {}
}
