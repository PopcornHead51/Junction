package com.example.examplemod.immersive;

/** Turns where a player is looking into a portal opening. Plain maths, without any game state. */
public class PortalAim {

    public static final int MAX_SIZE = 64;
    /** Just clear of the block that the portal lies against, so that the two never flicker. */
    private static final double GAP = 0.02;
    /** How far away the opposite corner can be. */
    private static final double REACH = 96;

    /** The cell that was pointed at, and the side of the block behind it (0 to 5), or -1 in mid-air. */
    public static class Cell {

        public final int x, y, z, side;

        public Cell(int x, int y, int z, int side) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.side = side;
        }
    }

    /** An opening whose size has just been drawn. */
    public static class Drawn {

        public final PortalEnd end;
        public final int width, height;

        Drawn(PortalEnd end, int width, int height) {
            this.end = end;
            this.width = width;
            this.height = height;
        }
    }

    /** Nearest of the four compass directions. */
    static double cardinal(double yaw) {
        return ((Math.round(yaw / 90) * 90) % 360 + 360) % 360;
    }

    public static double snap(double yaw, int step) {
        return step <= 1 ? Math.round(yaw) : (double) Math.round(yaw / step) * step;
    }

    /** The opening between the first corner and the cell the player now looks at. */
    public static Drawn draw(int dimension, Cell corner, double[] eye, double[] look, double yaw, boolean flat) {
        return flat ? drawFlat(dimension, corner, eye, look, yaw) : drawUpright(dimension, corner, eye, look);
    }

    private static Drawn drawUpright(int dimension, Cell corner, double[] eye, double[] look) {
        double dx = eye[0] - (corner.x + 0.5), dz = eye[2] - (corner.z + 0.5);
        boolean againstWall = corner.side >= 2;
        // The wall runs along x, so its front looks north or south.
        boolean alongX = againstWall ? corner.side <= 3 : Math.abs(dz) >= Math.abs(dx);
        double facing = againstWall ? sideYaw(corner.side) : alongX ? (dz >= 0 ? 0 : 180) : (dx >= 0 ? 270 : 90);
        double plane = (alongX ? corner.z : corner.x) + depth(corner.side, againstWall);

        int axis = alongX ? 2 : 0;
        double[] hit = hit(eye, look, axis, plane);
        int first = alongX ? corner.x : corner.z;
        int side = hit == null ? first : limit(first, floor(alongX ? hit[0] : hit[2]));
        int top = hit == null ? corner.y : Math.max(0, Math.min(255, limit(corner.y, floor(hit[1]))));

        double across = (first + side + 1) / 2.0;
        PortalEnd end = new PortalEnd(dimension, alongX ? across : plane, (corner.y + top + 1) / 2.0,
                alongX ? plane : across, facing, false, false);
        return new Drawn(end, Math.abs(side - first) + 1, Math.abs(top - corner.y) + 1);
    }

    private static Drawn drawFlat(int dimension, Cell corner, double[] eye, double[] look, double yaw) {
        double plane = corner.y + depth(corner.side, corner.side == 0 || corner.side == 1);
        double[] hit = hit(eye, look, 1, plane);
        int x = hit == null ? corner.x : limit(corner.x, floor(hit[0]));
        int z = hit == null ? corner.z : limit(corner.z, floor(hit[2]));
        int sizeX = Math.abs(x - corner.x) + 1, sizeZ = Math.abs(z - corner.z) + 1;
        double heading = cardinal(yaw);
        boolean alongX = heading == 90 || heading == 270;
        PortalEnd end = new PortalEnd(dimension, (corner.x + x + 1) / 2.0, plane, (corner.z + z + 1) / 2.0,
                heading, true, facesDown(corner.side, eye, plane));
        return new Drawn(end, alongX ? sizeZ : sizeX, alongX ? sizeX : sizeZ);
    }

    /** An opening of a known size at the cell the player looks at, still in line with the blocks. */
    public static PortalEnd place(int dimension, Cell cell, double[] eye, double yaw, boolean flat, int width,
                                  int height) {
        if (flat) {
            double heading = cardinal(yaw);
            boolean alongX = heading == 90 || heading == 270;
            double plane = cell.y + depth(cell.side, cell.side == 0 || cell.side == 1);
            return new PortalEnd(dimension, middle(cell.x, alongX ? height : width), plane,
                    middle(cell.z, alongX ? width : height), heading, true, facesDown(cell.side, eye, plane));
        }
        double facing = cell.side >= 2 ? sideYaw(cell.side) : cardinal(yaw + 180);
        boolean alongX = facing == 0 || facing == 180;
        double plane = (alongX ? cell.z : cell.x) + depth(cell.side, cell.side >= 2);
        // It stands on the block pointed at, or hangs from it.
        double y = cell.side == 0 ? cell.y + 1 - height / 2.0 : cell.y + height / 2.0;
        return new PortalEnd(dimension, alongX ? middle(cell.x, width) : plane, y,
                alongX ? plane : middle(cell.z, width), facing, false, false);
    }

    private static double middle(int cell, int size) {
        return cell + (size % 2 == 0 ? 1.0 : 0.5);
    }

    private static boolean facesDown(int side, double[] eye, double plane) {
        return side == 0 || side != 1 && eye[1] < plane;
    }

    /** Where in the cell the portal plane is: against the block when lying on that side of it, else in the middle. */
    private static double depth(int side, boolean parallel) {
        if (!parallel) return 0.5;
        return side % 2 == 1 ? GAP : 1 - GAP;
    }

    private static double sideYaw(int side) {
        return side == 2 ? 180 : side == 3 ? 0 : side == 4 ? 90 : 270;
    }

    private static int floor(double value) {
        return (int) Math.floor(value);
    }

    private static int limit(int first, int other) {
        return Math.max(first - MAX_SIZE + 1, Math.min(first + MAX_SIZE - 1, other));
    }

    /** Where the line of sight meets the plane at this coordinate, or null if it does not. */
    private static double[] hit(double[] eye, double[] look, int axis, double plane) {
        if (Math.abs(look[axis]) < 1.0E-6) return null;
        double distance = (plane - eye[axis]) / look[axis];
        if (distance <= 0) return null;
        distance = Math.min(distance, REACH);
        return new double[] { eye[0] + look[0] * distance, eye[1] + look[1] * distance, eye[2] + look[2] * distance };
    }
}
