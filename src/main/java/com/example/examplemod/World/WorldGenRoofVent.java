package com.example.examplemod.World;

import com.example.examplemod.packed.ExampleMod;
import cpw.mods.fml.common.IWorldGenerator;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;

import java.util.Random;

public class WorldGenRoofVent implements IWorldGenerator {

    private final StructureBedrockVentUpsideDown vent = new StructureBedrockVentUpsideDown();

    // Controls spacing: 8 = one vent every 8 chunks (128 blocks)
    private static final int SPACING = WorldGenBedrockVent.SPACING;

    @Override
    public void generate(Random rand, int chunkX, int chunkZ, World world,
                         IChunkProvider chunkGenerator, IChunkProvider chunkProvider) {
        if (world.provider.dimensionId != ExampleMod.dimensionIDDepths
                && world.provider.dimensionId != ExampleMod.dimensionIDVoid
                && world.provider.dimensionId != ExampleMod.dimensionIDAbyss
                && world.provider.dimensionId != ExampleMod.dimensionIDInferno) return;

        // Align to a consistent grid
        int alignedChunkX = chunkX - (chunkX % SPACING);
        int alignedChunkZ = chunkZ - (chunkZ % SPACING);

        if (chunkX == alignedChunkX && chunkZ == alignedChunkZ) {
            // Optional jitter for slight variation
            int x = chunkX * 16 + WorldGenBedrockVent.OFFSET;
            int z = chunkZ * 16 + WorldGenBedrockVent.OFFSET;
            int y = 255; // Roof height
           if (world.provider.dimensionId == ExampleMod.dimensionIDVoid) {vent.generate(world, rand, x, y, z, ExampleMod.TeleporterOverworld); }
           else if (world.provider.dimensionId == ExampleMod.dimensionIDDepths) {vent.generate(world, rand, x, y, z, ExampleMod.upToVoid);}
           else if (world.provider.dimensionId == ExampleMod.dimensionIDInferno) {vent.generate(world, rand, x, y, z, ExampleMod.blockUpToDepths);}
           else if (world.provider.dimensionId == ExampleMod.dimensionIDAbyss) {vent.generate(world, rand, x, y, z, ExampleMod.blockUpToInferno);}


        }
        }
        }


