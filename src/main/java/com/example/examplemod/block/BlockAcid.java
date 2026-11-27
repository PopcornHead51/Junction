package com.example.examplemod.block;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.MaterialLiquid;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;
import net.minecraftforge.fluids.BlockFluidClassic;
import net.minecraftforge.fluids.Fluid;

import java.util.Random;

public class BlockAcid extends BlockFluidClassic {

    @SideOnly(Side.CLIENT)
    protected IIcon stillIcon;
    @SideOnly(Side.CLIENT)
    protected IIcon flowingIcon;

    // Custom liquid material (no fire)
    public static class MaterialAcid extends MaterialLiquid {
        public MaterialAcid() {
            super(MapColor.greenColor);
            this.setNoPushMobility();
        }
    }

    public BlockAcid(Fluid fluid) {
        super(fluid, new MaterialAcid());
        this.setLightLevel(0.6F); // faint glow
        this.setTickRandomly(true);
        this.quantaPerBlock = 8;
    }



    @Override
    public boolean displaceIfPossible(World world, int x, int y, int z) {
        if (world.getBlock(x, y, z).getMaterial().isLiquid()) return false;
        return super.displaceIfPossible(world, x, y, z);
    }

    /** Apply effects & slow movement while inside */
    @Override
    public void onEntityCollidedWithBlock(World world, int x, int y, int z, Entity entity) {
        if (!world.isRemote) {
            if (entity instanceof EntityPlayer) {
                EntityPlayer player = (EntityPlayer) entity;
                player.addPotionEffect(new PotionEffect(Potion.poison.id, 40, 1, true));
                player.addPotionEffect(new PotionEffect(Potion.wither.id, 40, 0, true));
            }
        }
        // Slows motion like lava
        entity.motionX *= 0.4D;
        entity.motionZ *= 0.4D;
        entity.motionY *= 0.9D;
    }

    /** Visuals + sounds */
    @SideOnly(Side.CLIENT)
    @Override
    public void randomDisplayTick(World world, int x, int y, int z, Random rand) {
        super.randomDisplayTick(world, x, y, z, rand);

        // Passive bubbling sound (like lava)
        if (rand.nextInt(100) == 0) {
            world.playSound(x + 0.5D, y + 0.5D, z + 0.5D,
                    "liquid.lava", 0.5F + rand.nextFloat() * 0.2F,
                    0.8F + rand.nextFloat() * 0.4F, false);
        }

        // Steam + hiss when near water
        if (isTouchingWater(world, x, y, z)) {
            for (int i = 0; i < 4; i++) {
                world.spawnParticle("cloud",
                        x + rand.nextDouble(),
                        y + 1.0D,
                        z + rand.nextDouble(),
                        0.0D, 0.05D, 0.0D);
            }

            if (rand.nextInt(5) == 0) { // not constant, sometimes hiss
                world.playSound(x + 0.5D, y + 0.5D, z + 0.5D,
                        "random.fizz", 0.5F + rand.nextFloat() * 0.3F,
                        0.7F + rand.nextFloat() * 0.3F, false);
            }
        }
    }

    private boolean isTouchingWater(World world, int x, int y, int z) {
        return world.getBlock(x + 1, y, z) == Blocks.water
                || world.getBlock(x - 1, y, z) == Blocks.water
                || world.getBlock(x, y + 1, z) == Blocks.water
                || world.getBlock(x, y - 1, z) == Blocks.water
                || world.getBlock(x, y, z + 1) == Blocks.water
                || world.getBlock(x, y, z - 1) == Blocks.water;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public void registerBlockIcons(IIconRegister register) {
        this.stillIcon = register.registerIcon("examplemod:venenium_still");
        this.flowingIcon = register.registerIcon("examplemod:venenium_flow");
        this.getFluid().setIcons(stillIcon, flowingIcon);
    }


    @SideOnly(Side.CLIENT)
    @Override
    public IIcon getIcon(int side, int meta) {
        return side <= 1 ? stillIcon : flowingIcon;
    }

}
