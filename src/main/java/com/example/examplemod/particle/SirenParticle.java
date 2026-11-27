//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

package com.example.examplemod.particle;

import astrotibs.villagenames.prismarine.guardian.util.MathHelper1122;
import com.example.examplemod.entities.EntitySiren;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class SirenParticle extends EntityFX {
    private EntityLivingBase entity;
    private EntityClientPlayerMP targetPlayer;

    public SirenParticle(World worldIn, double xCoordIn, double yCoordIn, double zCoordIn, EntityClientPlayerMP entityIn) {
        super(worldIn, xCoordIn, yCoordIn, zCoordIn, 0.0, 0.0, 0.0);
        this.particleRed = this.particleGreen = this.particleBlue = 1.0F;
        this.motionX = this.motionY = this.motionZ = 0.0;
        this.particleGravity = 0.0F;
        this.particleMaxAge = 30;
        this.targetPlayer = entityIn;
    }

    public int getFXLayer() {
        return 3;
    }

    public void onUpdate() {
        super.onUpdate();
        if (this.entity == null) {
            EntitySiren entityguardian = new EntitySiren(this.worldObj);
            this.entity = entityguardian;
        }

    }

    public void renderParticle(Tessellator worldRendererIn, float partialTicks, float p_180434_4_, float p_180434_5_, float p_180434_6_, float p_180434_7_, float p_180434_8_) {
        if (this.entity != null) {
            RenderManager rendermanager = RenderManager.instance;
            RenderManager.renderPosX = EntityFX.interpPosX;
            RenderManager.renderPosY = EntityFX.interpPosY;
            RenderManager.renderPosZ = EntityFX.interpPosZ;
            float f = 1;
            float f1 = ((float)this.particleAge + partialTicks) / (float)this.particleMaxAge;
            GL11.glDepthMask(true);
            GL11.glEnable(3042);
            GL11.glEnable(2929);
            GL11.glBlendFunc(770, 771);
            float f2 = 240.0F;
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, f2, f2);
            GL11.glPushMatrix();
            float f3 = 0.05F + 0.5F * MathHelper1122.sin(f1 * 3.1415927F);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, f3);
            GL11.glTranslatef(0.0F, 0.0F, 0.0F);
            GL11.glRotatef(180.0F - this.targetPlayer.rotationYaw, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(60.0F - 150.0F * f1 - this.targetPlayer.rotationPitch, 1.0F, 0.0F, 0.0F);
            GL11.glTranslatef(0.0F, -0.4F, -1.5F);
            GL11.glScalef(f, f, f);
            this.entity.rotationYaw = this.entity.prevRotationYaw = 0.0F;
            this.entity.rotationYawHead = this.entity.prevRotationYawHead = 0.0F;
            rendermanager.renderEntityWithPosYaw(this.entity, 0.0, 0.0, 0.0, 0.0F, partialTicks);
            GL11.glPopMatrix();
            GL11.glEnable(2929);
        }

    }
}
