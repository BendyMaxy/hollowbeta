package com.hollowbeta.dread;

import com.hollowbeta.entity.DoubleEntity;
import com.hollowbeta.entity.ModEntities;
import com.hollowbeta.network.HauntPacket;
import com.hollowbeta.network.ModNetwork;
import com.hollowbeta.world.HollowDim;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetCarriedItemPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.Vec3;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/** Todos los "sustos" psicologicos. Ninguno hace dano: juegan con tu cabeza. */
public final class Haunts {

    /** scope: 0 = ambos, 1 = solo overworld, 2 = solo dimension liminal. */
    public enum Haunt {
        SOUND_BEHIND(0, 22, 0),
        FOOTSTEPS(8, 14, 0),
        TORCH_OUT(8, 10, 1),
        DOOR(8, 10, 1),
        BELL(18, 5, 1),
        FAKE_JOIN(16, 11, 0),
        FAKE_CHAT(20, 16, 0),
        SIGN(26, 7, 0),
        WINDOW_TITLE(28, 6, 0),
        GLITCH(28, 9, 0),
        WHISPER(34, 9, 0),
        HEARTBEAT(34, 8, 0),
        SLOT_SHIFT(38, 4, 0),
        FAKE_ADVANCEMENT(40, 4, 0),
        FALSE_SCREEN(48, 5, 0),
        DOUBLE(50, 10, 0),
        FAKE_DEATH(55, 4, 0),
        BLINK(60, 7, 0),
        LAMPS(0, 14, 2),
        // ---- v1.1
        KNOCK(14, 8, 0),
        MUSIC_BOX(30, 6, 0),
        SILENCE(36, 5, 0),
        STORM(25, 6, 1),
        ECLIPSE(45, 5, 1),
        ANIMALS_STARE(22, 6, 1),
        CROSS(55, 5, 1),
        TORCH_RED(30, 5, 1),
        NOTE(42, 5, 0),
        DARKNESS(40, 6, 0),
        VERTIGO(48, 4, 0),
        WATCHER(32, 9, 0),
        EYES(24, 12, 0),
        CONGREGATION(65, 5, 0),
        ROOM_SHIFT(0, 4, 2),
        EXTERNAL_FILE(45, 4, 0),
        EXTERNAL_NOTIFY(50, 4, 0),
        ITEM_SWAP(42, 4, 0),
        LOOK_BEHIND(52, 3, 0),
        // ---- v1.2
        JUMPSCARE(52, 5, 0),
        SUBLIMINAL(24, 9, 0),
        INVERT(36, 6, 0),
        REDFLOOD(32, 7, 0),
        WINDOW_SWARM(58, 4, 0),
        WINDOW_SHAKE(46, 4, 0),
        // ---- v2.0
        CRAWLER(38, 8, 0),
        PARALYSIS(50, 4, 0),
        SCAN(48, 4, 0),
        TAKEOVER(62, 3, 0),
        VIRUS(30, 7, 0),
        // ---- v3.0
        HANDS(0, 12, 0),
        LITTLE(14, 7, 0),
        SCREEN(22, 6, 0),
        BRIDE(30, 6, 0),
        CHOIR(36, 5, 0),
        PREACHER(34, 5, 0),
        HOST(40, 6, 0);

        public final int minDread;
        public final int weight;
        public final int scope;

        Haunt(int minDread, int weight, int scope) {
            this.minDread = minDread;
            this.weight = weight;
            this.scope = scope;
        }
    }

    // ------------------------------------------------------------------ seleccion

    /** Elige y ejecuta un susto adecuado al nivel de miedo. */
    public static void trigger(ServerPlayer sp, float dread, boolean hollow) {
        RandomSource r = sp.getRandom();
        for (int attempt = 0; attempt < 6; attempt++) {
            int total = 0;
            for (Haunt h : Haunt.values()) {
                if (eligible(h, dread, hollow)) total += h.weight;
            }
            if (total <= 0) return;
            int roll = r.nextInt(total);
            Haunt chosen = null;
            for (Haunt h : Haunt.values()) {
                if (!eligible(h, dread, hollow)) continue;
                roll -= h.weight;
                if (roll < 0) {
                    chosen = h;
                    break;
                }
            }
            if (chosen != null && run(chosen, sp)) return;
        }
    }

