package com.example.examplemod.item;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import java.util.List;

/**
 * Fire dragon blood — alchemy ingredient, port of I&F fire_dragon_blood.
 * Drops when a player right-clicks the corpse during the death loot sequence.
 */
public class ItemFireDragonBlood extends Item {

    public ItemFireDragonBlood() {
        super();
        setUnlocalizedName("fire_dragon_blood");
        setTextureName("examplemod:fire_dragon_blood");
        setCreativeTab(CreativeTabs.tabMisc);
        setMaxStackSize(16);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, net.minecraft.entity.player.EntityPlayer player,
                               List list, boolean advanced) {
        list.add("\u00a74Scalding hot");
    }
}
