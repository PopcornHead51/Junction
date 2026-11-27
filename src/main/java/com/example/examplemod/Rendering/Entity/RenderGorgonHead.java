package com.example.examplemod.Rendering.Entity;

import com.example.examplemod.entities.TileEntityDummyGorgonHead;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.client.Minecraft;
import org.lwjgl.opengl.GL11;

public class RenderGorgonHead extends TileEntitySpecialRenderer {

    private static final ResourceLocation ACTIVE_TEXTURE = new ResourceLocation("examplemod:textures/mob/gorgon/head_active.png");
    private static final ResourceLocation INACTIVE_TEXTURE = new ResourceLocation("examplemod:textures/mob/gorgon/head_inactive.png");
    private static final ModelBase ACTIVE_MODEL = new ModelGorgonHeadActive();
    private static final ModelBase INACTIVE_MODEL = new ModelGorgonHead();
    private final boolean active;

    public RenderGorgonHead(boolean active) {
        this.active = active;
    }

    @Override
    public void renderTileEntityAt(TileEntity tileEntity, double x, double y, double z, float partialTick) {
        // Use your dummy tile entity if needed – here it isn't actually used in rendering.
        // Select the model based on the active flag.
        ModelBase model = active ? ACTIVE_MODEL : INACTIVE_MODEL;

        GL11.glPushMatrix();
        // Translate as needed.
        GL11.glTranslatef((float)x + 0.5F, (float)y - 0.75F, (float)z + 0.5F);

        // Bind texture using Minecraft's TextureManager rather than this.bindTexture()
        Minecraft.getMinecraft().getTextureManager().bindTexture(active ? ACTIVE_TEXTURE : INACTIVE_TEXTURE);

        // Render the model. (Parameters here assume your model supports these values.)
        model.render(null, 0, 0, 0, 0, 0, 0.0625F);
        GL11.glPopMatrix();
    }
}
