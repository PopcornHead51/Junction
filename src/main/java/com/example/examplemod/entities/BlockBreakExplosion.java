package com.example.examplemod.entities;

import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.enchantment.EnchantmentProtection;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.*;
import net.minecraft.world.ChunkPosition;
import net.minecraft.world.Explosion;
import net.minecraft.world.World;

import java.util.*;

public class BlockBreakExplosion extends Explosion {
    private final World worldObj;
    private final double explosionX;
    private final double explosionY;
    private final double explosionZ;
    private final EntityCreature exploder;
    private final float explosionSize;
    private final List<ChunkPosition> affectedBlockPositions;
    private final Map<EntityPlayer, Vec3> playerKnockbackMap;
    private final Vec3 position;

    public BlockBreakExplosion(World world, EntityCreature entity, double x, double y, double z, float size) {
        super(world, entity, x, y, z, size);
        this.affectedBlockPositions = new ArrayList<ChunkPosition>();
        this.playerKnockbackMap = new HashMap<EntityPlayer, Vec3>();
        this.worldObj = world;
        this.exploder = entity;
        this.explosionSize = size;
        this.explosionX = x;
        this.explosionY = y;
        this.explosionZ = z;
        this.position = Vec3.createVectorHelper(x, y, z);
    }

    @Override
    public void doExplosionA() {
        Set<ChunkPosition> set = new HashSet<ChunkPosition>();
        for (int j = 0; j < 16; ++j) {
            for (int k = 0; k < 16; ++k) {
                for (int l = 0; l < 16; ++l) {
                    if (j == 0 || j == 15 || k == 0 || k == 15 || l == 0 || l == 15) {
                        double d0 = j / 15.0F * 2.0F - 1.0F;
                        double d1 = k / 15.0F * 2.0F - 1.0F;
                        double d2 = l / 15.0F * 2.0F - 1.0F;
                        double d3 = MathHelper.sqrt_double(d0 * d0 + d1 * d1 + d2 * d2);
                        d0 /= d3;
                        d1 /= d3;
                        d2 /= d3;
                        float f = this.explosionSize * (0.7F + this.worldObj.rand.nextFloat() * 0.6F);
                        double d4 = this.explosionX;
                        double d6 = this.explosionY;
                        double d8 = this.explosionZ;

                        for (; f > 0.0F; f -= 0.22500001F) {
                            int x = MathHelper.floor_double(d4);
                            int y = MathHelper.floor_double(d6);
                            int z = MathHelper.floor_double(d8);
                            Block block = this.worldObj.getBlock(x, y, z);

                            if (block.getMaterial() != Material.air) {
                                float resistance = this.exploder != null ? block.getExplosionResistance(this.exploder) : block.getExplosionResistance(null);
                                f -= (resistance + 0.3F) * 0.3F;
                            }

                            if (f > 0.0F && (this.exploder == null || block.canEntityDestroy(worldObj, x, y, z, this.exploder))) {
                                set.add(new ChunkPosition(x, y, z));
                            }

                            d4 += d0 * 0.3D;
                            d6 += d1 * 0.3D;
                            d8 += d2 * 0.3D;
                        }
                    }
                }
            }
        }

        this.affectedBlockPositions.addAll(set);
        float radius = this.explosionSize * 2.0F;
        int minX = MathHelper.floor_double(this.explosionX - radius - 1.0D);
        int maxX = MathHelper.floor_double(this.explosionX + radius + 1.0D);
        int minY = MathHelper.floor_double(this.explosionY - radius - 1.0D);
        int maxY = MathHelper.floor_double(this.explosionY + radius + 1.0D);
        int minZ = MathHelper.floor_double(this.explosionZ - radius - 1.0D);
        int maxZ = MathHelper.floor_double(this.explosionZ + radius + 1.0D);

        List<Entity> entities = this.worldObj.getEntitiesWithinAABBExcludingEntity(this.exploder,
                AxisAlignedBB.getBoundingBox(minX, minY, minZ, maxX, maxY, maxZ));

        for (Entity entity : entities) {
            if (!(entity instanceof EntityLivingBase) || !((EntityLivingBase) entity).isEntityInvulnerable()) {
                double distance = entity.getDistance(this.explosionX, this.explosionY, this.explosionZ) / radius;
                if (distance <= 1.0D) {
                    double dx = entity.posX - this.explosionX;
                    double dy = entity.posY + entity.getEyeHeight() - this.explosionY;
                    double dz = entity.posZ - this.explosionZ;
                    double distVec = MathHelper.sqrt_double(dx * dx + dy * dy + dz * dz);

                    if (distVec != 0.0D) {
                        dx /= distVec;
                        dy /= distVec;
                        dz /= distVec;

                        double density = this.worldObj.getBlockDensity(this.position, entity.boundingBox);
                        double scale = (1.0D - distance) * density;

                        entity.attackEntityFrom(DamageSource.setExplosionSource(this), (float) ((scale * scale + scale) / 2.0D * 7.0D * radius + 1.0D));

                        double knockback = 0.5D;
                        if (entity instanceof EntityLivingBase) {
                            knockback = EnchantmentProtection.func_92092_a((EntityLivingBase) entity, scale);
                        }

                        entity.motionX += dx * knockback;
                        entity.motionY += dy * knockback;
                        entity.motionZ += dz * knockback;

                        if (entity instanceof EntityPlayer && !((EntityPlayer) entity).capabilities.disableDamage) {
                            this.playerKnockbackMap.put((EntityPlayer) entity, Vec3.createVectorHelper(dx * scale, dy * scale, dz * scale));
                        }
                    }
                }
            }
        }
    }

