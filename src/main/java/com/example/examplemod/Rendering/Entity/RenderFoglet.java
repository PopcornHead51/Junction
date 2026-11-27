package com.example.examplemod.Rendering.Entity;

import com.example.examplemod.entities.EntityFoglet;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

import net.minecraft.entity.EntityLivingBase;
import org.lwjgl.opengl.GL11;
import com.example.examplemod.mcCode.LightingUtil ;

public class RenderFoglet extends RenderLiving {

    protected ResourceLocation fogletTexture1 = new ResourceLocation("examplemod:textures/mob/foglet.png");
    private ResourceLocation fogletTexture2 = new ResourceLocation("examplemod:textures/mob/foglet2.png");
    protected ResourceLocation eyeTexture = new ResourceLocation("examplemod:textures/mob/foglet_eyes.png");

    public RenderFoglet(ModelBase modelBase, float shadowSize) {
        super(modelBase, shadowSize);
        setRenderPassModel(new ModelFoglet());
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity foglet) {
        return this.getEntityTexture((EntityFoglet) foglet);
    }

    protected ResourceLocation getEntityTexture(EntityFoglet foglet) {
        // REMEMBER to change the rendering if conditions in ShoulderRiding.determineShoulderVariantInt !!!

        if (foglet.getSkin() == 1) {

            return fogletTexture1;

        } else {

            return fogletTexture2;

        }
    }


    @Override
    protected void preRenderCallback(EntityLivingBase entity, float f) {

        preRenderCallbackFoglet((EntityFoglet) entity, f);

    }

    protected void preRenderCallbackFoglet(EntityFoglet foglet, float f) {
    }

    protected int setSwampHagEyeBrightness(EntityFoglet entity, int pass, float partialTickTime) {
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
        return setSwampHagEyeBrightness((EntityFoglet) entity, pass, partialTickTime);
    }


}

