package com.example.examplemod.entities.ai;

import com.example.examplemod.entities.EntityHippogryph;
import com.google.common.base.Predicate;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.player.EntityPlayer;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Nearest-attackable-target selector for the hippogryph.
 *
 * Written as a standalone AI (not extending EntityAINearestAttackableTarget)
 * because that class keeps its found target in a private field that subclasses
 * cannot access in this version of Minecraft.
 */
public class HippogryphAITarget<T extends EntityLivingBase> extends EntityAIBase {

    private final EntityHippogryph hippogryph;
    private final Class<T> targetClass;
    private final boolean checkSight;
    private final Predicate<? super T> extraSelector;
    private int targetSearchDelay = 0;

    public HippogryphAITarget(EntityHippogryph entityIn, Class<T> classTarget,
                               boolean checkSight, Predicate<? super T> targetSelector) {
        this.hippogryph    = entityIn;
        this.targetClass   = classTarget;
        this.checkSight    = checkSight;
        this.extraSelector = targetSelector;
        this.setMutexBits(1);
    }

    @Override
    public boolean shouldExecute() {
        if (--targetSearchDelay > 0) return false;
        targetSearchDelay = 20;
        if (hippogryph.getAttackTarget() != null) return false;

        @SuppressWarnings("unchecked")
        List<T> candidates = hippogryph.worldObj.getEntitiesWithinAABB(
                targetClass, hippogryph.boundingBox.expand(16, 8, 16));

        if (candidates.isEmpty()) return false;

        Collections.sort(candidates, new Comparator<T>() {
            @Override public int compare(T a, T b) {
                return Double.compare(hippogryph.getDistanceSqToEntity(a),
                                      hippogryph.getDistanceSqToEntity(b));
            }
        });

        for (T candidate : candidates) {
            if (!isValidTarget(candidate)) continue;
            if (checkSight && !hippogryph.canEntityBeSeen(candidate)) continue;
            hippogryph.setAttackTarget(candidate);
            return true;
        }
        return false;
    }

    @Override
    public boolean continueExecuting() {
        EntityLivingBase target = hippogryph.getAttackTarget();
        return target != null && target.isEntityAlive();
    }

    @Override
    public void resetTask() {
        hippogryph.setAttackTarget(null);
    }

    @SuppressWarnings("unchecked")
    private boolean isValidTarget(T candidate) {
        if (candidate == hippogryph) return false;
        if (candidate.getClass().equals(hippogryph.getClass())) return false;
        if (!candidate.isEntityAlive()) return false;
        if (hippogryph.width < candidate.width) return false;
        if (extraSelector != null && !extraSelector.apply(candidate)) return false;

        if (candidate instanceof EntityPlayer) {
            EntityPlayer p = (EntityPlayer) candidate;
            if (p.capabilities.isCreativeMode) return false;
            return !hippogryph.isTamed();
        }
        if (candidate instanceof EntityAnimal) {
            return hippogryph.isTamed() ? canTameDragonAttack(candidate) : true;
        }
        return false;
    }

    private boolean canTameDragonAttack(Object entity) {
        if (entity instanceof EntityPlayer) return false;
        if (entity instanceof net.minecraft.entity.INpc) return false;
        if (entity instanceof net.minecraft.entity.monster.EntityGolem) return false;
        if (entity instanceof EntityTameable && ((EntityTameable) entity).isTamed()) return false;
        return true;
    }
}
