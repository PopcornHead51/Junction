package com.example.examplemod.item;

import baubles.api.BaubleType;
import baubles.api.IBauble;
import baubles.api.expanded.BaubleExpandedSlots;
import baubles.api.expanded.IBaubleExpanded;
import com.example.examplemod.packed.ExampleMod;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.StatCollector;

import java.util.List;

public class ItemObsidianSkull extends Item implements IBaubleExpanded {

    public ItemObsidianSkull() {
        this.setUnlocalizedName("obsidianSkull");
        this.setTextureName("examplemod:trinket_obsidian_skull");
        this.setMaxStackSize(1);
        this.setCreativeTab(ExampleMod.tabExampleMod);
        GameRegistry.registerItem(this, "obsidianSkull");
    }

    @Override
    public BaubleType getBaubleType(ItemStack itemstack) {
        return null;
    }

    /**
     * Tells Baubles Expanded to place this item in a slot named "amulet" (adjust if needed).
     */
    public String[] getBaubleTypes(ItemStack itemstack) {
        return new String[] {BaubleExpandedSlots.charmType};
    }

    @Override
    public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced) {
        list.add(StatCollector.translateToLocal("item.obsidianSkull.desc.0"));
        list.add(StatCollector.translateToLocal("item.obsidianSkull.desc.1"));
    }

    @Override
    public void onWornTick(ItemStack itemstack, EntityLivingBase entity) {
        if (!(entity instanceof EntityPlayer)) return;
        EntityPlayer player = (EntityPlayer) entity;

        // Grant fire resistance if not already active
        if (!player.isPotionActive(Potion.fireResistance)) {
            player.addPotionEffect(new PotionEffect(Potion.fireResistance.id, 220, 0, true)); // 11s duration, refreshed each tick
        }

        // Extinguish fire if player is burning
        if (player.isBurning()) {
            player.extinguish();
        }
    }

    @Override
    public void onEquipped(ItemStack itemstack, EntityLivingBase entity) {}

    @Override
    public void onUnequipped(ItemStack itemstack, EntityLivingBase entity) {}

    @Override
    public boolean canEquip(ItemStack itemstack, EntityLivingBase entity) {
        return true;
    }

    @Override
    public boolean canUnequip(ItemStack itemstack, EntityLivingBase entity) {
        return true;
    }
}
