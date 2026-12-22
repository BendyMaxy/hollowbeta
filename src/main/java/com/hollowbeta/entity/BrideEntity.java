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

/** La Novia: solo se mueve cuando tu te mueves. */
public class BrideEntity extends GhostEntity {
    private double lastX;
    private double lastZ;
    private int stare;

    public BrideEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
    }

    @Override
    protected int maxLife() {
        return 20 * 60;
    }

    @Override
    protected void ghostTick(Player t) {
        faceTarget(t);
        double moved = Math.abs(t.getX() - lastX) + Math.abs(t.getZ() - lastZ);
        boolean moving = life > 1 && moved > 0.02D;
        lastX = t.getX();
        lastZ = t.getZ();
        if (moving) stepToward(t, Math.min(0.3D, moved * 0.95D));
        else if (life % 60 == 0) sound(t, SoundEvents.GHAST_AMBIENT, 0.35F, 0.5F);
        if (isLookedAt(t)) {
            if (++stare == 100) sound(t, SoundEvents.GHAST_HURT, 1.4F, 0.6F);
        } else {
            stare = 0;
        }
        if (this.distanceTo(t) < 1.5D) grab(t);
    }

    private void sound(Player t, net.minecraft.sounds.SoundEvent ev, float vol, float pitch) {
        if (t instanceof ServerPlayer sp) Haunts.playTo(sp, ev, this.position(), vol, pitch);
    }
}
