package com.example.examplemod.event;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;


import astrotibs.villagenames.utility.BlockPos;
import com.example.examplemod.World.WorldGenCyclopsCave;
import com.example.examplemod.World.WorldGenSirenIsland;
import cpw.mods.fml.common.IWorldGenerator;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.world.World;
import net.minecraft.world.WorldType;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.BiomeDictionary.Type;

public class WorldGenIceandFire implements IWorldGenerator {

    // ============================================
    // CONFIGURATION DEFAULTS (from IceAndFireConfig)
    // ============================================
    // Whether to generate cyclops caves at all.
    public static boolean generateCyclopsCaves = true;
    // 1 out of (spawnCyclopsCaveChance + 1) chance per chunk.
    public static int spawnCyclopsCaveChance = 300;
    // How far apart (in blocks) structures are allowed to spawn.
    // (Squared distance is used in generation.)

    public static boolean generateSirenIslands = true;
    public static int spawnSirenIslandChance = 500;
    private ChunkCoordinates lastSirenIsland = null;
    private static final WorldGenSirenIsland SIREN_ISLAND = new WorldGenSirenIsland();




    public static int worldGenDistance = 150;
    // Minimum safe distance from world spawn for dangerous structures.
    public static int dangerousWorldGenDistanceLimit = 200;
    // Dimension filtering: if true, use blacklists.
    public static boolean useDimensionBlackList = true;
    // For miscellaneous structures (like cyclops caves) the blacklisted dimension IDs.
    public static int[] structureBlacklistedDimensions = new int[]{-1, 1};
    // For miscellaneous structures, the whitelisted dimension IDs.
    public static int[] structureWhitelistedDimensions = new int[]{0};

    // ============================================
    // END OF CONFIGURATION DEFAULTS
    // ============================================

    // The Cyclops Cave generator (its generate method in 1.7.10 expects (World, Random, int, int, int)).
    private static final WorldGenCyclopsCave CYCLOPS_CAVE = new WorldGenCyclopsCave();
    // Last placed Cyclops Cave position (to avoid cluster generation).
    private ChunkCoordinates lastCyclopsCave = null;
    public static boolean generateFireDragonRoosts = true;
    public static int generateFireDragonRoostChance = 2000;
    private ChunkCoordinates lastDragonRoost = null;
    private static final com.example.examplemod.World.WorldGenFireDragonRoost
            FIRE_DRAGON_ROOST = new com.example.examplemod.World.WorldGenFireDragonRoost();
    public static boolean generateFireDragonDens = true;
    public static int generateFireDragonDenChance = 2500;
    private ChunkCoordinates lastDragonDen = null;
    private static final com.example.examplemod.World.WorldGenFireDragonDen
            FIRE_DRAGON_DEN = new com.example.examplemod.World.WorldGenFireDragonDen();
    // Lightning dragon
    public static boolean generateLightningDragonRoosts = true;
    public static int generateLightningDragonRoostChance = 2000;
    private ChunkCoordinates lastLightningDragonRoost = null;
    private static final com.example.examplemod.World.WorldGenLightningDragonRoost
            LIGHTNING_DRAGON_ROOST = new com.example.examplemod.World.WorldGenLightningDragonRoost();
    public static boolean generateLightningDragonDens = true;
    public static int generateLightningDragonDenChance = 2500;
    private ChunkCoordinates lastLightningDragonDen = null;
    private static final com.example.examplemod.World.WorldGenLightningDragonDen
            LIGHTNING_DRAGON_DEN = new com.example.examplemod.World.WorldGenLightningDragonDen();
    // Ice dragon
    public static boolean generateIceDragonRoosts = true;
    public static int generateIceDragonRoostChance = 2000;
    private ChunkCoordinates lastIceDragonRoost = null;
    private static final com.example.examplemod.World.WorldGenIceDragonRoost
            ICE_DRAGON_ROOST = new com.example.examplemod.World.WorldGenIceDragonRoost();
    public static boolean generateIceDragonDens = true;
    public static int generateIceDragonDenChance = 2500;
    private ChunkCoordinates lastIceDragonDen = null;
    private static final com.example.examplemod.World.WorldGenIceDragonDen
            ICE_DRAGON_DEN = new com.example.examplemod.World.WorldGenIceDragonDen();

    /**
     * Returns the surface coordinate at x,z.
     * In 1.7.10, world.getTopSolidOrLiquidBlock(x, z) returns an int y-coordinate.
     */
    public static ChunkCoordinates getSurface(World world, int x, int z) {
        int y = world.getTopSolidOrLiquidBlock(x, z);
        return new ChunkCoordinates(x, y, z);
    }

