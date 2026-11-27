package com.example.examplemod.Rendering.Entity;


import com.example.examplemod.entities.EntitySoulWorm;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderSoulWorm extends RenderLiving {

    private static final ResourceLocation TEXTURES_EYE =
            new ResourceLocation("examplemod:textures/mob/soulworm/soulworm_glow.png");
    private static final ResourceLocation[] TEXTURES = new ResourceLocation[]{
            new ResourceLocation("examplemod:textures/mob/soulworm/soulworm.png"),
            new ResourceLocation("examplemod:textures/mob/soulworm/soulworm1.png")
    };


    public RenderSoulWorm(RenderManager rendermanager) {
        // In 1.7.10, the RenderLiving constructor takes the render manager, model, and shadow size.
        super(new ModelBoneWorm(), 0.5F);
        // Remove addLayer since it doesn't exist in 1.7.10.
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        // Cast to your custom entity and return the appropriate texture based on its skin
        return TEXTURES[1];
    }

    @Override
    public void doRender(Entity entity, double x, double y, double z, float entityYaw, float partialTicks) {
        EntitySoulWorm soulWorm = (EntitySoulWorm) entity;
        // Adjust shadow size conditionally based on location fix value
        this.shadowSize = soulWorm.getLocationFix() > 3.0D ? 0.0F : 0.5F;
        super.doRender(entity, x, y, z, entityYaw, partialTicks);
    }

    @Override
    protected void preRenderCallback(EntityLivingBase entity, float partialTickTime) {
        EntitySoulWorm soulWorm = (EntitySoulWorm) entity;
        // Use GL11 for translations and rotations instead of GlStateManager
        GL11.glTranslatef(0.0F, (float) soulWorm.getLocationFix(), 0.0F);
        GL11.glRotatef(90.0F * (float) soulWorm.getLocationFix(), 0.0F, 1.0F, 0.0F);
    }

    /**
     * In Forge 1.7.10, an extra rendering pass (like for glowing eyes) is typically done by overriding
     * the shouldRenderPass method. This example sets up a glow pass using the TEXTURES_EYE texture.
     */
    @Override
    protected int shouldRenderPass(EntityLivingBase entity, int pass, float partialTickTime) {
        // You can decide which pass renders the glow. For example, we'll use pass 1.
        if (pass == 1) {
            // Prepare for the glowing effect: enable blending and disable alpha testing.
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glDisable(GL11.GL_ALPHA_TEST);
            GL11.glBlendFunc(GL11.GL_ONE, GL11.GL_ONE);

            // Bind the glowing texture.
            this.bindTexture(TEXTURES_EYE);
            return 1; // Return 1 to indicate the render pass should proceed.
        } else if (pass == 2) {
            // Restore render state after the glow pass.
            GL11.glDisable(GL11.GL_BLEND);
            GL11.glEnable(GL11.GL_ALPHA_TEST);
        }
        return -1; // Return -1 for passes that should not be rendered.
    }
}
