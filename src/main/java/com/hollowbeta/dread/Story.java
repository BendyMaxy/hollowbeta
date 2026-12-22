package com.hollowbeta.dread;

import com.hollowbeta.network.HauntPacket;
import com.hollowbeta.network.ModNetwork;
import com.hollowbeta.world.HollowDim;
import com.hollowbeta.world.Realms;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;

/**
 * La historia: 17 mundos en orden. Hollow(0) -> Campo(1) -> 15 capas (2..16) -> final con creditos.
 * El progreso es el indice mas alto alcanzado ("chapter").
 */
public final class Story {

    public static int chapter(ServerPlayer sp) {
        return DreadManager.data(sp).getInt("chapter");
    }

    public static boolean ended(ServerPlayer sp) {
        return DreadManager.data(sp).getBoolean("ended");
    }

    /** Teletransporta al mundo 'index' (0..16) y anuncia su nombre. */
    public static void enter(ServerPlayer sp, int index) {
        MinecraftServer server = sp.getServer();
        if (server == null) return;
        index = Math.max(0, Math.min(Realms.LAST, index));
        Realms.Realm r = Realms.get(index);
        ServerLevel lvl = server.getLevel(r.key());
        if (lvl == null) return;
        CompoundTag d = DreadManager.data(sp);
        if (index > d.getInt("chapter")) d.putInt("chapter", index);
        if (index == Realms.FIELD) {
            sp.teleportTo(lvl, HollowDim.FIELD_X, HollowDim.FIELD_Y, HollowDim.FIELD_Z, 180.0F, 0.0F);
        } else {
            sp.teleportTo(lvl, Realms.SPAWN_X, Realms.SPAWN_Y, Realms.SPAWN_Z, sp.getRandom().nextFloat() * 360.0F, 0.0F);
        }
        sp.fallDistance = 0.0F;
        DreadManager.sendIntensity(sp);
        final Realms.Realm fr = r;
        Scheduler.later(server, 10, () -> {
            if (sp.isRemoved()) return;
            sp.connection.send(new ClientboundSetTitlesAnimationPacket(15, 70, 30));
            sp.connection.send(new ClientboundSetSubtitleTextPacket(Component.literal(fr.subtitle()).withStyle(ChatFormatting.DARK_GRAY)));
            String t = fr.isGenerated() ? "Capa " + fr.layer() + ": " + fr.title() : fr.title();
            sp.connection.send(new ClientboundSetTitleTextPacket(Component.literal(t).withStyle(ChatFormatting.DARK_RED)));
        });
    }

    /** Una criatura te agarra: negro, y apareces en otro mundo (o en el que dejaste, si vienes de afuera). */
    public static void drag(ServerPlayer sp, Entity by) {
        MinecraftServer server = sp.getServer();
        if (server == null) return;
        CompoundTag d = DreadManager.data(sp);
        if (d.getInt("dragCd") > 0) return;
        d.putInt("dragCd", 12);
        MoreHaunts.scare(sp, 4 + sp.getRandom().nextInt(4));
        ModNetwork.sendTo(sp, new HauntPacket(HauntPacket.BLACKOUT, 70, ""));
        Haunts.playTo(sp, SoundEvents.WARDEN_HEARTBEAT, sp.position(), 1.2F, 0.6F);
        if (ended(sp)) return; // la historia termino: asustan, pero ya no te llevan
        final int top = chapter(sp);
        Scheduler.later(server, 24, () -> {
            if (sp.isRemoved()) return;
            int target = top;   // siempre a la capa en la que vas (o a su principio)
            enter(sp, target);
        });
    }

    /** Puerta de hierro de una capa (indice 2..16): con su archivo cede y avanza. */
    public static void useDoor(ServerPlayer sp, Realms.Realm r) {
        MinecraftServer server = sp.getServer();
        if (server == null) return;
        if (!Logs.has(sp, r.index()) && !DreadManager.data(sp).getBoolean("log" + r.index())) {
            sp.displayClientMessage(Component.literal("La puerta no cede. Falta el archivo de esta capa.")
                    .withStyle(ChatFormatting.DARK_RED), true);
            Haunts.playTo(sp, SoundEvents.IRON_DOOR_CLOSE, sp.position(), 0.8F, 0.6F);
            return;
        }
        ModNetwork.sendTo(sp, new HauntPacket(HauntPacket.BLACKOUT, 60, ""));
        Haunts.playTo(sp, SoundEvents.IRON_DOOR_OPEN, sp.position(), 1.0F, 0.5F);
        if (r.index() >= Realms.LAST) {
            Scheduler.later(server, 40, () -> ending(sp));
            return;
        }
        final int next = r.index() + 1;
        Scheduler.later(server, 36, () -> {
            if (!sp.isRemoved()) enter(sp, next);
        });
    }

    /** Final: creditos en el cliente, y de vuelta al Overworld. */
    public static void ending(ServerPlayer sp) {
        MinecraftServer server = sp.getServer();
        if (server == null) return;
        CompoundTag d = DreadManager.data(sp);
        d.putBoolean("ended", true);
        d.putInt("exits", d.getInt("exits") + 1);
        ItemStack book = Diaries.finalEntry(sp.getGameProfile().getName());
        if (!sp.getInventory().add(book)) sp.drop(book, false);
        ModNetwork.sendTo(sp, new HauntPacket(HauntPacket.ENDING, 0, sp.getGameProfile().getName()));
        Scheduler.later(server, 30, () -> {
            if (sp.isRemoved()) return;
            DreadManager.leaveHollow(sp);
            DreadManager.setDread(sp, 0.0F);
        });
    }

    /** Intro: tarjeta de arranque y, un minuto despues, las primeras manos te arrastran. */
    public static void tickIntro(ServerPlayer sp, int secs) {
        CompoundTag d = DreadManager.data(sp);
        if (d.getBoolean("introDone") || secs < 20) return;
        d.putBoolean("introDone", true);
        MinecraftServer server = sp.getServer();
        if (server == null) return;
        ModNetwork.sendTo(sp, new HauntPacket(HauntPacket.INTRO, 0, sp.getGameProfile().getName()));
        Scheduler.later(server, 20 * 70, () -> {
            if (sp.isRemoved() || Realms.isOurs(sp.level().dimension())) return;
            drag(sp, null);
        });
    }

    private Story() {}
}
