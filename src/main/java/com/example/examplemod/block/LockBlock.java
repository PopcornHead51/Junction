package com.example.examplemod.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockButton;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class LockBlock extends Block {
    public LockBlock() {
        super(Material.rock);
    }


    public boolean onBlockActivated(World world, int posX, int posY, int posZ, EntityPlayer player, int p_149727_6_, float p_149727_7_, float p_149727_8_, float p_149727_9_) {
        int i1 = world.getBlockMetadata(posX, posY, posZ);
        int j1 = i1 & 7;
        int k1 = 8 - (i1 & 8);
        
        if (k1 == 0) {
            return true;
        } else {
            world.setBlockMetadataWithNotify(posX, posY, posZ, j1 + k1, 3);
            world.markBlockRangeForRenderUpdate(posX, posY, posZ, posX, posY, posZ);
            world.playSoundEffect((double) posX + 0.5D, (double) posY + 0.5D, (double) posZ + 0.5D, "random.click", 0.3F, 0.6F);
            this.func_150042_a(world, posX, posY, posZ, j1);
            world.scheduleBlockUpdate(posX, posY, posZ, this, this.tickRate(world));
            return true;
        }
    }

    private void func_150042_a(World p_150042_1_, int p_150042_2_, int p_150042_3_, int p_150042_4_, int p_150042_5_) {
        p_150042_1_.notifyBlocksOfNeighborChange(p_150042_2_, p_150042_3_, p_150042_4_, this);

        if (p_150042_5_ == 1) {
            p_150042_1_.notifyBlocksOfNeighborChange(p_150042_2_ - 1, p_150042_3_, p_150042_4_, this);
        } else if (p_150042_5_ == 2) {
            p_150042_1_.notifyBlocksOfNeighborChange(p_150042_2_ + 1, p_150042_3_, p_150042_4_, this);
        } else if (p_150042_5_ == 3) {
            p_150042_1_.notifyBlocksOfNeighborChange(p_150042_2_, p_150042_3_, p_150042_4_ - 1, this);
        } else if (p_150042_5_ == 4) {
            p_150042_1_.notifyBlocksOfNeighborChange(p_150042_2_, p_150042_3_, p_150042_4_ + 1, this);
        } else {
            p_150042_1_.notifyBlocksOfNeighborChange(p_150042_2_, p_150042_3_ - 1, p_150042_4_, this);
        }
    }

}

