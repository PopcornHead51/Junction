package com.example.examplemod.item;

import com.example.examplemod.packed.ExampleMod;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.player.EntityPlayer;

import java.util.List;

/**
 * Dragon meal — fed to a tamed dragon to advance its age by 1 day.
 * Also restores 20 hunger and heals half max HP.
 *
 * Mirrors I&F IafItemRegistry.dragon_meal (ItemGeneric) with usage handled
 * in EntityDragonBase.interact() checking stack.getItem() == dragon_meal.
 *
 * Recipe (same as I&F): arranged crafting of meat + bone + dye (see RecipeRegistry).
 */
public class ItemDragonMeal extends Item {

    public ItemDragonMeal() {
        setUnlocalizedName("dragon_meal");
        setTextureName("examplemod:dragon_meal");
        setCreativeTab(ExampleMod.tabExampleMod);
        setMaxStackSize(16);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced) {
        list.add("\u00a73Feed to a tamed dragon to help it grow");
        list.add("\u00a77Advances age by 1 day");
    }
}