    @Override
    public void doExplosionB(boolean spawnParticles) {
        for (ChunkPosition pos : this.affectedBlockPositions) {
            Block block = this.worldObj.getBlock(pos.chunkPosX, pos.chunkPosY, pos.chunkPosZ);

            if (spawnParticles && this.worldObj.getBlock(pos.chunkPosX, pos.chunkPosY, pos.chunkPosZ).getMaterial() != Material.air) {
                double d0 = (float) pos.chunkPosX + this.worldObj.rand.nextFloat();
                double d1 = (float) pos.chunkPosY + this.worldObj.rand.nextFloat();
                double d2 = (float) pos.chunkPosZ + this.worldObj.rand.nextFloat();
                double dx = d0 - this.explosionX;
                double dy = d1 - this.explosionY;
                double dz = d2 - this.explosionZ;
                double dist = MathHelper.sqrt_double(dx * dx + dy * dy + dz * dz);

                dx /= dist;
                dy /= dist;
                dz /= dist;

                double velocity = 0.5D / (dist / (double) this.explosionSize + 0.1D);
                velocity *= this.worldObj.rand.nextFloat() * this.worldObj.rand.nextFloat() + 0.3F;

                dx *= velocity;
                dy *= velocity;
                dz *= velocity;

                this.worldObj.spawnParticle("explode", (d0 + this.explosionX) / 2.0D, (d1 + this.explosionY) / 2.0D, (d2 + this.explosionZ) / 2.0D, dx, dy, dz);
                this.worldObj.spawnParticle("smoke", d0, d1, d2, dx, dy, dz);
            }

            if (block.getMaterial() != Material.air) {
                if (block.canDropFromExplosion(this)) {
                    int meta = block.getDamageValue(this.worldObj, pos.chunkPosX, pos.chunkPosY, pos.chunkPosZ);
                    block.dropBlockAsItemWithChance(this.worldObj, pos.chunkPosX, pos.chunkPosY, pos.chunkPosZ, meta, 1.0F / this.explosionSize, 0);
                }
                block.onBlockExploded(this.worldObj, pos.chunkPosX, pos.chunkPosY, pos.chunkPosZ, this);
            }
        }
    }

    public Map<EntityPlayer, Vec3> getPlayerKnockbackMap() {
        return this.playerKnockbackMap;
    }

    public EntityLivingBase getExplosivePlacedBy() {
        return this.exploder;
    }

    public void clearAffectedBlockPositions() {
        this.affectedBlockPositions.clear();
    }

    public List<ChunkPosition> getAffectedBlockPositions() {
        return this.affectedBlockPositions;
    }

    public Vec3 getPosition() {
        return this.position;
    }
}
