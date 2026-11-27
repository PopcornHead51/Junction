package com.example.examplemod.Rendering.Entity;

import com.example.examplemod.entities.EntityYeti;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;

public class RenderYeti extends RenderLiving {

    protected ResourceLocation YetiTexture ;

    public RenderYeti(ModelBase modelBase, float shadowSize) {
        super(modelBase, shadowSize);
        setEntityTexture();
    }



    @Override
    protected void preRenderCallback(EntityLivingBase entity, float f) {

        preRenderCallbackYeti((EntityYeti)entity, f);

    }

    protected void preRenderCallbackYeti(EntityYeti Yeti, float f) {}

    protected void setEntityTexture() {

        YetiTexture = new ResourceLocation("examplemod:textures/mob/sculk_incinerator (1).png") ;


    }

    @Override
    protected ResourceLocation getEntityTexture(Entity p_110775_1_) {
        return YetiTexture;
    }
}
