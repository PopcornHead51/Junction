package com.example.examplemod.item;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import java.util.List;

/**
 * Fire dragon heart — rare crafting ingredient dropped at the midpoint
 * of the death loot sequence. Port of I&F fire_dragon_heart.
 */
public class ItemFireDragonHeart extends Item {

    public ItemFireDragonHeart() {
        super();
        setUnlocalizedName("fire_dragon_heart");
        setTextureName("examplemod:fire_dragon_heart");
        setCreativeTab(CreativeTabs.tabMisc);
        setMaxStackSize(1);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, net.minecraft.entity.player.EntityPlayer player,
                               List list, boolean advanced) {
        list.add("\u00a74Still burning");
    }
}
