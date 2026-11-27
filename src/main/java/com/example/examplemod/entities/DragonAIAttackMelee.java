package com.example.examplemod.entities;

import com.example.examplemod.entities.EntityDragonBase;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.pathfinding.PathEntity;

/**
 * Melee attack AI for dragons on the ground.
 * Direct copy of HippogryphAIAttackMelee adapted for EntityDragonBase.
 * Does not execute while dragon is flying or hovering.
 */
public class DragonAIAttackMelee extends EntityAIBase {

    protected final int attackInterval = 20;
    protected final EntityDragonBase dragon;
    protected int attackTick;
    private final double speedTowardsTarget;
    private final boolean longMemory;
    private PathEntity path;
    private int delayCounter;
    private double targetX, targetY, targetZ;

    public DragonAIAttackMelee(EntityDragonBase dragon, double speed, boolean longMemory) {
        this.dragon = dragon;
        this.speedTowardsTarget = speed;
        this.longMemory = longMemory;
        this.setMutexBits(3);
    }

    @Override
    public boolean shouldExecute() {
        EntityLivingBase target = dragon.getAttackTarget();
        if (target == null || !target.isEntityAlive()) return false;
        // Don't chase while flying — let FlightManager handle that
        if (dragon.isFlying() || dragon.isHovering()) return false;
        if (!dragon.canMove()) return false;

        this.path = dragon.getNavigator().getPathToEntityLiving(target);
        if (this.path != null) return true;

        // Close enough to swing even without a path
        double reach = getAttackReachSqr(target);
        double dist  = dragon.getDistanceSq(target.posX, target.boundingBox.minY, target.posZ);
        return reach >= dist;
    }

    @Override
    public void startExecuting() {
        dragon.getNavigator().setPath(this.path, this.speedTowardsTarget);
        this.delayCounter = 0;
    }

    @Override
    public boolean continueExecuting() {
        EntityLivingBase target = dragon.getAttackTarget();
        if (target == null || !target.isEntityAlive()) return false;
        if (dragon.isFlying() || dragon.isHovering()) return false;
        if (target instanceof EntityPlayer && ((EntityPlayer) target).capabilities.isCreativeMode) return false;
        if (longMemory) return true;
        return !dragon.getNavigator().noPath();
    }

    @Override
    public void resetTask() {
        EntityLivingBase target = dragon.getAttackTarget();
        if (target instanceof EntityPlayer && ((EntityPlayer) target).capabilities.isCreativeMode) {
            dragon.setAttackTarget(null);
        }
        dragon.getNavigator().clearPathEntity();
    }

    @Override
    public void updateTask() {
        EntityLivingBase target = dragon.getAttackTarget();
        if (target == null) return;

        dragon.getLookHelper().setLookPositionWithEntity(target, 30.0F, 30.0F);
        double dist = dragon.getDistanceSq(target.posX, target.boundingBox.minY, target.posZ);
        --this.delayCounter;

        if ((longMemory || dragon.canEntityBeSeen(target)) && delayCounter <= 0
                && (targetX == 0 && targetY == 0 && targetZ == 0
                || target.getDistanceSq(targetX, targetY, targetZ) >= 1.0D
                || dragon.getRNG().nextFloat() < 0.05F)) {
            targetX = target.posX;
            targetY = target.boundingBox.minY;
            targetZ = target.posZ;
            delayCounter = 4 + dragon.getRNG().nextInt(7);
            if (dist > 1024) delayCounter += 10;
            else if (dist > 256) delayCounter += 5;
            if (!dragon.getNavigator().tryMoveToEntityLiving(target, speedTowardsTarget)) {
                delayCounter += 15;
            }
        }

        attackTick = Math.max(attackTick - 1, 0);
        double reach = getAttackReachSqr(target);
        if (dist <= reach && attackTick <= 0) {
            attackTick = attackInterval;
            dragon.attackEntityAsMob(target);
        }
    }

    protected double getAttackReachSqr(EntityLivingBase target) {
        // Scale reach with dragon size
        float w = dragon.width * 2.0F;
        return w * w + target.width;
    }
}