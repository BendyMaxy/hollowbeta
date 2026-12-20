package com.hollowbeta.entity;

import com.hollowbeta.dread.DreadManager;
import com.hollowbeta.dread.Haunts;
import net.minecraft.core.BlockPos;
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
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

/**
 * "El Doble": una copia de TI (usa tu propia skin en el cliente).
 * Se comporta como un angel llorón: si lo miras se queda quieto, si parpadeas
 * esta mas cerca. No hace dano normal: te arrastra a la dimension liminal.
 */
public class DoubleEntity extends PathfinderMob {
    private UUID targetId;
    private int stareTicks;
    private int lifeTicks;
    private int blinkCooldown;
    private boolean wasWatched;

    public DoubleEntity(EntityType<? extends PathfinderMob> type, Level level) {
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
                .add(Attributes.MOVEMENT_SPEED, 0.28D)
                .add(Attributes.FOLLOW_RANGE, 64.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
    }

    public void bindTo(Player player) {
        this.targetId = player.getUUID();
    }

    @Override
    public boolean shouldBeSaved() {
        return false; // nunca queda guardado en el mundo
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!this.level().isClientSide && source.getEntity() instanceof Player p) {
            vanish(p);
        }
        return false;
    }

    private Player resolveTarget() {
        if (targetId != null) {
            Player p = this.level().getPlayerByUUID(targetId);
            if (p != null && !p.isSpectator() && !p.isCreative()) return p;
            return null;
        }
        return this.level().getNearestPlayer(this, 64.0D);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) return;

        lifeTicks++;
        if (blinkCooldown > 0) blinkCooldown--;
        if (lifeTicks > 20 * 100 || this.getY() < this.level().getMinBuildHeight() - 8) {
            this.discard();
            return;
        }

        Player target = resolveTarget();
        if (target == null) {
            if (lifeTicks > 100) this.discard();
            return;
        }

        double dist = this.distanceTo(target);
        boolean watched = isLookedAt(target);

        if (watched) {
            this.getNavigation().stop();
            this.setDeltaMovement(0.0D, this.getDeltaMovement().y, 0.0D);
            this.getLookControl().setLookAt(target, 30.0F, 30.0F);
            stareTicks++;
            if (stareTicks > 90 && dist > 5.0D) {
                vanish(target);
                return;
            }
        } else {
            // Parpadeo: cuando dejas de mirarlo, da un salto hacia ti.
            if (wasWatched && stareTicks > 15 && dist > 7.0D && blinkCooldown <= 0) {
                blinkCloser(target, dist);
                blinkCooldown = 80;
            }
            this.getNavigation().moveTo(target, 1.15D);
            this.getLookControl().setLookAt(target, 30.0F, 30.0F);
            if (!wasWatched) stareTicks = Math.max(0, stareTicks - 1);
        }
        wasWatched = watched;

        if (dist < 1.6D) {
            touch(target);
        }
    }

    private boolean isLookedAt(Player p) {
        Vec3 look = p.getViewVector(1.0F).normalize();
        Vec3 to = new Vec3(this.getX() - p.getX(), this.getEyeY() - p.getEyeY(), this.getZ() - p.getZ());
        double len = to.length();
        if (len < 0.001D) return true;
        to = to.scale(1.0D / len);
        double threshold = 1.0D - 1.5D / (len + 8.0D);
        return look.dot(to) > threshold && p.hasLineOfSight(this);
    }

    private void blinkCloser(Player target, double dist) {
        Vec3 dir = this.position().subtract(target.position());
        dir = new Vec3(dir.x, 0.0D, dir.z);
        if (dir.lengthSqr() < 1.0E-4D) return;
        dir = dir.normalize();
        double nd = Math.max(3.5D, dist * 0.72D);
        double nx = target.getX() + dir.x * nd;
        double nz = target.getZ() + dir.z * nd;
        BlockPos start = BlockPos.containing(nx, target.getY() + 2.0D, nz);
        for (int dy = 0; dy <= 8; dy++) {
            BlockPos p = start.below(dy);
            if (!this.level().isLoaded(p)) return;
            boolean solidBelow = !this.level().getBlockState(p.below()).getCollisionShape(this.level(), p.below()).isEmpty();
            boolean free = this.level().getBlockState(p).getCollisionShape(this.level(), p).isEmpty()
                    && this.level().getBlockState(p.above()).getCollisionShape(this.level(), p.above()).isEmpty();
            if (solidBelow && free) {
                this.moveTo(p.getX() + 0.5D, p.getY(), p.getZ() + 0.5D, this.getYRot(), this.getXRot());
                this.getNavigation().stop();
                return;
            }
        }
    }

    private void touch(Player p) {
        if (p instanceof ServerPlayer sp) {
            DreadManager.onDoubleTouch(sp, this);
        }
        this.discard();
    }

    private void vanish(Player target) {
        if (this.level() instanceof ServerLevel sl) {
            sl.sendParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 1.0D, this.getZ(),
                    14, 0.25D, 0.6D, 0.25D, 0.01D);
        }
        if (target instanceof ServerPlayer sp) {
            Haunts.playTo(sp, SoundEvents.ENDERMAN_STARE, this.position(), 0.5F, 0.5F);
        }
        this.discard();
    }
}
