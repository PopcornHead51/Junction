package com.example.examplemod.entities.worm;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

public class EntityWyrmSpit extends EntityThrowable {

    private static final float HIT_DAMAGE   = 35.0F;
    private static final int   POISON_TICKS = 60;
    private static final int   POISON_AMP   = 0;

    // Projectile speed in blocks/tick. Slow enough to be dodgeable but fast
    // enough to be threatening. Gravity is set via getGravityVelocity().
    private static final double PROJ_SPEED = 0.5D;

    public EntityWyrmSpit(World world) {
        super(world);
    }

    public EntityWyrmSpit(World world, EntityLivingBase thrower) {
        super(world, thrower);
    }

    // ── Predictive aim ────────────────────────────────────────────────────
    // Called by mouth segments instead of setThrowableHeading().
    // Solves for the launch angle that will intercept the player at their
    // predicted future position, accounting for:
    //   - player's current XZ velocity
    //   - projectile travel time at PROJ_SPEED
    //   - gravity on the projectile
    //
    // We use a first-order approximation: estimate travel time from the
    // current distance, predict where the player will be after that time,
    // then aim at the predicted position. One iteration is enough at these
    // speeds to be visually convincing.
    public void aimAt(EntityPlayer player) {
        double sx = this.posX;
        double sy = this.posY + this.getEyeHeight();
        double sz = this.posZ;

        double tx = player.posX;
        double ty = player.posY + player.getEyeHeight();
        double tz = player.posZ;

        // Step 1: raw distance → rough time-of-flight estimate.
        double dx0 = tx - sx;
        double dy0 = ty - sy;
        double dz0 = tz - sz;
        double dist = Math.sqrt(dx0*dx0 + dy0*dy0 + dz0*dz0);
        double tof  = dist / PROJ_SPEED; // ticks

        // Step 2: predict player position after tof ticks using current velocity.
        // motionX/Z are blocks/tick; motionY includes their jump/fall.
        double predX = tx + player.motionX * tof;
        double predY = ty + player.motionY * tof;
        double predZ = tz + player.motionZ * tof;

        // Step 3: vector to predicted position.
        double dx = predX - sx;
        double dy = predY - sy;
        double dz = predZ - sz;

        // Step 4: compensate for gravity over the flight.
        // A projectile with gravity g launched at vy will drop g*tof*0.5 blocks
        // over tof ticks (sum of arithmetic series: g + 2g + … = g*tof*(tof+1)/2,
        // approximated as g*tof^2/2 for large tof). We add that back to dy so the
        // arc lands on the target rather than falling short.
        double g = this.getGravityVelocity(); // blocks/tick²
        dy += g * tof * tof * 0.5;

        // Step 5: normalise and scale to PROJ_SPEED.
        double len = Math.sqrt(dx*dx + dy*dy + dz*dz);
        if (len < 1e-6) return;

        this.motionX = (dx / len) * PROJ_SPEED;
        this.motionY = (dy / len) * PROJ_SPEED;
        this.motionZ = (dz / len) * PROJ_SPEED;
    }

    // ── Impact ────────────────────────────────────────────────────────────

    @Override
    protected void onImpact(MovingObjectPosition mop) {
        if (mop.entityHit instanceof EntityWormSegment) return;

        if (mop.entityHit instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) mop.entityHit;
            player.attackEntityFrom(
                    DamageSource.causeThrownDamage(this, this.getThrower()), HIT_DAMAGE);
            player.addPotionEffect(
                    new PotionEffect(Potion.poison.id, POISON_TICKS, POISON_AMP));
        }

        // Splash particles on any impact.
        if (this.worldObj.isRemote) {
            for (int i = 0; i < 12; i++) {
                com.example.examplemod.particle.WormClientParticles.spawnEmissiveDust(
                        this.worldObj,
                        this.posX + (this.rand.nextDouble() - 0.5) * this.width,
                        this.posY + this.rand.nextDouble() * this.height,
                        this.posZ + (this.rand.nextDouble() - 0.5) * this.width,
                        0.0F, 1.0F, 0.0F);
            }
        }

        if (!this.worldObj.isRemote) {
            this.setDead();
        }
    }

    // ── Trail particles ───────────────────────────────────────────────────

    @Override
    public void onUpdate() {
        super.onUpdate();
        if (this.worldObj.isRemote) {
            for (int i = 0; i < 2; i++) {
                com.example.examplemod.particle.WormClientParticles.spawnEmissiveDust(
                        this.worldObj,
                        this.posX + (this.rand.nextDouble() - 0.5) * this.width,
                        this.posY + this.rand.nextDouble() * this.height,
                        this.posZ + (this.rand.nextDouble() - 0.5) * this.width,
                        0.0F, 1.0F, 0.0F);
            }
        }
    }

    // Slow gravity — gives a visible arc over medium distances.
    @Override
    protected float getGravityVelocity() {
        return 0.015F;
    }
}