    private static boolean eligible(Haunt h, float dread, boolean hollow) {
        if (h.weight <= 0 || h.minDread > dread) return false;
        if (h.scope == 1 && hollow) return false;
        return h.scope != 2 || hollow;
    }

    public static boolean run(Haunt h, ServerPlayer sp) {
        boolean ok = switch (h) {
            case SOUND_BEHIND -> soundBehind(sp);
            case FOOTSTEPS -> footsteps(sp);
            case TORCH_OUT -> torchOut(sp);
            case DOOR -> doorCreak(sp);
            case BELL -> bell(sp);
            case FAKE_JOIN -> fakeJoin(sp);
            case FAKE_CHAT -> fakeChat(sp);
            case SIGN -> sign(sp);
            case WINDOW_TITLE -> windowTitle(sp);
            case GLITCH -> glitch(sp);
            case WHISPER -> whisper(sp);
            case HEARTBEAT -> heartbeat(sp);
            case SLOT_SHIFT -> slotShift(sp);
            case FAKE_ADVANCEMENT -> fakeAdvancement(sp);
            case FALSE_SCREEN -> falseScreen(sp);
            case DOUBLE -> doubleEvent(sp);
            case FAKE_DEATH -> fakeDeath(sp);
            case BLINK -> blink(sp);
            case LAMPS -> lamps(sp);
            case KNOCK -> MoreHaunts.knock(sp);
            case MUSIC_BOX -> MoreHaunts.musicBox(sp);
            case SILENCE -> MoreHaunts.silence(sp);
            case STORM -> MoreHaunts.storm(sp);
            case ECLIPSE -> MoreHaunts.eclipse(sp);
            case ANIMALS_STARE -> MoreHaunts.animalsStare(sp);
            case CROSS -> MoreHaunts.cross(sp);
            case TORCH_RED -> MoreHaunts.torchRed(sp);
            case NOTE -> MoreHaunts.note(sp);
            case DARKNESS -> MoreHaunts.darkness(sp);
            case VERTIGO -> MoreHaunts.vertigo(sp);
            case WATCHER -> MoreHaunts.watcher(sp);
            case EYES -> MoreHaunts.eyes(sp);
            case CONGREGATION -> MoreHaunts.congregation(sp);
            case ROOM_SHIFT -> MoreHaunts.roomShift(sp);
            case EXTERNAL_FILE -> MoreHaunts.externalFile(sp);
            case EXTERNAL_NOTIFY -> MoreHaunts.externalNotify(sp);
            case ITEM_SWAP -> MoreHaunts.itemSwap(sp);
            case LOOK_BEHIND -> MoreHaunts.lookBehind(sp);
            case JUMPSCARE -> MoreHaunts.jumpscare(sp);
            case SUBLIMINAL -> MoreHaunts.subliminal(sp);
            case INVERT -> MoreHaunts.invert(sp);
            case REDFLOOD -> MoreHaunts.redFlood(sp);
            case WINDOW_SWARM -> MoreHaunts.swarm(sp);
            case WINDOW_SHAKE -> MoreHaunts.shake(sp);
            case CRAWLER -> MoreHaunts.crawler(sp);
            case PARALYSIS -> MoreHaunts.paralysis(sp);
            case SCAN -> MoreHaunts.scan(sp);
            case TAKEOVER -> MoreHaunts.takeover(sp);
            case VIRUS -> MoreHaunts.virus(sp);
            case HANDS -> MoreHaunts.apparition(sp, com.hollowbeta.entity.ModEntities.HANDS.get(), 4.0D, 180.0D, 3);
            case LITTLE -> MoreHaunts.apparition(sp, com.hollowbeta.entity.ModEntities.LITTLE.get(), 10.0D, 50.0D, 1);
            case SCREEN -> MoreHaunts.apparition(sp, com.hollowbeta.entity.ModEntities.SCREEN.get(), 9.0D, 40.0D, 1);
            case BRIDE -> MoreHaunts.apparition(sp, com.hollowbeta.entity.ModEntities.BRIDE.get(), 11.0D, 90.0D, 1);
            case CHOIR -> MoreHaunts.apparition(sp, com.hollowbeta.entity.ModEntities.CHOIR.get(), 8.0D, 180.0D, 5);
            case PREACHER -> MoreHaunts.apparition(sp, com.hollowbeta.entity.ModEntities.PREACHER.get(), 14.0D, 120.0D, 1);
            case HOST -> MoreHaunts.apparition(sp, com.hollowbeta.entity.ModEntities.HOST.get(), 12.0D, 180.0D, 1);
        };
        if (ok) DreadManager.markScare(sp);
        return ok;
    }

