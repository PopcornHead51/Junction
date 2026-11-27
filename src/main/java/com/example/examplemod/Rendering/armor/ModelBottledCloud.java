package com.example.examplemod.Rendering.armor;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import org.lwjgl.opengl.GL11;

/**
 * Ported from the Artifacts mod (1.12.2) to 1.7.10.
 *
 * Changes from the original:
 *   - GlStateManager replaced with direct GL11 calls (GlStateManager did not
 *     exist until 1.8).
 *   - EntityEquipmentSlot.LEGS replaced with player.getCurrentArmor(1), which
 *     is the 1.7.10 equivalent for the leggings slot.
 *   - Math.sin casts added where needed since GL11 takes floats.
 *
 * This model does NOT extend ModelBiped, so it cannot use the renderBipedModel
 * helper directly.  Instead it is driven from BaubleRenderHandler after
 * bipedBody.postRender() has been called on a dummy ModelBiped, which puts the
 * GL matrix into torso-relative space before this model's render() runs.
 */
public class ModelBottledCloud extends ModelBase {

    public ModelRenderer belt;
    public ModelRenderer jar;
    public ModelRenderer lid;
    public ModelRenderer cloud1;
    public ModelRenderer cloud2;

    public ModelBottledCloud() {
        this.textureWidth = 64;
        this.textureHeight = 32;

        belt   = new ModelRenderer(this,  0,  0);
        jar    = new ModelRenderer(this,  0, 16);
        lid    = new ModelRenderer(this, 44,  0);
        cloud1 = new ModelRenderer(this, 24,  0);
        cloud2 = new ModelRenderer(this, 24, 10);

        belt.addBox(-4,     0,     -2,    8, 12, 4);
        jar.addBox(   0,    0,      0,    7,  9, 7);
        lid.addBox(   1,   -1.0F,   1,   5,  1, 5);
        cloud1.addBox(-2.5F, -2.5F, -2.5F, 5,  5, 5);
        cloud2.addBox(-1.5F, -1.5F, -1.5F, 3,  3, 3);
    }

    @Override
    public void render(Entity entity, float partialTicks, float f1, float f2,
                       float f3, float f4, float scale) {
        // In 1.7.10 the legs slot is getCurrentArmor(1).
        // The original used EntityEquipmentSlot.LEGS which maps to armorSlot index 1.
        boolean hasPants = (entity instanceof EntityPlayer)
                && ((EntityPlayer) entity).getCurrentArmor(1) != null;

        // --- Belt ---
        GL11.glScalef(7 / 6F, 7 / 6F, 7 / 6F);
        GL11.glScalef(1, 1, hasPants ? 1.2F : 1.1F);
        belt.render(scale);
        GL11.glScalef(1, 1, hasPants ? 1 / 1.2F : 1 / 1.1F);

        // --- Jar and lid ---
        GL11.glScalef(0.5F, 0.5F, 0.5F);
        GL11.glTranslatef(0, 1, -2 / 3F);
        GL11.glTranslatef(1 / 5F, 0, 0);
        GL11.glRotatef(-15, 0, 1, 0);
        jar.render(scale);
        lid.render(scale);

        // --- Cloud (translucent, animated) ---
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glColor4f(1, 1, 1, 0.5F);

        GL11.glTranslatef(3.5F / 16F, 4.5F / 16F, 3.5F / 16F);

        float time = entity.ticksExisted + partialTicks;

        // Inner cloud (cloud2) — separate push/pop so its scale doesn't affect cloud1
        GL11.glPushMatrix();
        GL11.glTranslatef(0,
                (float) (1 / 16F * Math.sin(0.05 * time)), 0);
        GL11.glScalef(
                (float) (1 + 0.1F * Math.sin(0.03  * time)),
                (float) (0.8F + 0.1F * Math.sin(0.032 * time)),
                (float) (0.8F + 0.1F * Math.sin(0.034 * time)));
        cloud2.render(scale);
        GL11.glPopMatrix();

        // Outer cloud (cloud1)
        GL11.glTranslatef(0,
                (float) (1 / 16F * Math.sin(0.05 * time + 0.5)), 0);
        GL11.glScalef(
                (float) (1 + 0.1F * Math.sin(0.033 * time)),
                (float) (0.8F + 0.1F * Math.sin(0.031 * time)),
                (float) (0.8F + 0.1F * Math.sin(0.034 * time)));
        cloud1.render(scale);

        GL11.glDisable(GL11.GL_BLEND);
        GL11.glColor4f(1, 1, 1, 1); // reset colour so subsequent renders aren't tinted
    }
}