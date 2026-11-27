package com.example.examplemod.particle;

import com.example.examplemod.entities.EntityDragonBase;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

/**
 * 1.7.10 port of I&F ParticleDragonFrost.
 *
 * Key 1.7.10 API differences:
 *  - extends EntityFX (not ParticleFlame)
 *  - renderParticle(Tessellator, partialTick, rotX, rotZ, rotYZ, rotXY, rotXZ)
 *  - No BufferBuilder; use Tessellator.startDrawingQuads() / addVertexWithUV() / draw()
 *  - No GlStateManager; use GL11 directly
 *  - getFXLayer() == 3 → custom texture binding
 *  - No cameraViewDir field
 */
@SideOnly(Side.CLIENT)
public class ParticleDragonFrost extends EntityFX {

    private static final ResourceLocation SNOWFLAKE =
            new ResourceLocation("examplemod:textures/particles/snowflake_0.png");
    private static final ResourceLocation SNOWFLAKE_BIG =
            new ResourceLocation("examplemod:textures/particles/snowflake_1.png");

    private final float dragonSize;
    private final double initialX, initialY, initialZ;
    private double targetX, targetY, targetZ;
    private int touchedTime = 0;
    private final float speedBonus;
    private EntityDragonBase dragon;
    private final boolean big;

    /** Constructor for standalone particle (no dragon reference). */
    public ParticleDragonFrost(World world, double x, double y, double z,
                               double motX, double motY, double motZ, float dragonSize) {
        // Use the 3-arg constructor — the 6-arg EntityFX constructor normalises
        // the velocity vector and scales it down to ~0.06-0.18 blocks/tick, which
        // destroys the look-vector speed we need for a directed breath stream.
        super(world, x, y, z);
        // Set motion directly so the full look-vector velocity is preserved.
        this.motionX = motX;
        this.motionY = motY;
        this.motionZ = motZ;
        this.dragonSize = dragonSize;
        this.initialX = x; this.initialY = y; this.initialZ = z;
        this.particleMaxAge = 30;
        this.particleGravity = 0.0F;
        this.particleRed = this.particleGreen = this.particleBlue = 1.0F;
        this.speedBonus = rand.nextFloat() * 0.015F;
        this.big = rand.nextBoolean();
        this.targetX = x;
        this.targetY = y;
        this.targetZ = z;
    }

    /** Constructor for dragon-attached breath particle. */
    public ParticleDragonFrost(World world, double x, double y, double z,
                               double motX, double motY, double motZ,
                               EntityDragonBase dragon, int startingAge) {
        this(world, x, y, z, motX, motY, motZ,
                MathHelper.clamp_float(dragon.getRenderSize() * 0.08F, 0.55F, 3F));
        this.dragon = dragon;
        this.targetX = dragon.burnParticleX + (rand.nextFloat() - rand.nextFloat()) * 3.5F;
        this.targetY = dragon.burnParticleY + (rand.nextFloat() - rand.nextFloat()) * 3.5F;
        this.targetZ = dragon.burnParticleZ + (rand.nextFloat() - rand.nextFloat()) * 3.5F;
        this.posX = x; this.posY = y; this.posZ = z;
        this.particleAge = startingAge;
    }

    @Override
    public int getFXLayer() { return 3; } // custom texture

    @Override
    public void onUpdate() {
        this.prevPosX = this.posX;
        this.prevPosY = this.posY;
        this.prevPosZ = this.posZ;

        if (dragon != null) {
            // Dragon-attached: accelerate toward burnParticle target (I&F pattern)
            double d2 = this.targetX - this.initialX;
            double d3 = this.targetY - this.initialY;
            double d4 = this.targetZ - this.initialZ;
            float speed = 0.015F + speedBonus;
            this.motionX += d2 * speed;
            this.motionY += d3 * speed;
            this.motionZ += d4 * speed;
            if (touchedTime > 3) { setDead(); return; }
        }
        // When dragon == null (standalone breath particle spawned by addMouthParticles),
        // motionX/Y/Z were set by the EntityFX base constructor from the look-vector
        // velocity passed in. We just let them carry the particle forward, applying
        // a tiny bit of drag and a slight upward curl to make it look icy.
        // No drift-to-initial — that killed the directionality entirely.
        else {
            this.motionY += 0.004F; // gentle upward curl, like rising cold air
        }

        this.posX += this.motionX;
        this.posY += this.motionY;
        this.posZ += this.motionZ;
        this.motionX *= 0.92;  // slightly more drag than fire (0.98) — frost disperses
        this.motionY *= 0.92;
        this.motionZ *= 0.92;

        if (++this.particleAge >= this.particleMaxAge
                || (dragon != null && this.particleAge > 30)) {
            setDead();
        }
    }

    @Override
    public void renderParticle(Tessellator tess, float partialTick,
                               float rotX, float rotZ, float rotYZ, float rotXY, float rotXZ) {
        float width = dragonSize * 5F * 0.09F;

        float px = (float)(this.prevPosX + (this.posX - this.prevPosX) * partialTick
                - EntityFX.interpPosX);
        float py = (float)(this.prevPosY + (this.posY - this.prevPosY) * partialTick
                - EntityFX.interpPosY);
        float pz = (float)(this.prevPosZ + (this.posZ - this.prevPosZ) * partialTick
                - EntityFX.interpPosZ);

        GL11.glPushMatrix();
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glDepthMask(false);

        Minecraft.getMinecraft().getTextureManager()
                .bindTexture(big ? SNOWFLAKE_BIG : SNOWFLAKE);

        tess.startDrawingQuads();
        tess.setBrightness(240);
        tess.setColorRGBA_F(1F, 1F, 1F, 1F);

        tess.addVertexWithUV(
                px + (-rotX - rotXY) * width,
                py + (-rotZ) * width,
                pz + (-rotYZ - rotXZ) * width, 0, 1);
        tess.addVertexWithUV(
                px + (-rotX + rotXY) * width,
                py + (rotZ) * width,
                pz + (-rotYZ + rotXZ) * width, 1, 1);
        tess.addVertexWithUV(
                px + (rotX + rotXY) * width,
                py + (rotZ) * width,
                pz + (rotYZ + rotXZ) * width, 1, 0);
        tess.addVertexWithUV(
                px + (rotX - rotXY) * width,
                py + (-rotZ) * width,
                pz + (rotYZ - rotXZ) * width, 0, 0);
        tess.draw();

        GL11.glDepthMask(true);
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glPopMatrix();
    }
}