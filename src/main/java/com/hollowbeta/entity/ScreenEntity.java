package com.hollowbeta.entity;

import com.hollowbeta.dread.Haunts;
import com.hollowbeta.network.HauntPacket;
import com.hollowbeta.network.ModNetwork;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** La Pantalla: si la miras demasiado, sale de tu juego. */
public class ScreenEntity extends GhostEntity {
    private int watched;

    public ScreenEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
    }

    @Override
    protected int maxLife() {
        return 20 * 40;
    }

    @Override
    protected void ghostTick(Player t) {
        faceTarget(t);
        if (isLookedAt(t) && t instanceof ServerPlayer sp) {
            if (++watched == 40) {
                ModNetwork.sendTo(sp, new HauntPacket(HauntPacket.GLITCH, 40, ""));
                ModNetwork.sendTo(sp, new HauntPacket(HauntPacket.SWARM, 3, ""));
                sound(t, SoundEvents.BEACON_DEACTIVATE, 1.0F, 0.5F);
            }
        }
        if (this.distanceTo(t) < 2.0D) grab(t);
    }

    private void sound(Player t, net.minecraft.sounds.SoundEvent ev, float vol, float pitch) {
        if (t instanceof ServerPlayer sp) Haunts.playTo(sp, ev, this.position(), vol, pitch);
    }
}
