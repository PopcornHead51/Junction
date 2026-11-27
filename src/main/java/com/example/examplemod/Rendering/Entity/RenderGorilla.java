package com.example.examplemod.Rendering.Entity;

import com.example.examplemod.entities.EntityFoglet;
import com.example.examplemod.entities.EntityGorilla;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;

public class RenderGorilla extends RenderLiving {

    protected ResourceLocation GorillaTexture = new ResourceLocation("examplemod:textures/mob/gorilla.png");

    protected ResourceLocation FunkyTexture = new ResourceLocation("examplemod:textures/mob/gorilla_funky.png");

    protected ResourceLocation DKTexture = new ResourceLocation("examplemod:textures/mob/gorilla_dk.png");

    protected ResourceLocation SilverTexture = new ResourceLocation("examplemod:textures/mob/gorilla_silverback.png");


    public RenderGorilla(ModelBase modelBase, float shadowSize) {
        super(modelBase, shadowSize);

    }

    @Override
    protected void preRenderCallback(EntityLivingBase entity, float f) {

        preRenderCallbackGorilla((EntityGorilla) entity, f);

    }

    protected void preRenderCallbackGorilla(EntityGorilla Gorilla, float f) {
    }


    @Override
    protected ResourceLocation getEntityTexture(Entity gorilla) {
        return this.getEntityTexture((EntityGorilla) gorilla);
    }

    protected ResourceLocation getEntityTexture(EntityGorilla gorilla) {

        if (gorilla.getSkin(gorilla) == 1){

            return FunkyTexture ;

        }else if (gorilla.getSkin(gorilla) == 2){

            return DKTexture;

        }else if (gorilla.getSkin(gorilla) == 3){

            return SilverTexture;

        } else {

            return GorillaTexture ;

        }

    }
}