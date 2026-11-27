package com.example.examplemod.Rendering.Entity;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;

import java.util.*;

/**
 * 1.7.10 port of I&F LightningBoltData + LightningRender (Mekanism origin).
 *
 * Generates a branching quad-strip lightning bolt between two world-space points
 * and renders it using the 1.7.10 Tessellator API.
 *
 * Algorithm:
 *  - Subdivide the straight-line path into segments.
 *  - Each segment is perturbed perpendicular to the bolt direction.
 *  - Each segment is extruded into a 3D quad strip (4 quads forming a tube cross).
 *  - Branches randomly sprout from any segment (decreasing probability toward end).
 *  - Memory spreader: perpendicular offset accumulates with damping (ELECTRICITY preset).
 */
@SideOnly(Side.CLIENT)
public class LightningBoltRenderer {

    // ELECTRICITY preset parameters (from BoltRenderInfo.electricity())
    private static final float COLOR_R = 0.70F;
    private static final float COLOR_G = 0.45F;
    private static final float COLOR_B = 0.89F;
    private static final float COLOR_A = 0.8F;
    private static final float PARALLEL_NOISE    = 0.5F;
    private static final float SPREAD_FACTOR     = 0.25F;
    private static final float BRANCH_INIT       = 0.25F;
    private static final float BRANCH_CONTINUE   = 0.15F;
    private static final float MEMORY_FACTOR     = 0.8F;

    private final Random random = new Random();

    /** Render a lightning bolt from start to end at the given bolt width. */
    public void render(Vec3 start, Vec3 end, float size) {
        List<BoltQuads> quads = generate(start, end, size);
        if (quads.isEmpty()) return;

        Tessellator tess = Tessellator.instance;

        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
        GL11.glDepthMask(false);
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 0.0F);

        for (BoltQuads bq : quads) {
            tess.startDrawingQuads();
            tess.setColorRGBA_F(COLOR_R, COLOR_G, COLOR_B, COLOR_A);
            for (int i = 0; i + 3 < bq.vecs.size(); i += 4) {
                Vec3 v0 = bq.vecs.get(i);
                Vec3 v1 = bq.vecs.get(i+1);
                Vec3 v2 = bq.vecs.get(i+2);
                Vec3 v3 = bq.vecs.get(i+3);
                tess.addVertex(v0.xCoord, v0.yCoord, v0.zCoord);
                tess.addVertex(v1.xCoord, v1.yCoord, v1.zCoord);
                tess.addVertex(v2.xCoord, v2.yCoord, v2.zCoord);
                tess.addVertex(v3.xCoord, v3.yCoord, v3.zCoord);
            }
            tess.draw();
        }

