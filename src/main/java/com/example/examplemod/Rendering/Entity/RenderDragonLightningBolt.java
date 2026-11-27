package com.example.examplemod.Rendering.Entity;

import com.example.examplemod.entities.EntityDragonLightningBolt;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

import java.util.Random;

/**
 * 1.7.10 port of I&F RenderDragonLightningBolt.
 *
 * Renders a jagged purple/blue lightning bolt using quads.
 * Key 1.7.10 differences:
 *  - Tessellator.startDrawingQuads() / addVertex() / draw() (no BufferBuilder)
 *  - No POSITION_COLOR vertex format — use addVertexWithUV and setColorRGBA_F
 *  - GL11 directly (no GlStateManager)
 */
@SideOnly(Side.CLIENT)
public class RenderDragonLightningBolt extends Render {

    public RenderDragonLightningBolt() { this.shadowSize = 0F; }

    @Override
    public void doRender(Entity entity, double x, double y, double z,
                          float entityYaw, float partialTick) {
        EntityDragonLightningBolt bolt = (EntityDragonLightningBolt) entity;
        Tessellator tess = Tessellator.instance;

        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);

        double[] xOff = new double[8];
        double[] zOff = new double[8];
        double dx = 0, dz = 0;

        Random random = new Random(bolt.boltVertex);

        for (int i = 7; i >= 0; i--) {
            xOff[i] = dx;
            zOff[i] = dz;
            dx += random.nextInt(11) - 5;
            dz += random.nextInt(11) - 5;
        }

        for (int pass = 0; pass < 4; pass++) {
            Random r2 = new Random(bolt.boltVertex);
            for (int branch = 0; branch < 3; branch++) {
                int topSeg = 7;
                int botSeg = 0;
                if (branch > 0) topSeg = 7 - branch;
                if (branch > 0) botSeg = topSeg - 2;

                double dxB = xOff[topSeg] - dx;
                double dzB = zOff[topSeg] - dz;

                for (int seg = topSeg; seg >= botSeg; seg--) {
                    double dxPrev = dxB;
                    double dzPrev = dzB;
                    if (branch == 0) {
                        dxB += r2.nextInt(11) - 5;
                        dzB += r2.nextInt(11) - 5;
                    } else {
                        dxB += r2.nextInt(31) - 15;
                        dzB += r2.nextInt(31) - 15;
                    }

                    double w1 = 0.1 + pass * 0.2;
                    double w2 = 0.1 + pass * 0.2;
                    if (branch == 0) { w1 *= seg * 0.1 + 1.0; w2 *= (seg-1) * 0.1 + 1.0; }

                    tess.startDrawingQuads();
                    tess.setColorRGBA_F(0.6F, 0.2F, 0.9F, 0.3F);

                    for (int corner = 0; corner < 5; corner++) {
                        double qx1 = x + 0.5 - w1;
                        double qz1 = z + 0.5 - w1;
                        if (corner == 1 || corner == 2) qx1 += w1 * 2;
                        if (corner == 2 || corner == 3) qz1 += w1 * 2;

                        double qx2 = x + 0.5 - w2;
                        double qz2 = z + 0.5 - w2;
                        if (corner == 1 || corner == 2) qx2 += w2 * 2;
                        if (corner == 2 || corner == 3) qz2 += w2 * 2;

                        tess.addVertex(qx2 + dxB,  y + seg * 16,       qz2 + dzB);
                        tess.addVertex(qx1 + dxPrev, y + (seg+1) * 16, qz1 + dzPrev);
                    }
                    tess.draw();
                }
            }
        }

        GL11.glDisable(GL11.GL_BLEND);
        GL11.glEnable(GL11.GL_LIGHTING);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) { return null; }
}
