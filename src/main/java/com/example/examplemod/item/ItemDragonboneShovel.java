package com.example.examplemod.item;

import com.example.examplemod.packed.ExampleMod;
import net.minecraft.item.ItemSpade;
import net.minecraft.item.ItemStack;

public class ItemDragonboneShovel extends ItemSpade {
    public ItemDragonboneShovel(ToolMaterial mat) {
        super(mat);
        setUnlocalizedName("dragonbone_shovel");
        setTextureName("examplemod:dragon_shovel");
        setCreativeTab(ExampleMod.tabExampleMod);
    }
    @Override public boolean getIsRepairable(ItemStack t, ItemStack r) {
        return r.getItem() == ExampleMod.dragonBone;
    }
}
