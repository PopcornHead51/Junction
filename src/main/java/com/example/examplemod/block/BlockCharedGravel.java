package com.example.examplemod.block;

import com.example.examplemod.packed.ExampleMod;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.BlockFalling;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;

import java.util.Random;

/**
 * 1.7.10 port of I&F BlockFallingReturningState (chared gravel).
 * Falling block that may revert to vanilla gravel (meta 1).
 */
public class BlockCharedGravel extends BlockFalling {

    public BlockCharedGravel() {
        super();
        setBlockName("chared_gravel");
        setBlockTextureName("examplemod:chared_gravel");
        setHardness(0.6F);
        setResistance(0F);
        setCreativeTab(ExampleMod.tabExampleMod);
        setStepSound(soundTypeGravel);
        setTickRandomly(true);
    }

    @Override
    public void updateTick(World world, int x, int y, int z, Random rand) {
        super.updateTick(world, x, y, z, rand); // handles falling
        if (!world.isRemote) {
            int meta = world.getBlockMetadata(x, y, z);
            if ((meta & 1) != 0 && rand.nextInt(3) == 0) {
                world.setBlock(x, y, z, Blocks.gravel, 0, 3);
            }
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister reg) {
        blockIcon = reg.registerIcon("examplemod:chared_gravel");
    }
}
