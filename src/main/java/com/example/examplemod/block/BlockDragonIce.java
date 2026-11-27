package com.example.examplemod.block;

import com.example.examplemod.packed.ExampleMod;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;

/** Dense decorative ice block (I&F BlockGeneric dragon_ice). */
public class BlockDragonIce extends Block {

    public BlockDragonIce() {
        super(Material.packedIce);
        setBlockName("dragon_ice");
        setBlockTextureName("examplemod:dragon_ice");
        setHardness(0.5F);
        setResistance(0.0F);
        setCreativeTab(ExampleMod.tabExampleMod);
        setStepSound(soundTypeGlass);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister reg) {
        blockIcon = reg.registerIcon("examplemod:dragon_ice");
    }
}
