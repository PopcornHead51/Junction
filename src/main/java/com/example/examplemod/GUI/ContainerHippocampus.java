package com.example.examplemod.GUI;

import com.example.examplemod.entities.EntityHippocampus;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class ContainerHippocampus extends SyncedFieldContainer {
    private final IInventory hippocampusInventory;
    private final EntityHippocampus hippocampus;

    public ContainerHippocampus(final EntityHippocampus hippocampus, EntityPlayer player) {
        super(hippocampus.hippocampusInventory);
        this.hippocampusInventory = hippocampus.hippocampusInventory;
        this.hippocampus = hippocampus;
        hippocampusInventory.openInventory();

        // Saddle slot
        this.addSlotToContainer(new Slot(hippocampusInventory, 0, 8, 18) {
            @Override
            public boolean isItemValid(ItemStack stack) {
                return stack != null && stack.getItem() == Items.saddle && !this.getHasStack();
            }
        });

        // Chest slot
        this.addSlotToContainer(new Slot(hippocampusInventory, 1, 8, 36) {
            @Override
            public boolean isItemValid(ItemStack stack) {
                return stack != null && Item.getItemFromBlock(Blocks.chest).equals(stack.getItem()) && !this.getHasStack();
            }

            @Override
            public void onSlotChanged() {
                ContainerHippocampus.this.hippocampus.refreshInventory();
            }
        });

        // Armor slot
        this.addSlotToContainer(new Slot(hippocampusInventory, 2, 8, 52) {
            @Override
            public boolean isItemValid(ItemStack stack) {
                return stack != null && hippocampus.getIntFromArmor(stack) != 0;
            }

            @Override
            public int getSlotStackLimit() {
                return 1;
            }
        });

        // Chest inventory slots (15 total, if chested)
        for (int k = 0; k < 3; ++k) {
            for (int l = 0; l < 5; ++l) {
                final int index = 3 + l + k * 5;
                this.addSlotToContainer(new Slot(hippocampusInventory, index, 80 + l * 18, 18 + k * 18) {
                    @Override
                    public boolean isItemValid(ItemStack stack) {
                        return ContainerHippocampus.this.hippocampus.isChested();
                    }

                    @Override
                    public boolean canTakeStack(EntityPlayer player) {
                        return ContainerHippocampus.this.hippocampus.isChested();
                    }
                });
            }
        }

        // Player inventory
        for (int i1 = 0; i1 < 3; ++i1) {
            for (int k1 = 0; k1 < 9; ++k1) {
                this.addSlotToContainer(new Slot(player.inventory, k1 + i1 * 9 + 9, 8 + k1 * 18, 102 + i1 * 18 - 18));
            }
        }

        // Hotbar
        for (int j1 = 0; j1 < 9; ++j1) {
            this.addSlotToContainer(new Slot(player.inventory, j1, 8 + j1 * 18, 142));
        }
    }

    @Override
    public boolean canInteractWith(EntityPlayer player) {
        return this.hippocampusInventory.isUseableByPlayer(player)
                && this.hippocampus.isEntityAlive()
                && this.hippocampus.getDistanceToEntity(player) < 8.0F;
    }

    @Override
    public void onContainerClosed(EntityPlayer player) {
        super.onContainerClosed(player);
        this.hippocampusInventory.closeInventory();
    }

    @Override
    protected int getField(int index) {
        // Replace with real logic if hippocampusInventory supports it
        return 0;
    }

    @Override
    protected void setField(int index, int value) {
        // Replace with real logic if hippocampusInventory supports it
    }

    @Override
    protected int getFieldCount() {
        // Replace with real logic if hippocampusInventory supports it
        return 0;
    }


}