    // ------------------------------------------------------------------ utilidades

    /** Reproduce un sonido SOLO para este jugador, en una posicion concreta. */
    public static void playTo(ServerPlayer sp, SoundEvent ev, Vec3 pos, float vol, float pitch) {
        sp.connection.send(new ClientboundSoundPacket(Holder.direct(ev), SoundSource.AMBIENT,
                pos.x, pos.y, pos.z, vol, pitch, sp.getRandom().nextLong()));
    }

    static Vec3 behindOf(ServerPlayer sp) {
        Vec3 look = sp.getLookAngle();
        Vec3 back = new Vec3(-look.x, 0.0D, -look.z);
        if (back.lengthSqr() < 1.0E-4D) back = new Vec3(0.0D, 0.0D, 1.0D);
        return back.normalize();
    }

    static boolean isHollow(ServerPlayer sp) {
        return HollowDim.isOurs(sp.level().dimension());
    }

    private static String name(ServerPlayer sp) {
        return sp.getGameProfile().getName();
    }

    /** Busca un sitio donde pararse cerca de "around" (suelo firme y 2 de aire). */
    public static BlockPos findStand(ServerLevel lvl, BlockPos around) {
        for (int dy = 4; dy >= -8; dy--) {
            BlockPos p = around.offset(0, dy, 0);
            if (!lvl.isLoaded(p)) return null;
            BlockPos below = p.below();
            if (lvl.getBlockState(below).isFaceSturdy(lvl, below, Direction.UP)
                    && lvl.getBlockState(p).getCollisionShape(lvl, p).isEmpty()
                    && lvl.getBlockState(p.above()).getCollisionShape(lvl, p.above()).isEmpty()
                    && lvl.getFluidState(p).isEmpty()) {
                return p;
            }
        }
        return null;
    }

    static List<BlockPos> scan(ServerLevel lvl, BlockPos center, int rad, Predicate<BlockState> test) {
        List<BlockPos> out = new ArrayList<>();
        for (BlockPos p : BlockPos.betweenClosed(center.offset(-rad, -rad / 2, -rad), center.offset(rad, rad / 2, rad))) {
            if (!lvl.isLoaded(p)) continue;
            if (test.test(lvl.getBlockState(p))) out.add(p.immutable());
        }
        return out;
    }

    private static boolean isBehind(ServerPlayer sp, BlockPos p) {
        Vec3 to = Vec3.atCenterOf(p).subtract(sp.getEyePosition()).normalize();
        return to.dot(sp.getLookAngle()) < 0.2D;
    }

    // ------------------------------------------------------------------ sonidos

    private static final SoundEvent[] BEHIND = {
            SoundEvents.GRAVEL_STEP, SoundEvents.WOODEN_DOOR_OPEN, SoundEvents.WOODEN_DOOR_CLOSE,
            SoundEvents.CHEST_OPEN, SoundEvents.CHEST_CLOSE, SoundEvents.STONE_STEP,
            SoundEvents.ZOMBIE_AMBIENT, SoundEvents.SKELETON_AMBIENT, SoundEvents.ENDERMAN_STARE,
            SoundEvents.WARDEN_NEARBY_CLOSE, SoundEvents.CREEPER_PRIMED, SoundEvents.PLAYER_BREATH,
            SoundEvents.WARDEN_AMBIENT, SoundEvents.WITCH_AMBIENT
    };

    static boolean soundBehind(ServerPlayer sp) {
        RandomSource r = sp.getRandom();
        double d = 3.0D + r.nextDouble() * 5.0D;
        Vec3 pos = sp.position().add(behindOf(sp).scale(d));
        SoundEvent ev = BEHIND[r.nextInt(BEHIND.length)];
        float pitch = 0.6F + r.nextFloat() * 0.35F;
        playTo(sp, ev, pos, 0.8F, pitch);
        return true;
    }

