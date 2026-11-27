package com.example.examplemod.World;

import com.example.examplemod.entities.EntityLightningDragon;
import com.example.examplemod.packed.ExampleMod;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenerator;
import java.util.Random;

/** Mirrors WorldGenFireDragonRoost but uses crackled blocks, no gold pile. */
public class WorldGenLightningDragonRoost extends WorldGenerator {

    @Override
    public boolean generate(World world, Random rand, int posX, int posY, int posZ) {
        boolean isMale = rand.nextBoolean();
        int radius = 12 + rand.nextInt(8);

        // Pass 1: crackle the surface
        int j = radius, k = 2, l = radius;
        float f = (j+k+l)*0.333F+0.5F;
        for (int bx=posX-j;bx<=posX+j;bx++)
            for (int by=posY-k;by<=posY+k;by++)
                for (int bz=posZ-l;bz<=posZ+l;bz++) {
                    int yAdd = by - posY;
                    if (distSq(bx,by,bz,posX,posY,posZ) <= f*f
                            && yAdd < 2+rand.nextInt(k)
                            && !world.isAirBlock(bx,by-1,bz)
                            && world.getBlock(bx,by,bz).getMaterial() == Material.grass)
                        world.setBlock(bx, by, bz, ExampleMod.blockCrackledGrass, 1, 2);
                }
        for (int bx=posX-j;bx<=posX+j;bx++)
            for (int by=posY-k;by<=posY+k;by++)
                for (int bz=posZ-l;bz<=posZ+l;bz++)
                    if (world.getBlock(bx,by,bz)==ExampleMod.blockCrackledGrass
                            && !world.isAirBlock(bx,by+1,bz))
                        world.setBlock(bx, by, bz, ExampleMod.blockCrackledDirt, 1, 2);

        // Pass 2: rubble fill
        {int jj=radius,kk=radius/5,ll=radius; float ff=(jj+kk+ll)*0.333F+0.5F;
        for (int bx=posX-jj;bx<=posX+jj;bx++)
            for (int by=posY-kk;by<=posY;by++)
                for (int bz=posZ-ll;bz<=posZ+ll;bz++) {
                    double d=distSq(bx,by,bz,posX,posY,posZ);
                    if (d<ff*ff) world.setBlock(bx,by,bz,rand.nextBoolean()
                            ? ExampleMod.blockCrackledDirt : ExampleMod.blockCrackledCobblestone, 1, 2);
                    else if (d==ff*ff) world.setBlock(bx,by,bz, ExampleMod.blockCrackledCobblestone, 1, 2);
                }}

        // Pass 3: clear air bowl
        {int jj=radius-2,kk=2,ll=radius-2; float ff=(jj+kk+ll)*0.333F+0.5F;
        for (int bx=posX-jj;bx<=posX+jj;bx++)
            for (int by=posY-kk+2;by<=posY+kk;by++)
                for (int bz=posZ-ll;bz<=posZ+ll;bz++)
                    if (distSq(bx,by,bz,posX,posY,posZ)<=ff*ff)
                        world.setBlock(bx,by,bz,Blocks.air,0,2);}

        // Chest
        if (rand.nextInt(3) == 0) {
            int sy = world.getTopSolidOrLiquidBlock(posX, posZ) + 1;
            world.setBlock(posX, sy, posZ, Blocks.chest, 0, 2);
            TileEntityChest chest = (TileEntityChest) world.getTileEntity(posX, sy, posZ);
            if (chest != null) {
                if (rand.nextInt(4)==0) chest.setInventorySlotContents(0, new ItemStack(ExampleMod.lightningdragonScales,  1+rand.nextInt(6)));
                if (rand.nextInt(5)==0) chest.setInventorySlotContents(1, new ItemStack(Items.gold_ingot,   3+rand.nextInt(8)));
                if (rand.nextInt(6)==0) chest.setInventorySlotContents(2, new ItemStack(ExampleMod.dragonBone, 1+rand.nextInt(4)));
                if (rand.nextInt(8)==0) chest.setInventorySlotContents(3, new ItemStack(Items.diamond,        1+rand.nextInt(2)));
            }
        }

        // Spawn dead lightning dragon as a decorative skeleton — mirrors I&F WorldGenLightningDragonRoosts
        EntityLightningDragon dragon = new EntityLightningDragon(world);
        dragon.setGender(isMale);
        dragon.growDragon(40 + radius);
        dragon.setAgingDisabled(true);
        dragon.setHealth(dragon.getMaxHealth());
        dragon.setVariant(rand.nextInt(4));
        dragon.setPositionAndRotation(posX+0.5,
                world.getTopSolidOrLiquidBlock(posX,posZ)+1.5,
                posZ+0.5, rand.nextFloat()*360F, 0F);
        dragon.homePos = new int[]{posX, posY, posZ};
        dragon.hasHomePosition = true;
        dragon.setHunger(50);
        if (!world.isRemote) world.spawnEntityInWorld(dragon);
        return true;
    }

    private static double distSq(int x,int y,int z,int cx,int cy,int cz) {
        double dx=x-cx,dy=y-cy,dz=z-cz; return dx*dx+dy*dy+dz*dz;
    }
}
