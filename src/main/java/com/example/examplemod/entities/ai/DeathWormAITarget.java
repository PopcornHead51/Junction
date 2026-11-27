package com.example.examplemod.entities.ai;

import com.example.examplemod.entities.EntityDeathWorm;
import com.google.common.base.Predicate;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAITarget;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;

import java.util.List;

public class DeathWormAITarget extends EntityAITarget {
    //generated
    private final EntityDeathWorm deathworm;
    private final Class<? extends EntityLivingBase> targetClass;
    private final boolean checkSight;
    private EntityLivingBase customTarget;

    public DeathWormAITarget(EntityDeathWorm entityIn, Class<? extends EntityLivingBase> classTarget, boolean checkSight, Predicate<EntityLivingBase> predicate) {
        super(entityIn, checkSight);
        this.deathworm = entityIn;
        this.targetClass = classTarget;
        this.checkSight = checkSight;
    }

    @Override
    public boolean shouldExecute() {
        double targetDistance = this.getTargetDistance();
        AxisAlignedBB searchBox = this.deathworm.boundingBox.expand(targetDistance, 4.0D, targetDistance);
        List<EntityLivingBase> list = this.deathworm.worldObj.getEntitiesWithinAABB(this.targetClass, searchBox);

        double closestDist = Double.MAX_VALUE;
        EntityLivingBase closest = null;

        for (EntityLivingBase entity : list) {
            if (entity == this.deathworm || entity.isDead) continue;
            if (!this.isSuitableTarget(entity, false)) continue;

            if (entity.getClass().equals(this.deathworm.getClass())) continue;

            if (entity instanceof EntityPlayer) {
                if (deathworm.getOwner() == (entity) || deathworm.isTamed()) continue;
            } else if (deathworm.getOwner() != (entity)) {
                continue;
            } else if (entity instanceof EntityMob) {
                if (deathworm.getWormAge() <= 2) continue;
                if (entity instanceof EntityCreeper && deathworm.getWormAge() <= 3) continue;
            }

            double dist = this.deathworm.getDistanceSqToEntity(entity);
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
        ((EntityDeathWorm)taskOwner).setEntityToAttack(this.customTarget);
        super.startExecuting();
    }

    @Override
    public boolean continueExecuting() {
        Entity target = this.taskOwner.getEntityToAttack();
        return target != null && target.isEntityAlive();
    }
}