        GL11.glDepthMask(true);
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glEnable(GL11.GL_LIGHTING);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
    }

    private List<BoltQuads> generate(Vec3 start, Vec3 end, float size) {
        List<BoltQuads> quads = new ArrayList<>();
        Vec3 diff = subtract(end, start);
        float totalDist = (float) diff.lengthVector();
        int segments = (int) Math.sqrt(totalDist * 100);
        if (segments < 4) segments = 4;

        Queue<BoltInstr> queue = new LinkedList<>();
        queue.add(new BoltInstr(start, 0, Vec3.createVectorHelper(0, 0, 0), null, false));

        while (!queue.isEmpty()) {
            BoltInstr data = queue.poll();
            Vec3 perpDist = data.perpDist;
            float progress = data.progress + (1F / segments) * (1 - PARALLEL_NOISE + random.nextFloat() * PARALLEL_NOISE * 2);
            Vec3 segEnd;

            float spreadScale = spreadFunction(progress);
            if (progress >= 1 && spreadScale <= 0) {
                segEnd = end;
            } else {
                float maxDiff = SPREAD_FACTOR * spreadScale * totalDist;
                Vec3 randVec = randomOrthogonal(diff);
                double rand = random.nextFloat();
                // Memory spreader
                double nextDiff = maxDiff * (1 - MEMORY_FACTOR) * rand;
                Vec3 cur = scale(randVec, nextDiff);
                perpDist = add(perpDist, cur);
                double len = perpDist.lengthVector();
                if (len > maxDiff && maxDiff > 0) perpDist = scale(perpDist, maxDiff / len);
                perpDist = add(perpDist, cur);
                segEnd = add(add(start, scale(diff, progress)), perpDist);
            }

            float boltSize = size * (0.5F + (1 - progress) * 0.5F);
            Object[] result = createQuads(data.cache, data.start, segEnd, boltSize);
            quads.add((BoltQuads) result[0]);
            Object[] newCache = (Object[]) result[1];

            if (progress >= 1) break;

            if (!data.isBranch) {
                queue.add(new BoltInstr(segEnd, progress, perpDist, newCache, false));
            } else if (random.nextFloat() < BRANCH_CONTINUE) {
                queue.add(new BoltInstr(segEnd, progress, perpDist, newCache, true));
            }
            while (random.nextFloat() < BRANCH_INIT * (1 - progress)) {
                queue.add(new BoltInstr(segEnd, progress, perpDist, newCache, true));
            }
        }
        return quads;
    }

    private float spreadFunction(float progress) {
        // SINE: sin(PI * progress)
        return (float) Math.sin(Math.PI * progress);
    }

    private Object[] createQuads(Object[] cache, Vec3 startPos, Vec3 endPos, float size) {
        Vec3 diff = subtract(endPos, startPos);
        Vec3 rightAdd = scale(normalize(cross(diff, Vec3.createVectorHelper(0.5, 0.5, 0.5))), size);
        Vec3 backAdd  = scale(normalize(cross(diff, rightAdd)), size);
        Vec3 rightAddSplit = scale(rightAdd, 0.5F);

        Vec3 s         = cache != null ? (Vec3) cache[0] : startPos;
        Vec3 sRight    = cache != null ? (Vec3) cache[1] : add(s, rightAdd);
        Vec3 sBack     = cache != null ? (Vec3) cache[2] : add(add(s, rightAddSplit), backAdd);
        Vec3 eRight    = add(endPos, rightAdd);
        Vec3 eBack     = add(add(endPos, rightAddSplit), backAdd);

        BoltQuads bq = new BoltQuads();
        bq.addQuad(s, endPos, eRight, sRight);
        bq.addQuad(sRight, eRight, endPos, s);
        bq.addQuad(sRight, eRight, eBack, sBack);
        bq.addQuad(sBack, eBack, eRight, sRight);

        return new Object[]{ bq, new Object[]{ endPos, eRight, eBack } };
    }

    private Vec3 randomOrthogonal(Vec3 v) {
        Vec3 r = Vec3.createVectorHelper(-0.5 + random.nextDouble(), -0.5 + random.nextDouble(), -0.5 + random.nextDouble());
        return normalize(cross(v, r));
    }

    // Vec3 helpers (1.7.10 Vec3 is not a record, needs manual ops)
    private static Vec3 subtract(Vec3 a, Vec3 b) { return Vec3.createVectorHelper(a.xCoord-b.xCoord, a.yCoord-b.yCoord, a.zCoord-b.zCoord); }
    private static Vec3 add(Vec3 a, Vec3 b)      { return Vec3.createVectorHelper(a.xCoord+b.xCoord, a.yCoord+b.yCoord, a.zCoord+b.zCoord); }
    private static Vec3 scale(Vec3 v, double s)   { return Vec3.createVectorHelper(v.xCoord*s, v.yCoord*s, v.zCoord*s); }
    private static Vec3 cross(Vec3 a, Vec3 b) {
        return Vec3.createVectorHelper(a.yCoord*b.zCoord - a.zCoord*b.yCoord,
                a.zCoord*b.xCoord - a.xCoord*b.zCoord,
                a.xCoord*b.yCoord - a.yCoord*b.xCoord);
    }
    private static Vec3 normalize(Vec3 v) {
        double len = v.lengthVector();
        return len < 1e-10 ? Vec3.createVectorHelper(0,1,0) : scale(v, 1.0 / len);
    }

    private static class BoltInstr {
        final Vec3 start, perpDist;
        final Object[] cache;
        final float progress;
        final boolean isBranch;
        BoltInstr(Vec3 s, float p, Vec3 pd, Object[] c, boolean b) {
            start=s; progress=p; perpDist=pd; cache=c; isBranch=b;
        }
    }

    private static class BoltQuads {
        final List<Vec3> vecs = new ArrayList<>();
        void addQuad(Vec3 a, Vec3 b, Vec3 c, Vec3 d) {
            vecs.add(a); vecs.add(b); vecs.add(c); vecs.add(d);
        }
    }
}