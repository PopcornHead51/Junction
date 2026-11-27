package com.example.examplemod.Rendering.Entity;

import com.example.examplemod.entities.EntityMiniWorm;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

/**
 * Mini worm renderer, structured to mirror RenderWormSegment as closely as
 * possible: extend plain Render (NOT RenderLiving) and apply the exact same
 * manual matrix sequence — push -> translate -> yaw -> pitch(Z) -> bind ->
 * scale -> model -> overlay -> pop.
 *
 * Why not RenderLiving (the source of the old rotation issues):
 *   • RenderLiving applies its own yaw via rotateCorpse(), driven by
 *     renderYawOffset with vanilla body-turn smoothing — a different formula
 *     from the boss's (180 - wrap(yaw) + 90), and one that lags or sits at 0
 *     for entities whose motion doesn't come from vanilla AI. The model
 *     visibly disagreed with the entity's actual heading.
 *   • The old preRenderCallback then added pitch about the X axis — but this
 *     Blockbench export's forward axis is X, so rotating about X is ROLL,
 *     not pitch (the same trap documented in RenderWormSegment; pitch for
 *     this model is a rotation about Z).
 *   • It also used raw rotationPitch with no prev interpolation, stepping at
 *     tick rate instead of frame rate.
 *
 * Differences from the boss renderer, all deliberate:
 *   • No submerge translate — the boss sinks the model by
 *     SURFACE_SUBMERGE_FRAC * HITBOX_HEIGHT because its 10-block hitbox
 *     rides half-buried; the mini worm's 0.5-block hitbox does not.
 *   • No roll — EntityMiniWorm has no roll/prevRoll fields or DW_ROLL sync.
 *     If it ever gains them, add the boss's third glRotatef about X here.
 *   • No blink check — EntityMiniWorm has no blink state; the overlay
 *     simply always draws for head/eye segments.
 * Losing RenderLiving also drops the vanilla red hurt-flash and death
 * fall-over — the boss segments don't have those either, so the minis now
 * match the boss's look under fire exactly.
 */
@SideOnly(Side.CLIENT)
public class RenderMiniWorm extends Render {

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

    public RenderMiniWorm() {
        this.shadowSize = 0.25F;
    }

    /**
     * Same shape as RenderWormSegment.renderMe: push matrix -> translate ->
     * rotate yaw -> rotate pitch -> bind texture -> scale -> render model ->
     * overlay -> pop matrix.
     */
    public void renderMe(Entity entityIn, double x, double y, double z,
                         float entityYaw, float partialTick) {
        EntityMiniWorm worm = (EntityMiniWorm) entityIn;

        GL11.glPushMatrix();
        GL11.glTranslatef((float) x, (float) y, (float) z);

        // Yaw — identical formula to the boss. entityYaw arrives already
        // interpolated by RenderManager for plain Render subclasses.
        GL11.glRotatef(180F - MathHelper.wrapAngleTo180_float(entityYaw) + 90, 0.0F, 1.0F, 0.0F);

        // Pitch — about Z, interpolated. This model's forward axis is X, so
        // Z is pitch and X is roll (see RenderWormSegment).
        float pitch = worm.prevRotationPitch
                + (worm.rotationPitch - worm.prevRotationPitch) * partialTick;
        GL11.glRotatef(-pitch, 0.0F, 0.0F, 1.0F);

        this.bindTexture(getEntityTexture(worm));

        // Positive uniform scale by entity width — same convention as the
        // boss (its width is 10, the mini's is 0.5; the model is authored at
        // unit scale either way).
        GL11.glScalef(worm.width, worm.width, worm.width);
        model.render(worm, 0.0F, 0.0F, -0.1F, 0.0F, 0.0F, 0.0625F);

        // Additive glow overlay — mirrors the boss: no overlay for mouth
        // segments (odd); eye overlay for even body segments; head overlay
        // for segment 0.
        int n = worm.getSegNumber();
        boolean isMouth = n > 0 && n % 2 == 1;
        if (!isMouth) {
            ResourceLocation overlay = (n > 0 && n % 2 == 0)
                    ? TEXTURE_EYE_OVERLAY
                    : TEXTURE_HEAD_OVERLAY;

            this.bindTexture(overlay);
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_ONE, GL11.GL_ONE);
            OpenGlHelper.setLightmapTextureCoords(
                    OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
            GL11.glColor4f(1.5F, 1.5F, 1.5F, 1.0F);

            model.render(worm, 0.0F, 0.0F, -0.1F, 0.0F, 0.0F, 0.0625F);

            int brightness = worm.getBrightnessForRender(partialTick);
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
        if (!(entity instanceof EntityMiniWorm)) return;
        this.renderMe(entity, x, y, z, entityYaw, partialTick);
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        if (!(entity instanceof EntityMiniWorm)) return TEXTURE_HEAD;
        int n = ((EntityMiniWorm) entity).getSegNumber();
        if (n == 0)      return TEXTURE_HEAD;
        if (n % 2 == 0)  return TEXTURE_EYE;
        return TEXTURE_MOUTH;
    }
}