// TeleporterPit.java
package com.example.examplemod.dimension;

import net.minecraft.entity.Entity;
import net.minecraft.world.Teleporter;
import net.minecraft.world.WorldServer;

/**
 * Places an entity at one exact, pre-computed spot.
 *
 * ServerConfigurationManager.transferEntityToWorld calls placeInPortal BEFORE
 * spawnEntityInWorld and before setPlayerLocation, so whatever position is set
 * here is the only position the destination world -- and PlayerManager -- ever
 * sees. Passing the tower coordinates in means one chunk region is generated
 * and streamed instead of two: previously the entity landed at the scaled
 * arrival x/z, that region generated, and then setPositionAndUpdate moved them
 * up to 800 blocks away and forced a second region plus a full chunk-map
 * resend on the client.
 *
 * placeInExistingPortal and makePortal are never reached -- vanilla only calls
 * them from Teleporter.placeInPortal, which is overridden here -- so they are
 * left as no-ops purely to keep the class from inheriting portal-carving
 * behaviour if this override is ever removed.
 */
public class TeleporterPit extends Teleporter {

    private static final double LEGACY_Y = 500.0D;

    private final boolean hasDestination;
    private final double destX;
    private final double destY;
    private final double destZ;

    /** Exact placement. Prefer this. */
    public TeleporterPit(WorldServer world, double destX, double destY, double destZ) {
        super(world);
        this.hasDestination = true;
        this.destX = destX;
        this.destY = destY;
        this.destZ = destZ;
    }

    /** Legacy behaviour: drop at the arrival x/z, high up. Kept for callers that
     *  have no specific target. Anything that repositions the player afterwards
     *  should use the constructor above instead. */
    public TeleporterPit(WorldServer world) {
        super(world);
        this.hasDestination = false;
        this.destX = 0.0D;
        this.destY = LEGACY_Y;
        this.destZ = 0.0D;
    }

    @Override
    public void placeInPortal(Entity entity, double x, double y, double z, float yaw) {
        double px = hasDestination ? destX : x;
        double pz = hasDestination ? destZ : z;

        // setLocationAndAngles syncs prevPos/lastTickPos too, so the client does
        // not interpolate between the old and new positions.
        entity.setLocationAndAngles(px, destY, pz, yaw, entity.rotationPitch);

        entity.motionX = 0.0D;
        entity.motionY = 0.0D;
        entity.motionZ = 0.0D;
        entity.fallDistance = 0.0F; // caller applies its own fall compensation
    }

    @Override
    public boolean placeInExistingPortal(Entity entity, double x, double y, double z, float yaw) {
        placeInPortal(entity, x, y, z, yaw);
        return true;
    }

    @Override
    public boolean makePortal(Entity entity) {
        return true; // nothing to build
    }

    @Override
    public void removeStalePortalLocations(long worldTime) {
        // no destination cache to prune
    }
}