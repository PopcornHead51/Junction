package com.example.examplemod.immersive;

import net.minecraft.nbt.NBTTagCompound;

/**
 * How one end of a portal moves. A movement and a rotation, each with its own formula and time, that can be used
 * together. Everything is relative to how the end was placed, and only depends on the time, so that the server and
 * every client come to the same position by themselves.
 */
public class PortalMotion {

    /** The way the middle of the portal goes. */
    public enum Path { NONE, LINE, CIRCLE, EIGHT }

    public enum Turn { NONE, SPIN, SWING }

    /** The portal's own axes. */
    public enum Axis {
        NORMAL, RIGHT, UP;

        double[] of(PortalFrame frame) {
            return this == NORMAL ? frame.normal() : this == RIGHT ? frame.right : frame.up;
        }
    }

    /** Progress over time. All go from 0 to 1 while t does. */
    public enum Curve {
        LINEAR, SINE, EASE, HOLD, BOUNCE, SPRING;

        public double at(double t) {
            switch (this) {
                case SINE:
                    return (1 - Math.cos(Math.PI * t)) / 2;
                case EASE:
                    return t < 0.5 ? 4 * t * t * t : 1 - 4 * (1 - t) * (1 - t) * (1 - t);
                case HOLD:
                    double s = Math.max(0, Math.min(1, t * 2 - 0.5));
                    return s * s * (3 - 2 * s);
                case BOUNCE:
                    if (t < 4 / 11.0) return 121 / 16.0 * t * t;
                    if (t < 8 / 11.0) return 121 / 16.0 * (t - 6 / 11.0) * (t - 6 / 11.0) + 0.75;
                    if (t < 10 / 11.0) return 121 / 16.0 * (t - 9 / 11.0) * (t - 9 / 11.0) + 0.9375;
                    return 121 / 16.0 * (t - 21 / 22.0) * (t - 21 / 22.0) + 0.984375;
                case SPRING:
                    return (1 - Math.exp(-6 * t) * Math.cos(3 * Math.PI * t)) / (1 + Math.exp(-6));
                default:
                    return t;
            }
        }
    }

    public static final double MIN_DISTANCE = 0.5, MAX_DISTANCE = 32, MIN_ANGLE = 5, MAX_ANGLE = 180;
    /** Seconds for a whole cycle: there and back, or once around. */
    public static final double MIN_TIME = 1, MAX_TIME = 60;

    public Path path = Path.NONE;
    public Axis pathAxis = Axis.UP;
    public Curve pathCurve = Curve.SINE;
    public double distance = 3, pathTime = 5;
    /** The part of a cycle, from 0 to 1, that has already passed at the start. */
    public double pathOffset;
    public boolean pathReversed;

    public Turn turn = Turn.NONE;
    public Axis turnAxis = Axis.UP;
    public Curve turnCurve = Curve.LINEAR;
    public double angle = 45, turnTime = 5, turnOffset;
    public boolean turnReversed;

    public boolean still() {
        return path == Path.NONE && turn == Turn.NONE;
    }

    /** Where in its cycle a movement is, from 0 to 1. */
    public static double phase(double seconds, double time, double offset) {
        double cycles = seconds / time + offset;
        return cycles - Math.floor(cycles);
    }

    private static double thereAndBack(double phase) {
        return phase < 0.5 ? phase * 2 : 2 - phase * 2;
    }

    /** How far along the movement is at this point of its cycle: what the graph in the menu shows. */
    public double pathProgress(double phase) {
        return pathCurve.at(path == Path.LINE ? thereAndBack(phase) : phase);
    }

    public double turnProgress(double phase) {
        // A swing starts in the middle, where the portal was placed.
        if (turn == Turn.SWING) phase = phase + 0.25 - Math.floor(phase + 0.25);
        return turnCurve.at(turn == Turn.SWING ? thereAndBack(phase) : phase);
    }

