package com.hollowbeta.expansion.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Ojo flotante que mantiene distancia y se desvanece cuando el jugador se acerca. */
public class EyeEntity extends Monster {
    public EyeEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.setNoGravity(true);
        this.xpReward = 0;
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 8.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.18D)
                .add(Attributes.FOLLOW_RANGE, 36.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new LookAtPlayerGoal(this, Player.class, 40.0F));
        this.goalSelector.addGoal(2, new RandomLookAroundGoal(this));
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide || !this.isAlive()) return;
        Player nearest = this.level().getNearestPlayer(this, 40.0D);
        if (nearest == null) return;

        Vec3 delta = nearest.position().add(0.0D, 1.5D, 0.0D).subtract(this.position());
        double distance = delta.length();
        if (distance < 5.0D) {
            this.discard();
            return;
        }
        if (distance > 13.0D) {
            Vec3 drift = delta.normalize().scale(0.018D);
            this.setDeltaMovement(this.getDeltaMovement().scale(0.88D).add(drift)
                    .add(0.0D, Math.sin(this.tickCount * 0.08D) * 0.002D, 0.0D));
        } else {
            this.setDeltaMovement(this.getDeltaMovement().scale(0.88D));
        }
        this.setYRot((float) (-Math.atan2(delta.x, delta.z) * (180.0D / Math.PI)));
        this.setXRot((float) (-Math.atan2(delta.y, Math.sqrt(delta.x * delta.x + delta.z * delta.z))
                * (180.0D / Math.PI)));
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        return false;
    }
}