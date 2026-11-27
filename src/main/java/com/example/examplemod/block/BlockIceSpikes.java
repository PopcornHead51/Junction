package com.example.examplemod.block;

import com.example.examplemod.packed.ExampleMod;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

/**
 * 1.7.10 port of I&F BlockIceSpikes (1.12.2).
 *
 * In 1.12, I&F uses the "block/crop" parent model — a plain cross/X shape
 * (two intersecting quads, same as tall grass) rotated by blockstate JSON.
 * There is NO TileEntity, NO tabula model, NO custom TESR.
 *
 * In 1.7.10 the equivalent is RenderBlockCrops (render type 6), which renders
 * two crossed diagonal quads using the block's icon. We get this for free by
 * returning getRenderType() == 6.
 *
 * Direction is stored in metadata (same encoding as our previous version):
 *   0=UP, 1=DOWN, 2=NORTH, 3=SOUTH, 4=WEST, 5=EAST
 * The cross shape is always axis-aligned with the texture; the metadata
 * adjusts the collision/selection AABB only.
 */
public class BlockIceSpikes extends Block {

    public BlockIceSpikes() {
        super(Material.packedIce);
        setBlockName("dragon_ice_spikes");
        setBlockTextureName("examplemod:dragon_ice_spikes");
        setHardness(2.5F);
        setResistance(10.0F);
        setCreativeTab(ExampleMod.tabExampleMod);
        setStepSound(soundTypeGlass);
        setHarvestLevel("pickaxe", 1);
    }

    /** Render type 6 = RenderBlockCrops: two crossed diagonal quads, like tall grass. */
    @Override
    public int getRenderType() { return 6; }

    @Override
    public boolean isOpaqueCube() { return false; }

    @Override
    public boolean renderAsNormalBlock() { return false; }

    @Override
    public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
        if (!(entity instanceof com.example.examplemod.entities.EntityIceDragon)) {
            entity.attackEntityFrom(DamageSource.cactus, 1.0F);
            if (entity instanceof EntityLivingBase
                    && (entity.motionX != 0 || entity.motionZ != 0)) {
                ((EntityLivingBase) entity).knockBack(entity, 0.5F,
                        entity.motionX, entity.motionZ);
            }
        }
    }

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
        setSpikeBounds(world.getBlockMetadata(x, y, z));
    }

    @Override
    public void setBlockBoundsForItemRender() {
        setSpikeBounds(0);
    }

    private void setSpikeBounds(int meta) {
        // Matches I&F 1.12 AABBs exactly (converted from 0-1 doubles)
        final float hi = 0.6875F, lo = 0.3125F, sq0 = 0.0625F, sq1 = 0.9375F;
        switch (meta) {
            case 1: setBlockBounds(sq0, lo,  sq0, sq1, 1.0F, sq1); break; // DOWN
            case 2: setBlockBounds(sq0, sq0, lo,  sq1, sq1, 1.0F); break; // NORTH
            case 3: setBlockBounds(sq0, sq0, 0F,  sq1, sq1, hi);   break; // SOUTH
            case 4: setBlockBounds(lo,  sq0, sq0, 1.0F,sq1, sq1);  break; // WEST
            case 5: setBlockBounds(0F,  sq0, sq0, hi,  sq1, sq1);  break; // EAST
            default: setBlockBounds(sq0, 0F,  sq0, sq1, hi,  sq1); break; // UP
        }
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
        setBlockBoundsBasedOnState(world, x, y, z);
        return super.getCollisionBoundingBoxFromPool(world, x, y, z);
    }

    @Override
    public boolean canPlaceBlockAt(World world, int x, int y, int z) {
        return !world.isAirBlock(x-1,y,z) || !world.isAirBlock(x+1,y,z)
                || !world.isAirBlock(x,y-1,z) || !world.isAirBlock(x,y+1,z)
                || !world.isAirBlock(x,y,z-1) || !world.isAirBlock(x,y,z+1);
    }

    @Override
    public void onNeighborBlockChange(World world, int x, int y, int z, Block neighbor) {
        if (!canPlaceBlockAt(world, x, y, z)) world.setBlockToAir(x, y, z);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister reg) {
        blockIcon = reg.registerIcon("examplemod:dragon_ice_spikes");
    }

    protected net.minecraft.item.Item getDropItem() {
        return net.minecraft.init.Items.snowball;
    }
}