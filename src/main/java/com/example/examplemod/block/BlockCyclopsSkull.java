package com.example.examplemod.block;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.ITileEntityProvider;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import com.example.examplemod.tileentity.TileEntityCyclopsSkull;

public class BlockCyclopsSkull extends Block implements ITileEntityProvider {

    public BlockCyclopsSkull() {
        // Use a non-solid material if desired (here we use circuits as an example)
        super(Material.circuits);
        // Set a bounding box to roughly match a skull (adjust as needed)
        this.setBlockBounds(0.25F, 0F, 0.25F, 0.75F, 0.5F, 0.75F);
        this.setHardness(1.0F);
        this.setStepSound(soundTypeStone);
        this.setBlockName("cyclopsSkull");
        // Optionally set a texture name (in 1.7.10, texture registration is still used)
        // this.setBlockTextureName("examplemod:cyclops_skull");
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileEntityCyclopsSkull();
    }

    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z,
                                EntityLivingBase placer, ItemStack stack) {
        super.onBlockPlacedBy(world, x, y, z, placer, stack);

        // Get player's yaw (in degrees) and normalize if needed.
        float yaw = placer.rotationYaw;
        yaw = yaw % 360;
        if (yaw < 0) {
            yaw += 360;
        }
        // Option 1: You can convert the yaw into one of four discrete rotations:
        // int rotation = MathHelper.floor_double((yaw * 4.0F / 360.0F) + 0.5D) & 3;
        // Option 2: Store the raw yaw value so the TESR can rotate smoothly.

        TileEntityCyclopsSkull tile = (TileEntityCyclopsSkull) world.getTileEntity(x, y, z);
        if (tile != null) {
            // Store yaw in the tile entity so the renderer knows how to orient the head.
            tile.skullRotation = yaw;
        }
    }
}
