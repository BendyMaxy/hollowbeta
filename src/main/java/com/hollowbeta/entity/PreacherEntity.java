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

/** El Predicador: te llama, y tu cabeza gira sola hacia el. */
public class PreacherEntity extends GhostEntity {

    public PreacherEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
    }

    @Override
    protected int maxLife() {
        return 20 * 40;
    }

    @Override
    protected void ghostTick(Player t) {
        faceTarget(t);
        double dist = this.distanceTo(t);
        if (life % 100 == 40 && dist < 24.0D && t instanceof ServerPlayer sp && sp.hasLineOfSight(this)) {
            double dx = this.getX() - sp.getX();
            double dy = this.getEyeY() - sp.getEyeY();
            double dz = this.getZ() - sp.getZ();
            float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
            float pitch = (float) -Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)));
            sp.connection.teleport(sp.getX(), sp.getY(), sp.getZ(), yaw, pitch);
            sound(t, SoundEvents.ELDER_GUARDIAN_CURSE, 0.8F, 0.5F);
        }
        if (life % 4 == 0 && dist > 5.0D) stepToward(t, 0.09D);
        if (dist < 2.5D) grab(t);
    }

    private void sound(Player t, net.minecraft.sounds.SoundEvent ev, float vol, float pitch) {
        if (t instanceof ServerPlayer sp) Haunts.playTo(sp, ev, this.position(), vol, pitch);
    }
}
