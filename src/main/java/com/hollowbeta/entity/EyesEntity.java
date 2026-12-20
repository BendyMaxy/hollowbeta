package com.hollowbeta.entity;

import com.hollowbeta.network.HauntPacket;
import com.hollowbeta.network.ModNetwork;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** "Ojos": dos puntos brillantes flotando en la oscuridad. Se acercan despacio; si los miras, se cierran. */
public class EyesEntity extends GhostEntity {
    private int watchTicks;

    public EyesEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
    }

    @Override
    protected int maxLife() {
        return 20 * 20;
    }

    @Override
    public boolean isPickable() {
        return false;
    }

    @Override
    protected void vanish(Player target) {
        this.discard();
    }

    @Override
    protected void ghostTick(Player t) {
        faceTarget(t);
        Vec3 to = new Vec3(t.getX() - this.getX(), t.getEyeY() - 0.3D - this.getY(), t.getZ() - this.getZ());
        double dist = to.length();
        if (isLookedAt(t)) {
            watchTicks++;
            if (watchTicks > 10) {
                this.discard();
                return;
            }
        } else {
            watchTicks = 0;
            if (dist > 2.0D) {
                Vec3 step = to.scale(0.028D / dist);
                this.setPos(this.getX() + step.x, this.getY() + step.y, this.getZ() + step.z);
            }
        }
        if (dist < 2.2D) {
            if (t instanceof ServerPlayer sp) {
                ModNetwork.sendTo(sp, new HauntPacket(HauntPacket.BLACKOUT, 14, ""));
            }
            this.discard();
        }
    }
}
