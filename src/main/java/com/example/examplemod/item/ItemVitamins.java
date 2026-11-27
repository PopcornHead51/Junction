package com.example.examplemod.item;

import baubles.api.expanded.BaubleExpandedSlots;
import baubles.api.expanded.IBaubleExpanded;
import baubles.api.BaubleType;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import org.lwjgl.input.Keyboard;

import java.util.List;

public class ItemVitamins extends Item implements IBaubleExpanded {

    public ItemVitamins() {
        super();
        this.maxStackSize = 1;
        setUnlocalizedName("vitamins");
        setTextureName("examplemod:trinket_vitamins");
        // Optionally, set the texture name or creative tab here.
    }

    @Override
    public boolean hasEffect(ItemStack stack) {
        return true;
    }

    public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean advanced) {
        tooltip.add("Gives the wearer immunity to weakness and mining fatigue");
        super.addInformation(stack,player,tooltip,false);
    }

    /**
     * For IBaubleExpanded, getBaubleType returns null and getBaubleTypes() defines the slot(s).
     */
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
    public void onWornTick(ItemStack itemstack, EntityLivingBase entity) {
        if (!(entity instanceof EntityPlayer)) return;
        EntityPlayer player = (EntityPlayer) entity;

        // Remove Weakness and Mining Fatigue if present
        if (player.isPotionActive(Potion.weakness)) {
            player.removePotionEffect(Potion.weakness.id);
        }
        if (player.isPotionActive(Potion.digSlowdown)) {
            player.removePotionEffect(Potion.digSlowdown.id);
        }
    }



    @Override
    public void onEquipped(ItemStack itemstack, EntityLivingBase entity) {
        // Optional: behavior on equip.
    }

    @Override
    public void onUnequipped(ItemStack itemstack, EntityLivingBase entity) {
        // Optional: behavior on unequip.
    }

    @Override
    public boolean canEquip(ItemStack itemstack, EntityLivingBase entity) {
        return true;
    }

    @Override
    public boolean canUnequip(ItemStack itemstack, EntityLivingBase entity) {
        return true;
    }

}
