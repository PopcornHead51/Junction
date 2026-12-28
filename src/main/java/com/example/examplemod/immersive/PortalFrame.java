package com.example.examplemod.immersive;

import net.minecraft.nbt.NBTTagCompound;

/** Where one end of a portal is and which way it faces, in any orientation. */
public class PortalFrame {

    public final int dimension;
    public final double x, y, z;
    /** Unit vectors along the width and towards the top edge, seen from the front. */
    final double[] right, up;

    public PortalFrame(int dimension, double x, double y, double z, double[] right, double[] up) {
        this.dimension = dimension;
        this.x = x;
        this.y = y;
        this.z = z;
        this.right = right;
        this.up = up;
    }

    double[] normal() {
        return cross(right, up);
    }

    /** A point of the opening: across along the width, along towards the top edge and out of the front. */
    double[] point(double across, double along, double out) {
        double[] n = normal();
        return new double[] {
                x + right[0] * across + up[0] * along + n[0] * out,
                y + right[1] * across + up[1] * along + n[1] * out,
                z + right[2] * across + up[2] * along + n[2] * out };
    }

    /** The reverse of {@link #point}. */
    double[] local(double px, double py, double pz) {
        double[] d = { px - x, py - y, pz - z };
        return new double[] { dot(d, right), dot(d, up), dot(d, normal()) };
    }

    PortalFrame moved(double dx, double dy, double dz) {
        return new PortalFrame(dimension, x + dx, y + dy, z + dz, right, up);
    }

    PortalFrame turned(double[] axis, double radians) {
        return new PortalFrame(dimension, x, y, z, turn(right, axis, radians), turn(up, axis, radians));
    }

    private static double[] turn(double[] v, double[] axis, double radians) {
        double cos = Math.cos(radians), sin = Math.sin(radians), along = dot(v, axis) * (1 - cos);
        double[] side = cross(axis, v);
        return new double[] { v[0] * cos + side[0] * sin + axis[0] * along,
                v[1] * cos + side[1] * sin + axis[1] * along, v[2] * cos + side[2] * sin + axis[2] * along };
    }

    private static double dot(double[] a, double[] b) {
        return a[0] * b[0] + a[1] * b[1] + a[2] * b[2];
    }

    static double[] cross(double[] a, double[] b) {
        return new double[] { a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0] };
    }

    NBTTagCompound write() {
        NBTTagCompound tag = new NBTTagCompound();
        tag.setInteger("dim", dimension);
        double[] all = { x, y, z, right[0], right[1], right[2], up[0], up[1], up[2] };
        for (int i = 0; i < all.length; i++) tag.setDouble("v" + i, all[i]);
        return tag;
    }

    static PortalFrame read(NBTTagCompound tag) {
        double[] v = new double[9];
        for (int i = 0; i < v.length; i++) v[i] = tag.getDouble("v" + i);
        return new PortalFrame(tag.getInteger("dim"), v[0], v[1], v[2], new double[] { v[3], v[4], v[5] },
                new double[] { v[6], v[7], v[8] });
    }
}
