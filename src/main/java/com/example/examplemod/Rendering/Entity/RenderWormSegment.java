package com.example.examplemod.Rendering.Entity;

import com.example.examplemod.entities.worm.EntityWormSegment;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class RenderWormSegment extends Render {

    private static final ResourceLocation TEXTURE_HEAD =
            new ResourceLocation("examplemod:textures/mob/worm/WyrmSegmentHead.png");
    private static final ResourceLocation TEXTURE_HEAD_OVERLAY =
            new ResourceLocation("examplemod:textures/mob/worm/WyrmSegmentHead_Overlay.png");
    private static final ResourceLocation TEXTURE_EYE =
            new ResourceLocation("examplemod:textures/mob/worm/WyrmSegmentEye.png");
    private static final ResourceLocation TEXTURE_EYE_OVERLAY =
            new ResourceLocation("examplemod:textures/mob/worm/WyrmSegmentEye_Overlay.png");
    private static final ResourceLocation TEXTURE_MOUTH =
            new ResourceLocation("examplemod:textures/mob/worm/WyrmSegmentMouth.png");

    private final ModelWormSegment model = new ModelWormSegment();

    public RenderWormSegment() {
        this.shadowSize = 0.5F;
    }

    // NOTE: the eye laser is no longer drawn here. It is a standalone entity
    // (EntityWormLaser) with its own renderer (RenderWormLaser) — that is
    // what makes the beam visible even when this segment is outside the
    // camera frustum. This class renders only the segment model itself.

    /**
     * Mirrors RenderTFNagaSegment.renderMe as closely as possible: push matrix
     * -> translate -> rotate yaw -> rotate pitch -> rotate roll -> bind
     * texture -> scale -> render model -> pop matrix.
     */
    public void renderMe(Entity entityIn, double x, double y, double z, float entityYaw, float partialTick) {
        EntityWormSegment seg = (EntityWormSegment) entityIn;

        GL11.glPushMatrix();
        GL11.glTranslatef((float) x, (float) ((float) y - (seg.SURFACE_SUBMERGE_FRAC * seg.HITBOX_HEIGHT)), (float) z);

        GL11.glRotatef(180F - MathHelper.wrapAngleTo180_float(entityYaw) + 90, 0.0F, 1.0F, 0.0F);

        // pitch — rotates about Z for this model, since its "forward" axis
        // runs along X rather than the usual Z (confirmed: rotating about X
        // produced roll, not pitch, for this particular Blockbench export).
        float pitch = seg.prevRotationPitch + (seg.rotationPitch - seg.prevRotationPitch) * partialTick;
        GL11.glRotatef(-pitch, 0.0F, 0.0F, 1.0F);

        // roll — banking into turns. This is exactly the axis that turned out
        // to be roll (not pitch) when we first tested rotating about X, so
        // it's the correct axis here: X is this model's own forward axis.
        // roll/prevRoll are synced by hand via DW_ROLL on the entity side,
        // since — unlike yaw/pitch, which ride along on the position/rotation
        // packets this class already sends every tick — there's no vanilla
        // network channel for a third rotation axis.
        float roll = seg.prevRoll + (seg.roll - seg.prevRoll) * partialTick;
        // Display formula: −roll/2 reads better in game than the raw bank
        // angle. KEEP IN LOCKSTEP with EntityWormSegment.getEyeSocketOffset,
        // which replicates this exact application so the laser's eye-socket
        // origin lands on the pixel the eye actually renders at.
        GL11.glRotatef(-roll / 2.0F, 1.0F, 0.0F, 0.0F);

        this.bindTexture(getEntityTexture(seg));

        // ageInTicks drives every converter-emitted sine animation (eye
        // flaps, mouth, lids). Vanilla RendererLivingEntity supplies this as
        // ticksExisted + partialTick via handleRotationFloat; since we don't
        // extend it, we must feed the value ourselves — the old constant
        // (-0.1F) froze every animation at a single pose.
        float ageInTicks = seg.ticksExisted + partialTick;

        // Positive scale only — matches your ORIGINAL preRenderCallback
        // exactly. No X/Y mirroring: that mirror is a Naga-model-specific
        // correction (their model is built mirrored), and applying it here
        // flipped the sign of the head bone's baked pivot translate, which is
        // what caused the model to jump ~10 blocks out of place vertically.
        GL11.glScalef(seg.width, seg.width, seg.width);
        model.render(seg, 0.0F, 0.0F, ageInTicks, 0.0F, 0.0F, 0.0625F);

        // Additive glow overlay — no overlay for mouth segments, and suppressed
        // entirely while blinking.
        if (!seg.isMouthSegmentPublic() && !seg.isBlinking()) {
            ResourceLocation overlay = seg.isEyeSegmentPublic()
                    ? TEXTURE_EYE_OVERLAY
                    : TEXTURE_HEAD_OVERLAY;

            this.bindTexture(overlay);
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_ONE, GL11.GL_ONE);
            // 61680 = max vanilla brightness. We go above it via the lightmap
            // directly to make the eyes glow brighter than the environment.
            OpenGlHelper.setLightmapTextureCoords(
                    OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
            GL11.glColor4f(1.5F, 1.5F, 1.5F, 1.0F);

            model.render(seg, 0.0F, 0.0F, ageInTicks, 0.0F, 0.0F, 0.0625F);

            int brightness = seg.getBrightnessForRender(partialTick);
            int bx = brightness % 65536;
            int by = brightness / 65536;
            OpenGlHelper.setLightmapTextureCoords(
                    OpenGlHelper.lightmapTexUnit, (float) bx, (float) by);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            GL11.glDisable(GL11.GL_BLEND);
        }

        GL11.glPopMatrix();
    }

    @Override
    public void doRender(Entity entity, double x, double y, double z,
                         float entityYaw, float partialTick) {
        if (!(entity instanceof EntityWormSegment)) return;
        this.renderMe(entity, x, y, z, entityYaw, partialTick);
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        if (!(entity instanceof EntityWormSegment)) return TEXTURE_HEAD;
        EntityWormSegment seg = (EntityWormSegment) entity;
        if (seg.isMouthSegmentPublic()) return TEXTURE_MOUTH;
        if (seg.isEyeSegmentPublic())   return TEXTURE_EYE;
        return TEXTURE_HEAD;
    }
}