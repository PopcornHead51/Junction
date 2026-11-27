package com.example.examplemod.item;

import net.minecraft.entity.Entity;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;

public class ItemSheepDisguise extends ItemArmor {

    public ItemSheepDisguise(ArmorMaterial material, int renderIndex, int armorType) {
        super(material, renderIndex, armorType);
    }

    // Override this method so that the armor renderer uses the correct custom texture.
    // The method selects layer 2 for leggings, and layer 1 for the other armor pieces.
    @Override
    public String getArmorTexture(ItemStack stack, Entity entity, int slot, String type) {
        return "examplemod:textures/armor/sheep_disguise_layer_" + (this.armorType == 2 ? "2" : "1") + ".png";
    }
}
