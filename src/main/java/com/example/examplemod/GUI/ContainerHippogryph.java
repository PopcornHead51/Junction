package com.example.examplemod.GUI;

import com.example.examplemod.entities.EntityHippogryph;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class ContainerHippogryph extends SyncedFieldContainer {

    private final IInventory hippogryphInventory;
    private final EntityHippogryph hippogryph;

    public ContainerHippogryph(final EntityHippogryph hippogryph, EntityPlayer player) {
        super(hippogryph.hippogryphInventory);
        this.hippogryphInventory = hippogryph.hippogryphInventory;
        this.hippogryph = hippogryph;
        hippogryphInventory.openInventory();

        // Slot 0: Saddle
        this.addSlotToContainer(new Slot(hippogryphInventory, 0, 8, 18) {
            @Override
            public boolean isItemValid(ItemStack stack) {
                return stack != null && stack.getItem() == Items.saddle && !this.getHasStack();
            }
        });

        // Slot 1: Chest
        this.addSlotToContainer(new Slot(hippogryphInventory, 1, 8, 36) {
            @Override
            public boolean isItemValid(ItemStack stack) {
                return stack != null && stack.getItem() == Item.getItemFromBlock(Blocks.chest)
                        && !this.getHasStack();
            }

            @Override
            public void onSlotChanged() {
                ContainerHippogryph.this.hippogryph.refreshInventory();
            }
        });

        // Slot 2: Armor (horse armor items repurposed for hippogryph)
        this.addSlotToContainer(new Slot(hippogryphInventory, 2, 8, 52) {
            @Override
            public boolean isItemValid(ItemStack stack) {
                return stack != null && hippogryph.getIntFromArmor(stack) != 0;
            }

            @Override
            public int getSlotStackLimit() {
                return 1;
            }
        });

        // Slots 3-17: Chest storage (only accessible when chested)
        for (int k = 0; k < 3; ++k) {
            for (int l = 0; l < 5; ++l) {
                final int slotIndex = 3 + l + k * 5;
                this.addSlotToContainer(new Slot(hippogryphInventory, slotIndex,
                        80 + l * 18, 18 + k * 18) {
                    @Override
                    public boolean isItemValid(ItemStack stack) {
                        return ContainerHippogryph.this.hippogryph.isChested();
                    }

                    @Override
                    public boolean canTakeStack(EntityPlayer player) {
                        return ContainerHippogryph.this.hippogryph.isChested();
                    }
                });
            }
        }

        // Player inventory (rows)
        for (int i = 0; i < 3; ++i) {
            for (int j = 0; j < 9; ++j) {
                this.addSlotToContainer(new Slot(player.inventory, j + i * 9 + 9,
                        8 + j * 18, 102 + i * 18 - 18));
            }
        }

        // Player hotbar
        for (int j = 0; j < 9; ++j) {
            this.addSlotToContainer(new Slot(player.inventory, j, 8 + j * 18, 142));
        }
    }

    @Override
    public boolean canInteractWith(EntityPlayer player) {
        return hippogryphInventory.isUseableByPlayer(player)
                && hippogryph.isEntityAlive()
                && hippogryph.getDistanceToEntity(player) < 8.0F;
    }

    @Override
    public void onContainerClosed(EntityPlayer player) {
        super.onContainerClosed(player);
        hippogryphInventory.closeInventory();
    }

    @Override
    protected int getField(int index) { return 0; }

    @Override
    protected void setField(int index, int value) {}

    @Override
    protected int getFieldCount() { return 0; }
}
