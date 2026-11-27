package com.example.examplemod.block;

import com.example.examplemod.packed.ExampleMod;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.BlockFalling;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;

import java.util.Random;

/** 1.7.10 port of I&F BlockFallingReturningState (frozen gravel). */
public class BlockFrozenGravel extends BlockFalling {

    public BlockFrozenGravel() {
        super();
        setBlockName("frozen_gravel");
        setBlockTextureName("examplemod:frozen_gravel");
        setHardness(0.6F);
        setCreativeTab(ExampleMod.tabExampleMod);
        setStepSound(soundTypeGlass);
        setTickRandomly(true);
    }

    @Override
    public void updateTick(World world, int x, int y, int z, Random rand) {
        super.updateTick(world, x, y, z, rand);
        if (!world.isRemote && (world.getBlockMetadata(x, y, z) & 1) != 0 && rand.nextInt(3) == 0) {
            world.setBlock(x, y, z, Blocks.gravel, 0, 3);
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister reg) {
        blockIcon = reg.registerIcon("examplemod:frozen_gravel");
    }
}
