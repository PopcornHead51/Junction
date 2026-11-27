package com.example.examplemod.item;

import baubles.api.IBauble;
import baubles.api.BaubleType;
import baubles.api.expanded.BaubleExpandedSlots;
import baubles.api.expanded.IBaubleExpanded;
import com.example.examplemod.packed.ExampleMod;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;

import java.util.List;

public class ItemBezoar extends Item implements IBaubleExpanded {

    public ItemBezoar() {
        this.setUnlocalizedName("ItemBezoar");
        this.setTextureName("examplemod:trinket_bezoar");
        this.setCreativeTab(ExampleMod.tabExampleMod);
        this.setMaxStackSize(1);
        // Optionally, set your creative tab:
        // this.setCreativeTab(CreativeTabs.tabMisc);
    }

    // Tells Baubles in which slot this bauble should be equipped.
    @Override
    public BaubleType getBaubleType(ItemStack itemstack) {
        return null;
    }

    public String[] getBaubleTypes(ItemStack itemstack) {
        return new String[] {
                BaubleExpandedSlots.charmType
        };
    }

    // Called every tick when the item is worn.
    @Override
    public void onWornTick(ItemStack itemstack, EntityLivingBase entity) {
        // Ensure the entity is a player (optional, if you want to restrict to players)
        if (entity instanceof EntityPlayer) {
            // Check if the player is affected by poison
            if (entity.isPotionActive(Potion.poison)) {
                // Remove the poison effect (in 1.7.10, use the potion's ID)
                entity.removePotionEffect(Potion.poison.id);
            }
        }
    }

    @Override
    public void onEquipped(ItemStack itemStack, EntityLivingBase entityLivingBase) {

    }

    // Always return true so the enchanted glint appears.
    @Override
    public boolean hasEffect(ItemStack stack) {
        return true;
    }

    public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean advanced) {
        tooltip.add("Gives the wearer immunity to poison");
        super.addInformation(stack,player,tooltip,false);
    }

    @Override
    public void onUnequipped(ItemStack itemStack, EntityLivingBase entityLivingBase) {

    }

    @Override
    public boolean canEquip(ItemStack itemStack, EntityLivingBase entityLivingBase) {
        return true;
    }

    @Override
    public boolean canUnequip(ItemStack itemStack, EntityLivingBase entityLivingBase) {
        return true;
    }

    // You may optionally override other IBauble methods if needed:
    // onEquipped, onUnequipped, onItemRightClick, etc.

}
