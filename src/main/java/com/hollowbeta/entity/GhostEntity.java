package com.hollowbeta.entity;

import com.hollowbeta.dread.Haunts;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

/**
 * Base de las apariciones: no hacen dano, no se guardan en el mundo, solo existen
 * para UN jugador y desaparecen solas. Sin objetivos de IA: se quedan donde aparecen.
 */
public abstract class GhostEntity extends PathfinderMob {
    protected UUID targetId;
    protected int life;

    protected GhostEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.setSilent(true);
        this.xpReward = 0;
        this.setPersistenceRequired();
        this.setCustomName(Component.literal("Legión"));
        this.setCustomNameVisible(false);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.0D)
                .add(Attributes.FOLLOW_RANGE, 48.0D);
    }

    protected abstract int maxLife();

    protected abstract void ghostTick(Player target);

    public void bindTo(Player player) {
        this.targetId = player.getUUID();
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!this.level().isClientSide && source.getEntity() instanceof Player p) {
            vanish(p);
        }
        return false;
    }

    protected Player target() {
        if (targetId != null) {
            Player p = this.level().getPlayerByUUID(targetId);
            if (p != null && !p.isSpectator() && p.isAlive()) return p;
            return null;
        }
        return this.level().getNearestPlayer(this, 64.0D);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) return;
        life++;
        if (life > maxLife() || this.getY() < this.level().getMinBuildHeight() - 8) {
            this.discard();
            return;
        }
        Player t = target();
        if (t == null) {
            if (life > 100) this.discard();
            return;
        }
        ghostTick(t);
    }

    protected boolean isLookedAt(Player p) {
        Vec3 look = p.getViewVector(1.0F).normalize();
        Vec3 to = new Vec3(this.getX() - p.getX(), this.getEyeY() - p.getEyeY(), this.getZ() - p.getZ());
        double len = to.length();
        if (len < 0.001D) return true;
        to = to.scale(1.0D / len);
        double threshold = 1.0D - 1.5D / (len + 8.0D);
        return look.dot(to) > threshold && p.hasLineOfSight(this);
    }

    protected void faceTarget(Player p) {
        double dx = p.getX() - this.getX();
        double dz = p.getZ() - this.getZ();
        float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
        this.setYRot(yaw);
        this.setYHeadRot(yaw);
        this.yBodyRot = yaw;
    }

    /** Un paso hacia el jugador (sin IA): sube escalones de 1 bloque. */
    protected void stepToward(Player t, double speed) {
        Vec3 dir = new Vec3(t.getX() - this.getX(), 0.0D, t.getZ() - this.getZ());
        if (dir.lengthSqr() < 0.04D) return;
        dir = dir.normalize().scale(speed);
        if (this.level().noCollision(this, this.getBoundingBox().move(dir.x, 0.0D, dir.z))) {
            this.setPos(this.getX() + dir.x, this.getY(), this.getZ() + dir.z);
        } else if (this.level().noCollision(this, this.getBoundingBox().move(dir.x, 1.0D, dir.z))) {
            this.setPos(this.getX() + dir.x, this.getY() + 1.0D, this.getZ() + dir.z);
        }
    }

    /** Te agarra y te arrastra a otro mundo. */
    protected void grab(Player t) {
        if (t instanceof ServerPlayer sp) com.hollowbeta.dread.Story.drag(sp, this);
        puff();
        this.discard();
    }

    protected void puff() {
        if (this.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + this.getBbHeight() * 0.5D, this.getZ(),
                    12, 0.25D, 0.5D, 0.25D, 0.01D);
        }
    }

    protected void vanish(Player target) {
        puff();
        if (target instanceof ServerPlayer sp) {
            Haunts.playTo(sp, SoundEvents.ENDERMAN_STARE, this.position(), 0.4F, 0.5F);
        }
        this.discard();
    }
}
