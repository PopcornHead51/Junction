package com.example.examplemod.dimension;

import com.example.examplemod.World.WorldGenBedrockVent;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.gen.MapGenBase;

import java.util.Random;

/**
 * Caves for the Abyss (dimension 43). Its only rock is a slab from about y=205 to 224 (see MapGenAbyssUnderside) up to the bedrock roof, with open
 * void below, and vanilla caves start far beneath that. These tunnels wind through the slab instead, and most of
 * them end by plunging out of its underside.
 */
public class MapGenAbyssCaves extends MapGenBase {

    // ── Tuning ────────────────────────────────────────────────────────────

    /** Average number of cave systems per chunk. Raise for more caves. */
    private static final double SYSTEMS_PER_CHUNK = 0.35D;
    /** Share of tunnels that end in a drop into the void. Raise for more ways out. */
    private static final double DIVE_CHANCE = 0.5D;
    /** Average number of open sinkholes per chunk, each a wide hole through the floor. */
    private static final double SINKHOLES_PER_CHUNK = 0.03D;

    /** Tunnels keep their centre between these heights until they dive. */
    private static final int LOWEST = 224, HIGHEST = 242;
    /** Nothing above this is carved, which leaves a solid layer under the bedrock roof. */
    private static final int CEILING = 248;
    /** A dive ends here, safely below the underside of the slab. */
    private static final int VOID = 200;
    /** Rock left standing around the middle of each roof vent, under the pool that arriving players land in. */
    private static final int LANDING_RADIUS = 4;

    @Override
    protected void func_151538_a(World world, int fromX, int fromZ, int chunkX, int chunkZ, Block[] blocks) {
        for (int i = count(SYSTEMS_PER_CHUNK); i > 0; i--) {
            double x = fromX * 16 + this.rand.nextInt(16);
            double y = LOWEST + this.rand.nextInt(HIGHEST - LOWEST + 1);
            double z = fromZ * 16 + this.rand.nextInt(16);
            // Tunnels of one system share a starting point, so they are connected.
            for (int tunnels = 2 + this.rand.nextInt(3); tunnels > 0; tunnels--) {
                tunnel(this.rand.nextLong(), chunkX, chunkZ, blocks, x, y, z);
            }
        }
        for (int i = count(SINKHOLES_PER_CHUNK); i > 0; i--) {
            double x = fromX * 16 + this.rand.nextInt(16);
            double z = fromZ * 16 + this.rand.nextInt(16);
            double width = 4.0D + this.rand.nextDouble() * 4.0D;
            carve(blocks, chunkX, chunkZ, x, 216.0D, z, width, 14.0D + this.rand.nextDouble() * 10.0D);
        }
    }

    /** A whole number that is `average` on average. */
    private int count(double average) {
        double roll = this.rand.nextDouble() * average * 2.0D;
        int whole = (int) roll;
        return whole + (this.rand.nextDouble() < roll - whole ? 1 : 0);
    }

    /**
     * Every chunk in reach replays the whole tunnel from its seed and keeps the part inside itself, so nothing
     * here may depend on the chunk being generated.
     */
    private void tunnel(long seed, int chunkX, int chunkZ, Block[] blocks, double x, double y, double z) {
        Random random = new Random(seed);
        int length = 35 + random.nextInt(45);
        double size = 1.6D + random.nextDouble() * 1.6D;
        boolean dives = random.nextDouble() < DIVE_CHANCE;
        double yaw = random.nextDouble() * Math.PI * 2.0D, turn = 0.0D;
        double pitch = (random.nextDouble() - 0.5D) * 0.4D;

        // The dive itself is not counted, but is short: it always heads for the void. The limit is a safeguard
        // that keeps every tunnel within the 8 chunks that MapGenBase looks at.
        for (int step = 0; step < 110; step++) {
            boolean diving = step >= length;
            if (diving && (!dives || y < VOID)) return;

            turn = turn * 0.75D + (random.nextDouble() - random.nextDouble()) * 0.18D;
            yaw += turn;
            if (diving) {
                pitch += (-1.25D - pitch) * 0.2D;
            } else {
                pitch = pitch * 0.92D + (random.nextDouble() - random.nextDouble()) * 0.12D;
                if (y > HIGHEST) pitch -= 0.12D;
                if (y < LOWEST) pitch += 0.12D;
            }
            x += Math.cos(yaw) * Math.cos(pitch);
            y += Math.sin(pitch);
            z += Math.sin(yaw) * Math.cos(pitch);

            // Uneven walls, narrow at the far end of a dead end, wider towards the void.
            double radius = size * (0.85D + random.nextDouble() * 0.3D) + Math.sin(step * 0.21D) * 0.5D;
            if (diving) radius += 0.6D;
            else if (!dives) radius *= Math.min(1.0D, 0.4D + (length - step) * 0.06D);
            carve(blocks, chunkX, chunkZ, x, y, z, radius, radius);
        }
    }

    /** The area lies well inside the chunk that holds the vent. */
    private static boolean isLanding(int chunkX, int chunkZ, int x, int z) {
        return chunkX % WorldGenBedrockVent.SPACING == 0 && chunkZ % WorldGenBedrockVent.SPACING == 0
                && Math.abs(x - WorldGenBedrockVent.OFFSET) <= LANDING_RADIUS
                && Math.abs(z - WorldGenBedrockVent.OFFSET) <= LANDING_RADIUS;
    }

    /** Remove an ellipsoid of rock, limited to this chunk. */
    private static void carve(Block[] blocks, int chunkX, int chunkZ, double x, double y, double z,
                              double radius, double height) {
        x -= chunkX * 16;
        z -= chunkZ * 16;
        int minX = Math.max(0, MathHelper.floor_double(x - radius)), maxX = Math.min(15, MathHelper.floor_double(x + radius));
        int minZ = Math.max(0, MathHelper.floor_double(z - radius)), maxZ = Math.min(15, MathHelper.floor_double(z + radius));
        if (minX > maxX || minZ > maxZ) return;
        int minY = Math.max(1, MathHelper.floor_double(y - height)), maxY = Math.min(CEILING, MathHelper.floor_double(y + height));
        for (int bx = minX; bx <= maxX; bx++) {
            double dx = (bx + 0.5D - x) / radius;
            for (int bz = minZ; bz <= maxZ; bz++) {
                double dz = (bz + 0.5D - z) / radius;
                if (dx * dx + dz * dz >= 1.0D || isLanding(chunkX, chunkZ, bx, bz)) continue;
                for (int by = minY; by <= maxY; by++) {
                    double dy = (by + 0.5D - y) / height;
                    if (dx * dx + dy * dy + dz * dz >= 1.0D) continue;
                    int index = (bx * 16 + bz) * 256 + by;
                    if (blocks[index] != Blocks.bedrock) blocks[index] = null;
                }
            }
        }
    }
}
