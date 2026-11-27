package com.example.examplemod.entities;

import com.example.examplemod.entities.EntityDragonBase;
import com.google.common.base.Predicate;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Target AI for tamed dragons attacking on the owner's behalf.
 * Mirrors HippogryphAITarget exactly — sets target on entity, clears in resetTask.
 */
public class DragonAITarget<T extends EntityLivingBase> extends EntityAIBase {

    private final EntityDragonBase dragon;
    private final Class<T> targetClass;
    private final boolean checkSight;
    private final Predicate<? super T> selector;
    private int searchDelay = 0;

    public DragonAITarget(EntityDragonBase dragon, Class<T> targetClass,
                          boolean checkSight, @Nullable Predicate<? super T> selector) {
        this.dragon = dragon;
        this.targetClass = targetClass;
        this.checkSight = checkSight;
        this.selector = selector;
        this.setMutexBits(1);
    }

    @Override
    public boolean shouldExecute() {
        if (!dragon.isTamed() || dragon.isSleeping() || dragon.getCommand() == 1) return false;
        if (--searchDelay > 0) return false;
        searchDelay = 20;
        if (dragon.getAttackTarget() != null) return false;

        AxisAlignedBB aabb = dragon.boundingBox.expand(16, 8, 16);
        @SuppressWarnings("unchecked")
        List<T> candidates = dragon.worldObj.getEntitiesWithinAABB(targetClass, aabb);
        if (candidates.isEmpty()) return false;

        Collections.sort(candidates, new Comparator<T>() {
            @Override public int compare(T a, T b) {
                return Double.compare(dragon.getDistanceSqToEntity(a), dragon.getDistanceSqToEntity(b));
            }
        });

        for (T candidate : candidates) {
            if (!isValidTarget(candidate)) continue;
            if (checkSight && !dragon.canEntityBeSeen(candidate)) continue;
            dragon.setAttackTarget(candidate);
            return true;
        }
        return false;
    }

    @Override
    public boolean continueExecuting() {
        EntityLivingBase target = dragon.getAttackTarget();
        return target != null && target.isEntityAlive();
    }

    @Override
    public void resetTask() {
        dragon.setAttackTarget(null);
    }

    private boolean isValidTarget(T candidate) {
        if (!candidate.isEntityAlive() || candidate == dragon) return false;
        if (candidate.getClass().equals(dragon.getClass())) return false;
        if (selector != null && !selector.apply(candidate)) return false;
        // Don't attack the owner
        if (candidate instanceof EntityPlayer && dragon.isOwner((EntityPlayer) candidate)) return false;
        // Don't attack other tamed animals belonging to same owner
        if (candidate instanceof EntityTameable) {
            EntityTameable pet = (EntityTameable) candidate;
            if (pet.getOwner() != null && dragon.getOwner() != null
                    && pet.getOwner().equals(dragon.getOwner())) return false;
        }
        // Don't attack other dragons of the same type
        if (candidate instanceof EntityDragonBase) {
            EntityDragonBase other = (EntityDragonBase) candidate;
            if (other.isModelDead()) return false;
        }
        return true;
    }
}