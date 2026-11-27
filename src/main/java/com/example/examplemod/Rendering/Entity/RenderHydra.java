package com.example.examplemod.Rendering.Entity;

import com.example.examplemod.Rendering.Entity.ModelHydraBody;
import com.example.examplemod.Rendering.Entity.ModelHydraHead;
import com.example.examplemod.entities.EntityHydra;
import com.example.examplemod.entities.EntityGorgon;
import net.ilexiconn.llibrary.client.model.tools.AdvancedModelRenderer;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderHydra extends RenderLiving {

    public static final ResourceLocation TEXTURE_0 = new ResourceLocation("examplemod", "textures/mob/hydra_0.png");
    public static final ResourceLocation TEXTURE_1 = new ResourceLocation("iceandfire", "textures/models/hydra/hydra_1.png");
    public static final ResourceLocation TEXTURE_2 = new ResourceLocation("iceandfire", "textures/models/hydra/hydra_2.png");
    public static final ResourceLocation TEXTURE_STONE = new ResourceLocation("iceandfire", "textures/models/hydra/stone.png");
    public static final ResourceLocation TEXTURE_EYES = new ResourceLocation("examplemod", "textures/mob/hydra_eyes.png");

    // Define per-head translation and rotation arrays.
    private static final float[][] TRANSLATE = new float[][]{
            {0F, 0F, 0F, 0F, 0F, 0F, 0F, 0F, 0F},
            {-0.15F, 0.15F, 0F, 0F, 0F, 0F, 0F, 0F, 0F},
            {-0.3F, 0F, 0.3F, 0F, 0F, 0F, 0F, 0F, 0F},
            {-0.4F, -0.1F, 0.1F, 0.4F, 0F, 0F, 0F, 0F, 0F},
            {-0.5F, -0.2F, 0F, 0.2F, 0.5F, 0F, 0F, 0F, 0F},
            {-0.7F, -0.4F, -0.2F, 0.2F, 0.4F, 0.7F, 0F, 0F, 0F},
            {-0.7F, -0.4F, -0.2F, 0F, 0.2F, 0.4F, 0.7F, 0F, 0F},
            {-0.6F, -0.4F, -0.2F, -0.1F, 0.1F, 0.2F, 0.4F, 0.6F, 0F},
            {-0.6F, -0.4F, -0.2F, -0.1F, 0F, 0.1F, 0.2F, 0.4F, 0.6F},
    };

    private static final float[][] ROTATE = new float[][]{
            {0F, 0F, 0F, 0F, 0F, 0F, 0F, 0F, 0F},
            {10F, -10F, 0F, 0F, 0F, 0F, 0F, 0F, 0F},
            {10F, 0F, -10F, 0F, 0F, 0F, 0F, 0F, 0F},
            {25F, 10F, -10F, -25F, 0F, 0F, 0F, 0F, 0F},
            {30F, 15F, 0F, -15F, -30F, 0F, 0F, 0F, 0F},
            {40F, 25F, 5F, -5F, -25F, -40F, 0F, 0F, 0F},
            {40F, 30F, 15F, 0F, -15F, -30F, -40F, 0F, 0F},
            {45F, 30F, 20F, 5F, -5F, -20F, -30F, -45F, 0F},
            {50F, 37F, 25F, 15F, 0F, -15F, -25F, -37F, -50F},
    };

    // Offsets to adjust head positioning.
    private static final float HEAD_FORWARD_OFFSET = -0.5F;
    private static final float HEAD_VERTICAL_OFFSET = -0.35F;

    // Manually managed head models.
    private final ModelHydraHead[] headModels;

    public RenderHydra() {
        super(new ModelHydraBody(), 1.2F);
        headModels = new ModelHydraHead[EntityHydra.HEADS];
        for (int i = 0; i < headModels.length; i++) {
            headModels[i] = new ModelHydraHead(i);
        }
    }

    @Override
    protected void preRenderCallback(EntityLivingBase entity, float partialTickTime) {
        // Correct upside down issue.
        GL11.glRotatef(180F, 1F, 0F, 0F);
        // Apply scaling.
        GL11.glScalef(1.75F, 1.75F, 1.75F);
    }

    /**
     * Custom doRender method replicating the vanilla transformation chain.
     * Uses a smoothly incrementing limb swing value for the body.
     */
    @Override
    public void doRender(Entity entity, double x, double y, double z, float yaw, float partialTicks) {
        GL11.glPushMatrix();

        EntityLivingBase living = (EntityLivingBase) entity;
        // Translate to the entity's position.
        translateEntity(living, x, y, z);
        // Apply rotation.
        rotateEntity(living, yaw);
        // Scale and fix upside down.
        preRenderCallback(living, partialTicks);
        // Bind the hydra's texture.
        bindEntityTexture(entity);

        // Smooth body animation using ticksExisted.
        float smoothLimbSwing = living.ticksExisted + partialTicks;
        float bodyLimbSwingAmount = living.limbSwingAmount;
        float ageInTicks = handleRotationFloat(living, partialTicks);
        float pitch = living.rotationPitch;
        float scale = 0.0625F;

        // Render the main hydra body with an upward translation.
        GL11.glPushMatrix();
        GL11.glTranslatef(0.0F, -1.5F, 0.0F);
        this.mainModel.render(living, smoothLimbSwing, bodyLimbSwingAmount, ageInTicks, yaw, pitch, scale);
        GL11.glPopMatrix();

        // Render extra heads.
        renderExtraHeads((EntityHydra) entity, living.limbSwing, living.limbSwingAmount, ageInTicks, yaw, pitch, scale);
        // Render glowing eyes.
        renderGlowingEyes((EntityHydra) entity, scale);

        GL11.glPopMatrix();
    }

    /**
     * Translates to the entity's position.
     */
    protected void translateEntity(EntityLivingBase entity, double x, double y, double z) {
        GL11.glTranslatef((float) x, (float) y, (float) z);
    }

    /**
     * Applies a basic rotation to the entity.
     */
    protected void rotateEntity(EntityLivingBase entity, float yaw) {
        GL11.glRotatef(-yaw, 0.0F, 1.0F, 0.0F);
    }

    /**
     * Renders extra hydra heads so they inherit the hydra's transformation.
     * Applies both a forward and a vertical offset to correct their positioning.
     */
    private void renderExtraHeads(EntityHydra hydra, float limbSwing, float limbSwingAmount, float ageInTicks, float yaw, float pitch, float scale) {
        boolean stone = EntityGorgon.isStoneMob(hydra);
        if (hydra.isInvisible() && !stone) {
            return;
        }
        GL11.glPushMatrix();
        // Apply a fixed neck offset, now raised using HEAD_VERTICAL_OFFSET.
        GL11.glTranslatef(0.0F, HEAD_VERTICAL_OFFSET, 0.0F);

        int numHeads = hydra.getHeadCount();
        for (int i = 0; i < numHeads; i++) {
            GL11.glPushMatrix();
            // First, push the head forward along Z.
            GL11.glTranslatef(0.0F, 0.0F, HEAD_FORWARD_OFFSET);
            float bodyWidth = 0.5F;
            // Apply per-head translation along X and rotation.
            GL11.glTranslatef(TRANSLATE[numHeads - 1][i] * bodyWidth, 0F, 0F);
            GL11.glRotatef(ROTATE[numHeads - 1][i], 0F, 1F, 0F);
            if (stone) {
                Minecraft.getMinecraft().getTextureManager().bindTexture(TEXTURE_STONE);
            } else {
                Minecraft.getMinecraft().getTextureManager().bindTexture(getHydraTexture(hydra));
            }
            headModels[i].render(hydra, limbSwing, limbSwingAmount, ageInTicks, yaw, pitch, scale);
            GL11.glPopMatrix();
        }
        GL11.glPopMatrix();
    }

    /**
     * Renders a simple glowing eyes effect.
     */
    private void renderGlowingEyes(EntityHydra hydra, float scale) {
        GL11.glPushMatrix();
        float eyeOffsetY = 0.0F;
        GL11.glTranslatef(0.0F, eyeOffsetY, 0.0F);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_ONE, GL11.GL_ONE);
        Minecraft.getMinecraft().getTextureManager().bindTexture(TEXTURE_EYES);
        GL11.glBegin(GL11.GL_QUADS);
        GL11.glColor4f(1F, 1F, 1F, 1F);
        GL11.glVertex3f(-0.5F, 0.0F, 0F);
        GL11.glVertex3f(0.5F, 0.0F, 0F);
        GL11.glVertex3f(0.5F, 1.0F, 0F);
        GL11.glVertex3f(-0.5F, 1.0F, 0F);
        GL11.glEnd();
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glEnable(GL11.GL_LIGHTING);
        GL11.glPopMatrix();
    }

    /**
     * Returns the hydra texture based on its variant.
     */
    private ResourceLocation getHydraTexture(EntityHydra hydra) {
        switch (hydra.getVariant()) {
            default:
                return TEXTURE_0;
            case 1:
                return TEXTURE_1;
            case 2:
                return TEXTURE_2;
        }
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return getHydraTexture((EntityHydra) entity);
    }
}
