package com.example.examplemod.Rendering.Entity;

import com.example.examplemod.entities.EntityCyclops;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderCyclops extends RenderLiving {


    private String getDirectoryForVariant(int variant) {
        if (variant < 4) {
            return "base";
        } else if (variant < 8) {
            return "greek";
        } else {
            return "monster";
        }
    }

    private ResourceLocation getVariantTexture(EntityCyclops cyclops, String suffix) {
        int variant = cyclops.getVariant();
        String directory = getDirectoryForVariant(variant);
        int num = variant % 4;
        return new ResourceLocation("examplemod:textures/mob/cyclops/" + directory + "/cyclops_" + num + suffix + ".png");
    }

    public RenderCyclops(ModelBase modelBase, float shadowSize) {
        super(modelBase, shadowSize);
        setEntityTexture();
    }



    @Override
    protected void preRenderCallback(EntityLivingBase entity, float f) {

        preRenderCallbackCactyrant((EntityCyclops)entity, f);

    }

    protected void preRenderCallbackCactyrant(EntityCyclops Cactyrant, float f) {

        GL11.glScalef(2.25F, 2.25F, 2.25F);

    }

    protected void setEntityTexture() {

    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        EntityCyclops cyclops = (EntityCyclops) entity;
        if (cyclops.ticksExisted%120 == 0) {
            System.out.println("Cyclops blind = " + cyclops.isBlinded());
        }
        if (cyclops.isBlinded()) {
            return getVariantTexture(cyclops, "_injured");
        } else if (cyclops.isBlinking()) {
            return getVariantTexture(cyclops, "_blink");
        } else {
            return getVariantTexture(cyclops, "");
        }
    }
}
