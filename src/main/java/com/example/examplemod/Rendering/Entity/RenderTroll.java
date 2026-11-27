package com.example.examplemod.Rendering.Entity;

import com.example.examplemod.entities.EntityTroll;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class RenderTroll extends RenderLiving {

    public RenderTroll() {
        super(new ModelTroll(), 0);
        // Required — tells RenderLiving to call shouldRenderPass at all.
        // The same model instance is used for both the base and overlay passes.
        setRenderPassModel(new ModelTroll());
    }

    // ------------------------------------------------------------------
    // Base texture — driven by the entity's type
    // ------------------------------------------------------------------

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return ((EntityTroll) entity).getType().TEXTURE;
    }

    // ------------------------------------------------------------------
    // Scale / pre-render hook
    // ------------------------------------------------------------------

    @Override
    protected void preRenderCallback(EntityLivingBase entity, float partialTicks) {
        // Add per-type scale tweaks here if needed
        // e.g. GL11.glScalef(1.5F, 1.5F, 1.5F);
    }

    // ------------------------------------------------------------------
    // Multi-pass rendering
    //
    // Pass 1 — weapon texture: renders the full model (which includes the
    //           weapon geometry) bound to the weapon texture, so the axe/
    //           column/trunk parts pick up their correct skin.
    //
    // Pass 2 — glowing eyes: additive blend over the already-drawn skin,
    //           full brightness, using the per-type eye texture.
    //
    // Returns 1 to proceed with the pass, -1 to skip.
    // ------------------------------------------------------------------

    @Override
    protected int shouldRenderPass(EntityLivingBase entity, int pass, float partialTicks) {
        EntityTroll troll = (EntityTroll) entity;

        if (pass == 1) {
            // Weapon texture pass — opaque, normal depth test.
            // The weapon geometry (log1, handle, column, blade, etc.) is part
            // of ModelTroll, so binding the weapon texture and rendering the
            // full model paints the weapon parts correctly.
            this.bindTexture(troll.getWeaponType().TEXTURE);
            GL11.glDisable(GL11.GL_BLEND);
            GL11.glEnable(GL11.GL_DEPTH_TEST);
            return 1;
        }

        if (pass == 2) {
            // Eye glow pass — additive blend, full brightness regardless of
            // world lighting. Black pixels in the eye texture are invisible;
            // coloured pixels add their colour on top of the skin.
            this.bindTexture(troll.getType().TEXTURE_EYES);
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_ONE, GL11.GL_ONE);
            GL11.glDisable(GL11.GL_LIGHTING);

            // Force maximum lightmap brightness so the eyes ignore shadows
            int bright = 61680;
            OpenGlHelper.setLightmapTextureCoords(
                    OpenGlHelper.lightmapTexUnit,
                    (float)(bright % 65536),
                    (float)(bright / 65536));

            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            return 1;
        }

        if (pass == 3) {
            // Cleanup pass — revert lighting and blend state after the eye pass.
            GL11.glDisable(GL11.GL_BLEND);
            GL11.glEnable(GL11.GL_LIGHTING);

            int brightness = entity.getBrightnessForRender(0.0F);
            OpenGlHelper.setLightmapTextureCoords(
                    OpenGlHelper.lightmapTexUnit,
                    (float)(brightness % 65536),
                    (float)(brightness / 65536));
        }

        return -1;
    }
}