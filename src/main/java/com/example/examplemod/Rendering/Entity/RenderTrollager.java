package com.example.examplemod.Rendering.Entity;

import com.example.examplemod.entities.EntityTrollager;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

import net.minecraft.entity.EntityLivingBase;
import org.lwjgl.opengl.GL11;

public class RenderTrollager extends RenderLiving {

    protected ResourceLocation TrollagerTexture1 ;

    public RenderTrollager(ModelBase modelBase, float shadowSize) {
        super(modelBase, shadowSize);
        setEntityTexture();
    }


    protected void setEntityTexture() {

        {

            TrollagerTexture1 = new ResourceLocation("examplemod:textures/mob/troll.png");

        }



    }

    @Override
    protected void preRenderCallback(EntityLivingBase entity, float f) {

        preRenderCallbackTrollager((EntityTrollager) entity, f);

    }

    protected void preRenderCallbackTrollager(EntityTrollager trollager, float f) {

        GL11.glScalef(2F,2F,2F) ;

    }

    @Override
    protected ResourceLocation getEntityTexture(Entity p_110775_1_) {


        return TrollagerTexture1 ;


    }

}

