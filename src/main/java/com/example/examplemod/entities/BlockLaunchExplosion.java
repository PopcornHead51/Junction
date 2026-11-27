package com.example.examplemod.entities;

import astrotibs.villagenames.prismarine.minecraft.IBlockState;
import astrotibs.villagenames.utility.BlockPos;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.sun.javafx.geom.Vec3d;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.enchantment.EnchantmentProtection;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityFallingBlock;
import net.minecraft.entity.item.EntityTNTPrimed;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.Explosion;
import net.minecraft.world.World;

import java.util.List;
import java.util.Map;
import java.util.Set;

public class BlockLaunchExplosion extends Explosion {
    private final World worldObj;
    private final double explosionX;
    private final double explosionY;
    private final double explosionZ;
    private final Entity exploder;
    private final float explosionSize;
    private final List<BlockPos> affectedBlockPositions;
    private final Map<EntityPlayer, Vec3d> playerKnockbackMap;
    private final Vec3d position;

    public BlockLaunchExplosion(World world, Entity entity, double x, double y, double z, float size) {
        super(world, entity, x, y, z, size);
        this.affectedBlockPositions = Lists.newArrayList();
        this.playerKnockbackMap = Maps.newHashMap();
        this.worldObj = world;
        this.exploder = entity;
        this.explosionSize = size;
        this.explosionX = x;
        this.explosionY = y;
        this.explosionZ = z;
        this.position = new Vec3d(explosionX, explosionY, explosionZ);
    }

    @Override
    public void doExplosionA() {
        Set<BlockPos> set = Sets.newHashSet();
        for (int j = 0; j < 16; ++j) {
            for (int k = 0; k < 16; ++k) {
                for (int l = 0; l < 16; ++l) {
                    if (j == 0 || j == 15 || k == 0 || k == 15 || l == 0 || l == 15) {
                        double dx = j / 15.0F * 2.0F - 1.0F;
                        double dy = k / 15.0F * 2.0F - 1.0F;
                        double dz = l / 15.0F * 2.0F - 1.0F;
                        double dLen = MathHelper.sqrt_double(dx * dx + dy * dy + dz * dz);
                        dx /= dLen; dy /= dLen; dz /= dLen;
                        float power = explosionSize * (0.7F + worldObj.rand.nextFloat() * 0.6F);
                        double px = explosionX;
                        double py = explosionY;
                        double pz = explosionZ;

                        for (; power > 0.0F; power -= 0.3F) {
                            int bx = MathHelper.floor_double(px);
                            int by = MathHelper.floor_double(py);
                            int bz = MathHelper.floor_double(pz);
                            Block block = worldObj.getBlock(bx, by, bz);

                            if (block.getMaterial() != Material.air) {
                                float resistance = exploder != null ?
                                        block.getExplosionResistance(exploder) :
                                        block.getExplosionResistance(null);
                                power -= (resistance + 0.3F) * 0.3F;
                            }

                            if (power > 0.0F && block.canEntityDestroy(worldObj, bx, by, bz, exploder)) {
                                set.add(new BlockPos(bx, by, bz));
                            }

                            px += dx * 0.3D;
                            py += dy * 0.3D;
                            pz += dz * 0.3D;
                        }
                    }
                }
            }
        }
        this.affectedBlockPositions.addAll(set);

        float f3 = this.explosionSize * 2.0F;
        int minX = MathHelper.floor_double(explosionX - f3 - 1.0D);
        int maxX = MathHelper.floor_double(explosionX + f3 + 1.0D);
        int minY = MathHelper.floor_double(explosionY - f3 - 1.0D);
        int maxY = MathHelper.floor_double(explosionY + f3 + 1.0D);
        int minZ = MathHelper.floor_double(explosionZ - f3 - 1.0D);
        int maxZ = MathHelper.floor_double(explosionZ + f3 + 1.0D);

        List<Entity> entities = worldObj.getEntitiesWithinAABBExcludingEntity(exploder,
                AxisAlignedBB.getBoundingBox(minX, minY, minZ, maxX, maxY, maxZ));

        for (Entity entity : entities) {
            double distanceRatio = entity.getDistance(explosionX, explosionY, explosionZ) / f3;
            if (distanceRatio > 1.0D) continue;

            double dx = entity.posX - explosionX;
            double dy = entity.posY + entity.getEyeHeight() - explosionY;
            double dz = entity.posZ - explosionZ;
            double dist = MathHelper.sqrt_double(dx * dx + dy * dy + dz * dz);

            if (dist != 0.0D) {
                dx /= dist;
                dy /= dist;
                dz /= dist;

                double d10 = (1.0D - distanceRatio) * 1.0D;
                double knockback = 0.5D;

                if (entity instanceof EntityLivingBase) {
                    knockback = EnchantmentProtection.func_92092_a((EntityLivingBase) entity, d10);
                }

                entity.motionX += dx * knockback * 0.25;
                entity.motionY += dy * knockback * 0.25;
                entity.motionZ += dz * knockback * 0.25;

                if (entity instanceof EntityPlayer && !((EntityPlayer) entity).capabilities.disableDamage) {
                    playerKnockbackMap.put((EntityPlayer) entity, new Vec3d(dx * d10, dy * d10, dz * d10));
                }

                if (!(entity instanceof EntityLivingBase)) continue;
                entity.attackEntityFrom(DamageSource.setExplosionSource(this), (float) ((d10 * d10 + d10) / 2.0D * 7.0D * f3 + 1.0D) / 6);
            }
        }
    }

