package com.example.examplemod.Rendering.Entity;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

/** Renders EntityDragonIceCharge as a spinning packed-ice cube. */
@SideOnly(Side.CLIENT)
public class RenderDragonIceCharge extends Render {

    private final RenderBlocks renderBlocks = new RenderBlocks();

    public RenderDragonIceCharge() { this.shadowSize = 0F; }

    @Override
    public void doRender(Entity entity, double x, double y, double z, float yaw, float partialTick) {
        GL11.glPushMatrix();
        GL11.glTranslated(x, y, z);
        this.renderManager.renderEngine.bindTexture(TextureMap.locationBlocksTexture);
        float spin = entity.ticksExisted * 7F;
        GL11.glRotatef(spin, 1F, 1F, 1F);
        GL11.glTranslatef(-0.5F, 0F, 0.5F);
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        renderBlocks.renderBlockAsItem(Blocks.packed_ice, 0, entity.getBrightness(partialTick));
        GL11.glTranslatef(-1.0F, 0.0F, 1.0F);
        GL11.glDisable(GL12.GL_RESCALE_NORMAL);
        GL11.glPopMatrix();
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return TextureMap.locationBlocksTexture;
    }
}
