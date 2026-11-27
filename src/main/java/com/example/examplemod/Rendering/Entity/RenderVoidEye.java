package com.example.examplemod.Rendering.Entity;


import com.example.examplemod.entities.EntityVoidEye;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.culling.ICamera;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;

import org.lwjgl.opengl.GL11;

public class RenderVoidEye extends RenderLiving {

    private static final ResourceLocation VOIDEYE_TEXTURES = new ResourceLocation("primitivemobs:textures/entity/voideye/voideye.png");
    private static final ResourceLocation VOIDEYE_BEAM_TEXTURE = new ResourceLocation("primitivemobs:textures/entity/voideye/voideye_beam.png");
    private static final ResourceLocation VOIDEYE_BEAM_WEAK_TEXTURE = new ResourceLocation("primitivemobs:textures/entity/voideye/voideye_beam_weak.png");

    public RenderVoidEye() {
        super(new ModelVoidEye(true), 0.5f);
        // Layer rendering must be implemented manually for 1.7.10
        // This might require injecting custom rendering in doRender
    }

//    @Override
//    public boolean shouldRender(EntityLiving entity, ICamera camera, double camX, double camY, double camZ) {
//        if (super.shouldRender(entity, camera, camX, camY, camZ)) {
//            return true;
//        } else if (entity instanceof EntityVoidEye) {
//            EntityVoidEye voidEye = (EntityVoidEye) entity;
//            if (voidEye.hasTargetedEntity()) {
//                EntityLivingBase target = voidEye.getTargetedEntity();
//                if (target != null) {
//                    Vec3 vec3d = getPosition(target, target.height * 0.5D, 1.0F);
//                    Vec3 vec3d1 = getPosition(voidEye, voidEye.getEyeHeight(), 1.0F);
//                    return camera.isBoundingBoxInFrustum(
//                            AxisAlignedBB.getBoundingBox(
//                                    vec3d1.xCoord, vec3d1.yCoord, vec3d1.zCoord,
//                                    vec3d.xCoord, vec3d.yCoord, vec3d.zCoord));
//                }
//            }
//        }
//        return false;
//    }

    @Override
    public void doRender(EntityLiving entity, double x, double y, double z, float entityYaw, float partialTicks) {
        super.doRender(entity, x, y, z, entityYaw, partialTicks);

        if (!(entity instanceof EntityVoidEye)) return;
        EntityVoidEye voidEye = (EntityVoidEye) entity;
        EntityLivingBase target = voidEye.getTargetedEntity();

        if (target != null) {
            float attackScale = voidEye.getAttackAnimationScale(partialTicks);
            Tessellator tessellator = Tessellator.instance;
            this.bindTexture(voidEye.canSeeTarget() ? VOIDEYE_BEAM_TEXTURE : VOIDEYE_BEAM_WEAK_TEXTURE);

            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL11.GL_REPEAT);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL11.GL_REPEAT);
            GL11.glDisable(GL11.GL_LIGHTING);
            GL11.glDisable(GL11.GL_CULL_FACE);
            GL11.glDisable(GL11.GL_BLEND);
            GL11.glDepthMask(true);
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240f, 240f);

            float worldTime = voidEye.worldObj.getTotalWorldTime() + partialTicks;
            float f3 = worldTime * 0.5F % 1.0F;
            float eyeHeight = voidEye.getEyeHeight();

            GL11.glPushMatrix();
            GL11.glTranslated(x, y + eyeHeight, z);
            Vec3 vecTo = getPosition(target, target.height * 0.5D, partialTicks);
            Vec3 vecFrom = getPosition(voidEye, eyeHeight, partialTicks);
            Vec3 direction = vecTo.subtract(vecFrom).normalize();
            double length = vecTo.distanceTo(vecFrom) + 1.0D;

            float pitch = (float) Math.acos(direction.yCoord);
            float yaw = (float) Math.atan2(direction.zCoord, direction.xCoord);

            GL11.glRotatef((float) (90.0F - Math.toDegrees(yaw)), 0.0F, 1.0F, 0.0F);
            GL11.glRotatef((float) Math.toDegrees(pitch), 1.0F, 0.0F, 0.0F);

            tessellator.startDrawingQuads();
            int j = 64 + (int) (attackScale * attackScale * 191.0F);
            int k = 32 + (int) (attackScale * attackScale * 191.0F);
            int l = 128 - (int) (attackScale * attackScale * 128.0F);

            double d0 = 0.2D;
            double d1 = -1.5D * (double) worldTime * 0.05D;
            double d22 = -1.0D + f3;
            double d23 = length * 2.5D + d22;

            // Just drawing a simple beam quad here; full geometry port is long and would require rebuilding the circular ribbon
            tessellator.setColorRGBA(j, k, l, 255);
            tessellator.addVertexWithUV(0, length, 0, 0.5D, d23);
            tessellator.addVertexWithUV(0, 0.0D, 0, 0.5D, d22);
            tessellator.addVertexWithUV(d0, 0.0D, 0, 0.0D, d22);
            tessellator.addVertexWithUV(d0, length, 0, 0.0D, d23);
            tessellator.draw();

            GL11.glPopMatrix();
            GL11.glEnable(GL11.GL_LIGHTING);
            GL11.glEnable(GL11.GL_CULL_FACE);
            GL11.glEnable(GL11.GL_BLEND);
        }
    }

    private Vec3 getPosition(EntityLivingBase entity, double heightOffset, float partialTicks) {
        double dx = entity.lastTickPosX + (entity.posX - entity.lastTickPosX) * partialTicks;
        double dy = entity.lastTickPosY + (entity.posY - entity.lastTickPosY) * partialTicks + heightOffset;
        double dz = entity.lastTickPosZ + (entity.posZ - entity.lastTickPosZ) * partialTicks;
        return Vec3.createVectorHelper(dx, dy, dz);
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return VOIDEYE_TEXTURES;
    }

}
