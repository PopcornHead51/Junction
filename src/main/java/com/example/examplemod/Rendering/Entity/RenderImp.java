package com.example.examplemod.Rendering.Entity;

import com.example.examplemod.entities.EntityImp;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

import net.minecraft.entity.EntityLivingBase;
import org.lwjgl.opengl.GL11;
import com.example.examplemod.mcCode.LightingUtil ;

public class RenderImp extends RenderLiving {

    protected ResourceLocation ImpTexture1 = new ResourceLocation("examplemod:textures/mob/imp.png");
    protected ResourceLocation eyeTexture = new ResourceLocation("examplemod:textures/mob/foglet_eyes.png");

    public RenderImp(ModelBase modelBase, float shadowSize) {
        super(modelBase, shadowSize);
        setRenderPassModel(new ModelImp());
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity Imp) {
        return this.getEntityTexture((EntityImp) Imp);
    }

    protected ResourceLocation getEntityTexture(EntityImp Imp) {
        // REMEMBER to change the rendering if conditions in ShoulderRiding.determineShoulderVariantInt !!!



            return ImpTexture1;


    }


    @Override
    protected void preRenderCallback(EntityLivingBase entity, float f) {

        preRenderCallbackImp((EntityImp) entity, f);

    }

    protected void preRenderCallbackImp(EntityImp Imp, float f) {
    }

    protected int setSwampHagEyeBrightness(EntityImp entity, int pass, float partialTickTime) {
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
        return setSwampHagEyeBrightness((EntityImp) entity, pass, partialTickTime);
    }


}

