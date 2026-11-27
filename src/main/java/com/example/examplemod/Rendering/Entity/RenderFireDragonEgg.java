package com.example.examplemod.Rendering.Entity;

import com.example.examplemod.entities.EntityFireDragonEgg;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

/**
 * Faithful port of I&F RenderDragonEgg for 1.7.10.
 * Uses ModelDragonEgg (AdvancedModelBase) with per-variant textures.
 *
 * Texture paths mirror I&F: examplemod:textures/models/firedragon/egg_{color}.png
 * Variants: 0=red, 1=green, 2=bronze, 3=gray
 */
public class RenderFireDragonEgg extends RenderLiving {

    private static final ResourceLocation EGG_RED    =
            new ResourceLocation("examplemod", "textures/mob/firedragon/egg_red.png");
    private static final ResourceLocation EGG_GREEN  =
            new ResourceLocation("examplemod", "textures/mob/firedragon/egg_green.png");
    private static final ResourceLocation EGG_BRONZE =
            new ResourceLocation("examplemod", "textures/mob/firedragon/egg_bronze.png");
    private static final ResourceLocation EGG_GRAY   =
            new ResourceLocation("examplemod", "textures/mob/firedragon/egg_gray.png");

    public RenderFireDragonEgg() {
        super(new ModelDragonEgg(), 0.3F);
    }

    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        if (entity instanceof EntityFireDragonEgg) {
            switch (((EntityFireDragonEgg) entity).getVariant()) {
                case 1:  return EGG_GREEN;
                case 2:  return EGG_BRONZE;
                case 3:  return EGG_GRAY;
                default: return EGG_RED;
            }
        }
        return EGG_RED;
    }
}