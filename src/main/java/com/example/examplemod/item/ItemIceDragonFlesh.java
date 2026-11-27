package com.example.examplemod.item;

import com.example.examplemod.packed.ExampleMod;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.World;

import java.util.List;

/**
 * Ice dragon flesh — food that applies Slowness and Weakness.
 * Mirrors I&F ItemDragonFlesh(dragonType=1).
 */
public class ItemIceDragonFlesh extends ItemFood {

    public ItemIceDragonFlesh() {
        super(8, 0.8F, true);
        setUnlocalizedName("ice_dragon_flesh");
        setTextureName("examplemod:ice_dragon_meat");
        setCreativeTab(ExampleMod.tabExampleMod);
    }

    @Override
    protected void onFoodEaten(ItemStack stack, World world, EntityPlayer player) {
        if (!world.isRemote) {
            player.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 200, 0));
            player.addPotionEffect(new PotionEffect(Potion.weakness.id,      200, 0));
        }
    }

    @Override @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack s, EntityPlayer p, List l, boolean b) {
        l.add("Ice Dragon Flesh");
    }
}