package com.example.examplemod.entities.ai;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import com.example.examplemod.packed.ExampleMod;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.ai.EntityAITarget;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;

import com.google.common.base.Predicate;

public class CyclopsAITargetSheepPlayers extends EntityAITarget {
    protected final Class<? extends EntityPlayer> targetClass;
    protected final Sorter sorter;
    protected final Predicate targetEntitySelector;
    private final int targetChance;
    protected EntityPlayer targetEntity;

    public CyclopsAITargetSheepPlayers(EntityCreature creature, Class<? extends EntityPlayer> classTarget, boolean checkSight) {
        this(creature, classTarget, 10, checkSight, null);
    }

    public CyclopsAITargetSheepPlayers(EntityCreature creature, Class<? extends EntityPlayer> classTarget, int chance, boolean checkSight, final Predicate targetSelector) {
        super(creature, checkSight);
        this.targetClass = classTarget;
        this.targetChance = chance;
        this.sorter = new Sorter(creature);
        this.setMutexBits(1);
        // Build a selector that checks the optional targetSelector and whether the player is a suitable target.
        this.targetEntitySelector = new Predicate() {
            @Override
            public boolean apply(Object obj) {
                if (!(obj instanceof EntityPlayer)) {
                    return false;
                }
                EntityPlayer player = (EntityPlayer) obj;
                if (targetSelector != null && !targetSelector.apply(player)) {
                    return false;
                }
                return CyclopsAITargetSheepPlayers.this.isSuitableTarget(player, false);
            }
        };
    }

    @Override
    public boolean shouldExecute() {
        // Use chance to limit execution attempts.
        if (this.targetChance > 0 && this.taskOwner.getRNG().nextInt(this.targetChance) != 0) {
            return false;
        }
        // If we're not targeting all players directly...
        if (!this.targetClass.equals(EntityPlayer.class)) {
            List list = this.taskOwner.worldObj.getEntitiesWithinAABB(this.targetClass, this.getTargetableArea(this.getTargetDistance()));
            if (list.isEmpty()) {
                return false;
            } else {
                // Manually filter the list using our predicate.
                for (int i = list.size() - 1; i >= 0; i--) {
                    if (!this.targetEntitySelector.apply(list.get(i))) {
                        list.remove(i);
                    }
                }
                if (list.isEmpty()) {
                    return false;
                }
                Collections.sort(list, this.sorter);
                this.targetEntity = (EntityPlayer) list.get(0);
                return true;
            }
        } else {
            // Otherwise, when targeting players directly, we emulate a weighted search.
            AxisAlignedBB aabb = this.getTargetableArea(this.getTargetDistance());
            List list = this.taskOwner.worldObj.getEntitiesWithinAABB(EntityPlayer.class, aabb);
            if (list.isEmpty()) {
                return false;
            }
            double bestScore = Double.MAX_VALUE;
            EntityPlayer bestPlayer = null;
            for (Object o : list) {
                EntityPlayer player = (EntityPlayer) o;
                if (!this.targetEntitySelector.apply(player)) {
                    continue;
                }
                double score = getSubtractionScore(player);
                if (score < bestScore) {
                    bestScore = score;
                    bestPlayer = player;
                }
            }
            this.targetEntity = bestPlayer;
            return this.targetEntity != null;
        }
    }

    /**
     * Returns a bounding box expanded by the target distance.
     */
    protected AxisAlignedBB getTargetableArea(double targetDistance) {
        return this.taskOwner.boundingBox.expand(targetDistance, targetDistance, targetDistance);
    }

    @Override
    public void startExecuting() {
        this.taskOwner.setAttackTarget(this.targetEntity);
        super.startExecuting();
    }

    /**
     * Calculates a score that reduces the target’s "priority" based on equipped leather armor and whether they are sneaking.
     * A lower score makes the player more attractive as a target.
     */
    protected double getSubtractionScore(EntityPlayer player) {
        // In 1.7.10, armorInventory is an array with the following index order: [0] boots, [1] leggings, [2] chestplate, [3] helmet.
        ItemStack boots = player.inventory.armorInventory[0];
        ItemStack leggings = player.inventory.armorInventory[1];
        ItemStack chestplate = player.inventory.armorInventory[2];
        ItemStack helmet = player.inventory.armorInventory[3];
        double subHelm   = (helmet != null   && helmet.getItem()   == ExampleMod.sheepDisguiseHelmet)   ? 0.2D : 0;
        double subChest  = (chestplate != null && chestplate.getItem() == ExampleMod.sheepDisguiseChestplate) ? 0.2D : 0;
        double subLegs   = (leggings != null && leggings.getItem() == ExampleMod.sheepDisguiseLeggings)   ? 0.2D : 0;
        double subBoots  = (boots != null    && boots.getItem()    == ExampleMod.sheepDisguiseBoots)    ? 0.2D : 0;
        double subSneaking = player.isSneaking() ? 0.2D : 0;
        return 1.0D - subHelm - subChest - subLegs - subBoots - subSneaking;
    }

    public static class Sorter implements Comparator {
        private final Entity entity;

        public Sorter(Entity entityIn) {
            this.entity = entityIn;
        }

        @Override
        public int compare(Object o1, Object o2) {
            Entity entity1 = (Entity) o1;
            Entity entity2 = (Entity) o2;
            double d0 = this.entity.getDistanceSqToEntity(entity1);
            double d1 = this.entity.getDistanceSqToEntity(entity2);
            return d0 < d1 ? -1 : (d0 > d1 ? 1 : 0);
        }
    }
}
