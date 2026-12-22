package com.hollowbeta.dread;

import com.hollowbeta.Config;
import com.hollowbeta.HollowBeta;
import com.hollowbeta.entity.DoubleEntity;
import com.hollowbeta.network.HauntPacket;
import com.hollowbeta.network.ModNetwork;
import com.hollowbeta.world.HollowDim;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.player.PlayerWakeUpEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.fml.common.Mod;

import java.time.LocalTime;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.UUID;
import java.util.Set;

/**
 * Cerebro del miedo. Cada jugador tiene un nivel oculto de "dread" (0-100) que sube con la
 * oscuridad, la noche y la soledad y baja con la luz y la compania. Cuanto mas alto, mas
 * graves los sustos. Tambien gestiona la entrada y salida de la dimension liminal.
 */
@Mod.EventBusSubscriber(modid = HollowBeta.MODID)
public final class DreadManager {
    public static final String TAG = "hollowbeta";

    // ------------------------------------------------------------------ datos del jugador

    public static CompoundTag data(Player p) {
        CompoundTag root = p.getPersistentData();
        CompoundTag persisted = root.getCompound(Player.PERSISTED_NBT_TAG);
        if (!root.contains(Player.PERSISTED_NBT_TAG)) root.put(Player.PERSISTED_NBT_TAG, persisted);
        CompoundTag d = persisted.getCompound(TAG);
        if (!persisted.contains(TAG)) persisted.put(TAG, d);
        return d;
    }

    public static float getDread(Player p) {
        return data(p).getFloat("dread");
    }

    public static void setDread(ServerPlayer p, float value) {
        data(p).putFloat("dread", Mth.clamp(value, 0.0F, 100.0F));
        sendIntensity(p);
    }

    public static void sendIntensity(ServerPlayer sp) {
        float dread = getDread(sp);
        boolean hollow = HollowDim.isOurs(sp.level().dimension());
        int shown = (int) (hollow ? Math.max(dread, 60.0F) : dread);
        ModNetwork.sendTo(sp, new HauntPacket(HauntPacket.INTENSITY, shown, ""));
    }

