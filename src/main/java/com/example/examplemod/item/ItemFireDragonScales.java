package com.example.examplemod.item;

import com.example.examplemod.packed.ExampleMod;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import java.util.List;

/**
 * Fire dragon scales — one instance per colour variant.
 * Texture name format: examplemod:scales_{color}
 * e.g. examplemod:scales_red, examplemod:scales_green, etc.
 */
public class ItemFireDragonScales extends Item {

    /**
     * @param name     e.g. "dragonscales_red" — used as unlocalized name and registry name
     * @param colorKey e.g. "red" — used to form texture "examplemod:scales_red"
     */
    public ItemFireDragonScales(String name, String colorKey) {
        super();
        setUnlocalizedName(name);
        setTextureName("examplemod:scales_" + colorKey);
        setCreativeTab(ExampleMod.tabExampleMod);
        setMaxStackSize(64);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, net.minecraft.entity.player.EntityPlayer player,
                               List list, boolean advanced) {
        list.add("\u00a74Fire Dragon Scales");
    }
}