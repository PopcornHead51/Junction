package com.example.examplemod.entities;

import net.minecraft.block.Block;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import java.util.List;

public class DragonDestructionManager {

    private static final float FIRE_DAMAGE_SCALE = 2.0F;

    public static void destroyAreaFire(World world, int cx, int cy, int cz, EntityDragonBase dragon) {
        int stage = dragon.getDragonStage();
        double damageRadius = 3.5D;
        float dmgScale = stage * FIRE_DAMAGE_SCALE;

        if (stage <= 3) {
            for (int x = cx - 1; x <= cx + 1; x++) {
                for (int y = cy - 1; y <= cy + 1; y++) {
                    for (int z = cz - 1; z <= cz + 1; z++) {
                        if (world.rand.nextBoolean()) {
                            Block block = world.getBlock(x, y, z);
                            if (block != Blocks.air && canDragonBreak(block)) {
                                Block transformed = transformBlockFire(block);
                                if (transformed == Blocks.air) {
                                    world.setBlockToAir(x, y, z);
                                } else {
                                    world.setBlock(x, y, z, transformed);
                                }
                                if (world.rand.nextBoolean() && world.isAirBlock(x, y + 1, z)) {
                                    world.setBlock(x, y + 1, z, Blocks.fire);
                                }
                            }
                        }
                    }
                }
            }
            damageEntities(world, cx, cy, cz, damageRadius, dragon, dmgScale, 5 + stage * 5);
        } else {
            int radius = stage == 4 ? 2 : 3;
            for (int x = cx - radius; x <= cx + radius; x++) {
                for (int y = cy - radius; y <= cy + radius; y++) {
                    for (int z = cz - radius; z <= cz + radius; z++) {
                        Block block = world.getBlock(x, y, z);
                        if (block != Blocks.air && canDragonBreak(block)) {
                            if (world.rand.nextBoolean()) {
                                world.setBlockToAir(x, y, z);
                                if (world.rand.nextBoolean() && world.isAirBlock(x, y + 1, z)) {
                                    world.setBlock(x, y + 1, z, Blocks.fire);
                                }
                            } else {
                                world.setBlock(x, y, z, transformBlockFire(block));
                            }
                        }
                    }
                }
            }
            damageEntities(world, cx, cy, cz, damageRadius * 2, dragon, dmgScale, 10 + stage * 5);
        }
    }

    @SuppressWarnings("unchecked")
    private static void damageEntities(World world, int cx, int cy, int cz,
                                       double radius, EntityDragonBase dragon,
                                       float dmgScale, int fireTicks) {
        AxisAlignedBB aabb = AxisAlignedBB.getBoundingBox(
                cx - radius, cy - radius, cz - radius,
                cx + radius, cy + radius, cz + radius);
        List<EntityLivingBase> entities = world.getEntitiesWithinAABB(EntityLivingBase.class, aabb);
        for (EntityLivingBase entity : entities) {
            if (entity == dragon) continue;
            if (dragon.isOwner(entity)) continue;  // uses EntityDragonBase.isOwner(EntityLivingBase)
            entity.setFire(fireTicks);
            entity.attackEntityFrom(DamageSource.causeMobDamage(dragon), dmgScale);
        }
    }

    public static boolean canDragonBreak(Block block) {
        if (block == Blocks.bedrock) return false;
        if (block == Blocks.obsidian) return false;
        if (block == Blocks.end_portal_frame) return false;
        // No Blocks.barrier in 1.7.10
        // breakBlock already checks getBlockHardness(worldObj, x, y, z) before calling here,
        // so we only need the exclusion list above.
        return true;
    }

