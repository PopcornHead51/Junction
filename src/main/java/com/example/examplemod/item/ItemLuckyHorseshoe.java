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

import java.util.List;

public class ItemLuckyHorseshoe extends Item implements IBaubleExpanded {

    public ItemLuckyHorseshoe() {
        this.setUnlocalizedName("luckyHorseshoe");
        this.setTextureName("examplemod:trinket_lucky_horseshoe");
        this.setCreativeTab(ExampleMod.tabExampleMod);
        this.setMaxStackSize(1);
        // Optionally, set your creative tab:
        // this.setCreativeTab(CreativeTabs.tabMisc);
    }

    // Always return true so the enchanted glint appears.
    @Override
    public boolean hasEffect(ItemStack stack) {
        return true;
    }

    public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean advanced) {
        tooltip.add("Negates Fall Damage");
        super.addInformation(stack,player,tooltip,false);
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
        // Ensure we're dealing with a player (optional check)
        if (entity instanceof EntityPlayer) {
            // Reset fall distance so fall damage is canceled.
            entity.fallDistance = 0.0F;
        }
    }

    @Override
    public void onEquipped(ItemStack itemStack, EntityLivingBase entityLivingBase) {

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
