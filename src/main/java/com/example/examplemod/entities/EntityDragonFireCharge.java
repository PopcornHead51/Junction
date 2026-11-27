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
 * Dragon fire charge — ported from I&F 1.12.2.
 *
 * 1.7.10: EntityFireball already handles motion/acceleration and calls
 * onImpact(MovingObjectPosition) on collision. No ProjectileHelper needed.
 */
public class EntityDragonFireCharge extends EntityFireball {

    public int ticksInAir;

    public EntityDragonFireCharge(World world) {
        super(world);
        this.setSize(1.0F, 1.0F);
    }

    public EntityDragonFireCharge(World world,
                                  double posX, double posY, double posZ,
                                  double accelX, double accelY, double accelZ) {
        super(world, posX, posY, posZ, accelX, accelY, accelZ);
        normalise(accelX, accelY, accelZ);
        this.setSize(1.0F, 1.0F);
    }

    public EntityDragonFireCharge(World world, EntityDragonBase shooter,
                                  double accelX, double accelY, double accelZ) {
        super(world, shooter, accelX, accelY, accelZ);
        normalise(accelX, accelY, accelZ);
        this.setSize(1.0F, 1.0F);
    }

    private void normalise(double ax, double ay, double az) {
        double len = MathHelper.sqrt_double(ax*ax + ay*ay + az*az);
        if (len > 0) {
            // 0.04 = slow enough that the ray-trace collision in EntityFireball.onUpdate()
            // reliably hits blocks before the projectile skips through them.
            this.accelerationX = ax / len * 0.04D;
            this.accelerationY = ay / len * 0.04D;
            this.accelerationZ = az / len * 0.04D;
        }
    }

    @Override
    public void onUpdate() {
        // Client-side particles
        if (worldObj.isRemote) {
            for (int i = 0; i < 4; i++) {
                worldObj.spawnParticle("flame",
                        posX + (rand.nextDouble()-0.5D)*width,
                        posY + (rand.nextDouble()-0.5D)*width,
                        posZ + (rand.nextDouble()-0.5D)*width, 0, 0, 0);
                if (i == 0) worldObj.spawnParticle("smoke", posX, posY, posZ, 0, 0.02, 0);
            }
        }
        if (isInWater()) { setDead(); return; }
        // Explicit block ray-trace before movement to catch thin-wall cases that
        // EntityFireball.onUpdate() misses when the projectile travels > 1 block/tick.
        if (!worldObj.isRemote) {
            net.minecraft.util.Vec3 from = net.minecraft.util.Vec3.createVectorHelper(posX, posY, posZ);
            net.minecraft.util.Vec3 to = net.minecraft.util.Vec3.createVectorHelper(
                    posX + motionX + accelerationX,
                    posY + motionY + accelerationY,
                    posZ + motionZ + accelerationZ);
            net.minecraft.util.MovingObjectPosition pre = worldObj.rayTraceBlocks(from, to);
            if (pre != null && pre.typeOfHit == net.minecraft.util.MovingObjectPosition.MovingObjectType.BLOCK) {
                onImpact(pre);
                return;
            }
        }
        super.onUpdate(); // handles motion, acceleration, and collision callback
        setFire(1);
        ticksInAir++;
    }

    @Override
    protected void onImpact(MovingObjectPosition mop) {
        if (worldObj.isRemote) return;

        EntityDragonBase dragon = (shootingEntity instanceof EntityDragonBase)
                ? (EntityDragonBase) shootingEntity : null;

        if (mop.entityHit != null && !(mop.entityHit instanceof EntityFireDragon)) {
            Entity hit = mop.entityHit;
            // Never damage the shooting dragon itself (self-immunity)
            if (dragon != null && hit == dragon) return;
            // Also block hits on multi-part entities that belong to the shooter
            if (dragon != null && dragon.isEntityEqual(hit)) return;
            // Don't hurt the shooter's tamed pets (same owner)
            if (dragon != null && hit instanceof EntityTameable) {
                EntityTameable pet = (EntityTameable) hit;
                if (dragon.getOwner() != null && pet.getOwner() != null
                        && dragon.getOwner().equals(pet.getOwner())) return;
            }
            // Other dragons ARE valid targets — only the shooter itself is immune
            // damage — use dragon as source if available, else fire damage
            if (dragon != null) {
                hit.attackEntityFrom(DamageSource.causeMobDamage(dragon), 10.0F);
            } else {
                hit.attackEntityFrom(DamageSource.onFire, 10.0F);
            }
            hit.setFire(5);
            if (hit instanceof EntityLivingBase && dragon != null)
                net.minecraft.enchantment.EnchantmentHelper.func_151384_a(dragon, hit);
        }

        if (dragon != null) {
            int bx = MathHelper.floor_double(posX);
            int by = MathHelper.floor_double(posY);
            int bz = MathHelper.floor_double(posZ);
            DragonDestructionManager.destroyAreaFire(worldObj, bx, by, bz, dragon);
            dragon.randomizeAttacks();
        }
        setDead();
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) { return false; }

    public boolean isFireballFiery() { return true; }
}