package com.example.examplemod.item;


import com.example.examplemod.enums.EnumTroll;
import com.example.examplemod.packed.ExampleMod;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraft.world.GameRules;
import net.minecraft.world.World;

import java.util.List;

public class ItemTrollWeapon extends ItemSword {

    public EnumTroll.Weapon weapon = EnumTroll.Weapon.AXE;

    public ItemTrollWeapon(EnumTroll.Weapon weapon) {
        super(ExampleMod.trollWeapon);
        this.setUnlocalizedName("iceandfire.troll_weapon." + weapon.name().toLowerCase());
        this.setCreativeTab(ExampleMod.tabExampleMod);
        this.setTextureName(ExampleMod.MODID + ":troll_weapon_" + weapon.name().toLowerCase());
        this.weapon = weapon;
        GameRegistry.registerItem(this,this.getUnlocalizedName().substring(5));
    }

    @Override
    public Multimap<String, AttributeModifier> getItemAttributeModifiers() {
        Multimap<String, AttributeModifier> multimap = HashMultimap.create();
        multimap.put(SharedMonsterAttributes.attackDamage.getAttributeUnlocalizedName(), new AttributeModifier(field_111210_e, "Weapon modifier", 15D, 0));
        return multimap;
    }

//    @Override
//    public boolean onLeftClickEntity(ItemStack stack, EntityPlayer player, Entity entity) {
//        if (!player.worldObj.isRemote) {
//            if (stack.stackTagCompound == null) {
//                stack.stackTagCompound = new net.minecraft.nbt.NBTTagCompound();
//            }
//
//            long lastHit = stack.stackTagCompound.getLong("LastHitTime");
//            long currentTime = player.worldObj.getTotalWorldTime();
//
//            if (currentTime - lastHit < 20) { // 20 ticks = 1 second delay
//                return true; // cancel attack
//            }
//
//            stack.stackTagCompound.setLong("LastHitTime", currentTime);
//        }
//        return false; // allow normal attack
//    }


//    @Override
//    public boolean onEntitySwing(EntityLivingBase entityLiving, ItemStack stack) {
//        if (entityLiving instanceof EntityPlayer) {
//            EntityPlayer player = (EntityPlayer) entityLiving;
//
//            // If the player is mid-swing, cancel double swing
//            if (player.swingProgress > 0.0F) {
//                return true;
//            }
//
//            // Force slower swing
//            player.swingProgressInt = -4; // default is 0, lower value means slower reset
//        }
//        return false;
//    }
//
//    @Override
//    public void onUpdate(ItemStack stack, World world, Entity entity, int itemSlot, boolean isSelected) {
//        if (entity instanceof EntityPlayer && isSelected) {
//            EntityPlayer player = (EntityPlayer) entity;
//
//            // If mid-swing, make it slower by delaying progression
//            if (player.swingProgress > 0.0F && player.swingProgressInt < 5) {
//                player.swingProgressInt--;  // Delay swing reset
//            }
//        }
//    }


    @Override
    public void onUpdate(ItemStack stack, World world, Entity entity, int itemSlot, boolean isSelected) {
        if (!world.isRemote && entity instanceof EntityPlayer && isSelected) {
            EntityPlayer player = (EntityPlayer) entity;

            // Give mining fatigue 1 for 2 seconds (refreshed every tick while selected)
            player.addPotionEffect(new net.minecraft.potion.PotionEffect(net.minecraft.potion.Potion.digSlowdown.id, 10, 4, true));
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced) {
        list.add(EnumChatFormatting.GRAY + StatCollector.translateToLocal("item.iceandfire.legendary_weapon.desc"));
    }
}
