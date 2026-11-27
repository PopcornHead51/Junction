package com.example.examplemod.item.expArmory;

import ckathode.weaponmod.BalkonsWeaponMod;
import com.mr208.ExpandedArmory.WeaponCollection;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.ShapedOreRecipe;

public class CreateRecipesEasy {
    public static void createWeaponRecipes(WeaponCollection weapons, Object stickItem, Object materialItem) {
        if (BalkonsWeaponMod.instance.modConfig.isEnabled("battleaxe") && weapons.battleaxe != null) {
            GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(weapons.battleaxe), new Object[]{"###", "#X#", " X ", 'X', stickItem, '#', materialItem}));
        }

        if (BalkonsWeaponMod.instance.modConfig.isEnabled("boomerang") && weapons.boomerang != null) {
            GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(weapons.boomerang), new Object[]{"XX#", "  X", "  X", 'X', "plankWood", '#', materialItem}));
        }

        if (BalkonsWeaponMod.instance.modConfig.isEnabled("flail") && weapons.flail != null) {
            GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(weapons.flail), new Object[]{"  O", " XO", "X #", 'X', stickItem, 'O', Items.string, '#', materialItem}));
        }

        if (BalkonsWeaponMod.instance.modConfig.isEnabled("halberd") && weapons.halberd != null) {
            GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(weapons.halberd), new Object[]{" ##", " X#", "X  ", 'X', stickItem, '#', materialItem}));
        }

        if (BalkonsWeaponMod.instance.modConfig.isEnabled("katana") && weapons.katana != null) {
            GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(weapons.katana), new Object[]{"  #", " # ", "X  ", 'X', stickItem, '#', materialItem}));
        }

        if (BalkonsWeaponMod.instance.modConfig.isEnabled("knife") && weapons.knife != null) {
            GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(weapons.knife), new Object[]{"#X", 'X', stickItem, '#', materialItem}));
            GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(weapons.knife), new Object[]{"#", "X", 'X', stickItem, '#', materialItem}));
            if (BalkonsWeaponMod.instance.modConfig.isEnabled("musket") && weapons.musketWithBayonet != null) {
                GameRegistry.addShapelessRecipe(new ItemStack(weapons.musketWithBayonet), new Object[]{weapons.knife, BalkonsWeaponMod.musket});
            }
        }

        if (BalkonsWeaponMod.instance.modConfig.isEnabled("spear") && weapons.spear != null) {
            GameRegistry.addRecipe(new ShapedOreRecipe(weapons.spear, new Object[]{"  #", " X ", "X  ", 'X', stickItem, '#', materialItem}));
        }

        if (BalkonsWeaponMod.instance.modConfig.isEnabled("warhammer") && weapons.warhammer != null) {
            GameRegistry.addRecipe(new ShapedOreRecipe(weapons.warhammer, new Object[]{"#X#", "#X#", " X ", 'X', stickItem, '#', materialItem}));
        }

    }

}
