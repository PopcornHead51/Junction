package com.example.examplemod.Rendering.Entity.util;

import com.example.examplemod.entities.EntityDragonBase;
import net.minecraft.block.Block;
import net.minecraft.util.MathHelper;

/*
 * Port of I&F LegSolver (originally from JurassiCraft by paul101, used with permission).
 *
 * 1.7.10 API changes from 1.12:
 *   BlockPos          -> int x, y, z
 *   IBlockState       -> Block (via worldObj.getBlock)
 *   getCollisionBoundingBox(world, pos) -> block.getCollisionBoundingBoxFromPool(worldObj, x, y, z)
 *   entity.world      -> entity.worldObj
 *   MathHelper.clamp  -> MathHelper.clamp_float
 */
public class LegSolver {

    public final Leg[] legs;

    public LegSolver(Leg... legs) {
        this.legs = legs;
    }

    public final void update(EntityDragonBase entity, float scale) {
        this.update(entity, entity.renderYawOffset, scale);
    }

    public final void update(EntityDragonBase entity, float yaw, float scale) {
        double sideTheta   = yaw / (180.0 / Math.PI);
        double sideX       = Math.cos(sideTheta) * scale;
        double sideZ       = Math.sin(sideTheta) * scale;
        double forwardTheta = sideTheta + Math.PI / 2;
        double forwardX    = Math.cos(forwardTheta) * scale;
        double forwardZ    = Math.sin(forwardTheta) * scale;
        for (Leg leg : this.legs) {
            leg.update(entity, sideX, sideZ, forwardX, forwardZ, scale);
        }
    }

    // ── Leg ──────────────────────────────────────────────────────────────────

    public static final class Leg {

        public final float forward;
        public final float side;
        private final float range;
        private float height;
        private float prevHeight;

        public Leg(float forward, float side, float range, boolean isWing) {
            this.forward = forward;
            this.side    = side;
            this.range   = range;
        }

        public final float getHeight(float delta) {
            return this.prevHeight + (this.height - this.prevHeight) * delta;
        }

        public void update(EntityDragonBase entity,
                           double sideX, double sideZ,
                           double forwardX, double forwardZ,
                           float scale) {
            this.prevHeight = this.height;
            double posY = entity.posY;
            float settledHeight = this.settle(entity,
                    entity.posX + sideX * this.side + forwardX * this.forward,
                    posY,
                    entity.posZ + sideZ * this.side + forwardZ * this.forward,
                    this.height);
            this.height = MathHelper.clamp_float(settledHeight,
                    -this.range * scale, this.range * scale);
        }

        /**
         * Probe the ground height at (x, posY, z) and return the vertical
         * offset the leg should reach.  Mirrors I&F Leg.settle() exactly,
         * with 1.7.10 block-state API.
         */
        private float settle(EntityDragonBase entity,
                             double x, double y, double z,
                             float height) {
            int bx = MathHelper.floor_double(x);
            int by = MathHelper.floor_double(y + 1e-3);
            int bz = MathHelper.floor_double(z);
            float dist = getDistance(entity, bx, by, bz);
            if (1 - dist < 1e-3) {
                dist = getDistance(entity, bx, by - 1, bz) + (float)(y % 1);
            } else {
                dist -= 1 - (y % 1);
            }
            if (entity.onGround && height <= dist) {
                return height == dist ? height
                        : Math.min(height + getFallSpeed(), dist);
            } else if (height > 0) {
                return Math.max(height - getRiseSpeed(), dist);
            }
            return height;
        }

        /**
         * Returns the normalised "gap" above a block at (bx, by, bz).
         * 0 = full solid block, 1 = air / no collision.
         * Mirrors I&F Leg.getDistance() with 1.7.10 block API.
         */
        private float getDistance(EntityDragonBase entity, int bx, int by, int bz) {
            Block block = entity.worldObj.getBlock(bx, by, bz);
            if (block == null || block.isAir(entity.worldObj, bx, by, bz)) {
                return 1.0F;
            }
            // getCollisionBoundingBoxFromPool returns null for non-solid blocks
            net.minecraft.util.AxisAlignedBB aabb =
                    block.getCollisionBoundingBoxFromPool(entity.worldObj, bx, by, bz);
            if (aabb == null) return 1.0F;
            float top = (float) Math.min(aabb.maxY - by, 1.0);
            return 1.0F - top;
        }

        protected float getFallSpeed() { return 0.25F; }
        protected float getRiseSpeed() { return 0.25F; }
    }
}
