package com.example.examplemod.entities;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.projectile.EntityFireball;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

/**
 * 1.7.10 port of I&F EntityDragonLightningCharge.
 *
 * Key behaviour:
 *  - On impact: spawns EntityLightningBolt at impact point for visual effect
 *  - Deals DamageSource.magic (lightning damage equivalent in 1.7.10)
 *  - Calls DragonDestructionManager.destroyAreaLightningCharge on both entity and block hits
 *  - isFireballFiery() = false; never sets entities on fire
 *  - setFire() / isBurning() suppressed (same as ice charge)
 */
public class EntityDragonLightningCharge extends EntityFireball {

    public int ticksInAir;

    public EntityDragonLightningCharge(World world) {
        super(world);
        setSize(1.0F, 1.0F);
    }

    public EntityDragonLightningCharge(World world,
                                       double posX, double posY, double posZ,
                                       double accelX, double accelY, double accelZ) {
        super(world, posX, posY, posZ, accelX, accelY, accelZ);
        normalise(accelX, accelY, accelZ);
        setSize(1.0F, 1.0F);
    }

    public EntityDragonLightningCharge(World world, EntityDragonBase shooter,
                                       double accelX, double accelY, double accelZ) {
        super(world, shooter, accelX, accelY, accelZ);
        normalise(accelX, accelY, accelZ);
        setSize(1.0F, 1.0F);
    }

    private void normalise(double ax, double ay, double az) {
        double len = MathHelper.sqrt_double(ax*ax + ay*ay + az*az);
        if (len > 0) {
            accelerationX = ax / len * 0.07D;
            accelerationY = ay / len * 0.07D;
            accelerationZ = az / len * 0.07D;
        }
    }

    @Override
    public void onUpdate() {
        // Suppress fire
        if (isBurning()) extinguish();

        // Client particles
        if (worldObj.isRemote) {
            for (int i = 0; i < 4; i++) {
                worldObj.spawnParticle("reddust",
                        posX + (rand.nextDouble()-0.5)*width*2,
                        posY + (rand.nextDouble()-0.5)*width*2,
                        posZ + (rand.nextDouble()-0.5)*width*2,
                        0.3, 0.3, 1.0); // blue-tinted
            }
            worldObj.spawnParticle("smoke",
                    posX, posY, posZ, 0, 0.02, 0);
        }

        super.onUpdate();
        ticksInAir++;
    }

    @Override
    protected void onImpact(MovingObjectPosition mop) {
        if (worldObj.isRemote) return;

        EntityDragonBase dragon = (shootingEntity instanceof EntityDragonBase)
                ? (EntityDragonBase) shootingEntity : null;

        if (mop.entityHit != null  && !(mop.entityHit instanceof EntityLightningDragon)) {
            Entity hit = mop.entityHit;
            if (dragon != null && dragon.isEntityEqual(hit)) return;
            // Check multipart hitboxes
            if (dragon != null) {
                for (net.ilexiconn.llibrary.server.entity.multipart.PartEntity part : dragon.getParts())
                    if (part == hit) return;
            }
            if (dragon != null && hit instanceof EntityTameable) {
                EntityTameable pet = (EntityTameable) hit;
                if (dragon.getOwner() != null && pet.getOwner() != null
                        && dragon.getOwner().getEntityId() == pet.getOwner().getEntityId()) return;
            }
            // Lightning damage
            hit.attackEntityFrom(DamageSource.magic, 10.0F);
            if (hit instanceof EntityLivingBase) {
                double dx = (dragon != null ? dragon.posX : posX) - hit.posX;
                double dz = (dragon != null ? dragon.posZ : posZ) - hit.posZ;
                ((EntityLivingBase) hit).knockBack(hit, 0.3F, dx, dz);
                if (dragon != null)
                    net.minecraft.enchantment.EnchantmentHelper.func_151384_a(dragon, (EntityLivingBase) hit);
            }
        }

        if (dragon != null) {
            DragonDestructionManager.destroyAreaLightningCharge(
                    worldObj,
                    MathHelper.floor_double(posX),
                    MathHelper.floor_double(posY),
                    MathHelper.floor_double(posZ), dragon);
            dragon.randomizeAttacks();
        }
        setDead();
    }

    @Override public boolean attackEntityFrom(DamageSource s, float a) { return false; }
    @Override public void    setFire(int s)  { /* no-op */ }
    @Override public boolean isBurning()     { return false; }
    public    boolean isFireballFiery()      { return false; }
}