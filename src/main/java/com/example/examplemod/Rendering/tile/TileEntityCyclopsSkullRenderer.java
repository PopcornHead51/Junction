package com.example.examplemod.Rendering.tile;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import com.example.examplemod.tileentity.TileEntityCyclopsSkull;
import com.example.examplemod.Rendering.Entity.ModelCyclops;

import static net.ilexiconn.llibrary.server.core.patcher.LLibraryHooks.setRotationAngles;

public class TileEntityCyclopsSkullRenderer extends TileEntitySpecialRenderer {

    boolean onWall = false;
    ModelCyclops cyclopsModel ;
;    private static final ResourceLocation textureLocCyclopsSkull =
            new ResourceLocation("examplemod:textures/mob/cyclops/base/cyclops_0.png");
    public TileEntityCyclopsSkullRenderer() {
        cyclopsModel = new ModelCyclops();

    }

    @Override
    public void renderTileEntityAt(TileEntity tileentity, double x, double y, double z, float partialTicks) {
        TileEntityCyclopsSkull skullTile = (TileEntityCyclopsSkull) tileentity;

        GL11.glPushMatrix();
        // Ensure texture mapping is enabled and reset the color.
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glColor3f(1.0F, 1.0F, 1.0F);
        // Enable normalization to correct lighting after scaling.
        GL11.glEnable(GL11.GL_NORMALIZE);
        // (Optionally disable lighting to check brightness)
        // GL11.glDisable(GL11.GL_LIGHTING);

        // Translate to the center.
        GL11.glTranslatef((float)x + 0.5F, (float)y + 0.5F, (float)z + 0.5F);

        // Negative scaling to flip the model (common in 1.7.10).
        GL11.glScalef(1f, -1f, -1f);

        // Rotate so the skull faces according to stored rotation.
        GL11.glRotatef(-skullTile.skullRotation, 0F, 1F, 0F);

        // Bind your texture using Minecraft's render engine.
        Minecraft.getMinecraft().renderEngine.bindTexture(textureLocCyclopsSkull);
        this.bindTexture(textureLocCyclopsSkull);

        // Render the head (with a standard scale of 1/16th).
        float scale = 0.0625F;
        GL11.glTranslatef(0, 1.8F, -0.5F);
        GL11.glScalef(2.25F, 2.25F, 2.25F);
        cyclopsModel.resetToDefaultPose();
       // setRotationAngles(cyclopsModel.Head, onWall ? (float) Math.toRadians(50F) : 0F, 0, 0)
        cyclopsModel.Head.render(0.0625F);

        // Optionally, re-enable lighting if you disabled it earlier:
        // GL11.glEnable(GL11.GL_LIGHTING);

        GL11.glPopMatrix();
    }
    @Override
    protected void bindTexture(ResourceLocation resourceLocation) {
        super.bindTexture(resourceLocation);
    }
    }
