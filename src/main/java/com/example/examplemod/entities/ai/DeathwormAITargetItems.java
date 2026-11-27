package com.example.examplemod.entities.ai;

import java.util.Comparator;
import java.util.List;

import javax.annotation.Nullable;

import com.example.examplemod.entities.EntityDeathWorm;
import com.google.common.base.Predicate;

import net.minecraft.entity.Entity;
import net.minecraft.entity.ai.EntityAITarget;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;

public class DeathwormAITargetItems extends EntityAITarget {
    protected final Sorter theNearestAttackableTargetSorter;
    protected final Predicate<EntityItem> targetEntitySelector;
    private final int targetChance;
    protected EntityItem targetEntity;

    public DeathwormAITargetItems(EntityDeathWorm creature, boolean checkSight) {
        this(creature, checkSight, false);
    }

    public DeathwormAITargetItems(EntityDeathWorm creature, boolean checkSight, boolean onlyNearby) {
        this(creature, 100, checkSight, onlyNearby, null);
    }

    public DeathwormAITargetItems(EntityDeathWorm creature, int chance, boolean checkSight, boolean onlyNearby, @Nullable final Predicate<EntityItem> targetSelector) {
        super(creature, checkSight, onlyNearby);
        this.targetChance = chance;
        this.theNearestAttackableTargetSorter = new Sorter(creature);
        this.targetEntitySelector = targetSelector == null ? new Predicate<EntityItem>() {
            @Override
            public boolean apply(@Nullable EntityItem item) {
                return item != null && item.getEntityItem() != null && (item.getEntityItem()).getItem() == Item.getItemFromBlock(Blocks.tnt);
            }
        } : targetSelector;
    }

    @Override
    public boolean shouldExecute() {
        List<EntityItem> list = this.taskOwner.worldObj.getEntitiesWithinAABB(EntityItem.class, this.getTargetableArea(this.getTargetDistance()));
        if (list.isEmpty()) {
            return false;
        } else {
            list.sort(this.theNearestAttackableTargetSorter);
            this.targetEntity = list.get(0);
            return true;
        }
    }

    protected AxisAlignedBB getTargetableArea(double targetDistance) {
        return this.taskOwner.getBoundingBox().expand(targetDistance, 4.0D, targetDistance);
    }

    @Override
    public void startExecuting() {
        this.taskOwner.getNavigator().tryMoveToXYZ(this.targetEntity.posX, this.targetEntity.posY, this.targetEntity.posZ, 1);
        super.startExecuting();
    }

    @Override
    public void updateTask() {
        super.updateTask();

        if (this.taskOwner.getRNG().nextFloat() < targetChance / 100f) {
            if (this.targetEntity == null || this.targetEntity != null && this.targetEntity.isDead) {
                this.resetTask();
            }
            if (this.targetEntity != null && !this.targetEntity.isDead && this.taskOwner.getDistanceSqToEntity(this.targetEntity) < 1) {
                EntityDeathWorm deathWorm = (EntityDeathWorm) this.taskOwner;
                ItemStack stack = this.targetEntity.getEntityItem();
                if (stack != null && stack.stackSize > 0) {
                    stack.stackSize--;
                    this.taskOwner.playSound("random.eat", 1.0F, 1.0F);
                    deathWorm.setAnimation(EntityDeathWorm.ANIMATION_BITE);
                    deathWorm.setExplosive(true);
                }
                resetTask();
            }
        }
    }

    @Override
    public boolean continueExecuting() {
        return !this.taskOwner.getNavigator().noPath();
    }
    public static class Sorter implements Comparator<Entity> {
        private final Entity theEntity;

        public Sorter(Entity theEntityIn) {
            this.theEntity = theEntityIn;
        }

        public int compare(Entity p_compare_1_, Entity p_compare_2_) {
            double d0 = this.theEntity.getDistanceSqToEntity(p_compare_1_);
            double d1 = this.theEntity.getDistanceSqToEntity(p_compare_2_);
            return Double.compare(d0, d1);
        }
    }

}


