package com.example.examplemod.Rendering.Entity;


import com.example.examplemod.entities.EntitySiren;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import javax.annotation.Nullable;

@SideOnly(Side.CLIENT)
public class RenderSiren extends RenderLiving {
    public static final ResourceLocation TEXTURE_0 = new ResourceLocation("examplemod:textures/mob/siren/base/siren_0.png");
    public static final ResourceLocation TEXTURE_0_AGGRESSIVE = new ResourceLocation("examplemod:textures/mob/siren/base/siren_0_aggressive.png");
    public static final ResourceLocation TEXTURE_1 = new ResourceLocation("examplemod:textures/mob/siren/base/siren_1.png");
    public static final ResourceLocation TEXTURE_1_AGGRESSIVE = new ResourceLocation("examplemod:textures/mob/siren/base/siren_1_aggressive.png");
    public static final ResourceLocation TEXTURE_2 = new ResourceLocation("examplemod:textures/mob/siren/base/siren_2.png");
    public static final ResourceLocation TEXTURE_2_AGGRESSIVE = new ResourceLocation("examplemod:textures/mob/siren/base/siren_2_aggressive.png");

    public RenderSiren(ModelSiren renderManager) {
        super(new ModelSiren(), 0);
    }

    @Override
    protected void preRenderCallback(EntityLivingBase entity, float f) {
        preRenderCallbackDeathworm((EntitySiren) entity,f);
    }

    protected void preRenderCallbackDeathworm(EntitySiren entity, float f) {
        this.shadowSize = 0.8F ;
        GL11.glTranslatef(0, 0, -0.5F);
       // GL11.glScalef(1F,1F,1F);
    }

    @Nullable
    protected ResourceLocation getEntityTextureDeathworm(EntitySiren siren) {
        switch (siren.getHairColor()) {
            default:
                return siren.isAgressive() ? TEXTURE_0_AGGRESSIVE : TEXTURE_0;
            case 1:
                return siren.isAgressive() ? TEXTURE_1_AGGRESSIVE : TEXTURE_1;
            case 2:
                return siren.isAgressive() ? TEXTURE_2_AGGRESSIVE : TEXTURE_2;
        }    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return getEntityTextureDeathworm((EntitySiren) entity);
    }
}