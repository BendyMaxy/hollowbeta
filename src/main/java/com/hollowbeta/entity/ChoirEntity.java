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

/** Cantor: todas giran la cabeza a la vez y se acercan un paso por compas. */
public class ChoirEntity extends GhostEntity {
    private boolean awake;

    public ChoirEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
    }

    @Override
    protected int maxLife() {
        return 20 * 45;
    }

    @Override
    protected void ghostTick(Player t) {
        double dist = this.distanceTo(t);
        if (!awake) {
            this.setYRot(this.getId() % 4 * 90.0F);
            this.yBodyRot = this.getYRot();
            this.setYHeadRot(this.getYRot());
            if (dist < 8.0D || life > 20 * 8) {
                awake = true;
                sound(t, SoundEvents.ELDER_GUARDIAN_AMBIENT, 0.5F, 0.6F);
            }
            return;
        }
        faceTarget(t);
        if (life % 20 == 0) {
            stepToward(t, 0.6D);
            sound(t, SoundEvents.AMETHYST_BLOCK_CHIME, 0.7F, 0.5F);
        }
        if (dist < 1.6D) grab(t);
    }

    private void sound(Player t, net.minecraft.sounds.SoundEvent ev, float vol, float pitch) {
        if (t instanceof ServerPlayer sp) Haunts.playTo(sp, ev, this.position(), vol, pitch);
    }
}
