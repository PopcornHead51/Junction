package com.example.examplemod.Rendering.Entity;

import com.example.examplemod.entities.EntitySeaHag;
import com.example.examplemod.entities.EntityTarantulaHawk;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;

public class RenderTarantulaHawk extends RenderLiving {

    protected ResourceLocation SeaHagTexture ;

    public RenderTarantulaHawk(ModelBase modelBase, float shadowSize) {
        super(modelBase, shadowSize);
        setEntityTexture();
    }



    @Override
    protected void preRenderCallback(EntityLivingBase entity, float f) {

        preRenderCallbackSeaHag((EntityTarantulaHawk) entity, f);

    }

    protected void preRenderCallbackSeaHag(EntityTarantulaHawk SeaHag, float f) {}

    protected void setEntityTexture() {

        SeaHagTexture = new ResourceLocation("examplemod:textures/mob/tarantula_hawk_angry.png") ;


    }

    @Override
    protected ResourceLocation getEntityTexture(Entity p_110775_1_) {
        return SeaHagTexture;
    }
}
