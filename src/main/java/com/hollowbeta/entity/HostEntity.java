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

/** El Anfitrion: cuando no lo miras, aparece mas cerca, a tu espalda. */
public class HostEntity extends GhostEntity {

    public HostEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
    }

    @Override
    protected int maxLife() {
        return 20 * 90;
    }

    @Override
    protected void ghostTick(Player t) {
        faceTarget(t);
        double dist = this.distanceTo(t);
        if (!isLookedAt(t)) {
            if (life % 90 == 0 && dist > 6.0D) {
                var look = t.getLookAngle();
                double x = t.getX() - look.x * 4.0D;
                double z = t.getZ() - look.z * 4.0D;
                if (this.level().noCollision(this, this.getBoundingBox().move(x - this.getX(), t.getY() - this.getY(), z - this.getZ()))) {
                    this.setPos(x, t.getY(), z);
                    sound(t, SoundEvents.WARDEN_NEARBY_CLOSER, 0.9F, 0.6F);
                }
            }
            stepToward(t, 0.07D);
        }
        if (dist < 1.8D) grab(t);
    }

    private void sound(Player t, net.minecraft.sounds.SoundEvent ev, float vol, float pitch) {
        if (t instanceof ServerPlayer sp) Haunts.playTo(sp, ev, this.position(), vol, pitch);
    }
}
