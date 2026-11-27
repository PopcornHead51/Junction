package com.example.examplemod.block;

import com.example.examplemod.packed.ExampleMod;
import net.minecraft.block.BlockFalling;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import java.util.Random;

public class BlockCrackledGravel extends BlockFalling {
    public BlockCrackledGravel() {
        super();
        setBlockName("crackled_gravel");
        setBlockTextureName("examplemod:crackled_gravel");
        setHardness(0.6F);
        setCreativeTab(ExampleMod.tabExampleMod);
        setStepSound(soundTypeGravel);
        setTickRandomly(true);
    }
    @Override
    public void updateTick(World world, int x, int y, int z, Random rand) {
        super.updateTick(world, x, y, z, rand);
        if (!world.isRemote && (world.getBlockMetadata(x, y, z) & 1) != 0 && rand.nextInt(3) == 0)
            world.setBlock(x, y, z, Blocks.gravel, 0, 3);
    }
}
