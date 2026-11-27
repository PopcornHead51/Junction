package com.example.examplemod.entities;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;

/**
 * Flight steering for dragons.
 *
 * Rewritten to mirror EntityHippogryph.flyTowardsTarget() exactly:
 * directly manipulate motionX/Y/Z and rotationYaw rather than using a
 * MoveHelper (which doesn't exist in 1.7.10 for flying entities).
 */
public class DragonFlightManager {

    private final EntityDragonBase dragon;
    private Vec3 flightTarget;

    public DragonFlightManager(EntityDragonBase dragon) {
        this.dragon = dragon;
    }

    public void onSetAttackTarget(EntityLivingBase newTarget) {
        // Clear old flight target so we pick a new one relative to the new enemy
        if (newTarget != null) flightTarget = null;
    }

    public void update() {
        EntityLivingBase attackTarget = dragon.getAttackTarget();

        // ── With a live attack target ─────────────────────────────────────
        if (attackTarget != null && !attackTarget.isDead) {
            if (dragon.airAttack == DragonAIAttacks.Air.TACKLE) {
                // Dive straight at the target
                setFlightTarget(Vec3.createVectorHelper(
                        attackTarget.posX,
                        attackTarget.posY + attackTarget.height * 0.5,
                        attackTarget.posZ));
            } else if (dragon.airAttack == DragonAIAttacks.Air.HOVER_BLAST) {
                // Hover above target and breathe fire
                float hoverHeight = 5 + dragon.getDragonStage() * 2;
                if (dragon.getDistanceToEntity(attackTarget) < 4
                        || dragon.getDistanceToEntity(attackTarget) > 30
                        || flightTarget == null) {
                    int r = 20;
                    setFlightTarget(Vec3.createVectorHelper(
                            attackTarget.posX + dragon.getRNG().nextInt(r) - r / 2,
                            attackTarget.posY + hoverHeight,
                            attackTarget.posZ + dragon.getRNG().nextInt(r) - r / 2));
                }
            } else {
                // SCORCH_STREAM: fly past and breathe
                float hoverHeight = 5 + dragon.getDragonStage() * 2;
                if (flightTarget == null) {
                    setFlightTarget(Vec3.createVectorHelper(
                            attackTarget.posX,
                            attackTarget.posY + hoverHeight,
                            attackTarget.posZ));
                }
                dragon.tryScorchTarget();
            }
        } else {
            // ── No target: wander in the air ─────────────────────────────
            boolean needNew = flightTarget == null
                    || dragon.getDistance(flightTarget.xCoord, flightTarget.yCoord, flightTarget.zCoord) < 4
                    || !dragon.worldObj.isAirBlock(
                    MathHelper.floor_double(flightTarget.xCoord),
                    MathHelper.floor_double(flightTarget.yCoord),
                    MathHelper.floor_double(flightTarget.zCoord));
            if (needNew) {
                int[] block = getBlockInView();
                if (block != null) {
                    setFlightTarget(Vec3.createVectorHelper(block[0] + 0.5, block[1] + 0.5, block[2] + 0.5));
                }
            }
        }

        // ── Steer toward flight target — hippogryph flyTowardsTarget pattern ──
        if (flightTarget != null) {
            // Clamp height
            double maxY = 250;
            double ty = Math.min(flightTarget.yCoord, maxY);

            double tx = flightTarget.xCoord - dragon.posX;
            double dy = ty - dragon.posY;
            double tz = flightTarget.zCoord - dragon.posZ;

            // Nudge motion toward target — same constants as hippogryph
            double steer = 0.1D * 2;
            dragon.motionX += (Math.signum(tx) * 0.5D - dragon.motionX) * steer;
            dragon.motionY += (Math.signum(dy) * 0.5D - dragon.motionY) * steer;
            dragon.motionZ += (Math.signum(tz) * 0.5D - dragon.motionZ) * steer;

            // Counteract downward motion (anti-gravity)
            if (dragon.motionY < -0.05D) dragon.motionY *= 0.8D;

            // Face movement direction
            float angle = (float)(Math.atan2(dragon.motionZ, dragon.motionX) * 180.0D / Math.PI) - 90.0F;
            float rotation = MathHelper.wrapAngleTo180_float(angle - dragon.rotationYaw);
            dragon.moveForward = 0.5F;
            dragon.prevRotationYaw = dragon.rotationYaw;
            dragon.rotationYaw += rotation;
            dragon.renderYawOffset = dragon.rotationYaw;

            // Mark airborne so vanilla physics doesn't apply full gravity
            dragon.isAirBorne = true;
        }
    }

    private void setFlightTarget(Vec3 v) { this.flightTarget = v; }

    private int[] getBlockInView() {
        for (int attempt = 0; attempt < 8; attempt++) {
            float angle = dragon.rotationYaw + dragon.getRNG().nextFloat() * 60 - 30;
            int dist = 10 + dragon.getRNG().nextInt(20);
            int x = (int)(dragon.posX + dist * MathHelper.sin(-angle * 0.017453292F));
            int z = (int)(dragon.posZ + dist * MathHelper.cos(-angle * 0.017453292F));
            int y = Math.min((int) dragon.posY + 5 + dragon.getRNG().nextInt(10), 250);
            if (dragon.worldObj.isAirBlock(x, y, z) && dragon.worldObj.isAirBlock(x, y + 1, z)) {
                return new int[]{x, y, z};
            }
        }
        return null;
    }
}