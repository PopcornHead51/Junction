// WorldGenPitTower.java
package com.example.examplemod.World;

import com.example.examplemod.packed.ExampleMod;
import cpw.mods.fml.common.IWorldGenerator;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.ChunkProviderServer;

import java.util.Random;

public class WorldGenPitTower implements IWorldGenerator {

    /** One tower every 50 chunks (10x the vent spacing of 5). */
    public static final int SPACING = 50;

    /** BUILD_LIMIT - 1, lower lip course = landing height. */
    public static final int POOL_TOP_Y = 255;

    /**
     * Max horizontal reach of the structure from its origin, in blocks.
     * MUST stay <= 8 in -X/-Z and <= 23 in +X/+Z: during population of chunk
     * (cx, cz) only (cx,cz), (cx+1,cz), (cx,cz+1) and (cx+1,cz+1) are
     * guaranteed loaded. Writing outside that window makes World.setBlock
     * generate a neighbouring chunk mid-population, which populates *its*
     * neighbours, and so on -- classic cascading worldgen. That shows up as a
     * multi-second hitch the first time anyone visits the area.
     */
    public static final int MAX_RADIUS = 8;

    private final StructurePitTower tower = new StructurePitTower();

    @Override
    public void generate(Random rand, int chunkX, int chunkZ, World world,
                         IChunkProvider chunkGenerator, IChunkProvider chunkProvider) {

        if (world.provider.dimensionId != ExampleMod.dimensionIDPit) return;

        // Snap to grid -- only the anchor chunk of each cell triggers generation
        if (floorDiv(chunkX, SPACING) * SPACING != chunkX) return;
        if (floorDiv(chunkZ, SPACING) * SPACING != chunkZ) return;

        // Deterministic seed per grid cell so the tower always looks the same
        // regardless of the order chunks are visited
        long seed = ((long) chunkX * 341873128712L) ^ ((long) chunkZ * 132897987541L);
        Random towerRand = new Random(seed);

        // +8 offset: keeps the footprint inside the guaranteed-loaded 2x2 window
        int x = chunkX * 16 + 8;
        int z = chunkZ * 16 + 8;

        tower.build(world, towerRand, x, z);
    }

    // -------------------------------------------------------------------------
    // Lookup helpers. Towers sit at every chunk coordinate that is a multiple of
    // SPACING, so finding one is pure arithmetic -- no scanning, no world access.
    // -------------------------------------------------------------------------

    /** Chunk coords of the tower anchor nearest to the given world position. */
    public static int[] nearestTowerChunkXZ(double worldX, double worldZ) {
        int chunkX = (int) Math.floor(worldX / 16.0);
        int chunkZ = (int) Math.floor(worldZ / 16.0);

        // Round to the nearest anchor rather than flooring to the containing
        // cell: floor sends you up to SPACING-1 chunks away, round sends you at
        // most SPACING/2. Adding half a cell before the floor-divide rounds
        // correctly for negative coordinates too.
        int anchorChunkX = floorDiv(chunkX + SPACING / 2, SPACING) * SPACING;
        int anchorChunkZ = floorDiv(chunkZ + SPACING / 2, SPACING) * SPACING;

        return new int[]{ anchorChunkX, anchorChunkZ };
    }

    /** World-space centre of the nearest tower. Call this BEFORE dimension transfer. */
    public static int[] nearestTowerXZ(double worldX, double worldZ) {
        int[] c = nearestTowerChunkXZ(worldX, worldZ);
        // Same formula as generate()
        return new int[]{ c[0] * 16 + 8, c[1] * 16 + 8 };
    }

    /**
     * Force the anchor chunk to exist and be populated (i.e. the tower to be
     * built) before we move a player there.
     *
     * Chunk.populateChunk only fires once the chunk and its +X/+Z/+XZ
     * neighbours are loaded, so loading the 2x2 with the anchor at the minimum
     * corner is exactly what is needed -- four chunks instead of the ~400 the
     * old code generated at the wrong coordinates.
     */
    public static void ensureTowerGenerated(WorldServer world, int towerChunkX, int towerChunkZ) {
        ChunkProviderServer provider = world.theChunkProviderServer;
        if (provider == null) return;

        for (int dx = 0; dx <= 1; dx++) {
            for (int dz = 0; dz <= 1; dz++) {
                provider.loadChunk(towerChunkX + dx, towerChunkZ + dz);
            }
        }
    }

    /** Math.floorDiv is Java 8 only; 1.7.10 toolchains are often set to 6/7. */
    private static int floorDiv(int a, int b) {
        int q = a / b;
        if ((a ^ b) < 0 && q * b != a) q--;
        return q;
    }
}