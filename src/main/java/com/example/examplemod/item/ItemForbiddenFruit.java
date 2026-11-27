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
import net.minecraft.util.StatCollector;

import java.util.List;

public class ItemForbiddenFruit extends Item implements IBaubleExpanded {

    public ItemForbiddenFruit() {
        this.setUnlocalizedName("forbiddenFruit");
        this.setTextureName("examplemod:trinket_apple");
        this.setMaxStackSize(1);
        this.setCreativeTab(ExampleMod.tabExampleMod);
        GameRegistry.registerItem(this, "forbiddenFruit");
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
        list.add(StatCollector.translateToLocal("item.forbiddenFruit.desc.0"));
        list.add(StatCollector.translateToLocal("item.forbiddenFruit.desc.1"));
    }


    @Override
    public void onWornTick(ItemStack itemstack, EntityLivingBase entity) {
        if (!(entity instanceof EntityPlayer)) return;
        EntityPlayer player = (EntityPlayer) entity;

        // Remove Hunger and Nausea effects
        if (player.isPotionActive(Potion.hunger)) {
            player.removePotionEffect(Potion.hunger.id);
        }
        if (player.isPotionActive(Potion.confusion)) {
            player.removePotionEffect(Potion.confusion.id);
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
