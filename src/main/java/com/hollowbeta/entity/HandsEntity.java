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

/** Manos que salen del suelo, te agarran y te hunden. */
public class HandsEntity extends GhostEntity {

    public HandsEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
    }

    @Override
    protected int maxLife() {
        return 20 * 25;
    }

    @Override
    protected void ghostTick(Player t) {
        faceTarget(t);
        double dist = this.distanceTo(t);
        if (dist > 14.0D) {
            puff();
            this.discard();
            return;
        }
        if (life > 25) stepToward(t, 0.075D);
        if (life % 14 == 0) sound(t, SoundEvents.ROOTED_DIRT_BREAK, 0.8F, 0.5F);
        if (dist < 0.9D) {
            t.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 5, false, false));
            grab(t);
        }
    }

    private void sound(Player t, net.minecraft.sounds.SoundEvent ev, float vol, float pitch) {
        if (t instanceof ServerPlayer sp) Haunts.playTo(sp, ev, this.position(), vol, pitch);
    }
}
