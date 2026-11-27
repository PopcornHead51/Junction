package com.example.examplemod.client;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.RenderLivingEvent;
import org.lwjgl.opengl.GL11;

/**
 * Helper class for rendering extra texture layers on living entities.
 *
 * IMPORTANT: Entities that have their own RenderLiving subclass (EntityTroll,
 * EntityGorgon, etc.) should use shouldRenderPass() in their renderer instead
 * of this event — that keeps the GL matrix correct and scoped to that entity.
 *
 * Use this class only for:
 *   - Broad NBT/tag-driven overlays that apply to many entity types
 *   - Entities whose renderer you cannot subclass
 *
 * Register on BOTH buses in ClientProxy:
 *   MinecraftForge.EVENT_BUS.register(instance)             for RenderLivingEvent
 *   FMLCommonHandler.instance().bus().register(instance)    for RenderTickEvent
 */
@SideOnly(Side.CLIENT)
public class EntityLayerRenderer {

    // -----------------------------------------------------------------------
    // Partial ticks cache
    // -----------------------------------------------------------------------

    public static float cachedPartialTicks = 1.0F;

    @SubscribeEvent
    public void onRenderTick(TickEvent.RenderTickEvent event) {
        if (event.phase == TickEvent.Phase.START) {
            cachedPartialTicks = event.renderTickTime;
        }
    }

    // -----------------------------------------------------------------------
    // Main render event
    // Add your own entity/condition checks here as needed.
    // -----------------------------------------------------------------------

    @SubscribeEvent
    public void onRenderLivingPost(RenderLivingEvent.Post event) {
        EntityLivingBase entity = event.entity;
        float partialTicks = cachedPartialTicks;

        float limbSwingAmount = entity.prevLimbSwingAmount
                + (entity.limbSwingAmount - entity.prevLimbSwingAmount) * partialTicks;
        float limbSwing = entity.limbSwing
                - entity.limbSwingAmount * (1.0F - partialTicks);
        if (limbSwingAmount > 1.0F) limbSwingAmount = 1.0F;

        float ageInTicks = (float) entity.ticksExisted + partialTicks;

        float netHeadYaw = interpolateRotation(
                entity.prevRotationYawHead, entity.rotationYawHead, partialTicks)
                - interpolateRotation(
                entity.prevRenderYawOffset, entity.renderYawOffset, partialTicks);
        float headPitch = interpolateRotation(
                entity.prevRotationPitch, entity.rotationPitch, partialTicks);

        // ── Add your own entity/condition checks here ────────────────────
        // Example — NBT tag driven overlay that works on any entity type:
        //
        // if (entity.getEntityData().getBoolean("IsFrosted")) {
        //     renderBlendLayer(entity, someModel, FROST_TEXTURE,
        //             limbSwing, limbSwingAmount, ageInTicks,
        //             netHeadYaw, headPitch, partialTicks,
        //             0.8F, 0.9F, 1.0F, 0.5F);
        // }
    }

    // -----------------------------------------------------------------------
    // Render helpers — static so they can be called from anywhere
    // -----------------------------------------------------------------------

