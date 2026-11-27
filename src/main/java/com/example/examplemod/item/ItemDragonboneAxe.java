package com.example.examplemod.item;

import com.example.examplemod.packed.ExampleMod;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemStack;

public class ItemDragonboneAxe extends ItemAxe {
    public ItemDragonboneAxe(ToolMaterial mat) {
        super(mat);
        setUnlocalizedName("dragonbone_axe");
        setTextureName("examplemod:dragon_axe");
        setCreativeTab(ExampleMod.tabExampleMod);
    }
    @Override public boolean getIsRepairable(ItemStack t, ItemStack r) {
        return r.getItem() == ExampleMod.dragonBone;
    }
}
