package com.example.examplemod.Rendering.Entity;

import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.entity.RenderBiped;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

public class RenderBrotha extends RenderBiped {

    protected ResourceLocation brothaTexture ;

    public RenderBrotha(ModelBiped p_i1257_1_, float p_i1257_2_) {
        super(p_i1257_1_, p_i1257_2_);
        setBrothaTexture();
    }

    public RenderBrotha(ModelBiped p_i1258_1_, float p_i1258_2_, float p_i1258_3_) {
        super(p_i1258_1_, p_i1258_2_, p_i1258_3_);
    }

    protected void setBrothaTexture() {

        brothaTexture = new ResourceLocation("examplemod:textures/mob/brotha.png");

    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {

        return brothaTexture;

    }


}