    public static ChunkCoordinates getOceanSurface(World world, int x, int z) {
        return new ChunkCoordinates(x, 63, z);
    }

    /**
     * Degrades the surface coordinate (moves downward) until it finds an opaque block.
     */
    public static ChunkCoordinates degradeSurface(World world, ChunkCoordinates pos) {
        while (!world.getBlock(pos.posX, pos.posY, pos.posZ).isOpaqueCube() && pos.posY > 1) {
            pos = new ChunkCoordinates(pos.posX, pos.posY - 1, pos.posZ);
        }
        return pos;
    }

    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world, IChunkProvider chunkGenerator, IChunkProvider chunkProvider) {

        // Do not generate in superflat worlds unless allowed.
//        if (world.getWorldType() == WorldType.FLAT /* && you can add a custom flag here if desired */) {
//            return;
//        }

        int x = (chunkX * 16) + 8;
        int z = (chunkZ * 16) + 8;

        // Get the surface coordinate.
        ChunkCoordinates height = getSurface(world, x, z);
        ChunkCoordinates heightOcean = getOceanSurface(world, x, z);
        // Optional: further adjust the surface if needed.
        // height = degradeSurface(world, height);

        // Square of the minimum distance between structures.
        int spawnRadiusSq = worldGenDistance * worldGenDistance;

        // Check conditions for Cyclops Cave generation:
        // 1. Generation enabled.
        // 2. Position is far enough from the world spawn.
        // 3. Biome at (x,z) is of type BEACH.
        // 4. Random chance check passes.
        // 5. The block immediately below the surface is opaque.
        // 6. The dimension is acceptable (not blacklisted by our simple check).
        // 7. The previous cave (if one exists) is far away.
        if (generateCyclopsCaves
                && isFarEnoughFromSpawn(world, height)
                && BiomeDictionary.isBiomeOfType(world.getBiomeGenForCoords(x, z), Type.BEACH)
                && random.nextInt(spawnCyclopsCaveChance + 1) == 0
                && world.getBlock(height.posX, height.posY - 1, height.posZ).isOpaqueCube()
                && !isDimensionBlacklisted(world.provider.dimensionId)
                && (lastCyclopsCave == null || getDistanceSquared(lastCyclopsCave, height) >= spawnRadiusSq)) {

            // Call the generator with separate int coordinates.
            CYCLOPS_CAVE.generate(world, random, height.posX, height.posY, height.posZ);
            lastCyclopsCave = height;
        }

        if (generateSirenIslands
                && isFarEnoughFromSpawn(world, heightOcean)
                && BiomeDictionary.isBiomeOfType(world.getBiomeGenForCoords(x, z), Type.OCEAN)
                // && BiomeDictionary.isBiomeOfType(world.getBiomeGenForCoords(x, z), Type.COLD)
                && random.nextInt(spawnSirenIslandChance + 1) == 0
                && !isDimensionBlacklisted(world.provider.dimensionId)
                && (lastSirenIsland == null || getDistanceSquared(lastSirenIsland, heightOcean) >= spawnRadiusSq)) {
            SIREN_ISLAND.generate(world, random, heightOcean.posX, heightOcean.posY, heightOcean.posZ);
            lastSirenIsland = heightOcean;
        }

        // ── Fire dragon roost ──────────────────────────────
        if (generateFireDragonRoosts && world.provider.dimensionId == 0
                && isFarEnoughFromSpawn(world, height)
                && (lastDragonRoost == null ||
                distSq(height, lastDragonRoost) >= (double)(worldGenDistance * worldGenDistance))) {
            net.minecraft.world.biome.BiomeGenBase biome = world.getBiomeGenForCoords(x, z);
            boolean isWarm = !biome.getEnableSnow() && biome.temperature > 0.0F
                    && !BiomeDictionary.isBiomeOfType(biome, Type.COLD)
                    && !BiomeDictionary.isBiomeOfType(biome, Type.SNOWY)
                    && !BiomeDictionary.isBiomeOfType(biome, Type.WET)
                    && !BiomeDictionary.isBiomeOfType(biome, Type.OCEAN)
                    && !BiomeDictionary.isBiomeOfType(biome, Type.RIVER);
            boolean isHills = BiomeDictionary.isBiomeOfType(biome, Type.HILLS)
                    || BiomeDictionary.isBiomeOfType(biome, Type.MOUNTAIN);
            int chance = isHills ? generateFireDragonRoostChance
                    : generateFireDragonRoostChance * 2;
            if (isWarm && random.nextInt(chance + 1) == 0) {
                ChunkCoordinates surface = getSurface(world, x, z);
                FIRE_DRAGON_ROOST.generate(world, random, surface.posX, surface.posY, surface.posZ);
                lastDragonRoost = surface;
            }
        }

        // ── Fire dragon den (underground cave) ────────────────────────────
        if (generateFireDragonDens && world.provider.dimensionId == 0
                && isFarEnoughFromSpawn(world, height)
                && (lastDragonDen == null ||
                distSq(height, lastDragonDen) >= (double)(worldGenDistance * worldGenDistance))) {
            net.minecraft.world.biome.BiomeGenBase biome2 = world.getBiomeGenForCoords(x, z);
            boolean isWarm2 = !biome2.getEnableSnow() && biome2.temperature > 0.0F
                    && !BiomeDictionary.isBiomeOfType(biome2, Type.COLD)
                    && !BiomeDictionary.isBiomeOfType(biome2, Type.SNOWY)
                    && !BiomeDictionary.isBiomeOfType(biome2, Type.WET)
                    && !BiomeDictionary.isBiomeOfType(biome2, Type.OCEAN)
                    && !BiomeDictionary.isBiomeOfType(biome2, Type.RIVER)
                    && !BiomeDictionary.isBiomeOfType(biome2, Type.BEACH);
            boolean isHills2 = BiomeDictionary.isBiomeOfType(biome2, Type.HILLS)
                    || BiomeDictionary.isBiomeOfType(biome2, Type.MOUNTAIN);
            int denChance = isHills2 ? generateFireDragonDenChance
                    : generateFireDragonDenChance * 2;
            if (isWarm2 && random.nextInt(denChance + 1) == 0) {
                int denY = 20 + random.nextInt(20);
                // Only generate if underground (sky not visible)
                if (!world.canBlockSeeTheSky(x, denY, z)) {
                    FIRE_DRAGON_DEN.generate(world, random, x, denY, z);
                    lastDragonDen = new ChunkCoordinates(x, denY, z);
                }
            }
        }

        // ── Lightning dragon roost (JUNGLE / MESA / SAVANNA biomes) ────────
        if (generateLightningDragonRoosts && world.provider.dimensionId == 0
                && isFarEnoughFromSpawn(world, height)
                && (lastLightningDragonRoost == null
                || distSq(height, lastLightningDragonRoost) >= (double)(worldGenDistance * worldGenDistance))) {
            net.minecraft.world.biome.BiomeGenBase biomeL = world.getBiomeGenForCoords(x, z);
            boolean isHot = BiomeDictionary.isBiomeOfType(biomeL, Type.JUNGLE)
                    || BiomeDictionary.isBiomeOfType(biomeL, Type.MESA)
                    || BiomeDictionary.isBiomeOfType(biomeL, Type.SAVANNA);
            if (isHot && random.nextInt(generateLightningDragonRoostChance + 1) == 0) {
                ChunkCoordinates surface = getSurface(world, x, z);
                LIGHTNING_DRAGON_ROOST.generate(world, random, surface.posX, surface.posY, surface.posZ);
                lastLightningDragonRoost = surface;
            }
        }

        // ── Lightning dragon den (JUNGLE / MESA / SAVANNA, underground) ─────
        if (generateLightningDragonDens && world.provider.dimensionId == 0
                && isFarEnoughFromSpawn(world, height)
                && (lastLightningDragonDen == null
                || distSq(height, lastLightningDragonDen) >= (double)(worldGenDistance * worldGenDistance))) {
            net.minecraft.world.biome.BiomeGenBase biomeLd = world.getBiomeGenForCoords(x, z);
            boolean isHotD = BiomeDictionary.isBiomeOfType(biomeLd, Type.JUNGLE)
                    || BiomeDictionary.isBiomeOfType(biomeLd, Type.MESA)
                    || BiomeDictionary.isBiomeOfType(biomeLd, Type.SAVANNA);
            if (isHotD && random.nextInt(generateLightningDragonDenChance + 1) == 0) {
                int denY = 20 + random.nextInt(20);
                LIGHTNING_DRAGON_DEN.generate(world, random, x, denY, z);
                lastLightningDragonDen = new ChunkCoordinates(x, denY, z);
            }
        }

        // ── Ice dragon roost (COLD + SNOWY biomes) ────────────────────────
        if (generateIceDragonRoosts && world.provider.dimensionId == 0
                && isFarEnoughFromSpawn(world, height)
                && (lastIceDragonRoost == null
                || distSq(height, lastIceDragonRoost) >= (double)(worldGenDistance * worldGenDistance))) {
            net.minecraft.world.biome.BiomeGenBase biomeI = world.getBiomeGenForCoords(x, z);
            boolean isCold = BiomeDictionary.isBiomeOfType(biomeI, Type.COLD)
                    && BiomeDictionary.isBiomeOfType(biomeI, Type.SNOWY)
                    && !BiomeDictionary.isBiomeOfType(biomeI, Type.OCEAN)
                    && !BiomeDictionary.isBiomeOfType(biomeI, Type.RIVER);
            boolean isHillsI = BiomeDictionary.isBiomeOfType(biomeI, Type.HILLS)
                    || BiomeDictionary.isBiomeOfType(biomeI, Type.MOUNTAIN);
            int iceRoostChance = isHillsI ? generateIceDragonRoostChance
                    : generateIceDragonRoostChance * 2;
            if (isCold && random.nextInt(iceRoostChance + 1) == 0) {
                ChunkCoordinates surface = getSurface(world, x, z);
                ICE_DRAGON_ROOST.generate(world, random, surface.posX, surface.posY, surface.posZ);
                lastIceDragonRoost = surface;
            }
        }

        // ── Ice dragon den (COLD + SNOWY, underground) ───────────────────
        if (generateIceDragonDens && world.provider.dimensionId == 0
                && isFarEnoughFromSpawn(world, height)
                && (lastIceDragonDen == null
                || distSq(height, lastIceDragonDen) >= (double)(worldGenDistance * worldGenDistance))) {
            net.minecraft.world.biome.BiomeGenBase biomeID = world.getBiomeGenForCoords(x, z);
            boolean isColdD = BiomeDictionary.isBiomeOfType(biomeID, Type.COLD)
                    && BiomeDictionary.isBiomeOfType(biomeID, Type.SNOWY)
                    && !BiomeDictionary.isBiomeOfType(biomeID, Type.BEACH);
            boolean isHillsID = BiomeDictionary.isBiomeOfType(biomeID, Type.HILLS)
                    || BiomeDictionary.isBiomeOfType(biomeID, Type.MOUNTAIN);
            int iceDenChance = isHillsID ? generateIceDragonDenChance
                    : generateIceDragonDenChance * 2;
            if (isColdD && random.nextInt(iceDenChance + 1) == 0) {
                int denY = 20 + random.nextInt(20);
                ICE_DRAGON_DEN.generate(world, random, x, denY, z);
                lastIceDragonDen = new ChunkCoordinates(x, denY, z);
            }
        }
    }

    /**
     * Checks if the given position is far enough from the world spawn.
     * Uses dangerousWorldGenDistanceLimit (squared distance is computed).
     */
    private static double distSq(ChunkCoordinates a, ChunkCoordinates b) {
        double dx = a.posX - b.posX, dz = a.posZ - b.posZ;
        return dx*dx + dz*dz;
    }

    private boolean isFarEnoughFromSpawn(World world, ChunkCoordinates pos) {
        ChunkCoordinates spawn = new ChunkCoordinates(world.getSpawnPoint());
        int minDistanceSq = dangerousWorldGenDistanceLimit * dangerousWorldGenDistanceLimit;
        int dx = spawn.posX - pos.posX;
        int dy = spawn.posY - pos.posY;
        int dz = spawn.posZ - pos.posZ;
        return (dx * dx + dy * dy + dz * dz) > minDistanceSq;
    }

    /**
     * Returns the squared distance between two ChunkCoordinates.
     */
    private int getDistanceSquared(ChunkCoordinates a, ChunkCoordinates b) {
        int dx = a.posX - b.posX;
        int dy = a.posY - b.posY;
        int dz = a.posZ - b.posZ;
        return dx * dx + dy * dy + dz * dz;
    }

    /**
     * Checks if the given dimension is blacklisted.
     * In this example, we use a simple blacklist/whitelist based on the configured fields.
     */
    private boolean isDimensionBlacklisted(int dimensionId) {
        // Create a list from the blacklisted dimensions for simplicity.
        List<Integer> blacklist = new ArrayList<>();
        for (int dim : structureBlacklistedDimensions) {
            blacklist.add(dim);
        }
        // If the dimension is in the blacklist, then return true if we are using a blacklist.
        if (blacklist.contains(dimensionId)) {
            return useDimensionBlackList;
        }
        // Otherwise, if we are not using a blacklist, you might require the dimension to be in the whitelist.
        // For simplicity, here we assume if it is not blacklisted then it is allowed.
        return false;
    }



}