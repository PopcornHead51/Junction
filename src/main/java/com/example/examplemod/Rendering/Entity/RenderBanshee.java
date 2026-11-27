package com.example.examplemod.Rendering.Entity;

import com.example.examplemod.entities.EntityBanshee;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;

public class RenderBanshee extends RenderLiving {

    protected ResourceLocation BansheeTexture ;

    public RenderBanshee(ModelBase modelBase, float shadowSize) {
        super(modelBase, shadowSize);
        setEntityTexture();
    }



    @Override
    protected void preRenderCallback(EntityLivingBase entity, float f) {

        preRenderCallbackBanshee((EntityBanshee)entity, f);

    }

    protected void preRenderCallbackBanshee(EntityBanshee Banshee, float f) {}

    protected void setEntityTexture() {

        BansheeTexture = new ResourceLocation("examplemod:textures/mob/banshee.png") ;


    }

    @Override
    protected ResourceLocation getEntityTexture(Entity p_110775_1_) {
        return BansheeTexture;
    }
}
