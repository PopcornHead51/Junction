package com.example.examplemod.Rendering.Item;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;
import org.lwjgl.opengl.GL11;

/**
 * Ported from the Artifacts mod (1.12.2) to 1.7.10.
 *
 * Changes from the original:
 *   - GlStateManager replaced with direct GL11 calls.
 *   - bipedBody field kept public so BaubleRenderHandler can call
 *     bipedBody.postRender() to enter torso-relative space.
 */
public class ModelPanicNecklace extends ModelBase {

    public ModelRenderer bipedBody;
    public ModelRenderer gem1;
    public ModelRenderer gem2;
    public ModelRenderer gem3;
    public ModelRenderer gem4;

    public ModelPanicNecklace() {
        textureWidth  = 64;
        textureHeight = 32;

        bipedBody = new ModelRenderer(this,  0, 0);
        gem1      = new ModelRenderer(this, 50, 0);
        gem2      = new ModelRenderer(this, 56, 0);
        gem3      = new ModelRenderer(this, 50, 3);
        gem4      = new ModelRenderer(this, 58, 4);

        bipedBody.addBox(-8.5F, 0, -4, 17, 24, 8, 0);
        gem1.addBox(0, 0, 0, 2, 2, 1, 0);
        gem2.addBox(3, 0, 0, 2, 2, 1, 0);
        gem3.addBox(1, 1, 0, 3, 2, 1, 0);
        gem4.addBox(2, 3, 0, 1, 1, 1, 0);
    }

    @Override
    public void render(Entity entity, float f, float f1, float f2,
                       float f3, float f4, float scale) {
        GL11.glPushMatrix();
        GL11.glTranslatef(0, -0.02F, 0);
        GL11.glScalef(7 / 6F, 7 / 6F, 7 / 6F);
        GL11.glScalef(0.5F, 0.5F, 0.5F);

        bipedBody.render(scale);

        GL11.glTranslatef(-1.25F / 8F, 3.0F / 8F, -2.25F / 8F);
        gem4.render(scale);
        gem3.render(scale);
        gem2.render(scale);
        gem1.render(scale);

        GL11.glPopMatrix();
    }
}