package com.example.examplemod.immersive;

import net.minecraft.nbt.NBTTagCompound;

/**
 * One end of a pair made with the portal gadget: a flat opening with a position and a direction.
 * Yaw works as it does for players: 0 is south, 90 is west. An upright end faces along its yaw. A flat end faces up
 * or down, and its yaw is where its top edge points. Tilt then tips either kind back over its width: the front of an
 * upright end turns up for positive values and down for negative ones.
 */
public class PortalEnd {

    public final int dimension;
    /** The middle of the opening. */
    public final double x, y, z;
    public final double yaw;
    public final boolean flat;
    /** Flat ends only: the front faces down instead of up. */
    public final boolean down;
    /** From -90 to 90. */
    public final double tilt;

    public PortalEnd(int dimension, double x, double y, double z, double yaw, boolean flat, boolean down) {
        this(dimension, x, y, z, yaw, flat, down, 0);
    }

    private PortalEnd(int dimension, double x, double y, double z, double yaw, boolean flat, boolean down,
                      double tilt) {
        this.dimension = dimension;
        this.x = x;
        this.y = y;
        this.z = z;
        this.yaw = ((yaw % 360) + 360) % 360;
        this.flat = flat;
        this.down = flat && down;
        this.tilt = Double.isNaN(tilt) ? 0 : Math.max(-90, Math.min(90, tilt));
    }

    public PortalEnd rotated(double newYaw, boolean newDown, double newTilt) {
        return new PortalEnd(dimension, x, y, z, newYaw, flat, newDown, newTilt);
    }

    /** Out of the front. */
    public double[] normal() {
        return tip(untiltedNormal(), untiltedUp(), 1);
    }

    /** Towards the top edge. */
    public double[] up() {
        return tip(untiltedUp(), untiltedNormal(), -1);
    }

    private double[] untiltedNormal() {
        return flat ? new double[] { 0, down ? -1 : 1, 0 } : heading();
    }

    private double[] untiltedUp() {
        return flat ? heading() : new double[] { 0, 1, 0 };
    }

    private double[] tip(double[] from, double[] towards, int sign) {
        double cos = Math.cos(Math.toRadians(tilt)), sin = Math.sin(Math.toRadians(tilt)) * sign;
        return new double[] { from[0] * cos + towards[0] * sin, from[1] * cos + towards[1] * sin,
                from[2] * cos + towards[2] * sin };
    }

    /** Along the width: up x normal. */
    public double[] right() {
        double[] u = up(), n = normal();
        return new double[] { u[1] * n[2] - u[2] * n[1], u[2] * n[0] - u[0] * n[2], u[0] * n[1] - u[1] * n[0] };
    }

    private double[] heading() {
        double angle = Math.toRadians(yaw);
        return new double[] { -Math.sin(angle), 0, Math.cos(angle) };
    }

    public PortalFrame frame() {
        return new PortalFrame(dimension, x, y, z, right(), up());
    }

    /** A point of the opening: across along the width, along towards the top edge and out of the front. */
    public double[] point(double across, double along, double out) {
        double[] r = right(), u = up(), n = normal();
        return new double[] {
                x + r[0] * across + u[0] * along + n[0] * out,
                y + r[1] * across + u[1] * along + n[1] * out,
                z + r[2] * across + u[2] * along + n[2] * out };
    }

    public NBTTagCompound write() {
        NBTTagCompound tag = new NBTTagCompound();
        tag.setInteger("dim", dimension);
        tag.setDouble("x", x);
        tag.setDouble("y", y);
        tag.setDouble("z", z);
        tag.setDouble("yaw", yaw);
        tag.setBoolean("flat", flat);
        tag.setBoolean("down", down);
        tag.setDouble("tilt", tilt);
        return tag;
    }

    public static PortalEnd read(NBTTagCompound tag) {
        return new PortalEnd(tag.getInteger("dim"), tag.getDouble("x"), tag.getDouble("y"), tag.getDouble("z"),
                tag.getDouble("yaw"), tag.getBoolean("flat"), tag.getBoolean("down"), tag.getDouble("tilt"));
    }
}
