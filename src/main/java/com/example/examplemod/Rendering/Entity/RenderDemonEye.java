package com.example.examplemod.Rendering.Entity;

import com.example.examplemod.entities.EntityDemonEye;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;

public class RenderDemonEye extends RenderLiving {

    protected ResourceLocation DemonEyeTexture ;

    public RenderDemonEye(ModelBase modelBase, float shadowSize) {
        super(modelBase, shadowSize);
        setEntityTexture();
    }



    @Override
    protected void preRenderCallback(EntityLivingBase entity, float f) {

        preRenderCallbackDemonEye((EntityDemonEye)entity, f);

    }

    protected void preRenderCallbackDemonEye(EntityDemonEye DemonEye, float f) {}

    protected void setEntityTexture() {

        DemonEyeTexture = new ResourceLocation("examplemod:textures/mob/demoneye.png") ;


    }

    @Override
    protected ResourceLocation getEntityTexture(Entity p_110775_1_) {
        return DemonEyeTexture;
    }
}
