package com.example.examplemod.event;

import com.chocolate.chocolateQuest.entity.EntityHumanBase;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;

/**
 * ChocolateQuest adds a sixth equipment slot (index 5, the left hand) that is a plain
 * field on EntityHumanBase rather than part of the vanilla equipment array.
 *
 * setCurrentItemOrArmor(5, stack) is handled by EntityHumanBase, but getEquipmentInSlot(5)
 * is vanilla and would run off the end of a 5-element array. Always go through here.
 */
public final class CQSlots {

    public static final int LEFT_HAND = 5;

    private CQSlots() {}

    public static ItemStack get(EntityLivingBase entity, int slot) {
        if (slot == LEFT_HAND) {
            return entity instanceof EntityHumanBase
                    ? ((EntityHumanBase) entity).getLeftHandItem()
                    : null;
        }
        return entity.getEquipmentInSlot(slot);
    }

    public static void set(EntityLivingBase entity, int slot, ItemStack stack) {
        if (slot == LEFT_HAND) {
            // Not setLeftHandItem() — setCurrentItemOrArmor also refreshes the HandHelper.
            if (entity instanceof EntityHumanBase) {
                ((EntityHumanBase) entity).setCurrentItemOrArmor(LEFT_HAND, stack);
            }
            return;
        }
        entity.setCurrentItemOrArmor(slot, stack);
    }
}