package com.example.examplemod.Rendering.Entity;

import com.example.examplemod.entities.EntityDragonLightningCharge;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

/**
 * 1.7.10 port of I&F RenderDragonLightningCharge.
 *
 * Renders three spinning skull layers:
 *  1. Core skull  — bound to charge_core.png, spins at 20°/tick
 *  2. Inner glow  — bound to charge.png, 1.5× scale, additive blend, 15°/tick
 *  3. Outer glow  — bound to charge.png, 2.5× scale, additive blend, 10°/tick
 *
 * Key 1.7.10 differences from 1.12:
 *  - No GlStateManager: use GL11 directly
 *  - No OpenGlHelper.setLightmapTextureCoords: use GL11.glTexEnvf + lightmap manually
 *  - No BufferBuilder
 */
@SideOnly(Side.CLIENT)
public class RenderDragonLightningCharge extends Render {

    private static final ResourceLocation TEXTURE_CORE =
            new ResourceLocation("examplemod:textures/models/lightningdragon/charge_core.png");
    private static final ResourceLocation TEXTURE_LAYER =
            new ResourceLocation("examplemod:textures/models/lightningdragon/charge.png");

    private final ModelDreadLichSkull model = new ModelDreadLichSkull();

    public RenderDragonLightningCharge() {
        this.shadowSize = 0F;
    }

    @Override
    public void doRender(Entity entity, double x, double y, double z,
                         float entityYaw, float partialTick) {
        EntityDragonLightningCharge charge = (EntityDragonLightningCharge) entity;
        float f   = charge.ticksExisted + partialTick;
        float yaw = charge.prevRotationYaw
                + (charge.rotationYaw - charge.prevRotationYaw) * partialTick;

        GL11.glPushMatrix();
        GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glTranslated(x, y, z);
        GL11.glEnable(org.lwjgl.opengl.GL12.GL_RESCALE_NORMAL);
        GL11.glEnable(GL11.GL_ALPHA_TEST);
        GL11.glDisable(GL11.GL_LIGHTING);

        // Full-bright lightmap
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 0.0F);

        // ── Layer 1: core skull ───────────────────────────────────────────────
        GL11.glPushMatrix();
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glTranslatef(0F, 0.25F, 0F);
        GL11.glRotatef(yaw - 180F, 0F, 1F, 0F);
        GL11.glRotatef(f * 20F,    0F, 1F, 0F);
        bindEntityTexture(charge);   // charge_core.png via getEntityTexture
        model.render(entity, 0, 0, partialTick, 0, 0, 0.0625F);
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glPopMatrix();

        // ── Layer 2: inner glow (additive, 1.5×) ─────────────────────────────
        GL11.glPushMatrix();
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_ONE, GL11.GL_ONE);
        GL11.glColor4f(0.5F, 0.5F, 0.5F, 1F);
        GL11.glTranslatef(0F, 0.25F, 0F);
        GL11.glScalef(1.5F, 1.5F, 1.5F);
        GL11.glRotatef(yaw - 180F, 0F, 1F, 0F);
        GL11.glRotatef(f * 15F,    0F, 1F, 0F);
        renderManager.renderEngine.bindTexture(TEXTURE_LAYER);
        model.render(entity, 0, 0, partialTick, 0, 0, 0.0625F);
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glPopMatrix();

        // ── Layer 3: outer glow (additive, 2.5×) ─────────────────────────────
        GL11.glPushMatrix();
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_ONE, GL11.GL_ONE);
        GL11.glColor4f(0.5F, 0.5F, 0.5F, 1F);
        GL11.glTranslatef(0F, 0.5F, 0F);
        GL11.glScalef(2.5F, 2.5F, 2.5F);
        GL11.glRotatef(yaw - 180F, 0F, 1F, 0F);
        GL11.glRotatef(f * 10F,    0F, 1F, 0F);
        renderManager.renderEngine.bindTexture(TEXTURE_LAYER);
        model.render(entity, 0, 0, partialTick, 0, 0, 0.0625F);
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glPopMatrix();

        GL11.glEnable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_ALPHA_TEST);
        GL11.glDisable(org.lwjgl.opengl.GL12.GL_RESCALE_NORMAL);
        GL11.glEnable(GL11.GL_CULL_FACE);
        GL11.glPopMatrix();
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return TEXTURE_CORE;
    }
}