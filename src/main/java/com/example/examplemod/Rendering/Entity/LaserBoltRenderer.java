package com.example.examplemod.Rendering.Entity;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.List;

/**
 * Renders a solid green laser beam — straight core only, no offshoots.
 * Two passes: outer green core + thinner bright inner core for glow.
 */
@SideOnly(Side.CLIENT)
public class LaserBoltRenderer {

    private static final float CORE_R = 0.1F;
    private static final float CORE_G = 0.95F;
    private static final float CORE_B = 0.3F;
    private static final float CORE_A = 0.9F;

    public void render(Vec3 start, Vec3 end, float size) {
        Tessellator tess = Tessellator.instance;

        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
        GL11.glDepthMask(false);
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 0.0F);

        // Outer green core.
        renderBeam(tess, start, end, size, CORE_R, CORE_G, CORE_B, CORE_A);
        // Inner bright core for glow effect.
        renderBeam(tess, start, end, size * 0.4F, 0.8F, 1.0F, 0.9F, 0.95F);

        GL11.glDepthMask(true);
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glEnable(GL11.GL_LIGHTING);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
    }

    private void renderBeam(Tessellator tess, Vec3 start, Vec3 end,
                            float size, float r, float g, float b, float a) {
        Vec3 diff   = subtract(end, start);
        double len  = diff.lengthVector();
        int    segs = Math.max(4, (int)(len * 3));

        Object[] cache = null;
        for (int i = 0; i < segs; i++) {
            double t0 = (double) i      / segs;
            double t1 = (double)(i + 1) / segs;
            Vec3 s = add(start, scale(diff, t0));
            Vec3 e = add(start, scale(diff, t1));

            Object[] built = buildQuads(cache, s, e, size);
            BoltQuads bq   = (BoltQuads) built[0];
            cache           = (Object[])  built[1];

            tess.startDrawingQuads();
            tess.setColorRGBA_F(r, g, b, a);
            for (int v = 0; v + 3 < bq.vecs.size(); v += 4) {
                Vec3 v0 = bq.vecs.get(v),   v1 = bq.vecs.get(v+1),
                        v2 = bq.vecs.get(v+2), v3 = bq.vecs.get(v+3);
                tess.addVertex(v0.xCoord, v0.yCoord, v0.zCoord);
                tess.addVertex(v1.xCoord, v1.yCoord, v1.zCoord);
                tess.addVertex(v2.xCoord, v2.yCoord, v2.zCoord);
                tess.addVertex(v3.xCoord, v3.yCoord, v3.zCoord);
            }
            tess.draw();
        }
    }

    private Object[] buildQuads(Object[] cache, Vec3 startPos, Vec3 endPos, float size) {
        Vec3 diff      = subtract(endPos, startPos);
        Vec3 rightAdd  = scale(normalize(cross(diff, Vec3.createVectorHelper(0.5, 0.5, 0.5))), size);
        Vec3 backAdd   = scale(normalize(cross(diff, rightAdd)), size);
        Vec3 rightSplit = scale(rightAdd, 0.5F);

        Vec3 s      = cache != null ? (Vec3) cache[0] : startPos;
        Vec3 sRight = cache != null ? (Vec3) cache[1] : add(s, rightAdd);
        Vec3 sBack  = cache != null ? (Vec3) cache[2] : add(add(s, rightSplit), backAdd);
        Vec3 eRight = add(endPos, rightAdd);
        Vec3 eBack  = add(add(endPos, rightSplit), backAdd);

        BoltQuads bq = new BoltQuads();
        bq.addQuad(s,      endPos, eRight, sRight);
        bq.addQuad(sRight, eRight, endPos, s);
        bq.addQuad(sRight, eRight, eBack,  sBack);
        bq.addQuad(sBack,  eBack,  eRight, sRight);

        return new Object[]{ bq, new Object[]{ endPos, eRight, eBack } };
    }

    private static Vec3 subtract(Vec3 a, Vec3 b) {
        return Vec3.createVectorHelper(a.xCoord-b.xCoord, a.yCoord-b.yCoord, a.zCoord-b.zCoord);
    }
    private static Vec3 add(Vec3 a, Vec3 b) {
        return Vec3.createVectorHelper(a.xCoord+b.xCoord, a.yCoord+b.yCoord, a.zCoord+b.zCoord);
    }
    private static Vec3 scale(Vec3 v, double s) {
        return Vec3.createVectorHelper(v.xCoord*s, v.yCoord*s, v.zCoord*s);
    }
    private static Vec3 cross(Vec3 a, Vec3 b) {
        return Vec3.createVectorHelper(
                a.yCoord*b.zCoord - a.zCoord*b.yCoord,
                a.zCoord*b.xCoord - a.xCoord*b.zCoord,
                a.xCoord*b.yCoord - a.yCoord*b.xCoord);
    }
    private static Vec3 normalize(Vec3 v) {
        double len = v.lengthVector();
        return len < 1e-10 ? Vec3.createVectorHelper(0, 1, 0) : scale(v, 1.0/len);
    }

    private static class BoltQuads {
        final List<Vec3> vecs = new ArrayList<>();
        void addQuad(Vec3 a, Vec3 b, Vec3 c, Vec3 d) {
            vecs.add(a); vecs.add(b); vecs.add(c); vecs.add(d);
        }
    }
}