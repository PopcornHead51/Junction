package com.example.examplemod.block;

import com.example.examplemod.packed.ExampleMod;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import java.util.Random;

public class BlockFrozenGround extends Block {
    private final Block returnBlock;
    private final int   returnMeta;
    private final boolean isGrass;

    @SideOnly(Side.CLIENT) private IIcon iconTop;
    @SideOnly(Side.CLIENT) private IIcon iconSide;

    public BlockFrozenGround(Material material, String name, Block returnBlock, int returnMeta,
                             float hardness, float resistance) {
        super(material);
        this.returnBlock = returnBlock;
        this.returnMeta  = returnMeta;
        this.isGrass     = name.contains("grass");
        setBlockName(name);
        setHardness(hardness);
        setResistance(resistance);
        setCreativeTab(ExampleMod.tabExampleMod);
        setTickRandomly(true);
        setStepSound(soundTypeGlass);
    }

    @Override
    public void updateTick(World world, int x, int y, int z, Random rand) {
        if (!world.isRemote && (world.getBlockMetadata(x, y, z) & 1) != 0 && rand.nextInt(3) == 0)
            world.setBlock(x, y, z, returnBlock, returnMeta, 3);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister reg) {
        String name = getUnlocalizedName().substring(5);
        if (isGrass) {
            iconTop   = reg.registerIcon("examplemod:" + name + "_top");
            iconSide  = reg.registerIcon("examplemod:" + name + "_side");
            blockIcon = reg.registerIcon("minecraft:dirt");
        } else {
            blockIcon = reg.registerIcon("examplemod:" + name);
            iconTop  = blockIcon;
            iconSide = blockIcon;
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        if (!isGrass) return blockIcon;
        if (side == 1) return iconTop;
        if (side == 0) return blockIcon;
        return iconSide;
    }
}