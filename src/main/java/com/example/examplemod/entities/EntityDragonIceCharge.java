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
 * 1.7.10 port of I&F EntityDragonIceCharge.
 *
 * Mirrors EntityDragonFireCharge exactly, with these ice-specific differences:
 *  - isFireballFiery() returns false (does not set targets on fire)
 *  - Not extinguished by water (ice charge travels through water like I&F)
 *  - onImpact applies cold slow and ice block transforms (not fire)
 *  - Particles are snowshovel/cloud instead of flame/smoke
 *  - acceleration factor 0.07 (same as I&F, slightly higher than fire at 0.04)
 */
public class EntityDragonIceCharge extends EntityFireball {

    public int ticksInAir;

    public EntityDragonIceCharge(World world) {
        super(world);
        this.setSize(1.0F, 1.0F);
    }

    public EntityDragonIceCharge(World world,
                                 double posX, double posY, double posZ,
                                 double accelX, double accelY, double accelZ) {
        super(world, posX, posY, posZ, accelX, accelY, accelZ);
        normalise(accelX, accelY, accelZ);
        this.setSize(1.0F, 1.0F);
    }

    public EntityDragonIceCharge(World world, EntityDragonBase shooter,
                                 double accelX, double accelY, double accelZ) {
        super(world, shooter, accelX, accelY, accelZ);
        normalise(accelX, accelY, accelZ);
        this.setSize(1.0F, 1.0F);
    }

    private void normalise(double ax, double ay, double az) {
        double len = MathHelper.sqrt_double(ax*ax + ay*ay + az*az);
        if (len > 0) {
            // 0.07 matches I&F EntityDragonIceCharge (slightly faster than fire's 0.04)
            this.accelerationX = ax / len * 0.07D;
            this.accelerationY = ay / len * 0.07D;
            this.accelerationZ = az / len * 0.07D;
        }
    }

    @Override
    public void onUpdate() {
        // Client-side ice particles
        if (worldObj.isRemote) {
            net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getMinecraft();
            for (int i = 0; i < 8; i++) {
                com.example.examplemod.particle.ParticleDragonFrost p =
                        new com.example.examplemod.particle.ParticleDragonFrost(
                                worldObj,
                                posX + (rand.nextDouble()-0.5D) * width * 2,
                                posY + (rand.nextDouble()-0.5D) * width * 2,
                                posZ + (rand.nextDouble()-0.5D) * width * 2,
                                0, 0, 0, 1.0F);
                mc.effectRenderer.addEffect(p);
            }
        }
        // Extinguish immediately — ice charge must never be on fire
        if (isBurning()) extinguish();
        // Ice charge does NOT die in water (unlike fire charge) — mirrors I&F
        if (!worldObj.isRemote) {
            net.minecraft.util.Vec3 from = net.minecraft.util.Vec3.createVectorHelper(posX, posY, posZ);
            net.minecraft.util.Vec3 to = net.minecraft.util.Vec3.createVectorHelper(
                    posX + motionX + accelerationX,
                    posY + motionY + accelerationY,
                    posZ + motionZ + accelerationZ);
            net.minecraft.util.MovingObjectPosition pre = worldObj.rayTraceBlocks(from, to);
            if (pre != null && pre.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK) {
                onImpact(pre);
                return;
            }
        }
        super.onUpdate();
        ticksInAir++;
    }

    @Override
    protected void onImpact(MovingObjectPosition mop) {
        if (worldObj.isRemote) return;

        EntityDragonBase dragon = (shootingEntity instanceof EntityDragonBase)
                ? (EntityDragonBase) shootingEntity : null;

        if (mop.entityHit != null  && !(mop.entityHit instanceof EntityIceDragon)) {
            Entity hit = mop.entityHit;
            if (dragon != null && hit == dragon) return;
            if (dragon != null && dragon.isEntityEqual(hit)) return;
            if (dragon != null && hit instanceof EntityTameable) {
                EntityTameable pet = (EntityTameable) hit;
                if (dragon.getOwner() != null && pet.getOwner() != null
                        && dragon.getOwner().equals(pet.getOwner())) return;
            }
            // Apply ice damage (cold, not fire) — mirrors I&F dragonIce DamageSource
            if (dragon != null) {
                hit.attackEntityFrom(DamageSource.causeMobDamage(dragon), 10.0F);
            } else {
                hit.attackEntityFrom(DamageSource.generic, 10.0F);
            }
            // Slow down the target — mirrors I&F FrozenEntityProperties.setFrozenFor()
            if (hit instanceof EntityLivingBase) {
                hit.motionX *= 0.4;
                hit.motionZ *= 0.4;
            }
            if (hit instanceof EntityLivingBase && dragon != null)
                net.minecraft.enchantment.EnchantmentHelper.func_151384_a(dragon, hit);
        }

        if (dragon != null) {
            int bx = MathHelper.floor_double(posX);
            int by = MathHelper.floor_double(posY);
            int bz = MathHelper.floor_double(posZ);
            DragonDestructionManager.destroyAreaIce(worldObj, bx, by, bz, dragon);
            dragon.randomizeAttacks();
        }
        setDead();
    }

    @Override
    public boolean attackEntityFrom(DamageSource source, float amount) { return false; }

    /** Prevent EntityFireball.onUpdate() from setting us on fire each tick. */
    @Override
    public void setFire(int seconds) { /* no-op */ }

    /** Renderer checks this — always false so no fire overlay is drawn. */
    @Override
    public boolean isBurning() { return false; }

    public boolean isFireballFiery() { return false; }
}