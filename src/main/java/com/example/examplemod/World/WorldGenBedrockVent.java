package com.example.examplemod.World;

import com.example.examplemod.packed.ExampleMod;
import cpw.mods.fml.common.IWorldGenerator;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;

import java.util.Random;

public class WorldGenBedrockVent implements IWorldGenerator {

    private final StructureBedrockVent vent = new StructureBedrockVent();

    // Controls spacing: 8 = one vent every 8 chunks
    public static final int SPACING = 5;

    /** Position of a vent inside its chunk. Roof vents use the same grid, so both ends line up. */
    public static final int OFFSET = 8 - 2;

    @Override
    public void generate(Random rand, int chunkX, int chunkZ, World world,
                         IChunkProvider chunkGenerator, IChunkProvider chunkProvider) {

        if (world.provider.dimensionId != 0
                && world.provider.dimensionId != ExampleMod.dimensionIDVoid
                && world.provider.dimensionId != ExampleMod.dimensionIDDepths
                && world.provider.dimensionId != ExampleMod.dimensionIDInferno
        ) return;

        // Align vents to a consistent grid
        int alignedChunkX = chunkX - (chunkX % SPACING);
        int alignedChunkZ = chunkZ - (chunkZ % SPACING);

        // Only generate at the anchor chunk of each grid cell
        if (chunkX == alignedChunkX && chunkZ == alignedChunkZ) {
            // Optional: jitter inside the chunk to look natural
            int x = chunkX * 16 + OFFSET;
            int z = chunkZ * 16 + OFFSET;
            int y = 0;
            switch (world.provider.dimensionId) {
                case 0:vent.generate(world, rand, x, y, z, ExampleMod.newTeleporter,ExampleMod.crumblingBedrock); break;
                case ExampleMod.dimensionIDVoid: vent.generate(world, rand, x, y, z, ExampleMod.depthsTeleporter,ExampleMod.fracturedBedrock); break;
                case ExampleMod.dimensionIDDepths: vent.generate(world, rand, x, y, z, ExampleMod.blockDownToInferno,ExampleMod.crackedBedrock); break;
                case ExampleMod.dimensionIDInferno: vent.generate(world, rand, x, y, z, ExampleMod.downToAbyss,ExampleMod.dintedBedrock); break;
            }

        }
    }
}