    @Override
    public void doExplosionB(boolean spawnParticles) {
        for (BlockPos pos : this.affectedBlockPositions) {
            int x = pos.getX();
            int y = pos.getY();
            int z = pos.getZ();
            Block block = worldObj.getBlock(x, y, z);
            int meta = worldObj.getBlockMetadata(x, y, z);

            if (!worldObj.isRemote && block.getMaterial() != Material.air) {
                for (int i = 0; i < 3; ++i) {
                    double px = x + worldObj.rand.nextFloat();
                    double py = y + worldObj.rand.nextFloat();
                    double pz = z + worldObj.rand.nextFloat();

                    double dx = px - explosionX;
                    double dy = py - explosionY;
                    double dz = pz - explosionZ;
                    double dist = MathHelper.sqrt_double(dx * dx + dy * dy + dz * dz);
                    dx /= dist;
                    dy /= dist;
                    dz /= dist;

                    double scale = 0.5D / (dist / this.explosionSize + 0.1D);
                    scale *= (worldObj.rand.nextFloat() * worldObj.rand.nextFloat() + 0.3F);
                    dx *= scale;
                    dy *= scale;
                    dz *= scale;

                    // Block crack particles use ID: "blockcrack_" + (blockId + (meta << 12))
                    int blockID = Block.getIdFromBlock(block);
                    String particleName = "blockcrack_" + (blockID + (meta << 12));

                    worldObj.spawnParticle(particleName, px, py, pz, dx, dy, dz);
                }
            }

            if (!worldObj.isRemote) {
                EntityFallingBlock entity = new EntityFallingBlock(worldObj, x + 0.5D, y + 0.5D, z + 0.5D, block, meta);
                worldObj.spawnEntityInWorld(entity);
                double d5 = entity.posX - this.explosionX;
                double d9 = entity.posZ - this.explosionZ;
                double d11 = 0.6D;
                entity.motionX += d5 * d11;
                entity.motionY += 0.7F;
                entity.motionZ += d9 * d11;

            }
        }
    }


    public Map<EntityPlayer, Vec3d> getPlayerKnockbackMap() {
        return this.playerKnockbackMap;
    }

    @Override
    public EntityLivingBase getExplosivePlacedBy() {
        return this.exploder == null ? null : (this.exploder instanceof EntityTNTPrimed ? ((EntityTNTPrimed) this.exploder).getTntPlacedBy() : (this.exploder instanceof EntityLivingBase ? (EntityLivingBase) this.exploder : null));
    }

    public void clearAffectedBlockPositions() {
        this.affectedBlockPositions.clear();
    }

    public List<BlockPos> getAffectedBlockPositions() {
        return this.affectedBlockPositions;
    }

    public Vec3d getPosition() {
        return this.position;
    }
}