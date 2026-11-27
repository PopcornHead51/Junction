package com.example.examplemod.Rendering.Entity;

import com.example.examplemod.entities.EntityAvaton;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;

public class RenderAvaton extends RenderLiving {

    protected ResourceLocation AvatonTexture ;

    public RenderAvaton(ModelBase modelBase, float shadowSize) {
        super(modelBase, shadowSize);
        setEntityTexture();
    }



    @Override
    protected void preRenderCallback(EntityLivingBase entity, float f) {

        preRenderCallbackAvaton((EntityAvaton)entity, f);

    }

    protected void preRenderCallbackAvaton(EntityAvaton Avaton, float f) {}

    protected void setEntityTexture() {

        AvatonTexture = new ResourceLocation("examplemod:textures/mob/avaton.png") ;


    }

    @Override
    protected ResourceLocation getEntityTexture(Entity p_110775_1_) {
        return AvatonTexture;
    }
}
