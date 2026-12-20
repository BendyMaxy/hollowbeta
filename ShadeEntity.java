package com.hollowbeta.entity;

import com.hollowbeta.dread.Haunts;
import com.hollowbeta.network.HauntPacket;
import com.hollowbeta.network.ModNetwork;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** "Sombra": silueta negra con ojos blancos con forma de jugador. Nunca viene sola. */
public class ShadeEntity extends GhostEntity {
    private int watchTicks;

    public ShadeEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
    }

    @Override
    protected int maxLife() {
        return 20 * 26;
    }

    @Override
    protected void ghostTick(Player t) {
        faceTarget(t);
        double dist = this.distanceTo(t);
        boolean watched = isLookedAt(t);
        if (watched) {
            watchTicks++;
            if (watchTicks > 70 && dist > 3.0D) {
                vanish(t);
                return;
            }
        } else {
            if (watchTicks > 0) watchTicks--;
            // cuando no la miras, da un pasito hacia ti
            if (life % 24 == 0 && dist > 3.5D) {
                Vec3 dir = new Vec3(t.getX() - this.getX(), 0.0D, t.getZ() - this.getZ()).normalize().scale(0.7D);
                if (this.level().noCollision(this, this.getBoundingBox().move(dir.x, 0.0D, dir.z))) {
                    this.setPos(this.getX() + dir.x, this.getY(), this.getZ() + dir.z);
                }
            }
        }
        if (dist < 1.8D) {
            if (t instanceof ServerPlayer sp) {
                ModNetwork.sendTo(sp, new HauntPacket(HauntPacket.BLACKOUT, 26, ""));
                Haunts.playTo(sp, SoundEvents.WARDEN_HEARTBEAT, sp.position(), 1.0F, 0.9F);
            }
            puff();
            this.discard();
        }
    }
}