    static boolean footsteps(ServerPlayer sp) {
        MinecraftServer server = sp.getServer();
        if (server == null) return false;
        SoundEvent step = isHollow(sp) ? SoundEvents.WOOD_STEP : SoundEvents.GRAVEL_STEP;
        final Vec3 back = behindOf(sp);
        int n = 5 + sp.getRandom().nextInt(4);
        for (int i = 0; i < n; i++) {
            final double dist = Math.max(1.5D, 9.0D - i * 1.1D);
            Scheduler.later(server, i * 10, () -> {
                if (sp.isRemoved()) return;
                playTo(sp, step, sp.position().add(back.scale(dist)), 0.9F, 0.75F);
            });
        }
        return true;
    }

    static boolean bell(ServerPlayer sp) {
        MinecraftServer server = sp.getServer();
        if (server == null) return false;
        double ang = sp.getRandom().nextDouble() * Math.PI * 2.0D;
        final Vec3 pos = sp.position().add(Math.cos(ang) * 36.0D, 0.0D, Math.sin(ang) * 36.0D);
        for (int i = 0; i < 3; i++) {
            Scheduler.later(server, i * 70, () -> {
                if (!sp.isRemoved()) playTo(sp, SoundEvents.BELL_BLOCK, pos, 4.0F, 0.5F);
            });
        }
        return true;
    }

    static boolean heartbeat(ServerPlayer sp) {
        MinecraftServer server = sp.getServer();
        if (server == null) return false;
        int t = 0;
        for (int i = 0; i < 8; i++) {
            final int delay = t;
            Scheduler.later(server, delay, () -> {
                if (!sp.isRemoved()) playTo(sp, SoundEvents.WARDEN_HEARTBEAT, sp.position(), 1.0F, 1.0F);
            });
            t += Math.max(8, 26 - i * 2);
        }
        return true;
    }

    // ------------------------------------------------------------------ mundo

    static boolean torchOut(ServerPlayer sp) {
        ServerLevel lvl = (ServerLevel) sp.level();
        List<BlockPos> found = scan(lvl, sp.blockPosition(), 12,
                s -> s.is(Blocks.TORCH) || s.is(Blocks.WALL_TORCH) || s.is(Blocks.LANTERN));
        found.removeIf(p -> !isBehind(sp, p));
        if (found.isEmpty()) return false;
        BlockPos p = found.get(sp.getRandom().nextInt(found.size()));
        lvl.setBlock(p, Blocks.AIR.defaultBlockState(), 3);
        return true;
    }

    static boolean doorCreak(ServerPlayer sp) {
        ServerLevel lvl = (ServerLevel) sp.level();
        List<BlockPos> found = scan(lvl, sp.blockPosition(), 14, s ->
                s.is(BlockTags.WOODEN_DOORS) && s.getValue(DoorBlock.HALF) == DoubleBlockHalf.LOWER);
        if (found.isEmpty()) return false;
        BlockPos p = found.get(sp.getRandom().nextInt(found.size()));
        BlockState st = lvl.getBlockState(p);
        if (st.getBlock() instanceof DoorBlock door) {
            door.setOpen(null, lvl, st, p, !st.getValue(DoorBlock.OPEN));
            return true;
        }
        return false;
    }

    static boolean lamps(ServerPlayer sp) {
        MinecraftServer server = sp.getServer();
        if (server == null) return false;
        ServerLevel lvl = (ServerLevel) sp.level();
        List<BlockPos> lamps = scan(lvl, sp.blockPosition(), 16,
                s -> s.is(Blocks.REDSTONE_LAMP) && s.getValue(BlockStateProperties.LIT));
        if (lamps.isEmpty()) return false;
        RandomSource r = sp.getRandom();
        boolean blackout = r.nextFloat() < 0.22F;
        if (blackout) {
            for (BlockPos p : lamps) setLamp(lvl, p, false);
            Scheduler.later(server, 100 + r.nextInt(60), () -> {
                for (BlockPos p : lamps) setLamp(lvl, p, true);
            });
            Scheduler.later(server, 20, () -> {
                if (!sp.isRemoved()) playTo(sp, SoundEvents.WOODEN_DOOR_OPEN, sp.position().add(behindOf(sp).scale(4.0D)), 1.0F, 0.6F);
            });
            return true;
        }
        int count = Math.min(lamps.size(), 2 + r.nextInt(4));
        for (int i = 0; i < count; i++) {
            final BlockPos p = lamps.remove(r.nextInt(lamps.size()));
            setLamp(lvl, p, false);
            Scheduler.later(server, 3 + r.nextInt(40), () -> setLamp(lvl, p, true));
        }
        return true;
    }

