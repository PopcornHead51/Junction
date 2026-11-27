package com.example.examplemod.item;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;

/**
 * Dragon bone — crafting material for bone tools and dragon bone blocks.
 * Port of I&F ItemDragonBone. Shared across all dragon types.
 */
public class ItemDragonBone extends Item {

    public ItemDragonBone() {
        super();
        setUnlocalizedName("dragon_bone");
        setTextureName("examplemod:dragonbone");
        setCreativeTab(CreativeTabs.tabMisc);
        setMaxStackSize(64);
    }
}
