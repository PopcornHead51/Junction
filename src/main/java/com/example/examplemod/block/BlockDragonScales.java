package com.example.examplemod.block;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import java.util.List;

/**
 * Dragon scale decorative block — one instance per color variant per dragon type.
 *
 * Mirrors I&F BlockDragonScales. Hardness 30, resistance 500 (same as dragon bone).
 * Fire-immune (setBlockUnbreakable is not set — it just has very high hardness).
 *
 * dragonType: "fire", "ice", "lightning"
 * variant:    color string e.g. "red", "green", "bronze", "gray",
 *             "blue", "white", "sapphire", "silver",
 *             "electric", "amethyst", "copper", "black"
 *
 * Texture name: examplemod:dragonscales_{dragonType}_{variant}
 * e.g. dragonscales_fire_red, dragonscales_ice_blue, dragonscales_lightning_electric
 */
public class BlockDragonScales extends Block {

    public final String dragonType;
    public final String variant;

    public BlockDragonScales(String dragonType, String variant) {
        super(Material.rock);
        this.dragonType = dragonType;
        this.variant    = variant;
        String name = "dragonscales_" + "_" + variant;
        setBlockName(name);
        setBlockTextureName("examplemod:" + name);
        setCreativeTab(CreativeTabs.tabBlock);
        setHardness(30.0F);
        setResistance(500.0F);
        setStepSound(Block.soundTypeMetal);
        setHarvestLevel("pickaxe", 2);
    }

    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced) {
        switch (dragonType) {
            case "fire":      list.add("\u00a74Fire Dragon Scale Block");      break;
            case "ice":       list.add("\u00a7bIce Dragon Scale Block");       break;
            case "lightning": list.add("\u00a7eLightning Dragon Scale Block"); break;
        }
    }
}