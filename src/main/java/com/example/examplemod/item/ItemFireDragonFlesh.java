package com.example.examplemod.item;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import java.util.List;

/**
 * Fire dragon flesh — food that sets the consumer on fire.
 * Port of I&F ItemDragonFlesh(dragonType=0): 8 food points, 0.8 saturation.
 */
public class ItemFireDragonFlesh extends ItemFood {

    public ItemFireDragonFlesh() {
        super(8, 0.8F, true);   // 8 hunger, 0.8 saturation, meat=true
        setUnlocalizedName("fire_dragon_flesh");
        setTextureName("examplemod:fire_dragon_meat");
        setCreativeTab(CreativeTabs.tabFood);
        setMaxStackSize(64);
    }

    @Override
    protected void onFoodEaten(ItemStack stack, World world, EntityPlayer player) {
        if (!world.isRemote) {
            player.setFire(5);  // I&F: dragonType==0 sets player on fire for 5 seconds
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced) {
        list.add("\u00a74Dangerously hot");
    }
}