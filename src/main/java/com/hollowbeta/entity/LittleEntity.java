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

/** El Pequeno: espera. Si te acercas (o tardas), corre hacia ti. */
public class LittleEntity extends GhostEntity {
    private boolean running;

    public LittleEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
    }

    @Override
    protected int maxLife() {
        return 20 * 60;
    }

    @Override
    protected void ghostTick(Player t) {
        double dist = this.distanceTo(t);
        if (!running && (dist < 5.0D || life > 20 * 20)) {
            running = true;
            sound(t, SoundEvents.WITCH_CELEBRATE, 1.0F, 1.7F);
        }
        if (running) {
            faceTarget(t);
            stepToward(t, 0.42D);
        } else {
            this.setYRot(this.getId() % 4 * 90.0F);
            this.yBodyRot = this.getYRot();
            this.setYHeadRot(this.getYRot());
            if (life % 70 == 30) sound(t, SoundEvents.VEX_AMBIENT, 0.6F, 0.6F);
        }
        if (dist < 1.4D) grab(t);
    }

    private void sound(Player t, net.minecraft.sounds.SoundEvent ev, float vol, float pitch) {
        if (t instanceof ServerPlayer sp) Haunts.playTo(sp, ev, this.position(), vol, pitch);
    }
}
