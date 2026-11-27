package com.example.examplemod.GUI;

import com.example.examplemod.entities.EntityDragonBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

/**
 * 1.7.10 port of I&F ContainerDragon.
 *
 * Dragon inventory slots (5 total):
 *   Slot 0: Saddle (Items.saddle only) — enables player control when riding
 *   Slot 1: Head armor    (ItemDragonArmor meta 0)
 *   Slot 2: Neck armor    (ItemDragonArmor meta 1)
 *   Slot 3: Body armor    (ItemDragonArmor meta 2)
 *   Slot 4: Tail armor    (ItemDragonArmor meta 3)
 *
 * In 1.7.10, IInventory.openInventory() takes no arguments.
 */
public class ContainerDragon extends Container {

    private final IInventory dragonInventory;
    private final EntityDragonBase dragon;

    // GUI ID registered in GuiHandler
    public static final int GUI_ID = 6;

    public ContainerDragon(final EntityDragonBase dragon, EntityPlayer player) {
        this.dragon = dragon;
        this.dragonInventory = dragon.dragonInventory;
        dragonInventory.openInventory();

        // Slot 0: Saddle — x=8, y=18 (top-left of dragon equipment panel)
        this.addSlotToContainer(new Slot(dragonInventory, 0, 8, 54) {
            @Override
            public boolean isItemValid(ItemStack stack) {
                return stack != null && stack.getItem() == Items.saddle && !this.getHasStack();
            }
            @Override
            public void onSlotChanged() { inventory.markDirty(); }
        });

        // Slot 1: Head armor (ItemDragonArmor damage=0)
        this.addSlotToContainer(new Slot(dragonInventory, 1, 8, 18) {
            @Override
            public boolean isItemValid(ItemStack stack) {
                return isValidDragonArmor(stack, 0);
            }
            @Override
            public void onSlotChanged() { inventory.markDirty(); }
        });

        // Slot 2: Neck armor (ItemDragonArmor damage=1)
        this.addSlotToContainer(new Slot(dragonInventory, 2, 8, 36) {
            @Override
            public boolean isItemValid(ItemStack stack) {
                return isValidDragonArmor(stack, 1);
            }
            @Override
            public void onSlotChanged() { inventory.markDirty(); }
        });

        // Slot 3: Body armor (ItemDragonArmor damage=2) — right panel
        this.addSlotToContainer(new Slot(dragonInventory, 3, 153, 18) {
            @Override
            public boolean isItemValid(ItemStack stack) {
                return isValidDragonArmor(stack, 2);
            }
            @Override
            public void onSlotChanged() { inventory.markDirty(); }
        });

        // Slot 4: Tail armor (ItemDragonArmor damage=3)
        this.addSlotToContainer(new Slot(dragonInventory, 4, 153, 36) {
            @Override
            public boolean isItemValid(ItemStack stack) {
                return isValidDragonArmor(stack, 3);
            }
            @Override
            public void onSlotChanged() { inventory.markDirty(); }
        });

        // Player inventory (rows 0-2)
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlotToContainer(new Slot(player.inventory, col + row * 9 + 9,
                        8 + col * 18, 132 + row * 18));
            }
        }
        // Player hotbar
        for (int col = 0; col < 9; col++) {
            this.addSlotToContainer(new Slot(player.inventory, col, 8 + col * 18, 190));
        }
    }

    /** Returns true if the stack is the specific dragon armor item for this slot. */
    private static boolean isValidDragonArmor(ItemStack stack, int slotOrdinal) {
        return false; // Dragon armor items removed
    }

    @Override
    public boolean canInteractWith(EntityPlayer player) {
        return dragonInventory.isUseableByPlayer(player)
                && dragon.isEntityAlive()
                && dragon.getDistanceToEntity(player) < 8.0F;
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int slotIndex) {
        ItemStack result = null;
        Slot slot = (Slot) inventorySlots.get(slotIndex);
        if (slot == null || !slot.getHasStack()) return null;

        ItemStack stack = slot.getStack();
        result = stack.copy();
        int dragonSlots = dragonInventory.getSizeInventory(); // 5

        if (slotIndex < dragonSlots) {
            // Dragon slot → try to move to player inventory
            if (!this.mergeItemStack(stack, dragonSlots, inventorySlots.size(), true)) return null;
        } else {
            // Player inventory → try each dragon slot by validity
            boolean merged = false;
            for (int i = 0; i < dragonSlots; i++) {
                Slot ds = (Slot) inventorySlots.get(i);
                if (ds.isItemValid(stack) && !ds.getHasStack()) {
                    if (this.mergeItemStack(stack, i, i + 1, false)) { merged = true; break; }
                }
            }
            if (!merged) return null;
        }

        if (stack.stackSize == 0) slot.putStack(null);
        else slot.onSlotChanged();

        return result;
    }

    @Override
    public void onContainerClosed(EntityPlayer player) {
        super.onContainerClosed(player);
        dragonInventory.closeInventory();
    }
}