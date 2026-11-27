package com.example.examplemod.entities;

import com.example.examplemod.entities.EntityDragonBase;
import com.google.common.base.Predicate;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Target AI for untamed dragons — mirrors HippogryphAITarget exactly.
 * Sets the attack target on the entity and keeps it there until the target dies.
 * resetTask() DOES clear the target so the attack clears cleanly.
 */
public class DragonAITargetNonTamed<T extends EntityLivingBase> extends EntityAIBase {

    private final EntityDragonBase dragon;
    private final Class<T> targetClass;
    private final boolean checkSight;
    private final Predicate<? super T> selector;
    private int searchDelay = 0;

    public DragonAITargetNonTamed(EntityDragonBase dragon, Class<T> targetClass,
                                  boolean checkSight, @Nullable Predicate<? super T> selector) {
        this.dragon = dragon;
        this.targetClass = targetClass;
        this.checkSight = checkSight;
        this.selector = selector;
        this.setMutexBits(1);
    }

    @Override
    public boolean shouldExecute() {
        // Only fire when untamed and not sleeping
        if (dragon.isTamed() || dragon.isSleeping()) return false;
        // Throttle search to every 20 ticks
        if (--searchDelay > 0) return false;
        searchDelay = 20;
        // Don't search if we already have a target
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
        if (!candidate.isEntityAlive()) return false;
        if (candidate == dragon) return false;
        if (selector != null && !selector.apply(candidate)) return false;
        if (candidate instanceof EntityPlayer) {
            EntityPlayer p = (EntityPlayer) candidate;
            if (p.capabilities.isCreativeMode) return false;
        }
        return true;
    }
}