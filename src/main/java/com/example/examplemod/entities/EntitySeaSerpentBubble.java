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
 * 1.7.10 port of I&F EntitySeaSerpentBubbles.
 *
 * A slow water-bubble projectile fired by the sea serpent's ranged attack.
 * Extends EntityFireball for built-in motion/acceleration and onImpact callback.
 * Unlike fire charges, this does NOT set the target on fire.
 *
 * Differences from EntityDragonIceCharge:
 *  - Lower acceleration (0.03) — slower, more ominous arc
 *  - Deals damage scaled to the shooter's attack damage attribute
 *  - Applies slowness effect on hit (water-soaked)
 *  - Spawns water bubble particles while in flight
 *  - Not extinguished by water (it IS water)
 *  - Fixed size: 0.8 × 0.8
 */
public class EntitySeaSerpentBubble extends EntityFireball {

    private EntitySeaSerpent shooter;

    // ── No-arg constructor required by EntityList ─────────────────────────
    public EntitySeaSerpentBubble(World world) {
        super(world);
        this.setSize(0.8F, 0.8F);
    }

    public EntitySeaSerpentBubble(World world, EntitySeaSerpent shooter,
                                  double accelX, double accelY, double accelZ) {
        super(world, shooter, accelX, accelY, accelZ);
        this.shooter = shooter;
        normalise(accelX, accelY, accelZ);
        this.setSize(0.8F, 0.8F);
    }

    private void normalise(double ax, double ay, double az) {
        double len = MathHelper.sqrt_double(ax*ax + ay*ay + az*az);
        if (len > 0) {
            this.accelerationX = ax / len * 0.03D;
            this.accelerationY = ay / len * 0.03D;
            this.accelerationZ = az / len * 0.03D;
        }
    }

    @Override
    public void onUpdate() {
        // Water bubble particles in flight
        if (worldObj.isRemote) {
            for (int i = 0; i < 3; i++) {
                worldObj.spawnParticle("bubble",
                        posX + (rand.nextDouble() - 0.5) * width,
                        posY + (rand.nextDouble() - 0.5) * width,
                        posZ + (rand.nextDouble() - 0.5) * width,
                        0, 0.02, 0);
            }
            worldObj.spawnParticle("splash",
                    posX, posY, posZ, 0, 0.1, 0);
        }
        super.onUpdate();
    }

    @Override
    protected void onImpact(MovingObjectPosition mop) {
        if (worldObj.isRemote) return;

        if (mop.entityHit != null) {
            Entity hit = mop.entityHit;

            // Never damage the shooter
            if (shooter != null && hit == shooter) return;
            if (shooter != null && shooter.isEntityEqual(hit)) return;

            // Sea serpents are never tamed so there are no owned pets to protect.

            // Determine damage
            float damage = shooter != null
                    ? (float) shooter.getEntityAttribute(
                    net.minecraft.entity.SharedMonsterAttributes.attackDamage).getAttributeValue()
                    : 6F;

            if (shooter != null) {
                hit.attackEntityFrom(DamageSource.causeMobDamage(shooter), damage);
            } else {
                hit.attackEntityFrom(DamageSource.magic, damage);
            }

            // Slow the target (water pressure effect)
            if (hit instanceof EntityLivingBase) {
                ((EntityLivingBase) hit).addPotionEffect(
                        new net.minecraft.potion.PotionEffect(
                                net.minecraft.potion.Potion.moveSlowdown.id, 60, 1));
                hit.motionX *= 0.6;
                hit.motionZ *= 0.6;
            }

            if (shooter != null && hit instanceof EntityLivingBase)
                net.minecraft.enchantment.EnchantmentHelper.func_151384_a(shooter, (EntityLivingBase) hit);
        }

        // Splash particles on impact
        if (worldObj.isRemote) {
            for (int i = 0; i < 8; i++) {
                worldObj.spawnParticle("splash",
                        posX + (rand.nextDouble() - 0.5) * 2,
                        posY + rand.nextDouble(),
                        posZ + (rand.nextDouble() - 0.5) * 2,
                        rand.nextGaussian() * 0.1, rand.nextDouble() * 0.2,
                        rand.nextGaussian() * 0.1);
            }
        }

        setDead();
    }

    @Override
    public boolean attackEntityFrom(DamageSource src, float amount) { return false; }

    public boolean isFireballFiery() { return false; }

    // Not extinguished by water
    @Override
    public boolean handleWaterMovement() { return false; }
}