    private static Block transformBlockFire(Block block) {
        if (block == Blocks.grass)   return Blocks.dirt;
        if (block == Blocks.stone)   return Blocks.cobblestone;
        if (block == Blocks.cobblestone) return Blocks.air;
        if (block == Blocks.sand)    return Blocks.glass;
        if (block == Blocks.gravel)  return Blocks.air;
        if (block == Blocks.snow_layer || block == Blocks.snow) return Blocks.air;
        if (block == Blocks.ice || block == Blocks.packed_ice)  return Blocks.water;
        if (block == Blocks.dirt)    return Blocks.gravel;
        if (block == Blocks.leaves || block == Blocks.leaves2)  return Blocks.air;
        return block;
    }
    /**
     * 1.7.10 port of I&F IafDragonDestructionManager.destroyAreaIce.
     * Transforms blocks to frozen variants and applies cold damage to entities.
     * Called when an EntityDragonIceCharge impacts.
     */
    public static void destroyAreaIce(World world, int cx, int cy, int cz, EntityDragonBase dragon) {
        if (!world.getGameRules().getGameRuleBooleanValue("mobGriefing")) return;
        int stage = dragon.getDragonStage();
        int radius = stage <= 3 ? 1 : (stage == 4 ? 2 : 3);
        float f = (radius * 3) * 0.333F + 0.5F;
        for (int bx = cx - radius; bx <= cx + radius; bx++) {
            for (int by = cy - radius; by <= cy + radius; by++) {
                for (int bz = cz - radius; bz <= cz + radius; bz++) {
                    double d = (bx-cx)*(double)(bx-cx) + (by-cy)*(double)(by-cy) + (bz-cz)*(double)(bz-cz);
                    if (d <= f*f && world.rand.nextBoolean()) {
                        net.minecraft.block.Block b = world.getBlock(bx, by, bz);
                        if (b instanceof net.minecraft.block.BlockContainer) continue;
                        if (b.getBlockHardness(world, bx, by, bz) < 0) continue;
                        transformBlockIce(world, bx, by, bz, b);
                    }
                }
            }
        }
        double damageRadius = 3.5D;
        @SuppressWarnings("unchecked")
        java.util.List<net.minecraft.entity.EntityLivingBase> entities =
                world.getEntitiesWithinAABB(net.minecraft.entity.EntityLivingBase.class,
                        net.minecraft.util.AxisAlignedBB.getBoundingBox(
                                cx - damageRadius, cy - damageRadius, cz - damageRadius,
                                cx + damageRadius, cy + damageRadius, cz + damageRadius));
        for (net.minecraft.entity.EntityLivingBase entity : entities) {
            if (entity == dragon) continue;
            entity.attackEntityFrom(net.minecraft.util.DamageSource.generic,
                    stage * 4.0F);
            entity.motionX *= 0.5;
            entity.motionZ *= 0.5;
        }
    }

    private static void transformBlockIce(World world, int x, int y, int z, net.minecraft.block.Block b) {
        if (com.example.examplemod.packed.ExampleMod.blockFrozenGrass == null) return;
        net.minecraft.block.material.Material mat = b.getMaterial();
        net.minecraft.block.Block result = null;
        if (mat == net.minecraft.block.material.Material.grass) {
            result = com.example.examplemod.packed.ExampleMod.blockFrozenGrass;
        } else if (b == net.minecraft.init.Blocks.dirt) {
            result = com.example.examplemod.packed.ExampleMod.blockFrozenDirt;
        } else if (b == net.minecraft.init.Blocks.gravel) {
            result = com.example.examplemod.packed.ExampleMod.blockFrozenGravel;
        } else if (b == net.minecraft.init.Blocks.cobblestone || b == net.minecraft.init.Blocks.mossy_cobblestone) {
            result = com.example.examplemod.packed.ExampleMod.blockFrozenCobblestone;
        } else if (mat == net.minecraft.block.material.Material.rock
                && b != com.example.examplemod.packed.ExampleMod.blockFrozenCobblestone
                && b != com.example.examplemod.packed.ExampleMod.blockFrozenStone) {
            result = com.example.examplemod.packed.ExampleMod.blockFrozenStone;
        } else if (mat == net.minecraft.block.material.Material.wood) {
            result = com.example.examplemod.packed.ExampleMod.blockFrozenSplinters;
        } else if (mat == net.minecraft.block.material.Material.leaves
                || mat == net.minecraft.block.material.Material.plants) {
            world.setBlock(x, y, z, net.minecraft.init.Blocks.air, 0, 2);
            return;
        }
        if (result != null) {
            world.setBlock(x, y, z, result, 1, 2);
            if (result != com.example.examplemod.packed.ExampleMod.blockFrozenGravel
                    && result != com.example.examplemod.packed.ExampleMod.blockFrozenSplinters
                    && world.rand.nextInt(9) == 0
                    && world.isAirBlock(x, y + 1, z)) {
                world.setBlock(x, y + 1, z, com.example.examplemod.packed.ExampleMod.blockIceSpikes, 0, 2);
            }
        }
    }

    // ─── Lightning destruction ────────────────────────────────────────────────

