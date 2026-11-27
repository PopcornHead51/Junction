package com.example.examplemod.item;

import baubles.api.BaubleType;
import baubles.api.IBauble;
import baubles.api.expanded.BaubleExpandedSlots;
import baubles.api.expanded.IBaubleExpanded;
import com.example.examplemod.packed.ExampleMod;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;

import java.util.UUID;

public class ItemRingOverclocking extends Item implements IBaubleExpanded {

    private static final UUID SPEED_UUID = UUID.fromString("c3f5b118-b9e6-4ad8-8653-5506c133ddf0");

    public ItemRingOverclocking() {
        this.setUnlocalizedName("ringOverclocking");
        this.setTextureName("examplemod:ring_overclocking");
        this.setMaxStackSize(1);
        this.setCreativeTab(ExampleMod.tabExampleMod);
        GameRegistry.registerItem(this, "ringOverclocking");
    }

    @Override
    public BaubleType getBaubleType(ItemStack itemstack) {
        return null;
    }

    /**
     * Tells Baubles Expanded to place this item in a slot named "amulet" (adjust if needed).
     */
    public String[] getBaubleTypes(ItemStack itemstack) {
        return new String[] {BaubleExpandedSlots.ringType};
    }

    @Override
    public void onWornTick(ItemStack itemstack, EntityLivingBase entity) {
        if (!(entity instanceof EntityPlayer)) return;
        EntityPlayer player = (EntityPlayer) entity;

        // Remove Slowness
        if (player.isPotionActive(Potion.moveSlowdown)) {
            player.removePotionEffect(Potion.moveSlowdown.id);
        }

        // Add 7% movement speed if not already applied
        IAttributeInstance attr = player.getEntityAttribute(SharedMonsterAttributes.movementSpeed);
        if (attr.getModifier(SPEED_UUID) == null) {
            attr.applyModifier(new AttributeModifier(SPEED_UUID, "Ring of Overclocking Speed Boost", 0.07D, 1));
        }
    }

    @Override
    public void onUnequipped(ItemStack itemstack, EntityLivingBase entity) {
        if (!(entity instanceof EntityPlayer)) return;
        EntityPlayer player = (EntityPlayer) entity;

        // Remove speed boost if present
        IAttributeInstance attr = player.getEntityAttribute(SharedMonsterAttributes.movementSpeed);
        if (attr.getModifier(SPEED_UUID) != null) {
            AttributeModifier mod = attr.getModifier(SPEED_UUID);
            if (mod != null) {
                attr.removeModifier(mod);
            }
        }
    }

    @Override
    public void onEquipped(ItemStack itemstack, EntityLivingBase entity) {}

    @Override
    public boolean canEquip(ItemStack itemstack, EntityLivingBase entity) {
        return true;
    }

    @Override
    public boolean canUnequip(ItemStack itemstack, EntityLivingBase entity) {
        return true;
    }

    @Override
    public void addInformation(ItemStack stack, EntityPlayer player, java.util.List list, boolean advanced) {
        list.add("§7Grants immunity to Slowness");
        list.add("§7Increases movement speed by §a7%");
    }
}
