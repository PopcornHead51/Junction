package com.example.examplemod.entities;

import com.example.examplemod.entities.EntityDragonBase;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAITarget;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;

import java.util.List;

/**
 * Dragon targeting AI — direct copy of DeathWormAITarget logic adapted for EntityDragonBase.
 *
 * Key design (mirrors DeathWormAITarget exactly):
 *  - Extends EntityAITarget (inherits isSuitableTarget, getTargetDistance)
 *  - getEntitiesWithinAABB on a flat expanded box (not selectEntitiesWithinAABB)
 *  - Finds closest suitable target manually
 *  - startExecuting calls setAttackTarget (dragon uses attackTarget not entityToAttack)
 *  - continueExecuting checks getAttackTarget() not getEntityToAttack()
 */
public class DragonAIHunt extends EntityAITarget {

    private final EntityDragonBase dragon;
    private EntityLivingBase customTarget;

    public DragonAIHunt(EntityDragonBase dragon) {
        super(dragon, false);
        this.dragon = dragon;
        this.setMutexBits(1);
    }

    @Override
    public boolean shouldExecute() {
        // Don't hunt if sitting, sleeping, or model-dead
        if (dragon.isSitting() || dragon.isSleeping() || dragon.isModelDead()) return false;

        double targetDistance = this.getTargetDistance();
        AxisAlignedBB searchBox = dragon.boundingBox.expand(targetDistance, 4.0D, targetDistance);

        @SuppressWarnings("unchecked")
        List<EntityLivingBase> list = dragon.worldObj.getEntitiesWithinAABB(
                EntityLivingBase.class, searchBox);

        double closestDist = Double.MAX_VALUE;
        EntityLivingBase closest = null;

        for (EntityLivingBase entity : list) {
            if (entity == dragon || entity.isDead) continue;
            if (!this.isSuitableTarget(entity, false)) continue;
            if (entity.getClass().equals(dragon.getClass())) continue;

            if (entity instanceof EntityPlayer) {
                EntityPlayer player = (EntityPlayer) entity;
                // Creative players are never valid
                if (player.capabilities.isCreativeMode) continue;
                // Tamed dragons don't attack players
                if (dragon.isTamed()) continue;
                // Don't attack the owner
                if (dragon.isOwner(player)) continue;
            } else {
                // Non-player: skip the owner
                if (dragon.isOwner(entity)) continue;
                // Skip pets belonging to the same owner
                if (entity instanceof net.minecraft.entity.passive.EntityTameable) {
                    net.minecraft.entity.passive.EntityTameable pet =
                            (net.minecraft.entity.passive.EntityTameable) entity;
                    if (dragon.getOwner() != null && pet.getOwner() != null
                            && dragon.getOwner().equals(pet.getOwner())) continue;
                }
            }

            // Only attack entities smaller than the dragon (I&F canDinoHunt size check)
            if (entity.width > dragon.width * 1.5F) continue;

            double dist = dragon.getDistanceSqToEntity(entity);
            if (dist < closestDist) {
                closestDist = dist;
                closest = entity;
            }
        }

        if (closest != null) {
            this.customTarget = closest;
            return true;
        }

        return false;
    }

    @Override
    public void startExecuting() {
        // Set attackTarget (AI system) — same as DeathWorm sets entityToAttack
        dragon.setAttackTarget(this.customTarget);
        super.startExecuting();
    }

    @Override
    public boolean continueExecuting() {
        Entity target = dragon.getAttackTarget();
        return target != null && target.isEntityAlive()
                && !(target instanceof EntityPlayer
                && ((EntityPlayer) target).capabilities.isCreativeMode);
    }

    @Override
    public void resetTask() {
        customTarget = null;
        // Don't clear attackTarget — EntityAIHurtByTarget needs to maintain it after hits
    }
}