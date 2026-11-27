package com.example.examplemod.entities.ai;

import com.example.examplemod.entities.EntityHippogryph;
import com.example.examplemod.packed.ExampleMod;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Makes the hippogryph walk toward and eat dropped rabbit items on the ground.
 * Each item eaten increments feedings; after enough feedings the hippogryph
 * becomes tamed to whoever threw the item.
 *
 * Taming items: raw rabbit, cooked rabbit (mirrors Ice & Fire config default).
 */
public class HippogryphAITargetItems extends EntityAIBase {

    private static final int TARGET_CHANCE = 100; // % chance of eating per tick when adjacent

    private final EntityHippogryph hippogryph;
    private final boolean checkSight;
    private EntityItem targetItem;

    public HippogryphAITargetItems(EntityCreature creature, boolean checkSight) {
        this.hippogryph = (EntityHippogryph) creature;
        this.checkSight = checkSight;
        this.setMutexBits(3);
    }

    @Override
    public boolean shouldExecute() {
        if (!hippogryph.canMove()) return false;

        @SuppressWarnings("unchecked")
        List<EntityItem> candidates = hippogryph.worldObj.getEntitiesWithinAABB(
                EntityItem.class,
                hippogryph.boundingBox.expand(16, 4, 16));

        List<EntityItem> valid = new ArrayList<EntityItem>();
        for (EntityItem ei : candidates) {
            if (isTameItem(ei.getEntityItem())) valid.add(ei);
        }
        if (valid.isEmpty()) return false;

        valid.sort(new Comparator<EntityItem>() {
            @Override
            public int compare(EntityItem a, EntityItem b) {
                return Double.compare(hippogryph.getDistanceSqToEntity(a),
                        hippogryph.getDistanceSqToEntity(b));
            }
        });
        this.targetItem = valid.get(0);
        return true;
    }

    @Override
    public boolean continueExecuting() {
        return !hippogryph.getNavigator().noPath();
    }

    @Override
    public void startExecuting() {
        hippogryph.getNavigator().tryMoveToEntityLiving(targetItem, 1.0D);
    }

    @Override
    public void updateTask() {
        if (targetItem == null || targetItem.isDead) {
            resetTask();
            return;
        }

        // Walk toward item
        if (hippogryph.getRNG().nextInt(4) == 0) {
            hippogryph.getNavigator().tryMoveToEntityLiving(targetItem, 1.0D);
        }

        // Eat when close enough
        if (hippogryph.getDistanceSqToEntity(targetItem) < 1.5D
                && hippogryph.getRNG().nextInt(100) < TARGET_CHANCE) {

            ItemStack stack = targetItem.getEntityItem();
            stack.stackSize--;
            if (stack.stackSize <= 0) targetItem.setDead();

            hippogryph.playSound("random.eat", 1.0F, 1.0F);
            hippogryph.setAnimation(EntityHippogryph.ANIMATION_EAT);
            hippogryph.feedings++;
            hippogryph.heal(4);

            // Taming logic: after enough feedings, tame to the thrower
            String thrower = targetItem.func_145800_j(); // EntityItem.getThrower() in 1.7.10
            if (!hippogryph.isTamed() && thrower != null && !thrower.isEmpty()) {
                EntityPlayer owner = hippogryph.worldObj.getPlayerEntityByName(thrower);
                if (owner != null) {
                    boolean tame = hippogryph.feedings > 7
                            || (hippogryph.feedings > 3 && hippogryph.getRNG().nextInt(3) == 0);
                    if (tame) {
                        hippogryph.func_152115_b(owner.getUniqueID().toString());
                        hippogryph.setTamed(true);
                        hippogryph.setAttackTarget(null);
                        hippogryph.setCommand(1);
                        hippogryph.setSitting(true);
                        hippogryph.worldObj.setEntityState(hippogryph, (byte) 7); // tame particles
                    }
                }
            }
            resetTask();
        }
    }

    private boolean isTameItem(ItemStack stack) {
        if (stack == null) return false;
        return stack.getItem() == ExampleMod.rabbit || stack.getItem() == Items.cooked_chicken
                || stack.getItem() == Items.cooked_beef || stack.getItem() == Items.porkchop
                || stack.getItem() == Items.cooked_porkchop;
    }
}
