package com.example.examplemod.GUI;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import java.util.List;

public abstract class SyncedFieldContainer extends Container {
    private final int[] fields;
    private final IInventory inventory;

    public SyncedFieldContainer(IInventory inventory) {
        this.inventory = inventory;
        this.fields = new int[getFieldCount()];
    }

    @Override
    public void detectAndSendChanges() {
        super.detectAndSendChanges();
        for (int fieldIndex = 0; fieldIndex < this.fields.length; ++fieldIndex) {
            int fieldValue = getField(fieldIndex);
            if (fieldValue != this.fields[fieldIndex]) {
                for (Object listenerObj : this.crafters) {
                    if (listenerObj instanceof net.minecraft.inventory.ICrafting) {
                        ((net.minecraft.inventory.ICrafting) listenerObj).sendProgressBarUpdate(this, fieldIndex, fieldValue);
                    }
                }
                this.fields[fieldIndex] = fieldValue;
            }
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void updateProgressBar(int id, int data) {
        setField(id, data);
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer player, int slotIndex) {
        ItemStack transferred = null;
        Slot slot = (Slot) this.inventorySlots.get(slotIndex);
        int otherSlots = this.inventorySlots.size() - 36;

        if (slot != null && slot.getHasStack()) {
            ItemStack current = slot.getStack();
            transferred = current.copy();

            if (slotIndex < otherSlots) {
                if (!this.mergeItemStack(current, otherSlots, this.inventorySlots.size(), true)) {
                    return null;
                }
            } else if (!this.mergeItemStack(current, 0, otherSlots, false)) {
                return null;
            }

            if (current.stackSize == 0) {
                slot.putStack(null);
            } else {
                slot.onSlotChanged();
            }
        }

        return transferred;
    }

    // Abstract methods to simulate field tracking in 1.7.10
    protected abstract int getField(int index);
    protected abstract void setField(int index, int value);
    protected abstract int getFieldCount();
}
