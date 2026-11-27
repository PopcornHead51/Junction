package com.example.examplemod.Rendering.Entity;

import com.example.examplemod.entities.EntityWeta;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;

public class RenderWeta extends RenderLiving {

    protected ResourceLocation WetaTexture ;

    public RenderWeta(ModelBase modelBase, float shadowSize) {
        super(modelBase, shadowSize);
        setEntityTexture();
    }



    @Override
    protected void preRenderCallback(EntityLivingBase entity, float f) {

        preRenderCallbackWeta((EntityWeta)entity, f);

    }

    protected void preRenderCallbackWeta(EntityWeta Weta, float f) {}

    protected void setEntityTexture() {

        WetaTexture = new ResourceLocation("examplemod:textures/mob/weta.png") ;


    }

    @Override
    protected ResourceLocation getEntityTexture(Entity p_110775_1_) {
        return WetaTexture;
    }
}
