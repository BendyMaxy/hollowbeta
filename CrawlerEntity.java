package com.hollowbeta.entity;

import com.hollowbeta.dread.Haunts;
import com.hollowbeta.dread.MoreHaunts;
import com.hollowbeta.network.HauntPacket;
import com.hollowbeta.network.ModNetwork;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * "El Reptante": una figura humana a cuatro patas, con la cabeza boca abajo.
 * Si lo miras, se congela. Si dejas de mirarlo, corre. Esta lejos... y de pronto esta cerca.
 */
public class CrawlerEntity extends GhostEntity {
    private int watchTicks;

    public CrawlerEntity(EntityType<? extends PathfinderMob> type, Level level) {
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
        boolean watched = isLookedAt(t);
        if (watched) {
            watchTicks++;
            if (watchTicks > 150 && dist > 4.0D) {
                vanish(t);
                return;
            }
        } else {
            if (watchTicks > 0) watchTicks--;
            double speed = dist > 10.0D ? 0.62D : 0.40D;
            Vec3 dir = new Vec3(t.getX() - this.getX(), 0.0D, t.getZ() - this.getZ());
            if (dir.lengthSqr() > 0.01D) {
                dir = dir.normalize().scale(speed);
                var box = this.getBoundingBox();
                if (this.level().noCollision(this, box.move(dir.x, 0.0D, dir.z))) {
                    this.setPos(this.getX() + dir.x, this.getY(), this.getZ() + dir.z);
                } else if (this.level().noCollision(this, box.move(dir.x, 1.0D, dir.z))) {
                    this.setPos(this.getX() + dir.x, this.getY() + 1.0D, this.getZ() + dir.z);
                }
            }
            if (life % 5 == 0 && t instanceof ServerPlayer sp) {
                Haunts.playTo(sp, SoundEvents.SPIDER_STEP, this.position(), 0.9F, 0.45F);
            }
        }
        if (dist < 1.7D && t instanceof ServerPlayer sp) {
            MoreHaunts.scare(sp, 5);
            ModNetwork.sendTo(sp, new HauntPacket(HauntPacket.BLACKOUT, 30, ""));
            ModNetwork.sendTo(sp, new HauntPacket(HauntPacket.GLITCH, 50, ""));
            puff();
            this.discard();
        }
    }
}
