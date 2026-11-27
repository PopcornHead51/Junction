package com.example.examplemod.Rendering.Entity;

import com.example.examplemod.entities.EntityBoneWorm;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;

public class RenderBoneWorm extends RenderLiving {

    protected ResourceLocation BoneWormTexture ;

    public RenderBoneWorm(ModelBase modelBase, float shadowSize) {
        super(modelBase, shadowSize);
        setEntityTexture();
    }



    @Override
    protected void preRenderCallback(EntityLivingBase entity, float f) {

        preRenderCallbackBoneWorm((EntityBoneWorm)entity, f);

    }

    protected void preRenderCallbackBoneWorm(EntityBoneWorm BoneWorm, float f) {}

    protected void setEntityTexture() {

        BoneWormTexture = new ResourceLocation("examplemod:textures/mob/boneworm.png") ;

    }

    @Override
    protected ResourceLocation getEntityTexture(Entity p_110775_1_) {
        return BoneWormTexture;
    }
}
