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
import net.minecraft.world.gen.MapGenCaves;

import java.util.ArrayList;
import java.util.Arrays;

public class WorldProviderInferno extends WorldProvider {

    MapGenBase caves = new MapGenCaves();

    private static final ArrayList<BiomeGenBase> allowedBiomes =
            new ArrayList<BiomeGenBase>(Arrays.asList(ExampleMod.biomeCavernInferno,ExampleMod.biomeLava,ExampleMod.biomeRift,ExampleMod.biomeFlooded,ExampleMod.biomeAcidCave));

    BiomeGenBase[] biomes =
            new BiomeGenBase[] {ExampleMod.biomeCavernInferno,ExampleMod.biomeAcidCave,ExampleMod.biomeFlooded,ExampleMod.biomeLava,ExampleMod.biomeRift};

    public WorldProviderInferno(){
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
        return Vec3.createVectorHelper(0.02D, 0.005D, 0.005D);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public Vec3 getFogColor(float par1, float par2) {
        return Vec3.createVectorHelper(0.02D, 0.005D, 0.005D);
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
        return "Inferno";
    }

    @Override
    protected void registerWorldChunkManager(){
        this.worldChunkMgr = new WorldChunkManagerInferno(this.worldObj,allowedBiomes,biomes);
        this.dimensionId = ExampleMod.dimensionIDInferno;
    }


    @Override
    public IChunkProvider createChunkGenerator(){
        return new ChunkProviderMaze(this.worldObj,this.worldObj.getSeed(),false, caves);
    }



}