    /**
     * Opaque overlay — second pass with normal depth testing.
     */
    public static void renderSolidLayer(
            EntityLivingBase entity, ModelBase model, ResourceLocation texture,
            float limbSwing, float limbSwingAmount, float ageInTicks,
            float netHeadYaw, float headPitch, float partialTicks) {

        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        GL11.glPushMatrix();
        GL11.glEnable(GL11.GL_DEPTH_TEST);
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glDisable(GL11.GL_ALPHA_TEST);
        Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
        model.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, 0.0625F, entity);
        model.render(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, 0.0625F);
        GL11.glPopMatrix();
        GL11.glPopAttrib();
    }

    /**
     * Alpha-tested overlay — pixels with alpha < 0.1 are discarded.
     * Good for hard-edged transparency (spot patterns, decals).
     */
    public static void renderAlphaLayer(
            EntityLivingBase entity, ModelBase model, ResourceLocation texture,
            float limbSwing, float limbSwingAmount, float ageInTicks,
            float netHeadYaw, float headPitch, float partialTicks) {

        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        GL11.glPushMatrix();
        GL11.glEnable(GL11.GL_ALPHA_TEST);
        GL11.glAlphaFunc(GL11.GL_GREATER, 0.1F);
        GL11.glDisable(GL11.GL_BLEND);
        Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
        model.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, 0.0625F, entity);
        model.render(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, 0.0625F);
        GL11.glPopMatrix();
        GL11.glPopAttrib();
    }

    /**
     * Alpha-blended overlay — smooth semi-transparency.
     * Good for frost, aura, or soft glow effects.
     *
     * @param r Red   tint (0–1)
     * @param g Green tint (0–1)
     * @param b Blue  tint (0–1)
     * @param a Alpha — 1.0 = fully opaque, 0.0 = invisible
     */
    public static void renderBlendLayer(
            EntityLivingBase entity, ModelBase model, ResourceLocation texture,
            float limbSwing, float limbSwingAmount, float ageInTicks,
            float netHeadYaw, float headPitch, float partialTicks,
            float r, float g, float b, float a) {

        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        GL11.glPushMatrix();
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glDisable(GL11.GL_ALPHA_TEST);
        GL11.glColor4f(r, g, b, a);
        Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
        model.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, 0.0625F, entity);
        model.render(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, 0.0625F);
        GL11.glPopMatrix();
        GL11.glPopAttrib();
    }

    /**
     * Additive-blended overlay — bright areas add light, black adds nothing.
     * Good for magical shimmer, aura effects, enchantment glints.
     */
    public static void renderAdditiveLayer(
            EntityLivingBase entity, ModelBase model, ResourceLocation texture,
            float limbSwing, float limbSwingAmount, float ageInTicks,
            float netHeadYaw, float headPitch, float partialTicks,
            float r, float g, float b, float a) {

        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        GL11.glPushMatrix();
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
        GL11.glDisable(GL11.GL_ALPHA_TEST);
        GL11.glDepthMask(false);
        GL11.glColor4f(r, g, b, a);
        Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
        model.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, 0.0625F, entity);
        model.render(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, 0.0625F);
        GL11.glPopMatrix();
        GL11.glPopAttrib();
    }

    /**
     * Colour-tinted opaque overlay.
     * Pass r=g=b=a=1.0F for no tint (identical to renderSolidLayer).
     */
    public static void renderColorLayer(
            EntityLivingBase entity, ModelBase model, ResourceLocation texture,
            float limbSwing, float limbSwingAmount, float ageInTicks,
            float netHeadYaw, float headPitch, float partialTicks,
            float r, float g, float b, float a) {

        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        GL11.glPushMatrix();
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glColor4f(r, g, b, a);
        Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
        model.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, 0.0625F, entity);
        model.render(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, 0.0625F);
        GL11.glPopMatrix();
        GL11.glPopAttrib();
    }

    /**
     * Polygon-offset overlay — avoids Z-fighting on co-planar surfaces.
     * Typical values: factor = -1.0F, units = -1.0F.
     */
    public static void renderOffsetLayer(
            EntityLivingBase entity, ModelBase model, ResourceLocation texture,
            float limbSwing, float limbSwingAmount, float ageInTicks,
            float netHeadYaw, float headPitch, float partialTicks,
            float polyOffsetFactor, float polyOffsetUnits,
            float r, float g, float b, float a) {

        GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
        GL11.glPushMatrix();
        GL11.glEnable(GL11.GL_POLYGON_OFFSET_FILL);
        GL11.glPolygonOffset(polyOffsetFactor, polyOffsetUnits);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glColor4f(r, g, b, a);
        Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
        model.setRotationAngles(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, 0.0625F, entity);
        model.render(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, 0.0625F);
        GL11.glPopMatrix();
        GL11.glPopAttrib();
    }

    // -----------------------------------------------------------------------
    // Utility
    // -----------------------------------------------------------------------

    public static float interpolateRotation(float prev, float current, float partialTicks) {
        float delta = current - prev;
        while (delta < -180.0F) delta += 360.0F;
        while (delta >= 180.0F) delta -= 360.0F;
        return prev + partialTicks * delta;
    }
}