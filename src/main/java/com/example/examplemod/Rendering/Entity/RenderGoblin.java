package com.example.examplemod.Rendering.Entity;

import com.example.examplemod.entities.EntityGolin;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.entity.RenderBiped;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

import net.minecraft.entity.EntityLivingBase;

public class RenderGoblin extends RenderBiped {

    protected ResourceLocation goblinTexture1 ;

    public RenderGoblin(ModelBiped modelBase, float shadowSize) {
        super(modelBase, shadowSize);
        setEntityTexture();
    }

    @Override
    protected void preRenderCallback(EntityLivingBase entity, float f) {

        preRenderCallbackFoglet((EntityGolin)entity, f);

    }

    protected void preRenderCallbackFoglet(EntityGolin foglet, float f) {}



    protected void setEntityTexture() {

        {

            goblinTexture1 = new ResourceLocation("examplemod:textures/mob/goblin.png");

        }



    }

    @Override
    protected ResourceLocation getEntityTexture(Entity p_110775_1_) {


        return goblinTexture1 ;



    }

}

