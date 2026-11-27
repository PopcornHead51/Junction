package com.example.examplemod.pathfinding;

import com.example.examplemod.entities.EntityCyclops;
import net.minecraft.entity.Entity;
import net.minecraft.pathfinding.PathEntity;
import net.minecraft.pathfinding.PathFinder;
import net.minecraft.pathfinding.PathNavigate;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

/**
 * Custom path navigation for the Cyclops entity.
 * Extends PathNavigate (Forge 1.7.10) and is customized for a giant creature.
 */
public class PathNavigateCyclops extends PathNavigate {

    // We use ChunkCoordinates to track the target position.
    public ChunkCoordinates targetPosition;
    // Our own references to the Cyclops entity and world.
    private final EntityCyclops cyclops;
    private final World world;

    // Custom tick counter and stored position for stuck detection.
    private int customTicks = 0;
    private int customTicksAtLastPos = 0;
    private Vec3 customLastPosCheck = Vec3.createVectorHelper(0, 0, 0);

    public PathNavigateCyclops(EntityCyclops cyclops, World world) {
        // Call the parent constructor.
        super(cyclops, world);
        this.cyclops = cyclops;
        this.world = world;
    }

    /**
     * Returns a new PathFinder instance.
     * The constructor for PathFinder in these mappings expects:
     *   PathFinder(IBlockAccess, boolean, boolean, boolean, boolean)
     * For a giant creature like a Cyclops we use:
     *   - world as the IBlockAccess,
     *   - true to allow wooden doors,
     *   - true to allow movement block usage,
     *   - true to allow pathing in water,
     *   - false to prevent drowning.
     */
    protected PathFinder getPathFinder() {
        return new PathFinder(this.world, true, true, true, false);
    }

    /**
     * Computes a path to the specified coordinates.
     * Returns a PathEntity as expected in Forge 1.7.10.
     */
    public PathEntity getPathToPos(ChunkCoordinates pos) {
        this.targetPosition = pos;
        return this.getPathToXYZ(pos.posX, pos.posY, pos.posZ);
    }

    /**
     * Computes a path to the specified living entity.
     */
    @Override
    public PathEntity getPathToEntityLiving(Entity entityIn) {
        this.targetPosition = new ChunkCoordinates(
                MathHelper.floor_double(entityIn.posX),
                MathHelper.floor_double(entityIn.posY),
                MathHelper.floor_double(entityIn.posZ)
        );
        return super.getPathToEntityLiving(entityIn);
    }

    /**
     * Attempts to move the Cyclops toward the given entity.
     */
    @Override
    public boolean tryMoveToEntityLiving(Entity entityIn, double speedIn) {
        PathEntity path = this.getPathToEntityLiving(entityIn);
        if (path != null) {
            return this.setPath(path, speedIn);
        } else {
            this.targetPosition = new ChunkCoordinates(
                    MathHelper.floor_double(entityIn.posX),
                    MathHelper.floor_double(entityIn.posY),
                    MathHelper.floor_double(entityIn.posZ)
            );
            this.setSpeed(speedIn);
            return true;
        }
    }

    /**
     * Called every tick to update navigation.
     * Here we increment a custom tick counter and perform custom path-following logic.
     */
    @Override
    public void onUpdateNavigation() {
        customTicks++;
        // Let the parent class update the navigation as usual.
        super.onUpdateNavigation();
        // If there is an active path, perform our custom path-following logic.
        if (!noPath()) {
            customPathFollow();
        }
    }

    /**
     * Custom path-following logic similar to PathNavigateGround.
     * It skips waypoints that are already reached and detects if the Cyclops is stuck.
     */
    protected void customPathFollow() {
        Vec3 entityPos = getEntityPosition();
        PathEntity path = this.getPath();
        if (path == null) return;

        int pathLength = path.getCurrentPathLength();
        // Skip any waypoints that differ in Y-level.
        for (int i = path.getCurrentPathIndex(); i < path.getCurrentPathLength(); i++) {
            if (path.getPathPointFromIndex(i).yCoord != (int) entityPos.yCoord) {
                pathLength = i;
                break;
            }
        }
        // Use the Cyclops’ width to decide if a waypoint is reached.
        float entityWidthSq = cyclops.width * cyclops.width;
        for (int i = path.getCurrentPathIndex(); i < pathLength; i++) {
            Vec3 point = path.getVectorFromIndex(cyclops, i);
            if (entityPos.squareDistanceTo(point) < entityWidthSq) {
                path.setCurrentPathIndex(i + 1);
            }
        }
        // Stuck detection: if more than 100 ticks passed with minimal movement, clear the path.
        if (customTicks - customTicksAtLastPos > 100) {
            if (entityPos.squareDistanceTo(customLastPosCheck) < 2.25D) {
                clearPathEntity();
            }
            customTicksAtLastPos = customTicks;
            customLastPosCheck = entityPos;
        }
    }

    /**
     * Returns the current position of the Cyclops as a Vec3.
     */
    protected Vec3 getEntityPosition() {
        return Vec3.createVectorHelper(cyclops.posX, cyclops.posY, cyclops.posZ);
    }
}