    private static void setLamp(ServerLevel lvl, BlockPos p, boolean lit) {
        if (!lvl.isLoaded(p)) return;
        BlockState s = lvl.getBlockState(p);
        if (s.is(Blocks.REDSTONE_LAMP)) {
            lvl.setBlock(p, s.setValue(BlockStateProperties.LIT, lit), 2);
        }
    }

    static boolean sign(ServerPlayer sp) {
        ServerLevel lvl = (ServerLevel) sp.level();
        MinecraftServer server = sp.getServer();
        if (server == null) return false;
        RandomSource r = sp.getRandom();
        String n = name(sp);
        String[][] texts = {
                {"", "NO ESTÁS", "SOLO", ""},
                {"MARCOS 5:9", "", "LEGIÓN", ""},
                {"¿DÓNDE ESTÁS?", n, "", ""},
                {"ELÍAS FUE", "AQUÍ.", "TÚ SERÁS", "EL SIGUIENTE"},
                {"LA CASA ESTÁ", "BARRIDA Y", "ADORNADA", ""},
                {"ABADÓN", "TE VE", "", ""},
                {"ME LLAMO", n, "", "DESDE AYER"}
        };
        final String[] lines = texts[r.nextInt(texts.length)];

        for (int i = 0; i < 20; i++) {
            double ang = r.nextDouble() * Math.PI * 2.0D;
            double d = 4.0D + r.nextDouble() * 5.0D;
            BlockPos base = BlockPos.containing(sp.getX() + Math.cos(ang) * d, sp.getY(), sp.getZ() + Math.sin(ang) * d);
            BlockPos pos = findStand(lvl, base);
            if (pos == null || Math.abs(pos.getY() - sp.getBlockY()) > 3) continue;
            if (!lvl.getBlockState(pos).isAir()) continue;

            double vx = sp.getX() - (pos.getX() + 0.5D);
            double vz = sp.getZ() - (pos.getZ() + 0.5D);
            float yaw = (float) Math.toDegrees(Math.atan2(vx, -vz));
            int rot = Mth.floor((180.0F + yaw) * 16.0F / 360.0F + 0.5D) & 15;
            BlockState st = Blocks.OAK_SIGN.defaultBlockState().setValue(StandingSignBlock.ROTATION, rot);
            lvl.setBlock(pos, st, 3);
            BlockEntity be = lvl.getBlockEntity(pos);
            if (be instanceof SignBlockEntity sbe) {
                sbe.updateText(t -> {
                    SignText out = t;
                    for (int k = 0; k < 4; k++) {
                        out = out.setMessage(k, Component.literal(lines[k]));
                    }
                    return out;
                }, true);
            }
            // La evidencia desaparece sola a los 2 minutos.
            final BlockPos signPos = pos.immutable();
            Scheduler.later(server, 2400, () -> {
                if (lvl.isLoaded(signPos) && lvl.getBlockState(signPos).is(Blocks.OAK_SIGN)) {
                    lvl.setBlock(signPos, Blocks.AIR.defaultBlockState(), 3);
                }
            });
            return true;
        }
        return false;
    }

    // ------------------------------------------------------------------ chat falso

    static boolean fakeJoin(ServerPlayer sp) {
        MinecraftServer server = sp.getServer();
        if (server == null) return false;
        RandomSource r = sp.getRandom();
        String[] names = {name(sp), name(sp), "Elías", "Legión", "Inquilino"};
        final String who = names[r.nextInt(names.length)];
        sp.sendSystemMessage(Component.translatable("multiplayer.player.joined", Component.literal(who))
                .withStyle(ChatFormatting.YELLOW));
        Scheduler.later(server, 120 + r.nextInt(240), () -> {
            if (!sp.isRemoved()) {
                sp.sendSystemMessage(Component.translatable("multiplayer.player.left", Component.literal(who))
                        .withStyle(ChatFormatting.YELLOW));
            }
        });
        return true;
    }

