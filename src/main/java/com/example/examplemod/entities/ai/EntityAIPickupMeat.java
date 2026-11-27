package com.example.examplemod.entities.ai;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.ai.EntityAITarget;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.pathfinding.PathNavigate;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import com.google.common.base.Predicate;

public class EntityAIPickupMeat extends EntityAITarget {
    protected final Class<EntityItem> targetClass;
    private final int targetChance;
    protected final Sorter sorter;
    protected final Predicate targetEntitySelector;
    protected EntityItem targetEntity;

    public EntityAIPickupMeat(EntityCreature creature, Class<EntityItem> classTarget, boolean checkSight) {
        this(creature, classTarget, checkSight, false);
    }

    public EntityAIPickupMeat(EntityCreature creature, Class<EntityItem> classTarget, boolean checkSight, boolean onlyNearby) {
        this(creature, classTarget, 10, checkSight, onlyNearby, null);
    }

    public EntityAIPickupMeat(final EntityCreature creature, Class<EntityItem> classTarget, int chance, boolean checkSight, boolean onlyNearby, final Predicate targetSelector) {
        super(creature, checkSight, onlyNearby);
        this.targetClass = classTarget;
        this.targetChance = chance;
        this.sorter = new Sorter(creature);
        this.setMutexBits(1);
        this.targetEntitySelector = new Predicate() {
            public boolean apply(Object input) {
                return input instanceof EntityItem && isValidItem((EntityItem) input);
            }

            private boolean isValidItem(EntityItem item) {
                ItemStack stack = item.getEntityItem();
                return stack != null && stack.getItem() instanceof ItemFood && ((ItemFood) stack.getItem()).isWolfsFavoriteMeat();
            }
        };
    }

    @Override
    public boolean shouldExecute() {
        if (this.targetChance > 0 && this.taskOwner.getRNG().nextInt(this.targetChance) != 0) {
            return false;
        }

        double targetDist = this.getTargetDistance();
        AxisAlignedBB aabb = this.getTargetableArea(targetDist);
        List<EntityItem> list = this.taskOwner.worldObj.getEntitiesWithinAABB(this.targetClass, aabb);

        // Filter with predicate manually (Guava's Predicate not used by getEntitiesWithinAABB)
        for (int i = list.size() - 1; i >= 0; i--) {
            if (!this.targetEntitySelector.apply(list.get(i))) {
                list.remove(i);
            }
        }

        if (list.isEmpty()) {
            return false;
        } else {
            Collections.sort(list, this.sorter);
            this.targetEntity = list.get(0);
            return true;
        }
    }

    protected AxisAlignedBB getTargetableArea(double targetDistance) {
        return this.taskOwner.boundingBox.expand(targetDistance, 4.0D, targetDistance);
    }

    @Override
    public void startExecuting() {
        this.taskOwner.getNavigator().tryMoveToXYZ(
                this.targetEntity.posX,
                this.targetEntity.posY,
                this.targetEntity.posZ,
                1.0D
        );
        super.startExecuting();
    }

    @Override
    public void updateTask() {
        super.updateTask();
        if (this.targetEntity == null || this.targetEntity.isDead) {
            this.resetTask();
        }

        if (this.targetEntity != null && !this.targetEntity.isDead && this.taskOwner.getDistanceSqToEntity(this.targetEntity) < 1.5D) {
            ItemStack stack = this.targetEntity.getEntityItem();
            if (stack != null) {
                stack.stackSize--;
                if (stack.stackSize <= 0) {
                    this.targetEntity.setDead();
                }
                // Play eating sound
                this.taskOwner.playSound("random.eat", 1.0F, 1.0F);
                // Heal
                this.taskOwner.heal(this.taskOwner.getMaxHealth() * 0.1F);
            }
            this.resetTask();
        }
    }

    @Override
    public boolean continueExecuting() {
        return !this.taskOwner.getNavigator().noPath();
    }

    public static class Sorter implements Comparator<Entity> {
        private final Entity entity;

        public Sorter(Entity entityIn) {
            this.entity = entityIn;
        }

        public int compare(Entity a, Entity b) {
            double da = this.entity.getDistanceSqToEntity(a);
            double db = this.entity.getDistanceSqToEntity(b);
            return Double.compare(da, db);
        }
    }
}
