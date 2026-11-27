package com.example.examplemod.item;

import com.example.examplemod.packed.ExampleMod;
import net.minecraft.item.ItemHoe;
import net.minecraft.item.ItemStack;

public class ItemDragonboneHoe extends ItemHoe {
    public ItemDragonboneHoe(ToolMaterial mat) {
        super(mat);
        setUnlocalizedName("dragonbone_hoe");
        setTextureName("examplemod:dragon_hoe");
        setCreativeTab(ExampleMod.tabExampleMod);
    }
    @Override public boolean getIsRepairable(ItemStack t, ItemStack r) {
        return r.getItem() == ExampleMod.dragonBone;
    }
}
