package com.example.examplemod.block;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;

/**
 * Dragon bone block — crafted from 9 dragon bones.
 * Port of I&F BlockDragonBone: very hard, blast-resistant.
 */
public class BlockDragonBone extends Block {

    public BlockDragonBone() {
        super(Material.rock);
        setBlockName("dragon_bone_block");
        setBlockTextureName("examplemod:dragon_bone_block");
        setCreativeTab(CreativeTabs.tabBlock);
        setHardness(30.0F);
        setResistance(500.0F);
        setStepSound(Block.soundTypeStone);
        setHarvestLevel("pickaxe", 2);
    }
}
