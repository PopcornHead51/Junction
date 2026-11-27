package com.example.examplemod.Rendering.Entity;

import com.example.examplemod.entities.EntityCactyrant;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;

public class RenderCactyrant extends RenderLiving {

    protected ResourceLocation CactyrantTexture ;

    public RenderCactyrant(ModelBase modelBase, float shadowSize) {
        super(modelBase, shadowSize);
        setEntityTexture();
    }



    @Override
    protected void preRenderCallback(EntityLivingBase entity, float f) {

        preRenderCallbackCactyrant((EntityCactyrant)entity, f);

    }

    protected void preRenderCallbackCactyrant(EntityCactyrant Cactyrant, float f) {}

    protected void setEntityTexture() {

        CactyrantTexture = new ResourceLocation("examplemod:textures/mob/cactyrant.png") ;


    }

    @Override
    protected ResourceLocation getEntityTexture(Entity p_110775_1_) {
        return CactyrantTexture;
    }
}
