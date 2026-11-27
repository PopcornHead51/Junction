package com.example.examplemod.dimension;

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

import java.util.ArrayList;
import java.util.Arrays;

public class WorldProviderVoid extends WorldProvider {

    MapGenBase caves = new MapGenGregCaves();

    private static final ArrayList<BiomeGenBase> allowedBiomes =
            new ArrayList<BiomeGenBase>(Arrays.asList(ExampleMod.biomeCavern,ExampleMod.biomeLushCave,ExampleMod.biomeDesertCave,ExampleMod.biomeMushroomCave));
    BiomeGenBase[] biomes =
            new BiomeGenBase[] {ExampleMod.biomeCavern,ExampleMod.biomeLushCave,ExampleMod.biomeDesertCave,ExampleMod.biomeMushroomCave};

    public WorldProviderVoid(){
        this.hasNoSky = true;

    }

    @Override
    public boolean canRespawnHere() {
        return false; // return true to allow respawning in this dimension
    }

    public float calculateCelestialAngle(long par1, float par3)
    {
        return 0.0F;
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
        return "Void Dimension";
    }

    @Override
    protected void registerWorldChunkManager(){
        this.worldChunkMgr = new   WorldChunkManagerErebus(this.worldObj,allowedBiomes,biomes);
        this.dimensionId = ExampleMod.dimensionIDVoid;
    }


    @Override
    public IChunkProvider createChunkGenerator(){
        return new ChunkProviderMaze(this.worldObj,this.worldObj.getSeed(),true, caves);
    }



}
