package com.hollowbeta.expansion.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Presencia paciente: avanza cuando no la miran y se detiene al quedar observada. */
public class WatcherEntity extends Monster {
    public WatcherEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 0;
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 28.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.22D)
                .add(Attributes.FOLLOW_RANGE, 40.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new WaterAvoidingRandomStrollGoal(this, 0.42D));
        this.goalSelector.addGoal(2, new LookAtPlayerGoal(this, Player.class, 32.0F));
        this.goalSelector.addGoal(3, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide || !this.isAlive()) return;
        LivingEntity target = this.getTarget();
        if (target == null || !target.isAlive() || target.level() != this.level()) return;

        Vec3 toWatcher = this.position().subtract(target.getEyePosition()).normalize();
        boolean observed = target.getLookAngle().normalize().dot(toWatcher) > 0.965D
                && target.hasLineOfSight(this);
        if (observed) {
            this.getNavigation().stop();
            this.getLookControl().setLookAt(target, 20.0F, 20.0F);
        } else if (this.distanceToSqr(target) > 49.0D) {
            this.getNavigation().moveTo(target, 0.29D);
        } else {
            this.getNavigation().stop();
        }
        this.setAggressive(false);
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        return false;
    }
}