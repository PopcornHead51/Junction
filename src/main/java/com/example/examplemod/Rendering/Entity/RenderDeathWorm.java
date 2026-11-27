package com.example.examplemod.Rendering.Entity;

import com.example.examplemod.entities.EntityDeathWorm;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import javax.annotation.Nullable;

@SideOnly(Side.CLIENT)
public class RenderDeathWorm extends RenderLiving {
    public static final ResourceLocation TEXTURE_RED = new ResourceLocation("iceandfire:textures/models/deathworm/deathworm_red.png");
    public static final ResourceLocation TEXTURE_WHITE = new ResourceLocation("iceandfire:textures/models/deathworm/deathworm_white.png");
    public static final ResourceLocation TEXTURE_YELLOW = new ResourceLocation("iceandfire:textures/models/deathworm/deathworm_yellow.png");

    public RenderDeathWorm(ModelDeathWorm renderManager) {
        super(new ModelDeathWorm(), 0);
    }

    @Override
    protected void preRenderCallback(EntityLivingBase entity, float f) {
        preRenderCallbackDeathworm((EntityDeathWorm) entity,f);
    }

    protected void preRenderCallbackDeathworm(EntityDeathWorm entity, float f) {
        this.shadowSize = entity.getScaleForAge() / 3;
        GL11.glScalef(entity.getScaleForAge(), entity.getScaleForAge(), entity.getScaleForAge());
    }

    @Nullable
    protected ResourceLocation getEntityTextureDeathworm(EntityDeathWorm entity) {
        return entity.getVariant() == 2 ? TEXTURE_WHITE : entity.getVariant() == 1 ? TEXTURE_RED : TEXTURE_YELLOW;
        //return entity.getVariant() == 2 ? TEXTURE_WHITE : entity.getVariant() == 1 ? TEXTURE_RED : TEXTURE_YELLOW;
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        return getEntityTextureDeathworm((EntityDeathWorm) entity);
    }
}