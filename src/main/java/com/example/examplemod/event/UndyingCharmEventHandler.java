package com.example.examplemod.event;

import baubles.api.BaublesApi;
import com.example.examplemod.packed.ExampleMod;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.common.MinecraftForge;

public class UndyingCharmEventHandler {

    @SubscribeEvent
    public void onLivingHurt(LivingHurtEvent event) {
        // Only proceed if the entity is a player.
        if (!(event.entityLiving instanceof EntityPlayer)) {
            return;
        }
        EntityPlayer player = (EntityPlayer) event.entityLiving;
        float currentHealth = player.getHealth();
        float damage = event.ammount;

        // Check if this damage would be lethal.
        if (currentHealth - damage <= 0.0F) {
            // Get the player's baubles inventory.
            net.minecraft.inventory.IInventory baublesInv = BaublesApi.getBaubles(player);
            // Loop through each slot.
            for (int i = 0; i < baublesInv.getSizeInventory(); i++) {
                ItemStack stack = baublesInv.getStackInSlot(i);
                if (stack != null && stack.getItem() == ExampleMod.OneUpCape) {
                    // Consume the charm by removing it from the slot.
                    baublesInv.setInventorySlotContents(i, null);
                    // Prevent death by setting health to 1.
                    player.setHealth(1.0F);
                    // Cancel the damage event.
                    event.setCanceled(true);
                    // Play a sound effect (for example, the orb pickup sound).
                    World world = player.worldObj;
                    world.playSoundAtEntity(player, "random.orb", 1.0F, 1.0F);
                    // Exit after consuming one charm.
                    break;
                }
            }
        }
    }
}