    // ------------------------------------------------------------------ tick

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || e.side != LogicalSide.SERVER) return;
        if (!(e.player instanceof ServerPlayer sp)) return;
        if (sp.getY() < 40.0D && com.hollowbeta.world.Realms.isOurs(sp.level().dimension())) {
            com.hollowbeta.world.Realms.Realm here = com.hollowbeta.world.Realms.byKey(sp.level().dimension());
            sp.fallDistance = 0.0F;
            Story.enter(sp, here.index()); // el vacio te devuelve al principio de la capa
            return;
        }
        if (sp.tickCount % 20 != 0) return;
        tickSecond(sp);
    }

    private static void tickSecond(ServerPlayer sp) {
        if (sp.isSpectator()) return;
        MinecraftServer server = sp.getServer();
        if (server == null) return;
        CompoundTag d = data(sp);

        if (d.getBoolean("pendingHollow")) {
            d.putBoolean("pendingHollow", false);
            enterHollow(sp);
            return;
        }

        boolean hollow = HollowDim.isOurs(sp.level().dimension());
        int secs = d.getInt("secs") + 1;
        d.putInt("secs", secs);
        int dg = d.getInt("dragCd");
        if (dg > 0) d.putInt("dragCd", dg - 1);
        if (!hollow && Config.ENABLE_HAUNTINGS.get()) Story.tickIntro(sp, secs);
        if (!Config.ENABLE_HAUNTINGS.get()) return;
        if (!hollow && secs < Config.GRACE_SECONDS.get()) return;

        ServerLevel lvl = (ServerLevel) sp.level();
        float dread = d.getFloat("dread");
        double mult = Config.INTENSITY.get();

        float delta = 0.0F;
        if (hollow) {
            delta = 0.35F;
        } else {
            if (!d.getBoolean("ended")) delta += 0.10F;
            int light = lvl.getMaxLocalRawBrightness(sp.blockPosition());
            boolean night = lvl.isNight();
            if (light <= 4) delta += 0.12F;
            if (night) delta += 0.05F;
            if (sp.getY() < 50.0D && !lvl.canSeeSky(sp.blockPosition())) delta += 0.05F;
            boolean company = !lvl.getPlayers(p -> p != sp && p.distanceToSqr(sp) < 48.0D * 48.0D).isEmpty();
            if (!company && (night || light <= 7)) delta += 0.03F;
            if (company) delta -= 0.05F;
            if (!night && light >= 12) delta -= 0.10F;
        }
        if (hollow) rememberFinds(sp, d);
        dread = Mth.clamp(dread + (float) (delta * mult), 0.0F, 100.0F);
        d.putFloat("dread", dread);
        if (secs % 5 == 0) sendIntensity(sp);

        int dCd = d.getInt("doubleCd");
        if (dCd > 0) d.putInt("doubleCd", dCd - 1);
        int fCd = d.getInt("flinchCd");
        if (fCd > 0) d.putInt("flinchCd", fCd - 1);
        int gCd = d.getInt("ghostCd");
        if (gCd > 0) d.putInt("ghostCd", gCd - 1);

        int cd = d.contains("cd") ? d.getInt("cd") : 90;
        cd--;
        if (cd <= 0 && !sp.isSleeping()) {
            float eff = hollow ? Math.max(dread, 65.0F) : dread;
            Haunts.trigger(sp, eff, hollow);
            double base = Mth.lerp(eff / 100.0D, 140.0D, 28.0D) / mult;
            if (hollow) base *= 0.6D;
            if (LocalTime.now().getHour() == 3) base *= 0.5D; // la "hora del diablo"
            cd = (int) Math.max(8.0D, base * (0.7D + sp.getRandom().nextDouble() * 0.6D));
        }
        d.putInt("cd", cd);
    }

    // ------------------------------------------------------------------ dormir

    @SubscribeEvent
    public static void onWakeUp(PlayerWakeUpEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer sp)) return;
        if (sp.level().isClientSide || !Config.ENABLE_HAUNTINGS.get()) return;
        if (sp.level().dimension() != Level.OVERWORLD) return;
        if (sp.getSleepTimer() < 100) return; // solo si realmente durmio la noche
        CompoundTag d = data(sp);
        if (d.getFloat("dread") >= Config.SLEEP_THRESHOLD.get() && sp.getRandom().nextFloat() < 0.5F) {
            d.putBoolean("pendingHollow", true);
        }
    }

    // ------------------------------------------------------------------ la puerta

    @SubscribeEvent
    public static void onDoorUse(PlayerInteractEvent.RightClickBlock e) {
        Level lvl = e.getLevel();
        boolean inHollow = lvl.dimension() == HollowDim.LEVEL;
        boolean inField = lvl.dimension() == HollowDim.FIELD;
        com.hollowbeta.world.Realms.Realm realmHere = com.hollowbeta.world.Realms.byKey(lvl.dimension());
        if (realmHere == null) return;
        if (!lvl.getBlockState(e.getPos()).is(Blocks.IRON_DOOR)) return;
        e.setCanceled(true);
        if (lvl.isClientSide || e.getHand() != InteractionHand.MAIN_HAND) return;
        if (!(e.getEntity() instanceof ServerPlayer sp)) return;

        if (realmHere.isGenerated()) {
            if (!lvl.getBlockState(e.getPos()).is(Blocks.IRON_DOOR)) return;
            Story.useDoor(sp, realmHere);
            return;
        }
        if (inField) {
            // la puerta del Campo abre hacia la primera capa
            MinecraftServer server = sp.getServer();
            if (server == null) return;
            ModNetwork.sendTo(sp, new HauntPacket(HauntPacket.BLACKOUT, 50, ""));
            Haunts.playTo(sp, SoundEvents.IRON_DOOR_OPEN, sp.position(), 1.0F, 0.5F);
            Scheduler.later(server, 24, () -> {
                if (!sp.isRemoved()) Story.enter(sp, com.hollowbeta.world.Realms.FIRST);
            });
            return;
        }

        if (countDiaries(sp) >= 4) {
            exitThroughDoor(sp);
        } else {
            sp.displayClientMessage(Component.literal("La puerta no cede. Te faltan recuerdos.")
                    .withStyle(ChatFormatting.DARK_RED), true);
            Haunts.playTo(sp, SoundEvents.IRON_DOOR_CLOSE, sp.position(), 0.8F, 0.6F);
        }
    }

    /** Los diarios y archivos encontrados se recuerdan aunque mueras y pierdas el inventario. */
    private static void rememberFinds(ServerPlayer sp, CompoundTag d) {
        int mask = d.getInt("diaryMask");
        Set<Integer> found = new HashSet<>();
        for (ItemStack s : sp.getInventory().items) check(s, found);
        for (ItemStack s : sp.getInventory().offhand) check(s, found);
        for (int n : found) mask |= 1 << n;
        d.putInt("diaryMask", mask);
        com.hollowbeta.world.Realms.Realm r = com.hollowbeta.world.Realms.byKey(sp.level().dimension());
        if (r != null && r.isGenerated() && Logs.has(sp, r.index())) d.putBoolean("log" + r.index(), true);
    }

    private static int countDiaries(ServerPlayer sp) {
        rememberFinds(sp, data(sp));
        return Integer.bitCount(data(sp).getInt("diaryMask"));
    }

    private static void check(ItemStack s, Set<Integer> found) {
        if (s.is(Items.WRITTEN_BOOK) && s.hasTag() && s.getTag().contains("hb_diary")) {
            found.add(s.getTag().getInt("hb_diary"));
        }
    }

    private static void exitThroughDoor(ServerPlayer sp) {
        MinecraftServer server = sp.getServer();
        if (server == null) return;
        ModNetwork.sendTo(sp, new HauntPacket(HauntPacket.BLACKOUT, 90, ""));
        Haunts.playTo(sp, SoundEvents.IRON_DOOR_OPEN, sp.position(), 1.0F, 0.5F);
        Scheduler.later(server, 40, () -> {
            if (sp.isRemoved()) return;
            Story.enter(sp, com.hollowbeta.world.Realms.FIELD);
            setDread(sp, 70.0F);
        });
    }

    // ------------------------------------------------------------------ proteccion de la dimension

    @SubscribeEvent
    public static void onBreak(BlockEvent.BreakEvent e) {
        Player p = e.getPlayer();
        if (p != null && !p.isCreative() && HollowDim.isOurs(p.level().dimension())) {
            e.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onPlace(BlockEvent.EntityPlaceEvent e) {
        if (e.getEntity() instanceof Player p && !p.isCreative() && HollowDim.isOurs(p.level().dimension())) {
            e.setCanceled(true);
        }
    }

    // ------------------------------------------------------------------ teletransportes

    public static void enterHollow(ServerPlayer sp) {
        MinecraftServer server = sp.getServer();
        if (server == null) return;
        ServerLevel hollow = server.getLevel(HollowDim.LEVEL);
        if (hollow == null) {
            HollowBeta.LOGGER.error("La dimension hollowbeta:hollow no esta cargada (revisa el datapack del mod).");
            return;
        }
        sp.teleportTo(hollow, HollowDim.SPAWN_X, HollowDim.SPAWN_Y, HollowDim.SPAWN_Z, 0.0F, 0.0F);
        sp.fallDistance = 0.0F;
        sendIntensity(sp);
        Scheduler.later(server, 10, () -> {
            if (sp.isRemoved()) return;
            sp.connection.send(new ClientboundSetTitlesAnimationPacket(15, 70, 30));
            sp.connection.send(new ClientboundSetSubtitleTextPacket(
                    Component.literal("Habitación 0").withStyle(ChatFormatting.DARK_GRAY)));
            sp.connection.send(new ClientboundSetTitleTextPacket(
                    Component.literal("Despierta.").withStyle(ChatFormatting.DARK_RED)));
        });
    }

    public static void enterField(ServerPlayer sp) {
        MinecraftServer server = sp.getServer();
        if (server == null) return;
        ServerLevel field = server.getLevel(HollowDim.FIELD);
        if (field == null) {
            HollowBeta.LOGGER.error("La dimension hollowbeta:field no esta cargada (revisa el datapack del mod).");
            return;
        }
        sp.teleportTo(field, HollowDim.FIELD_X, HollowDim.FIELD_Y, HollowDim.FIELD_Z, 180.0F, 0.0F);
        sp.fallDistance = 0.0F;
        sendIntensity(sp);
        Scheduler.later(server, 10, () -> {
            if (sp.isRemoved()) return;
            sp.connection.send(new ClientboundSetTitlesAnimationPacket(15, 70, 30));
            sp.connection.send(new ClientboundSetSubtitleTextPacket(
                    Component.literal("Afuera no es mejor.").withStyle(ChatFormatting.DARK_GRAY)));
            sp.connection.send(new ClientboundSetTitleTextPacket(
                    Component.literal("El Campo").withStyle(ChatFormatting.DARK_RED)));
        });
    }

    public static void leaveHollow(ServerPlayer sp) {
        MinecraftServer server = sp.getServer();
        if (server == null) return;
        ServerLevel ow = server.overworld();
        BlockPos resp = sp.getRespawnPosition();
        double x;
        double y;
        double z;
        if (resp != null && sp.getRespawnDimension() == Level.OVERWORLD
                && ow.getBlockState(resp).getBlock() instanceof BedBlock) {
            x = resp.getX() + 0.5D;
            y = resp.getY() + 0.6D;
            z = resp.getZ() + 0.5D;
        } else {
            BlockPos spawn = ow.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ow.getSharedSpawnPos());
            x = spawn.getX() + 0.5D;
            y = spawn.getY();
            z = spawn.getZ() + 0.5D;
        }
        sp.teleportTo(ow, x, y, z, sp.getYRot(), 0.0F);
        sp.fallDistance = 0.0F;
        sendIntensity(sp);
    }

    /** Dentro de la dimension: te mueve a otra habitacion aleatoria (te pierdes mas). */
    public static void shuffleInHollow(ServerPlayer sp) {
        MinecraftServer server = sp.getServer();
        if (server == null) return;
        ServerLevel hollow = (ServerLevel) sp.level();
        com.hollowbeta.world.Realms.Realm here = com.hollowbeta.world.Realms.byKey(hollow.dimension());
        if (here == null || here.index() == com.hollowbeta.world.Realms.LAST) return;
        int cx = 0;
        int cz = 0;
        while (cx == 0 && cz == 0) {
            cx = sp.getRandom().nextInt(13) - 6;
            cz = sp.getRandom().nextInt(13) - 6;
        }
        sp.teleportTo(hollow, cx * 16 + 8.5D, 61.0D, cz * 16 + 8.5D, sp.getRandom().nextFloat() * 360.0F, 0.0F);
        sp.fallDistance = 0.0F;
    }

    public static void onDoubleTouch(ServerPlayer sp, DoubleEntity d) {
        if (!Config.DOUBLE_CAN_ABDUCT.get()) return;
        if (Config.DOUBLE_IS_LETHAL.get()) {
            sp.hurt(sp.damageSources().mobAttack(d), 1000.0F);
            return;
        }
        MinecraftServer server = sp.getServer();
        if (server == null) return;
        com.hollowbeta.world.Realms.Realm r = com.hollowbeta.world.Realms.byKey(sp.level().dimension());
        if (r != null && r.isGenerated()) {
            Story.drag(sp, d);
            return;
        }
        final boolean hollow = sp.level().dimension() == HollowDim.LEVEL;
        final boolean field = sp.level().dimension() == HollowDim.FIELD;
        MoreHaunts.scare(sp, 4 + sp.getRandom().nextInt(2) * 2);
        ModNetwork.sendTo(sp, new HauntPacket(HauntPacket.BLACKOUT, 70, ""));
        Scheduler.later(server, 20, () -> {
            if (sp.isRemoved()) return;
            if (field) enterHollow(sp);
            else if (hollow) {
                if (sp.getRandom().nextFloat() < 0.35F) enterField(sp);
                else shuffleInHollow(sp);
            } else enterHollow(sp);
        });
    }

    // ------------------------------------------------------------------ "te vi voltear"

    private static final Map<UUID, Float> LAST_YAW = new HashMap<>();
    private static final Map<UUID, Integer> LAST_SCARE = new HashMap<>();

    /** Se llama cada vez que ocurre un susto: durante un instante vigilamos como reaccionas. */
    public static void markScare(ServerPlayer sp) {
        LAST_SCARE.put(sp.getUUID(), sp.tickCount);
    }

    @SubscribeEvent
    public static void onReactionTick(TickEvent.PlayerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || e.side != LogicalSide.SERVER) return;
        if (!(e.player instanceof ServerPlayer sp) || sp.isSpectator()) return;
        UUID id = sp.getUUID();
        float yaw = sp.getYRot();
        Float last = LAST_YAW.put(id, yaw);
        if (last == null) return;
        Integer t = LAST_SCARE.get(id);
        if (t == null || sp.tickCount - t > 16 || sp.tickCount - t < 2) return;
        if (Math.abs(Mth.wrapDegrees(yaw - last)) < 18.0F) return;
        CompoundTag d = data(sp);
        if (d.getInt("flinchCd") > 0 || !Config.ENABLE_HAUNTINGS.get()) return;
        LAST_SCARE.remove(id);
        d.putInt("flinchCd", 28);
        flinch(sp);
    }

    private static void flinch(ServerPlayer sp) {
        MinecraftServer server = sp.getServer();
        if (server == null) return;
        String n = sp.getGameProfile().getName();
        setDread(sp, getDread(sp) + 3.0F);
        sp.displayClientMessage(Component.literal("Te vi voltear, " + n + ".").withStyle(ChatFormatting.DARK_RED), true);
        Haunts.playTo(sp, SoundEvents.WARDEN_HEARTBEAT, sp.position(), 1.0F, 1.1F);
        Scheduler.later(server, 25, () -> {
            if (!sp.isRemoved() && sp.getRandom().nextFloat() < 0.55F) MoreHaunts.crawlerWhereYouLook(sp);
        });
    }

    private DreadManager() {}

    @SuppressWarnings("unused")
    private static Vec3 unused() {
        return Vec3.ZERO;
    }
}
