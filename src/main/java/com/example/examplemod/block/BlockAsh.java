package com.example.examplemod.block;

import com.example.examplemod.packed.ExampleMod;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.BlockFalling;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;

/**
 * 1.7.10 port of I&F BlockFallingGeneric (ash block).
 * Simple grey falling block, like sand/gravel but grey.
 */
public class BlockAsh extends BlockFalling {

    public BlockAsh() {
        super(Material.sand);
        setBlockName("ash");
        setBlockTextureName("examplemod:ash");
        setHardness(0.5F);
        setResistance(0F);
        setCreativeTab(ExampleMod.tabExampleMod);
        setStepSound(soundTypeSand);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister reg) {
        blockIcon = reg.registerIcon("examplemod:ash");
    }
}
