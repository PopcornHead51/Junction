package com.example.examplemod.Rendering.Entity;

import com.example.examplemod.entities.EntityDemonEye;
import com.example.examplemod.entities.EntityEoC;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderEoCDash extends RenderLiving {

    protected ResourceLocation DemonEyeTexture;
    protected ResourceLocation EoCTexture;

    public RenderEoCDash(ModelBase modelBase, float shadowSize) {
        super(modelBase, shadowSize);
        setEntityTexture();
    }


    @Override
    protected void preRenderCallback(EntityLivingBase entity, float f) {

        preRenderCallbackDemonEye((EntityEoC) entity, f);

    }

    protected void preRenderCallbackDemonEye(EntityEoC DemonEye, float f) {
        GL11.glScalef(10F, 10F, 10F);

    }

    protected void setEntityTexture() {

        DemonEyeTexture = new ResourceLocation("examplemod:textures/mob/demoneye.png");
        EoCTexture = new ResourceLocation("examplemod:textures/mob/EoC.png");


    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        if (entity instanceof EntityLivingBase) {
            EntityLivingBase living = (EntityLivingBase) entity;
            float maxHealth = living.getMaxHealth();
            float currentHealth = living.getHealth();
            // If health is below half, use ModelEoC; otherwise, use ModelDemonEye.
            if (currentHealth < maxHealth / 2) {
                return EoCTexture;
            } else {
                return DemonEyeTexture;
            }
        } else {
            // For non-living entities, default to DemonEye.
            return DemonEyeTexture;
        }
    }
}
