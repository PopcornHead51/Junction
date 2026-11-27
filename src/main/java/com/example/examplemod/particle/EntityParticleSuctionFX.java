package com.example.examplemod.particle;

import net.minecraft.block.Block;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.init.Blocks;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

public class EntityParticleSuctionFX extends EntityFX {
    public EntityParticleSuctionFX(World world, double x, double y, double z, double targetX, double targetY, double targetZ, Block block, int meta) {
        super(world, x+0.5, y, z+0.5);

        this.particleTextureIndexX = rand.nextInt(4);
        this.particleTextureIndexY = rand.nextInt(4);

        this.particleMaxAge = 40; // 2 seconds at 20 ticks
        this.particleGravity = 0F;

        // compute velocity vector
        double dx = targetX - x;
        double dy = targetY - y;
        double dz = targetZ - z;
        double length = Math.sqrt(dx * dx + dy * dy + dz * dz);
        double speed = 0.15;

        //this.motionX = (dx / length) * speed;
        this.motionY = (dy / length) * speed;
        //this.motionZ = (dz / length) * speed;

        this.particleScale = (this.rand.nextFloat() * 0.5F + 0.5F) * 2.0F * 0.25F;


        // Set block texture
        // Set the icon from the block
        if (block != null) {
            IIcon icon = block.getIcon(0, meta); // Use face and metadata if needed
            this.setParticleIcon(icon);
        }    }

    @Override
    public void onUpdate() {
        super.onUpdate();
        this.motionY += 0.1;
        // Optional: Add drag or fade effects here
    }

    @Override
    public int getFXLayer() {
        // 1 = block texture atlas, 0 = particles.png
        return 1;
    }

    @Override
    public void renderParticle(Tessellator tessellator, float partialTicks, float rotX, float rotYZ, float rotZ, float rotXY, float rotXZ) {
        float uMin = this.particleIcon.getMinU();
        float uMax = this.particleIcon.getMaxU();
        float vMin = this.particleIcon.getMinV();
        float vMax = this.particleIcon.getMaxV();

        // Subdivide the texture into 4x4 tiles (like EntityDiggingFX does)
        float du = (uMax - uMin) / 4F;
        float dv = (vMax - vMin) / 4F;

        uMin += this.particleTextureIndexX * du;
        uMax = uMin + du;
        vMin += this.particleTextureIndexY * dv;
        vMax = vMin + dv;

        float scale = 0.1F * this.particleScale;

        float px = (float)(this.prevPosX + (this.posX - this.prevPosX) * partialTicks - interpPosX);
        float py = (float)(this.prevPosY + (this.posY - this.prevPosY) * partialTicks - interpPosY);
        float pz = (float)(this.prevPosZ + (this.posZ - this.prevPosZ) * partialTicks - interpPosZ);

        tessellator.setColorRGBA_F(this.particleRed, this.particleGreen, this.particleBlue, this.particleAlpha);
        tessellator.addVertexWithUV(px - rotX * scale - rotXY * scale, py - rotYZ * scale, pz - rotZ * scale - rotXZ * scale, uMin, vMax);
        tessellator.addVertexWithUV(px - rotX * scale + rotXY * scale, py + rotYZ * scale, pz - rotZ * scale + rotXZ * scale, uMin, vMin);
        tessellator.addVertexWithUV(px + rotX * scale + rotXY * scale, py + rotYZ * scale, pz + rotZ * scale + rotXZ * scale, uMax, vMin);
        tessellator.addVertexWithUV(px + rotX * scale - rotXY * scale, py - rotYZ * scale, pz + rotZ * scale - rotXZ * scale, uMax, vMax);
    }
}