    PortalFrame at(PortalFrame base, double seconds) {
        PortalFrame frame = base;
        if (turn != Turn.NONE) {
            double progress = turnProgress(phase(seconds, turnTime, turnOffset));
            double degrees = turn == Turn.SPIN ? progress * 360 : (progress * 2 - 1) * angle;
            frame = base.turned(turnAxis.of(base), Math.toRadians(turnReversed ? -degrees : degrees));
        }
        if (path == Path.NONE) return frame;

        double progress = pathProgress(phase(seconds, pathTime, pathOffset)), sign = pathReversed ? -1 : 1;
        if (path == Path.LINE) return moved(frame, pathAxis.of(base), distance * progress * sign, null, 0);
        double around = progress * 2 * Math.PI * sign;
        // The two directions of the plane that the axis stands on.
        double[] a = pathAxis == Axis.NORMAL ? base.right : base.normal();
        double[] b = pathAxis == Axis.UP ? base.right : base.up;
        return path == Path.CIRCLE ? moved(frame, a, distance * Math.cos(around), b, distance * Math.sin(around))
                : moved(frame, a, distance * Math.sin(around), b, distance * Math.sin(2 * around) / 2);
    }

    private static PortalFrame moved(PortalFrame frame, double[] a, double alongA, double[] b, double alongB) {
        double[] d = new double[3];
        for (int i = 0; i < 3; i++) d[i] = a[i] * alongA + (b == null ? 0 : b[i] * alongB);
        // Portals cannot be outside the world.
        double y = Math.max(0, Math.min(256, frame.y + d[1]));
        return frame.moved(d[0], y - frame.y, d[2]);
    }

    public NBTTagCompound write() {
        NBTTagCompound tag = new NBTTagCompound();
        tag.setInteger("path", path.ordinal());
        tag.setInteger("pathAxis", pathAxis.ordinal());
        tag.setInteger("pathCurve", pathCurve.ordinal());
        tag.setDouble("distance", distance);
        tag.setDouble("pathTime", pathTime);
        tag.setDouble("pathOffset", pathOffset);
        tag.setBoolean("pathReversed", pathReversed);
        tag.setInteger("turn", turn.ordinal());
        tag.setInteger("turnAxis", turnAxis.ordinal());
        tag.setInteger("turnCurve", turnCurve.ordinal());
        tag.setDouble("angle", angle);
        tag.setDouble("turnTime", turnTime);
        tag.setDouble("turnOffset", turnOffset);
        tag.setBoolean("turnReversed", turnReversed);
        return tag;
    }

    /** Anything missing or impossible becomes a sensible value, since this can come from a client. */
    public static PortalMotion read(NBTTagCompound tag) {
        PortalMotion motion = new PortalMotion();
        if (!tag.hasKey("path")) return motion;
        motion.path = pick(Path.values(), tag.getInteger("path"));
        motion.pathAxis = pick(Axis.values(), tag.getInteger("pathAxis"));
        motion.pathCurve = pick(Curve.values(), tag.getInteger("pathCurve"));
        motion.distance = clamp(tag.getDouble("distance"), MIN_DISTANCE, MAX_DISTANCE);
        motion.pathTime = clamp(tag.getDouble("pathTime"), MIN_TIME, MAX_TIME);
        motion.pathOffset = clamp(tag.getDouble("pathOffset"), 0, 1);
        motion.pathReversed = tag.getBoolean("pathReversed");
        motion.turn = pick(Turn.values(), tag.getInteger("turn"));
        motion.turnAxis = pick(Axis.values(), tag.getInteger("turnAxis"));
        motion.turnCurve = pick(Curve.values(), tag.getInteger("turnCurve"));
        motion.angle = clamp(tag.getDouble("angle"), MIN_ANGLE, MAX_ANGLE);
        motion.turnTime = clamp(tag.getDouble("turnTime"), MIN_TIME, MAX_TIME);
        motion.turnOffset = clamp(tag.getDouble("turnOffset"), 0, 1);
        motion.turnReversed = tag.getBoolean("turnReversed");
        return motion;
    }

    private static <T> T pick(T[] values, int index) {
        return values[index < 0 || index >= values.length ? 0 : index];
    }

    private static double clamp(double value, double min, double max) {
        // Written so that NaN becomes the minimum.
        return value > min ? Math.min(value, max) : min;
    }
}
