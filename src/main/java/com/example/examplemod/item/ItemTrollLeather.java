package com.example.examplemod.item;


import com.example.examplemod.enums.EnumTroll;
import com.example.examplemod.packed.ExampleMod;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.item.Item;

public class ItemTrollLeather extends Item {

    public ItemTrollLeather(EnumTroll troll) {
        String name = "troll_leather_" + troll.name().toLowerCase();
        this.setUnlocalizedName(name);
        this.setCreativeTab(ExampleMod.tabExampleMod);
        this.setTextureName("iceandfire" + ":" + name);
        GameRegistry.registerItem(this, name);
    }
}
