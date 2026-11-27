package com.example.examplemod.block;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockCrumblingBedrock extends Block {

    public BlockCrumblingBedrock(int level) {
        super(Material.rock);
        this.setBlockTextureName("examplemod:crumbling_bedrock");
        this.setCreativeTab(CreativeTabs.tabBlock);
        this.setStepSound(soundTypeStone);
        this.setHardness(50.0F+50F * (level - 1)); // High enough to resist weak tools
        this.setResistance(2000.0F); // Strong resistance to explosions
        this.setHarvestLevel("pickaxe", 2+level);
    }

    @Override
    public float getPlayerRelativeBlockHardness(EntityPlayer player, World world, int x, int y, int z) {
        ItemStack held = player.getHeldItem();
        if (held == null) return -1.0F;
        int toolLevel = held.getItem().getHarvestLevel(held, "pickaxe");

        // If tool is not a pickaxe or not strong enough, prevent breaking
        if (toolLevel < 2) {
            return -1.0F; // Unbreakable (no crack animation)
        }

        return super.getPlayerRelativeBlockHardness(player, world, x, y, z);
    }

    @Override
    public boolean canEntityDestroy(IBlockAccess world, int x, int y, int z, net.minecraft.entity.Entity entity) {
        return false; // Prevent Wither, Ender Dragon, etc.
    }
}
