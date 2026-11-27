package com.example.examplemod.entities.ai;

import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.pathfinding.PathEntity;
import net.minecraft.world.World;

public class HippogryphAIAttackMelee extends EntityAIBase {

    protected final int attackInterval = 20;
    protected EntityCreature attacker;
    protected int attackTick;
    World world;
    double speedTowardsTarget;
    boolean longMemory;
    PathEntity path;
    private int delayCounter;
    private double targetX, targetY, targetZ;

    public HippogryphAIAttackMelee(EntityCreature creature, double speedIn, boolean useLongMemory) {
        this.attacker = creature;
        this.world = creature.worldObj;
        this.speedTowardsTarget = speedIn;
        this.longMemory = useLongMemory;
        this.setMutexBits(3);
    }

    @Override
    public boolean shouldExecute() {
        EntityLivingBase target = this.attacker.getAttackTarget();
        if (target == null || !target.isEntityAlive()) return false;

        this.path = this.attacker.getNavigator().getPathToEntityLiving(target);
        if (this.path != null) return true;

        double reach = getAttackReachSqr(target);
        double dist  = this.attacker.getDistanceSq(target.posX,
                target.boundingBox.minY, target.posZ);
        return reach >= dist;
    }

    @Override
    public void startExecuting() {
        this.attacker.getNavigator().setPath(this.path, this.speedTowardsTarget);
        this.delayCounter = 0;
    }

    @Override
    public boolean continueExecuting() {
        EntityLivingBase target = this.attacker.getAttackTarget();
        if (target == null || !target.isEntityAlive()) return false;
        if (!this.longMemory) return !this.attacker.getNavigator().noPath();
        if (target instanceof EntityPlayer && ((EntityPlayer) target).capabilities.isCreativeMode) return false;
        return true;
    }

    @Override
    public void resetTask() {
        EntityLivingBase target = this.attacker.getAttackTarget();
        if (target instanceof EntityPlayer && ((EntityPlayer) target).capabilities.isCreativeMode) {
            this.attacker.setAttackTarget(null);
        }
        this.attacker.getNavigator().clearPathEntity();
    }

    @Override
    public void updateTask() {
        EntityLivingBase target = this.attacker.getAttackTarget();
        if (target == null) return;

        this.attacker.getLookHelper().setLookPositionWithEntity(target, 30.0F, 30.0F);
        double dist = this.attacker.getDistanceSq(target.posX, target.boundingBox.minY, target.posZ);
        --this.delayCounter;

        if ((this.longMemory || this.attacker.canEntityBeSeen(target)) && this.delayCounter <= 0
                && (targetX == 0 && targetY == 0 && targetZ == 0
                    || target.getDistanceSq(targetX, targetY, targetZ) >= 1.0D
                    || this.attacker.getRNG().nextFloat() < 0.05F)) {
            this.targetX = target.posX;
            this.targetY = target.boundingBox.minY;
            this.targetZ = target.posZ;
            this.delayCounter = 4 + this.attacker.getRNG().nextInt(7);
            if (dist > 1024) this.delayCounter += 10;
            else if (dist > 256) this.delayCounter += 5;
            if (!this.attacker.getNavigator().tryMoveToEntityLiving(target, speedTowardsTarget)) {
                this.delayCounter += 15;
            }
        }

        this.attackTick = Math.max(this.attackTick - 1, 0);
        checkAndPerformAttack(target, dist);
    }

    protected void checkAndPerformAttack(EntityLivingBase enemy, double distSqr) {
        double reach = getAttackReachSqr(enemy);
        if (distSqr <= reach && attackTick <= 0) {
            this.attackTick = attackInterval;
            this.attacker.attackEntityAsMob(enemy);
        }
    }

    protected double getAttackReachSqr(EntityLivingBase target) {
        return this.attacker.width * 4.0F * this.attacker.width * 4.0F + target.width;
    }
}
