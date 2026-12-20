package com.hollowbeta.entity;

import com.hollowbeta.dread.DreadManager;
import com.hollowbeta.dread.Haunts;
import com.hollowbeta.network.HauntPacket;
import com.hollowbeta.network.ModNetwork;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * "El Vigia": figura altisima, palida, inmovil. Si lo miras fijo se desvanece... y reaparece
 * DETRAS de ti, mas cerca. A la tercera vez, te toca.
 */
public class WatcherEntity extends GhostEntity {
    private int stage;
    private int watchTicks;

    public WatcherEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
    }

    @Override
    protected int maxLife() {
        return 20 * 80;
    }

    @Override
    protected void ghostTick(Player t) {
        faceTarget(t);
        double dist = this.distanceTo(t);

        if (isLookedAt(t)) {
            watchTicks++;
            if (watchTicks > 32) {
                watchTicks = 0;
                if (stage < 2 && dist > 4.5D) {
                    stage++;
                    if (!relocateBehind(t, Math.max(3.8D, dist * 0.55D))) {
                        vanish(t);
                    } else if (t instanceof ServerPlayer sp) {
                        Haunts.playTo(sp, SoundEvents.WARDEN_NEARBY_CLOSER, this.position(), 0.8F, 0.7F);
                    }
                } else {
                    touch(t);
                }
                return;
            }
        } else if (watchTicks > 0) {
            watchTicks--;
        }
        if (dist < 2.4D) touch(t);
    }

    private boolean relocateBehind(Player t, double d) {
        if (!(this.level() instanceof net.minecraft.server.level.ServerLevel lvl)) return false;
        Vec3 look = t.getLookAngle();
        Vec3 back = new Vec3(-look.x, 0.0D, -look.z);
        if (back.lengthSqr() < 1.0E-4D) return false;
        back = back.normalize();
        for (int i = 0; i < 6; i++) {
            double ang = (this.random.nextDouble() - 0.5D) * 1.0D;
            double cx = Math.cos(ang);
            double sx = Math.sin(ang);
            double bx = back.x * cx - back.z * sx;
            double bz = back.x * sx + back.z * cx;
            BlockPos stand = Haunts.findStand(lvl, BlockPos.containing(t.getX() + bx * d, t.getY(), t.getZ() + bz * d));
            if (stand != null && Math.abs(stand.getY() - t.getBlockY()) <= 3) {
                puff();
                this.moveTo(stand.getX() + 0.5D, stand.getY(), stand.getZ() + 0.5D, this.getYRot(), 0.0F);
                return true;
            }
            d = Math.max(3.0D, d - 0.8D);
        }
        return false;
    }

    private void touch(Player t) {
        if (t instanceof ServerPlayer sp) {
            ModNetwork.sendTo(sp, new HauntPacket(HauntPacket.BLACKOUT, 44, ""));
            ModNetwork.sendTo(sp, new HauntPacket(HauntPacket.GLITCH, 50, ""));
            Haunts.playTo(sp, SoundEvents.ENDERMAN_SCREAM, sp.position(), 0.9F, 0.5F);
            DreadManager.setDread(sp, DreadManager.getDread(sp) + 8.0F);
        }
        puff();
        this.discard();
    }
}
