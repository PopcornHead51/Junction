package com.example.examplemod.World;

import com.example.examplemod.entities.EntityLightningDragon;
import com.example.examplemod.packed.ExampleMod;
import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenerator;
import java.util.*;

/** Mirrors WorldGenFireDragonDen but uses crackled blocks. */
public class WorldGenLightningDragonDen extends WorldGenerator {
    @Override
    public boolean generate(World world, Random rand, int posX, int posY, int posZ) {
        boolean isMale = rand.nextBoolean();
        int dragonAge = 75 + rand.nextInt(50);
        int radius = (int)(dragonAge*0.2F)+rand.nextInt(8);
        List<int[]> spheres = new ArrayList<>();
        createShell(world, rand, posX, posY, posZ, radius, spheres);
        int[][] dirs = {{1,0},{-1,0},{0,1},{0,-1}};
        for (int i = 0; i < 3+rand.nextInt(2); i++) {
            int[] dir = dirs[rand.nextInt(dirs.length)];
            createShell(world, rand, posX+dir[0]*(radius-2), posY,
                    posZ+dir[1]*(radius-2), 2*(radius/3)+rand.nextInt(8), spheres);
        }
        for (int[] sphere : spheres) {
            hollowOut(world, rand, sphere[0],sphere[1],sphere[2],sphere[3]-2);
            decorate(world, rand, sphere[0],sphere[1],sphere[2],sphere[3]+2, isMale);
        }
        EntityLightningDragon dragon = new EntityLightningDragon(world);
        dragon.setGender(isMale);
        dragon.growDragon(dragonAge);
        dragon.setAgingDisabled(true);
        dragon.setHealth(dragon.getMaxHealth());
        dragon.setVariant(rand.nextInt(4));
        dragon.setPositionAndRotation(posX+0.5,posY+0.5,posZ+0.5,rand.nextFloat()*360F,0F);
        dragon.setSleeping(true);
        dragon.homePos = new int[]{posX,posY,posZ};
        dragon.hasHomePosition = true;
        dragon.setHunger(50);
        if (!world.isRemote) world.spawnEntityInWorld(dragon);
        return true;
    }

    private void createShell(World world, Random rand, int cx, int cy, int cz,
                               int radius, List<int[]> spheres) {
        int j=radius,k=radius/2,l=radius;
        float f=(j+k+l)*0.333F+0.5F;
        for (int bx=cx-j;bx<=cx+j;bx++)
            for (int by=cy-k;by<=cy+k;by++)
                for (int bz=cz-l;bz<=cz+l;bz++) {
                    if (distSq(bx,by,bz,cx,cy,cz)>f*f) continue;
                    Block here = world.getBlock(bx,by,bz);
                    if (here instanceof BlockContainer || here.getBlockHardness(world,bx,by,bz)<0) continue;
                    world.setBlock(bx,by,bz, rand.nextBoolean()
                            ? ExampleMod.blockCrackledCobblestone
                            : ExampleMod.blockCrackledStone, 1, 2);
                }
        spheres.add(new int[]{cx,cy,cz,radius});
    }

    private void hollowOut(World world, Random rand, int cx, int cy, int cz, int radius) {
        int j=radius,k=radius/2,l=radius;
        float f=(j+k+l)*0.333F+0.5F;
        for (int bx=cx-j;bx<=cx+j;bx++)
            for (int by=cy-k;by<=cy+k;by++)
                for (int bz=cz-l;bz<=cz+l;bz++) {
                    float fuzz = MathHelper.clamp_float(rand.nextFloat(),0.75F,1.0F);
                    if (distSq(bx,by,bz,cx,cy,cz)<=f*f*fuzz)
                        if (!(world.getBlock(bx,by,bz) instanceof BlockContainer))
                            world.setBlock(bx,by,bz,Blocks.air,0,2);
                }
    }

    private void decorate(World world, Random rand, int cx, int cy, int cz,
                           int radius, boolean isMale) {
        int j=radius,k=radius/2,l=radius;
        float f=(j+k+l)*0.333F+0.5F;
        for (int bx=cx-j;bx<=cx+j;bx++)
            for (int by=cy-k;by<=cy+k/2;by++)
                for (int bz=cz-l;bz<=cz+l;bz++) {
                    if (distSq(bx,by,bz,cx,cy,cz)>f*f) continue;
                    if (world.getBlock(bx,by-1,bz).getMaterial()==Material.rock
                            && world.isAirBlock(bx,by,bz)
                            && rand.nextInt(isMale?40:70)==0) {
                        world.setBlock(bx,by,bz,Blocks.chest,0,2);
                        TileEntityChest c=(TileEntityChest)world.getTileEntity(bx,by,bz);
                        if (c!=null) {
                            if(rand.nextInt(4)==0) c.setInventorySlotContents(0,new ItemStack(ExampleMod.lightningdragonScales,2+rand.nextInt(8)));
                            if(rand.nextInt(5)==0) c.setInventorySlotContents(1,new ItemStack(Items.gold_ingot,4+rand.nextInt(12)));
                            if(rand.nextInt(6)==0) c.setInventorySlotContents(2,new ItemStack(Items.diamond,1+rand.nextInt(3)));
                            if(rand.nextInt(8)==0) c.setInventorySlotContents(3,new ItemStack(ExampleMod.dragonBone,1+rand.nextInt(4)));
                        }
                    }
                }
    }

    private static double distSq(int x,int y,int z,int cx,int cy,int cz) {
        double dx=x-cx,dy=y-cy,dz=z-cz; return dx*dx+dy*dy+dz*dz;
    }
}
