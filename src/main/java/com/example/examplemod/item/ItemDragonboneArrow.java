package com.example.examplemod.item;

import com.example.examplemod.packed.ExampleMod;
import net.minecraft.item.Item;

public class ItemDragonboneArrow extends Item {
    public ItemDragonboneArrow() {
        setUnlocalizedName("dragonbone_arrow");
        setTextureName("examplemod:dragonbone_arrow");
        setCreativeTab(ExampleMod.tabExampleMod);
        setMaxStackSize(64);
    }
}
