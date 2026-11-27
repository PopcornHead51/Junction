package com.example.examplemod.enums;


import com.example.examplemod.item.ItemMobSkull;
import com.example.examplemod.packed.ExampleMod;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.item.Item;

public enum EnumSkullType {
    //HIPPOGRYPH,
    CYCLOPS,
    //COCKATRICE,
    //STYMPHALIAN,
    TROLL,
    //AMPHITHERE,
    //SEASERPENT,
    HYDRA;

    public String itemResourceName;
    public Item skull_item;

    EnumSkullType() {
        // Build the resource name by converting the enum name to lowercase and appending _skull.
        itemResourceName = this.name().toLowerCase() + "_skull";
    }

    public static void initItems() {
        for (EnumSkullType skull : EnumSkullType.values()) {
            // Instantiate the item with the current skull type.
            skull.skull_item = new ItemMobSkull(skull);
            skull.skull_item.setTextureName("examplemod:"  + skull.itemResourceName);
            // Register the item with a unique name composed of your mod ID and the skull's resource name.
            GameRegistry.registerItem(skull.skull_item, "examplemod:"  + skull.itemResourceName);
        }
    }
}
