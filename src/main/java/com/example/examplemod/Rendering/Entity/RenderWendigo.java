package com.example.examplemod.Rendering.Entity;

import com.example.examplemod.entities.EntityWendigo;
import com.example.examplemod.mcCode.LightingUtil;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

import net.minecraft.entity.EntityLivingBase;
import org.lwjgl.opengl.GL11;

public class RenderWendigo extends RenderLiving {

    protected ResourceLocation wendigoTexture ;
    protected ResourceLocation eyeTexture = new ResourceLocation("examplemod:textures/mob/wendigo_eyes.png") ;

    public RenderWendigo(ModelBase modelBase, float shadowSize) {
        super(modelBase, shadowSize);
        setEntityTexture();
        setRenderPassModel(new ModelWendigo());
    }



    @Override
    protected void preRenderCallback(EntityLivingBase entity, float f) {

        preRenderCallbackWendigo((EntityWendigo)entity, f);

    }

    protected void preRenderCallbackWendigo(EntityWendigo wendigo, float f) {

        GL11.glScalef(1.5F,1.5F,1.5F) ;


    }

    protected int setSwampHagEyeBrightness(EntityWendigo entity, int pass, float partialTickTime) {
        if (pass == 1) {
            bindTexture(eyeTexture);
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(GL11.GL_ONE, GL11.GL_ONE);
            LightingUtil.INSTANCE.setLighting(255);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            return 1;
        } else if (pass == 2) {
            LightingUtil.INSTANCE.revert();
            GL11.glDisable(GL11.GL_BLEND);
        }

        return -1;
    }

    protected int shouldRenderPass(EntityLivingBase entity, int pass, float partialTickTime) {
        return setSwampHagEyeBrightness((EntityWendigo) entity, pass, partialTickTime);
    }

    protected void setEntityTexture() {

        wendigoTexture = new ResourceLocation("examplemod:textures/mob/wendigo.png") ;


    }

    @Override
    protected ResourceLocation getEntityTexture(Entity p_110775_1_) {
        return wendigoTexture;
    }
}
