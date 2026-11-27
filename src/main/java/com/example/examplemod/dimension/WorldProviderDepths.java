package com.example.examplemod.dimension;

import com.example.examplemod.dimension.worley.WorleyCaveGenerator;
import com.example.examplemod.packed.ExampleMod;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.Entity;
import net.minecraft.util.Vec3;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.BiomeGenSnow;
import net.minecraft.world.biome.WorldChunkManagerHell;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.ChunkProviderFlat;
import net.minecraft.world.gen.MapGenBase;
import net.minecraft.world.gen.MapGenCaves;

import java.util.ArrayList;
import java.util.Arrays;

public class WorldProviderDepths extends WorldProvider {

    MapGenBase caves = new WorleyCaveGenerator();
    //MapGenBase caves = new MapGenCaves();

    private static final ArrayList<BiomeGenBase> allowedBiomes =
            new ArrayList<BiomeGenBase>(Arrays.asList(ExampleMod.biomeCavernDepths,ExampleMod.biomeCrystal,ExampleMod.biomeRedstoneCave,ExampleMod.biomePermafrost,ExampleMod.biomeSpirit));

    BiomeGenBase[] biomes =
            new BiomeGenBase[] {ExampleMod.biomeCavernDepths,ExampleMod.biomeCrystal,ExampleMod.biomeRedstoneCave,ExampleMod.biomePermafrost,ExampleMod.biomeSpirit};

    public WorldProviderDepths(){
        this.hasNoSky = true;

    }

    @Override
    public boolean canRespawnHere() {
        return false; // return true to allow respawning in this dimension
    }


    @Override
    @SideOnly(Side.CLIENT)
    public Vec3 getSkyColor(Entity cameraEntity, float partialTicks) {
        return Vec3.createVectorHelper(0.01D, 0.01D, 0.01D);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public Vec3 getFogColor(float par1, float par2) {
        return Vec3.createVectorHelper(0.01D, 0.01D, 0.01D);
    }


    @Override
    public boolean isSurfaceWorld(){
        return false;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean isSkyColored() {
        return false;
    }

    @Override
    public String getDimensionName() {
        return "The Depths";
    }

    @Override
    protected void registerWorldChunkManager(){
        this.worldChunkMgr = new WorldChunkManagerDepths(this.worldObj,allowedBiomes,biomes);
        this.dimensionId = ExampleMod.dimensionIDDepths;
    }

    public float calculateCelestialAngle(long par1, float par3)
    {
        return 0.0F;
    }


    @Override
    public IChunkProvider createChunkGenerator(){
        return new ChunkProviderMaze(this.worldObj,this.worldObj.getSeed(),true, caves);
    }



}
