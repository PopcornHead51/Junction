package com.example.examplemod.Rendering.Entity;

import com.example.examplemod.entities.EntityLilSludge;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;

public class RenderLilSludge extends RenderLiving {

    protected ResourceLocation LilSludgeTexture ;

    public RenderLilSludge(ModelBase modelBase, float shadowSize) {
        super(modelBase, shadowSize);
        setEntityTexture();

    }

    @Override
    protected void preRenderCallback(EntityLivingBase entity, float f) {

        preRenderCallbackLilSludge((EntityLilSludge)entity, f);

    }

    protected void preRenderCallbackLilSludge(EntityLilSludge LilSludge, float f) {}

    protected void setEntityTexture() {

        LilSludgeTexture = new ResourceLocation("examplemod:textures/mob/lilsludge.png") ;


    }

    @Override
    protected ResourceLocation getEntityTexture(Entity p_110775_1_) {
        return LilSludgeTexture;
    }
}
