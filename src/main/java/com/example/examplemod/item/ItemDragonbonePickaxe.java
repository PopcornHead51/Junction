package com.example.examplemod.item;

import com.example.examplemod.packed.ExampleMod;
import net.minecraft.item.ItemPickaxe;
import net.minecraft.item.ItemStack;

public class ItemDragonbonePickaxe extends ItemPickaxe {
    public ItemDragonbonePickaxe(ToolMaterial mat) {
        super(mat);
        setUnlocalizedName("dragonbone_pickaxe");
        setTextureName("examplemod:dragon_pickaxe");
        setCreativeTab(ExampleMod.tabExampleMod);
    }
    @Override public boolean getIsRepairable(ItemStack t, ItemStack r) {
        return r.getItem() == ExampleMod.dragonBone;
    }
}
