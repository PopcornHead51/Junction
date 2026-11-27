package com.example.examplemod.dimension;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;
import net.minecraft.world.Teleporter;
import net.minecraft.world.WorldServer;

/**
 * A Teleporter that never creates or looks for a portal structure: it simply
 * drops the entity on safe ground at (or near) the destination coordinates,
 * the way the vanilla nether teleporter positions you after it finds a
 * portal — minus the portal.
 *
 * How this hooks into vanilla: ServerConfigurationManager.transferEntityToWorld
 * scales and clamps the coordinates, calls setLocationAndAngles, and then
 * hands off to Teleporter.placeInPortal for final placement. Overriding the
 * three portal methods below means:
 *   • placeInPortal          → our safe-spot search (the only thing that runs)
 *   • placeInExistingPortal  → same search, reported as "handled" so vanilla
 *                              never falls through to makePortal
 *   • makePortal             → no-op returning true: nothing is ever built
 */
public class TeleporterNoPortal extends Teleporter {

    /** How far out (in blocks) to search for a landing spot. */
    private static final int SEARCH_RADIUS = 16;
    /** Blocks of headroom a landing spot needs. */
    private static final int REQUIRED_HEADROOM = 2;

    private final WorldServer world;

    public TeleporterNoPortal(WorldServer worldServer) {
        super(worldServer);
        this.world = worldServer;
    }

    @Override
    public void placeInPortal(Entity entity, double x, double y, double z, float yaw) {
        int bx = MathHelper.floor_double(entity.posX);
        int bz = MathHelper.floor_double(entity.posZ);

        // Force the destination chunk to load/generate before probing blocks.
        // Without this the column reads as air and every safety check passes
        // on ungenerated terrain — the classic "teleported into the void".
        this.world.getChunkProvider().loadChunk(bx >> 4, bz >> 4);

        ChunkCoordinates spot = findSafeSpot(bx, bz);

        if (spot == null) {
            // Nothing safe within the search radius: fall back to the world
            // spawn point, and if that is somehow unusable too, build a small
            // stone pad so the arrival can never be a fatal drop.
            ChunkCoordinates spawn = this.world.getSpawnPoint();
            this.world.getChunkProvider().loadChunk(spawn.posX >> 4, spawn.posZ >> 4);
            spot = findSafeSpot(spawn.posX, spawn.posZ);

            if (spot == null) {
                int py = Math.max(2, this.world.getHeightValue(spawn.posX, spawn.posZ));
                for (int dx = -1; dx <= 1; dx++) {
                    for (int dz = -1; dz <= 1; dz++) {
                        this.world.setBlock(spawn.posX + dx, py - 1, spawn.posZ + dz,
                                Blocks.stone);
                        this.world.setBlockToAir(spawn.posX + dx, py,     spawn.posZ + dz);
                        this.world.setBlockToAir(spawn.posX + dx, py + 1, spawn.posZ + dz);
                    }
                }
                spot = new ChunkCoordinates(spawn.posX, py, spawn.posZ);
            }
        }

        entity.setLocationAndAngles(
                spot.posX + 0.5D, spot.posY, spot.posZ + 0.5D,
                entity.rotationYaw, entity.rotationPitch);
        entity.motionX = 0.0D;
        entity.motionY = 0.0D;
        entity.motionZ = 0.0D;
        entity.fallDistance = 0.0F;
    }

    @Override
    public boolean placeInExistingPortal(Entity entity, double x, double y, double z, float yaw) {
        placeInPortal(entity, x, y, z, yaw);
        return true; // "handled" — stops vanilla from ever calling makePortal
    }

    @Override
    public boolean makePortal(Entity entity) {
        return true; // never build anything
    }

    @Override
    public void removeStalePortalLocations(long worldTime) {
        // No portal cache to maintain.
    }

    // ── Safe-spot search ───────────────────────────────────────────────────

    /**
     * Expanding square search around (originX, originZ) for a column with
     * solid, non-harmful footing and enough headroom. Returns the y the
     * entity should STAND at (feet level), or null if nothing qualifies.
     */
    private ChunkCoordinates findSafeSpot(int originX, int originZ) {
        for (int r = 0; r <= SEARCH_RADIUS; r++) {
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    // Only test the perimeter of each ring; interior columns
                    // were covered by smaller radii.
                    if (r > 0 && Math.abs(dx) != r && Math.abs(dz) != r) continue;

                    int x = originX + dx;
                    int z = originZ + dz;
                    this.world.getChunkProvider().loadChunk(x >> 4, z >> 4);

                    // getTopSolidOrLiquidBlock returns the y ABOVE the top
                    // solid/liquid block, or -1 if the column is empty.
                    int y = this.world.getTopSolidOrLiquidBlock(x, z);
                    if (y <= 0 || y >= this.world.getHeight() - REQUIRED_HEADROOM) continue;

                    if (isSafeStandingSpot(x, y, z)) {
                        return new ChunkCoordinates(x, y, z);
                    }
                }
            }
        }
        return null;
    }

    /** Solid non-hazardous floor at y-1, and REQUIRED_HEADROOM clear above y. */
    private boolean isSafeStandingSpot(int x, int y, int z) {
        Block floor = this.world.getBlock(x, y - 1, z);
        Material floorMat = floor.getMaterial();

        if (!floorMat.blocksMovement()) return false;          // air, plants, liquids
        if (floorMat == Material.lava || floorMat == Material.fire) return false;
        if (floor == Blocks.cactus || floor == Blocks.web) return false;

        for (int i = 0; i < REQUIRED_HEADROOM; i++) {
            Block b = this.world.getBlock(x, y + i, z);
            Material m = b.getMaterial();
            if (m.blocksMovement() || m.isLiquid() || b == Blocks.fire) return false;
        }
        return true;
    }
}