    static boolean fakeChat(ServerPlayer sp) {
        RandomSource r = sp.getRandom();
        String n = name(sp);
        BlockPos bp = sp.blockPosition();
        List<String[]> opts = new ArrayList<>();
        opts.add(new String[]{"Elías", "¿" + n + "? ¿Eres tú?"});
        opts.add(new String[]{"Elías", "Estás en " + bp.getX() + " " + bp.getY() + " " + bp.getZ() + ". Yo también."});
        opts.add(new String[]{n, "no cierres la puerta"});
        opts.add(new String[]{n, "no fui yo"});
        opts.add(new String[]{n, "ya no estoy solo"});
        opts.add(new String[]{"Legión", "Mi nombre es Legión, porque somos muchos."});
        opts.add(new String[]{"Legión", "¿Dónde estás?"});
        opts.add(new String[]{"Legión", "¿Quién te dijo que estabas desnudo?"});
        opts.add(new String[]{"Abadón", "La casa está barrida y adornada. Te esperábamos."});
        opts.add(new String[]{"Elías", "Mira arriba."});
        opts.add(new String[]{"Elías", "No te des la vuelta."});
        opts.add(new String[]{"Legión", "Somos " + (3 + r.nextInt(40)) + ". Tú, uno."});
        opts.add(new String[]{n, "estoy detrás de ti"});
        opts.add(new String[]{"Abadón", "Génesis 3:9. ¿Dónde estás, " + n + "?"});
        opts.add(new String[]{"???", "dejaste algo abierto"});

        BlockPos resp = sp.getRespawnPosition();
        if (resp != null && sp.getRespawnDimension() == sp.level().dimension()) {
            int dist = (int) Math.sqrt(resp.distSqr(bp));
            opts.add(new String[]{"Elías", "Tu cama está a " + dist + " bloques. No llegarás a tiempo."});
        }
        ItemStack held = sp.getMainHandItem();
        if (!held.isEmpty()) {
            opts.add(new String[]{"Elías", "¿Para qué llevas " + held.getHoverName().getString() + "? No te va a servir."});
        }
        if (sp.getHealth() <= 8.0F) {
            opts.add(new String[]{"Legión", "Estás herido. Se huele desde aquí."});
        }
        LocalTime now = LocalTime.now();
        opts.add(new String[]{"Elías", String.format("Son las %02d:%02d. Nadie debería estar despierto.", now.getHour(), now.getMinute())});
        int days = (int) (sp.level().getDayTime() / 24000L);
        opts.add(new String[]{"Elías", "Llevas " + days + " días en este mundo. Yo, todos."});
        if (isHollow(sp)) {
            opts.add(new String[]{"Elías", "No hay salida. Hay una puerta. No es lo mismo."});
            opts.add(new String[]{n, "ya estuve aquí antes"});
        }

        String[] pick = opts.get(r.nextInt(opts.size()));
        sp.sendSystemMessage(Component.translatable("chat.type.text", Component.literal(pick[0]), Component.literal(pick[1])));
        return true;
    }

    static boolean fakeAdvancement(ServerPlayer sp) {
        Component title = Component.literal("[¿Quién vive aquí?]").withStyle(ChatFormatting.GREEN);
        sp.sendSystemMessage(Component.translatable("chat.type.advancement.task", sp.getDisplayName(), title));
        return true;
    }

    static boolean fakeDeath(ServerPlayer sp) {
        sp.sendSystemMessage(Component.translatable("death.attack.mob", sp.getDisplayName(), Component.literal("Legión")));
        return true;
    }

    // ------------------------------------------------------------------ cliente

    static boolean windowTitle(ServerPlayer sp) {
        String n = name(sp);
        String[] t = {
                "Minecraft Beta 1.7.3 - No estás solo",
                "Minecraft - " + n + " (no responde)",
                "Minecraft - Legión",
                "Minecraft - ¿Quién soy?",
                "Minecraft Beta 1.7.3 - 03:00"
        };
        ModNetwork.sendTo(sp, new HauntPacket(HauntPacket.WINDOW_TITLE, 0, t[sp.getRandom().nextInt(t.length)]));
        return true;
    }

    static boolean glitch(ServerPlayer sp) {
        ModNetwork.sendTo(sp, new HauntPacket(HauntPacket.GLITCH, 25 + sp.getRandom().nextInt(45), ""));
        if (sp.getRandom().nextBoolean()) soundBehind(sp);
        return true;
    }

