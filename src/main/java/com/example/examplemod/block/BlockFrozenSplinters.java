package com.example.examplemod.block;

import com.example.examplemod.packed.ExampleMod;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;

/** Simple ice-encased wood block (I&F BlockGeneric frozen_splinters). */
public class BlockFrozenSplinters extends Block {

    public BlockFrozenSplinters() {
        super(Material.wood);
        setBlockName("frozen_splinters");
        setBlockTextureName("examplemod:frozen_splinters");
        setHardness(2.0F);
        setResistance(10.0F);
        setCreativeTab(ExampleMod.tabExampleMod);
        setStepSound(soundTypeGlass);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister reg) {
        blockIcon = reg.registerIcon("examplemod:frozen_splinters");
    }
}
