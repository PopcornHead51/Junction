package com.example.examplemod.entities;

import java.util.UUID;


import com.example.examplemod.packed.ExampleMod;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;

public class SpawnUtil {

    /**
     * Checks if it is daytime.
     * In 1.7.10 the world time runs continuously, so we use modulo 24000.
     */
    public static boolean isDay(World worldIn) {
        return worldIn.getWorldTime() % 24000L <= 12000;
    }

    /**
     * Checks if the given dimension is allowed.
     * Hard-coded to only allow the overworld (dimension 0).
     */
    public static boolean isAllowedDimension(int dimensionIn) {
        int[] allowedDimensions = { 0 };
        for (int i : allowedDimensions) {
            if (i == dimensionIn) {
                return true;
            }
        }
        return false;
    }

    /**
     * Checks if the given dimension is allowed for cemetery spawns.
     * Hard-coded to only allow the overworld (dimension 0).
     */
    public static boolean isAllowedDimensionCemetery(int dimensionIn) {
        int[] allowedCemeteryDimensions = { 0 };
        for (int i : allowedCemeteryDimensions) {
            if (i == dimensionIn) {
                return true;
            }
        }
        return false;
    }

    /**
     * Returns a ChunkCoordinates representing a height relative to the entity.
     * This method uses the entity's position and the chunk's height information.
     * Note: The returned value is the original position, not the adjusted height.
     */
    public static ChunkCoordinates getHeight(Entity entityIn) {
        World worldIn = entityIn.worldObj;
        ChunkCoordinates pos = new ChunkCoordinates((int) entityIn.posX, (int) entityIn.posY, (int) entityIn.posZ);
        Chunk chunk = worldIn.getChunkFromBlockCoords(pos.posX, pos.posZ);
        ChunkCoordinates blockpos;

        if (chunk == null) {
            blockpos = new ChunkCoordinates(pos.posX, pos.posY + 16, pos.posZ);
        } else {
            int height = chunk.getHeightValue(pos.posX & 15, pos.posZ & 15) + 16;
            blockpos = new ChunkCoordinates(pos.posX, height, pos.posZ);
        }

        // Lower the y until a solid block is found.
        while (blockpos.posY >= 0) {
            int x = blockpos.posX;
            int y = blockpos.posY - 1; // Check the block below
            int z = blockpos.posZ;
            Block block = worldIn.getBlock(x, y, z);
            Material material = block.getMaterial();
            // In 1.7.10, use isLeaves() and a stubbed isFoliage() to filter out non-solid blocks.
            if (material.blocksMovement() && !block.isLeaves(worldIn, x, y, z) && !isFoliage(block, worldIn, x, y, z)) {
                break;
            }
            blockpos.posY--;
        }

        // Return the original position. If an adjusted height is desired, return blockpos instead.
        return pos;
    }

    /**
     * Stub for foliage checking.
     * Customize this method if you wish to filter out foliage blocks.
     */
    private static boolean isFoliage(Block block, World world, int x, int y, int z) {
        return false;
    }

    /**
     * Checks whether a given position is inside a named structure.
     * Forge 1.7.10 does not provide native structure detection so this method is stubbed.
     */
    public static boolean isInsideStructure(World worldIn, String structureName, ChunkCoordinates pos) {
        // Structure detection is not supported in 1.7.10. Custom logic would be required.
        return false;
    }

    /**
     * Searches for an EntityLivingBase matching the given UUID.
     * Note: Vanilla 1.7.10 does not provide full UUID support for all entities.
     */
    public static EntityLivingBase getEntityByUniqueId(UUID uniqueId, World worldIn) {
        for (Object obj : worldIn.loadedEntityList) {
            Entity entity = (Entity) obj;
            if (entity instanceof EntityLivingBase) {
                // In 1.7.10, entities lack built-in UUIDs.
                // Implement your own UUID storage or comparison if required.
            }
        }
        return null;
    }

    /**
     * Checks for a nearby instance of the given block within a radius r around the position.
     */
    public static ChunkCoordinates isNearBlock(World worldIn, Block blockIn, ChunkCoordinates pos, int r) {
        int dx = pos.posX;
        int dy = pos.posY;
        int dz = pos.posZ;

        for (int i = dx - r; i < dx + r; i++) {
            for (int j = dy - r; j < dy + r; j++) {
                for (int k = dz - r; k < dz + r; k++) {
                    if (worldIn.getBlock(i, j, k) == blockIn) {
                        return new ChunkCoordinates(i, j, k);
                    }
                }
            }
        }
        return null;
    }

    /**
     * Creates a death message indicating that time is up.
     * The message uses the mod's ID from mod_LavaCow.MODID and the entity's command sender name.
     */
    public static ChatComponentTranslation TimeupDeathMessage(Entity entityIn) {
        return new ChatComponentTranslation("death." + ExampleMod.MODID + ".timeup", new Object[] { entityIn.getCommandSenderName() });
    }
}
