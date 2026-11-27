package com.example.examplemod.Rendering.Entity;

import com.example.examplemod.entities.EntitySludgeLord;
import com.example.examplemod.entities.EntityUnburied ;
import com.example.examplemod.mcCode.LightingUtil;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderUnburied extends RenderLiving {

    protected ResourceLocation UnburiedTexture ;
    protected ResourceLocation eyeTexture = new ResourceLocation("examplemod:textures/mob/unburied_eyes.png") ;


    public RenderUnburied(ModelBase modelBase, float shadowSize) {
        super(modelBase, shadowSize);
        setEntityTexture();
        setRenderPassModel(new ModelUnburied());
    }



    @Override
    protected void preRenderCallback(EntityLivingBase entity, float f) {

        preRenderCallbackUnburied((EntityUnburied)entity, f);

    }

    protected void preRenderCallbackUnburied(EntityUnburied entity, float f) {

        if(entity.isChild()) {
            GL11.glScalef(0.6F, 0.6F, 0.6F);
        }
        GL11.glTranslated(0.0D, (double)entity.getSpellTicks()/20.0D, 0.0D);
    }



    protected int setSwampHagEyeBrightness(EntityUnburied entity, int pass, float partialTickTime) {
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
        return setSwampHagEyeBrightness((EntityUnburied) entity, pass, partialTickTime);
    }

    protected void setEntityTexture() {

        UnburiedTexture = new ResourceLocation("examplemod:textures/mob/unburied.png") ;


    }

    @Override
    protected ResourceLocation getEntityTexture(Entity p_110775_1_) {
        return UnburiedTexture;
    }
}
