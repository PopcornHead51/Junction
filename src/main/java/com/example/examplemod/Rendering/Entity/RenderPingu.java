package com.example.examplemod.Rendering.Entity;

import com.example.examplemod.entities.EntityPingu;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderPingu extends RenderLiving {

    protected ResourceLocation PinguTexture ;

    public RenderPingu(ModelBase modelBase, float shadowSize) {
        super(modelBase, shadowSize);
        setEntityTexture();
    }



    @Override
    protected void preRenderCallback(EntityLivingBase entity, float f) {

        preRenderCallbackPingu((EntityPingu)entity, f);

    }

    protected void preRenderCallbackPingu(EntityPingu entity, float f) {

        if(entity.isAggressive() || entity.isInWater()) {
            GL11.glRotatef(75.0F, 1.0F, 0.0F, 0.0F);
            GL11.glTranslatef(0.0F, 0.0F, 0.25F);

        }

    }

    protected void setEntityTexture() {

        PinguTexture = new ResourceLocation("examplemod:textures/mob/pingu.png") ;


    }

    @Override
    protected ResourceLocation getEntityTexture(Entity p_110775_1_) {
        return PinguTexture;
    }
}
