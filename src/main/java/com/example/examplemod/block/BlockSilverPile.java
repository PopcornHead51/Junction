package com.example.examplemod.block;

import com.example.examplemod.packed.ExampleMod;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

/**
 * 1.7.10 port of I&F BlockSilverPile.
 * Ice dragon equivalent of BlockGoldPile — uses silver/iron ingots.
 * Metadata 0-7 = 1-8 layers (same as BlockGoldPile).
 */
public class BlockSilverPile extends Block {

    public BlockSilverPile() {
        super(Material.iron);
        setBlockName("silverpile");
        setBlockTextureName("examplemod:silverpile");
        setHardness(0.3F);
        setResistance(2.3F);
        setCreativeTab(ExampleMod.tabExampleMod);
        setStepSound(soundTypeMetal);
    }

    @Override
    public boolean isOpaqueCube() { return false; }
    @Override
    public boolean renderAsNormalBlock() { return false; }

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
        int layers = world.getBlockMetadata(x, y, z) + 1;
        float f = (float) layers / 8F;
        setBlockBounds(0F, 0F, 0F, 1F, f, 1F);
    }

    @Override
    public void setBlockBoundsForItemRender() {
        setBlockBounds(0F, 0F, 0F, 1F, 0.125F, 1F);
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
        setBlockBoundsBasedOnState(world, x, y, z);
        return super.getCollisionBoundingBoxFromPool(world, x, y, z);
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z,
                                    EntityPlayer player, int side, float fx, float fy, float fz) {
        if (!world.isRemote) {
            ItemStack held = player.getHeldItem();
            if (held != null && held.getItem() == net.minecraft.init.Items.iron_ingot) {
                int meta = world.getBlockMetadata(x, y, z);
                if (meta < 7) {
                    world.setBlockMetadataWithNotify(x, y, z, meta + 1, 3);
                    if (!player.capabilities.isCreativeMode) held.stackSize--;
                    return true;
                }
            }
        }
        return false;
    }

    protected Item getDropItem() {
        return net.minecraft.init.Items.iron_ingot;
    }

    public int quantityDropped(java.util.Random rand) {
        return 1 + rand.nextInt(3);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister reg) {
        blockIcon = reg.registerIcon("examplemod:silverpile");
    }
}