    static boolean whisper(ServerPlayer sp) {
        ModNetwork.sendTo(sp, new HauntPacket(HauntPacket.WHISPER, sp.getRandom().nextInt(5), ""));
        return true;
    }

    static boolean falseScreen(ServerPlayer sp) {
        ModNetwork.sendTo(sp, new HauntPacket(HauntPacket.FALSE_SCREEN, sp.getRandom().nextInt(6), ""));
        return true;
    }

    static boolean slotShift(ServerPlayer sp) {
        int slot = sp.getRandom().nextInt(9);
        if (slot == sp.getInventory().selected) slot = (slot + 1) % 9;
        sp.getInventory().selected = slot;
        sp.connection.send(new ClientboundSetCarriedItemPacket(slot));
        return true;
    }

    // ------------------------------------------------------------------ El Doble

    static boolean doubleEvent(ServerPlayer sp) {
        CompoundTagHolder h = new CompoundTagHolder(sp);
        if (h.cooldown() > 0) return false;
        double dist = isHollow(sp) ? 12.0D : 22.0D;
        if (spawnDouble(sp, dist, true)) {
            h.setCooldown(150);
            return true;
        }
        return false;
    }

    static boolean blink(ServerPlayer sp) {
        MinecraftServer server = sp.getServer();
        if (server == null) return false;
        CompoundTagHolder h = new CompoundTagHolder(sp);
        if (h.cooldown() > 0) return false;
        ServerLevel lvl = (ServerLevel) sp.level();
        if (!lvl.getEntitiesOfClass(DoubleEntity.class, sp.getBoundingBox().inflate(96.0D)).isEmpty()) return false;
        h.setCooldown(150);
        ModNetwork.sendTo(sp, new HauntPacket(HauntPacket.BLACKOUT, 34, ""));
        Scheduler.later(server, 14, () -> {
            if (sp.isRemoved()) return;
            spawnDouble(sp, 5.5D, true);
            playTo(sp, SoundEvents.WARDEN_HEARTBEAT, sp.position(), 1.0F, 0.8F);
        });
        return true;
    }

    /** Hace aparecer a El Doble delante (o detras) del jugador. */
    public static boolean spawnDouble(ServerPlayer sp, double dist, boolean front) {
        ServerLevel lvl = (ServerLevel) sp.level();
        if (!lvl.getEntitiesOfClass(DoubleEntity.class, sp.getBoundingBox().inflate(96.0D)).isEmpty()) return false;
        RandomSource r = sp.getRandom();
        for (int i = 0; i < 18; i++) {
            double offset = front ? (r.nextDouble() * 70.0D - 35.0D) : (180.0D + r.nextDouble() * 60.0D - 30.0D);
            double yaw = Math.toRadians(sp.getYRot() + offset);
            double d = dist + r.nextDouble() * 4.0D - 2.0D;
            double x = sp.getX() + (-Math.sin(yaw)) * d;
            double z = sp.getZ() + Math.cos(yaw) * d;
            BlockPos stand = findStand(lvl, BlockPos.containing(x, sp.getY(), z));
            if (stand == null) continue;
            DoubleEntity e = ModEntities.THE_DOUBLE.get().create(lvl);
            if (e == null) return false;
            double vx = sp.getX() - (stand.getX() + 0.5D);
            double vz = sp.getZ() - (stand.getZ() + 0.5D);
            float face = (float) Math.toDegrees(Math.atan2(-vx, vz));
            e.moveTo(stand.getX() + 0.5D, stand.getY(), stand.getZ() + 0.5D, face, 0.0F);
            e.setYHeadRot(face);
            e.bindTo(sp);
            lvl.addFreshEntity(e);
            return true;
        }
        return false;
    }

    /** Pequeno ayudante para el enfriamiento de El Doble guardado en los datos del jugador. */
    private static final class CompoundTagHolder {
        private final net.minecraft.nbt.CompoundTag data;

        CompoundTagHolder(ServerPlayer sp) {
            this.data = DreadManager.data(sp);
        }

        int cooldown() {
            return data.getInt("doubleCd");
        }

        void setCooldown(int seconds) {
            data.putInt("doubleCd", seconds);
        }
    }

    private Haunts() {}
}
