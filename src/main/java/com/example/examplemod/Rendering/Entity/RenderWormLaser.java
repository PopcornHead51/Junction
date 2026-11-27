package com.example.examplemod.Rendering.Entity;

import com.example.examplemod.entities.worm.EntityWormLaser;
import com.example.examplemod.entities.worm.EntityWormSegment;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;

/**
 * Renders the worm's eye laser. Registered for EntityWormLaser, which has
 * ignoreFrustumCheck = true and a large isInRangeToRenderDist, so this runs
 * every frame the laser exists regardless of where the camera points — the
 * fix for the beam vanishing when the owning segment was off-screen.
 *
 * The beam ORIGIN is deliberately not the laser entity's own (tracker-lagged)
 * position: it's re-derived from the owning segment's interpolated render
 * position every frame, so the beam stays welded to the segment through the
 * launch arc with zero packet lag. The beam END comes from the laser's
 * datawatcher (server-authoritative sweep). The fire-out grow animation runs
 * off the laser's own ticksExisted, replacing the old renderer's
 * beam-birth-tick bookkeeping map — the entity's lifetime IS the beam's
 * lifetime now, so no per-entity map or cleanup is needed.
 */
@SideOnly(Side.CLIENT)
public class RenderWormLaser extends Render {

    private static final float BEAM_SIZE      = 0.8F;
    private static final float FIRE_OUT_TICKS = 6.0F;

    private final LaserBoltRenderer laserRenderer = new LaserBoltRenderer();

    @Override
    public void doRender(Entity entity, double x, double y, double z,
                         float entityYaw, float partialTick) {
        if (!(entity instanceof EntityWormLaser)) return;
        EntityWormLaser laser = (EntityWormLaser) entity;

        EntityWormSegment owner = laser.getOwnerSegment();
        if (owner == null) return;

        // Beam origin: the chosen EYE SOCKET on the owner, computed with the
        // owner's per-frame interpolated position AND rotation fed into the
        // exact same transform math the server uses (getEyeSocketOffset), so
        // the beam stays welded to the pupil through the launch arc, banking
        // included.
        float yaw = owner.prevRotationYaw
                + (owner.rotationYaw - owner.prevRotationYaw) * partialTick;
        float pitch = owner.prevRotationPitch
                + (owner.rotationPitch - owner.prevRotationPitch) * partialTick;
        float roll = owner.prevRoll
                + (owner.roll - owner.prevRoll) * partialTick;
        Vec3 socketOff = owner.getEyeSocketOffset(
                laser.isPositiveZEye(), yaw, pitch, roll);

        double ox = owner.lastTickPosX + (owner.posX - owner.lastTickPosX) * partialTick
                + socketOff.xCoord;
        double oy = owner.lastTickPosY + (owner.posY - owner.lastTickPosY) * partialTick
                + socketOff.yCoord;
        double oz = owner.lastTickPosZ + (owner.posZ - owner.lastTickPosZ) * partialTick
                + socketOff.zCoord;
        Vec3 origin = Vec3.createVectorHelper(ox, oy, oz);

        Vec3 fullTarget = Vec3.createVectorHelper(
                laser.getBeamEndX(), laser.getBeamEndY(), laser.getBeamEndZ());

        // Fire-out grow animation, driven by the entity's own age.
        float ageTicks    = laser.ticksExisted + partialTick;
        float rawProgress = Math.min(1.0F, ageTicks / FIRE_OUT_TICKS);
        float progress    = (float) Math.sqrt(rawProgress);
        if (progress < 0.01F) return;

        Vec3 target = Vec3.createVectorHelper(
                origin.xCoord + (fullTarget.xCoord - origin.xCoord) * progress,
                origin.yCoord + (fullTarget.yCoord - origin.yCoord) * progress,
                origin.zCoord + (fullTarget.zCoord - origin.zCoord) * progress);

        // (x,y,z) is the LASER's interpolated position relative to the
        // camera. Translating by it and then by the negated interpolated
        // position lands the GL origin exactly at world (0,0,0) relative to
        // the camera, letting LaserBoltRenderer draw in absolute world
        // coordinates. Interpolating here (rather than using raw posX as the
        // old segment-renderer code did) makes the cancellation exact instead
        // of one-tick-stale.
        double lx = laser.lastTickPosX + (laser.posX - laser.lastTickPosX) * partialTick;
        double ly = laser.lastTickPosY + (laser.posY - laser.lastTickPosY) * partialTick;
        double lz = laser.lastTickPosZ + (laser.posZ - laser.lastTickPosZ) * partialTick;

        GL11.glPushMatrix();
        GL11.glTranslated(x, y, z);
        GL11.glTranslated(-lx, -ly, -lz);
        laserRenderer.render(origin, target, BEAM_SIZE);
        GL11.glPopMatrix();
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return null;
    }
}