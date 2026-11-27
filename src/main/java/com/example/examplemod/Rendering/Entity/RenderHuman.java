package com.example.examplemod.Rendering.Entity;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.entity.RenderBiped;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.util.ResourceLocation;

public class RenderHuman extends RenderBiped {

    public RenderHuman(ModelBiped model, float shadowSize) {
        super(model, shadowSize);
    }


    protected ResourceLocation getEntityTexture(EntityLiving entity) {

        return new ResourceLocation("examplemod:textures/mob/Notch.png") ;

    }



    public void doRender(EntityLiving entity, double x, double y, double z, float rotationYaw, float rotationPitch) {

        super.doRender(entity, x, y, z, rotationYaw, rotationPitch);

    }


}