    /**
     * Called when lightning breath touches a block — transforms it and
     * damages nearby entities.  Mirrors I&F destroyAreaLightning.
     */
    public static void destroyAreaLightning(World world, int cx, int cy, int cz,
                                            EntityDragonBase dragon) {
        int stage = dragon.getDragonStage();
        // Block destruction only when mobGriefing is on
        if (world.getGameRules().getGameRuleBooleanValue("mobGriefing")) {
            int radius = stage <= 3 ? 1 : (stage == 4 ? 2 : 3);
            for (int bx = cx-radius; bx <= cx+radius; bx++)
                for (int by = cy-radius; by <= cy+radius; by++)
                    for (int bz = cz-radius; bz <= cz+radius; bz++) {
                        if (!world.rand.nextBoolean()) continue;
                        net.minecraft.block.Block b = world.getBlock(bx, by, bz);
                        if (b instanceof net.minecraft.block.BlockContainer) continue;
                        if (b.getBlockHardness(world, bx, by, bz) < 0) continue;
                        transformBlockLightning(world, bx, by, bz, b);
                    }
        }
        // Entity damage always applies
        double dmgRadius = 3.5;
        @SuppressWarnings("unchecked")
        java.util.List<net.minecraft.entity.EntityLivingBase> entities =
                world.getEntitiesWithinAABB(net.minecraft.entity.EntityLivingBase.class,
                        net.minecraft.util.AxisAlignedBB.getBoundingBox(
                                cx-dmgRadius, cy-dmgRadius, cz-dmgRadius,
                                cx+dmgRadius, cy+dmgRadius, cz+dmgRadius));
        for (net.minecraft.entity.EntityLivingBase e : entities) {
            if (e == dragon) continue;
            e.attackEntityFrom(net.minecraft.util.DamageSource.magic, stage * 4.0F);
            double dx = dragon.posX - e.posX, dz = dragon.posZ - e.posZ;
            e.knockBack(e, 0.3F, dx, dz);
        }
    }

    /**
     * Called when an EntityDragonLightningCharge impacts.
     * Mirrors I&F destroyAreaLightningCharge.
     */
    public static void destroyAreaLightningCharge(World world, int cx, int cy, int cz,
                                                  EntityDragonBase dragon) {
        if (!world.getGameRules().getGameRuleBooleanValue("mobGriefing")) return;
        int stage = dragon.getDragonStage();
        int radius = stage <= 3 ? 2 : (stage == 4 ? 3 : 4);
        float f = radius + 0.5F;
        // First pass: blow out some blocks
        for (int bx = cx-radius; bx <= cx+radius; bx++)
            for (int by = cy-radius; by <= cy+radius; by++)
                for (int bz = cz-radius; bz <= cz+radius; bz++) {
                    double d = (bx-cx)*(double)(bx-cx)+(by-cy)*(double)(by-cy)+(bz-cz)*(double)(bz-cz);
                    if (d > f*f || !world.rand.nextBoolean()) continue;
                    net.minecraft.block.Block b = world.getBlock(bx, by, bz);
                    if (b instanceof net.minecraft.block.BlockContainer) continue;
                    if (b.getBlockHardness(world, bx, by, bz) < 0) continue;
                    if (world.rand.nextFloat() > (float)(d / (f*f)))
                        world.setBlock(bx, by, bz, net.minecraft.init.Blocks.air, 0, 2);
                    else
                        transformBlockLightning(world, bx, by, bz, b);
                }
        // Damage nearby entities
        @SuppressWarnings("unchecked")
        java.util.List<net.minecraft.entity.EntityLivingBase> entities =
                world.getEntitiesWithinAABB(net.minecraft.entity.EntityLivingBase.class,
                        net.minecraft.util.AxisAlignedBB.getBoundingBox(
                                cx-radius, cy-radius, cz-radius,
                                cx+radius, cy+radius, cz+radius));
        for (net.minecraft.entity.EntityLivingBase e : entities) {
            if (e == dragon) continue;
            e.attackEntityFrom(net.minecraft.util.DamageSource.magic,
                    Math.max(1, stage - 1) * 2.0F);
            double dx = dragon.posX - e.posX, dz = dragon.posZ - e.posZ;
            e.knockBack(e, 0.3F, dx, dz);
        }
    }

    private static void transformBlockLightning(World world, int x, int y, int z,
                                                net.minecraft.block.Block b) {
        com.example.examplemod.packed.ExampleMod em = null; // static fields only
        net.minecraft.block.material.Material mat = b.getMaterial();
        net.minecraft.block.Block result = null;
        if (mat == net.minecraft.block.material.Material.grass)
            result = com.example.examplemod.packed.ExampleMod.blockCrackledGrass;
        else if (b == net.minecraft.init.Blocks.dirt)
            result = com.example.examplemod.packed.ExampleMod.blockCrackledDirt;
        else if (b == net.minecraft.init.Blocks.gravel)
            result = com.example.examplemod.packed.ExampleMod.blockCrackledGravel;
        else if (b == net.minecraft.init.Blocks.cobblestone || b == net.minecraft.init.Blocks.mossy_cobblestone)
            result = com.example.examplemod.packed.ExampleMod.blockCrackledCobblestone;
        else if (mat == net.minecraft.block.material.Material.rock)
            result = com.example.examplemod.packed.ExampleMod.blockCrackledStone;
        else if (mat == net.minecraft.block.material.Material.wood)
            result = com.example.examplemod.packed.ExampleMod.blockAsh;
        else if (mat == net.minecraft.block.material.Material.leaves
                || mat == net.minecraft.block.material.Material.plants)
            world.setBlock(x, y, z, net.minecraft.init.Blocks.air, 0, 2);
        if (result != null)
            world.setBlock(x, y, z, result, 1, 2);
    }


}