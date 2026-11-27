package com.example.examplemod.Rendering.Entity;


import com.example.examplemod.entities.EntityGorgon;
import com.example.examplemod.entities.StoneEntityProperties;
import net.ilexiconn.llibrary.server.entity.EntityPropertiesHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class RenderGorgon extends RenderLiving {

    private static final ResourceLocation PASSIVE_TEXTURE = new ResourceLocation("examplemod", "textures/mob/gorgon/gorgon_passive.png");
    private static final ResourceLocation AGGRESSIVE_TEXTURE = new ResourceLocation("examplemod", "textures/mob/gorgon/gorgon_active.png");
    private static final ResourceLocation DEAD_TEXTURE = new ResourceLocation("examplemod", "textures/mob/gorgon/gorgon_decapitated.png");
    private static final ResourceLocation EYES_TEXTURE   = new ResourceLocation("examplemod", "textures/mob/gorgon/gorgon_eyes.png");

    public RenderGorgon(ModelBase renderManager) {
        super(new ModelGorgon(), 0.6F);
        // Set the render pass model (needed for additional passes)
        setRenderPassModel(new ModelGorgon());
    }

    @Override
    protected void preRenderCallback(EntityLivingBase entity, float partialTickTime) {
        GL11.glScalef(0.85F, 0.85F, 0.85F);
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        EntityGorgon gorgon = (EntityGorgon) entity;
        if (gorgon.getAnimation() == EntityGorgon.ANIMATION_SCARE) {
            return AGGRESSIVE_TEXTURE;
        } else if (gorgon.deathTime > 0) {
            return DEAD_TEXTURE;
        } else {
            return PASSIVE_TEXTURE;
        }
    }

    /**
     * This method is called for each additional render pass.
     * A return value of -1 tells Minecraft not to render an extra pass.
     */
    @Override
    protected int shouldRenderPass(EntityLivingBase entity, int pass, float partialTickTime) {
        return setGorgonEyeBrightness((EntityGorgon) entity, pass, partialTickTime);
    }

    /**
     * Configures the glowing eyes pass.
     * Pass 1: Bind the eyes texture, enable blending and force maximum brightness.
     * Pass 2: Revert brightness settings and disable blending.
     *
     * @param gorgon          The gorgon entity.
     * @param pass            The current render pass.
     * @param partialTickTime Interpolation parameter (not used here).
     * @return 1 to render the extra pass, or -1 if no extra pass should be rendered.
     */
    protected int setGorgonEyeBrightness(EntityGorgon gorgon, int pass, float partialTickTime) {
        // If the gorgon is turned to stone, do not render the glowing eyes.
        StoneEntityProperties properties = EntityPropertiesHandler.INSTANCE.getProperties(gorgon, StoneEntityProperties.class);
        if (properties != null && properties.isStone) {
            return -1;
        }
        if (pass == 1) {
            // Only render the eyes if the entity is active (scare or hit animations).
            if (gorgon.getAnimation() == EntityGorgon.ANIMATION_SCARE || gorgon.getAnimation() == EntityGorgon.ANIMATION_HIT) {
                this.bindTexture(EYES_TEXTURE);
                GL11.glEnable(GL11.GL_BLEND);
                GL11.glBlendFunc(GL11.GL_ONE, GL11.GL_ONE);
                // Force maximum brightness.
                int bright = 61680;
                int brightX = bright % 65536;
                int brightY = bright / 65536;
                OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, (float) brightX, (float) brightY);
                // Ensure that the color is white and fully opaque.
                GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                return 1;
            }
        } else if (pass == 2) {
            // On the second pass, revert lighting and disable blending.
            setLightmap(gorgon);
            GL11.glDisable(GL11.GL_BLEND);
        }
        return -1;
    }

    /**
     * Resets the lightmap brightness to the entity's standard brightness.
     *
     * @param gorgon The gorgon entity.
     */
    protected void setLightmap(EntityGorgon gorgon) {
        int brightness = gorgon.getBrightnessForRender(0.0F);
        int brightX = brightness % 65536;
        int brightY = brightness / 65536;
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, (float) brightX, (float) brightY);
    }
}
