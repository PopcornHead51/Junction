package com.example.examplemod.client;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

/**
 * Central rendering helper for all bauble visuals.
 *
 * Called from inside RenderLivingEvent.Post, which fires while the player's
 * full transform matrix is still on the stack.  At that point the coordinate
 * space is identical to the one the player model rendered in:
 *
 *   origin  = player's feet (after the -24*0.0625 translate in RendererLivingEntity)
 *   +Y      = up in model space (already flipped by the glScalef(-1,-1,1))
 *   facing  = determined by rotateCorpse, so already body-relative
 *
 * All we need to do is glTranslatef to the desired attachment point and then
 * call setRotationAngles + render, exactly as LayerBetterElytra does.
 * No manual yaw/pitch reconstruction is needed or correct here.
 */
@SideOnly(Side.CLIENT)
public class BaubleRendererHelper {

    /**
     * Render a bauble model in the current player matrix space.
     *
     * @param entity          The entity wearing the bauble.
     * @param texture         Texture to bind.
     * @param model           Model to render.
     * @param partialTicks    Partial tick (for animation smoothness).
     * @param scale           Render scale — 0.0625F is standard Minecraft.
     *
     * Attachment point, in model-space units relative to the player's feet:
     * @param translateX      Left/right  (positive = player's left in body space,
     *                        because the X axis is flipped by glScalef(-1,-1,1)).
     * @param translateY      Up/down     (positive = up).
     * @param translateZ      Front/back  (positive = towards the player's back,
     *                        use 0.125F to sit flush against the torso like the elytra).
     *
     * Animation values — pass the same values BaubleRenderHandler computed:
     * @param limbSwing       player.limbSwing
     * @param limbSwingAmount player.limbSwingAmount
     * @param ageInTicks      player.ticksExisted (+ partialTicks if available)
     * @param netHeadYaw      rotationYawHead - renderYawOffset
     * @param headPitch       player.rotationPitch
     */
    public static void renderBauble(
            EntityLivingBase entity,
            ResourceLocation texture,
            ModelBase model,
            float partialTicks,
            float scale,
            float translateX,
            float translateY,
            float translateZ,
            float limbSwing,
            float limbSwingAmount,
            float ageInTicks,
            float netHeadYaw,
            float headPitch) {

        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        GL11.glPushMatrix();

        // Move to the attachment point in the player's already-transformed space.
        // This is the only transform required — rotation and scale are inherited
        // from the matrix that RendererLivingEntity set up.
        GL11.glTranslatef(translateX, translateY, translateZ);

        Minecraft.getMinecraft().getTextureManager().bindTexture(texture);

        // Set bone rotations for the current pose, then render.
        // This mirrors LayerBetterElytra exactly.
        model.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks,
                netHeadYaw, headPitch, scale, entity);
        model.render(entity, limbSwing, limbSwingAmount, ageInTicks,
                netHeadYaw, headPitch, scale);

        GL11.glPopMatrix();
        GL11.glPopAttrib();
    }
}