package com.example.examplemod.item;

import baubles.api.BaubleType;
import baubles.api.expanded.BaubleExpandedSlots;
import baubles.api.expanded.IBaubleExpanded;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import java.util.List;

public class ItemThornPendant extends Item implements IBaubleExpanded {

    private static final float DAMAGE_CHANCE = 0.25F;
    private static final float DAMAGE_AMOUNT = 2.0F;

    public ItemThornPendant() {
        this.setUnlocalizedName("thornPendant");
        this.setTextureName("examplemod:thorn_pendant");
        this.setMaxStackSize(1);
    }

    @Override
    public BaubleType getBaubleType(ItemStack itemstack) { return null; }

    @Override
    public String[] getBaubleTypes(ItemStack itemstack) {
        return new String[]{BaubleExpandedSlots.amuletType};
    }

    @Override public void onWornTick(ItemStack itemstack, EntityLivingBase player) {}
    @Override public boolean canEquip(ItemStack itemstack, EntityLivingBase player) { return true; }
    @Override public boolean canUnequip(ItemStack itemstack, EntityLivingBase player) { return true; }
    @Override public void onEquipped(ItemStack itemstack, EntityLivingBase player) {}
    @Override public void onUnequipped(ItemStack itemstack, EntityLivingBase player) {}

    @SideOnly(Side.CLIENT)
    @Override
    public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced) {
        list.add("§7Has a chance to damage attackers");
    }

    // Rendering is handled by BaubleRenderHandler using ModelAmulet.
    // No renderBauble method needed here.
}