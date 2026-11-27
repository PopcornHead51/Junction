package com.example.examplemod;

import baubles.api.BaublesApi;
import baubles.api.expanded.BaubleExpandedSlots;
import com.example.examplemod.item.ItemFlightWings;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

public class CompatBaublesExpanded {

    public static int[] wingSlotIDs;

    // Call this during pre-init to ensure that at least one wings slot is assigned.
    public static void preInit() {
        BaubleExpandedSlots.tryAssignSlotsUpToMinimum(BaubleExpandedSlots.wingsType, 1);
    }

    // Call this during post-init to retrieve the indexes of all assigned wings slots.
    public static void postInit() {
        wingSlotIDs = BaubleExpandedSlots.getIndexesOfAssignedSlotsOfType(BaubleExpandedSlots.wingsType);
    }

    // Returns the flight wings item (if present) from the player's baubles slots.
    public static ItemStack getFlightWingsFromBaubles(EntityLivingBase entity) {
        if (entity instanceof EntityPlayer) {
            for (int slotIndex : wingSlotIDs) {
                ItemStack wings = BaublesApi.getBaubles((EntityPlayer) entity).getStackInSlot(slotIndex);
                if (wings != null && wings.getItem() instanceof ItemFlightWings) {
                    return wings;
                }
            }
        }
        return null;
    }
}
