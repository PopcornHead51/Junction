package com.example.examplemod.Rendering.Entity;

import com.example.examplemod.entities.EntitySeaSerpent;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderSeaSerpent extends RenderLiving {

    private static final ResourceLocation TEXTURE_BLUE = new ResourceLocation("iceandfire:textures/models/seaserpent/seaserpent_blue.png");
    private static final ResourceLocation TEXTURE_BLUE_BLINK = new ResourceLocation("iceandfire:textures/models/seaserpent/seaserpent_blue_blink.png");
    private static final ResourceLocation TEXTURE_BRONZE = new ResourceLocation("iceandfire:textures/models/seaserpent/seaserpent_bronze.png");
    private static final ResourceLocation TEXTURE_BRONZE_BLINK = new ResourceLocation("iceandfire:textures/models/seaserpent/seaserpent_bronze_blink.png");
    private static final ResourceLocation TEXTURE_DARKBLUE = new ResourceLocation("iceandfire:textures/models/seaserpent/seaserpent_darkblue.png");
    private static final ResourceLocation TEXTURE_DARKBLUE_BLINK = new ResourceLocation("iceandfire:textures/models/seaserpent/seaserpent_darkblue_blink.png");
    private static final ResourceLocation TEXTURE_GREEN = new ResourceLocation("iceandfire:textures/models/seaserpent/seaserpent_green.png");
    private static final ResourceLocation TEXTURE_GREEN_BLINK = new ResourceLocation("iceandfire:textures/models/seaserpent/seaserpent_green_blink.png");
    private static final ResourceLocation TEXTURE_PURPLE = new ResourceLocation("iceandfire:textures/models/seaserpent/seaserpent_purple.png");
    private static final ResourceLocation TEXTURE_PURPLE_BLINK = new ResourceLocation("iceandfire:textures/models/seaserpent/seaserpent_purple_blink.png");
    private static final ResourceLocation TEXTURE_RED = new ResourceLocation("iceandfire:textures/models/seaserpent/seaserpent_red.png");
    private static final ResourceLocation TEXTURE_RED_BLINK = new ResourceLocation("iceandfire:textures/models/seaserpent/seaserpent_red_blink.png");
    private static final ResourceLocation TEXTURE_TEAL = new ResourceLocation("iceandfire:textures/models/seaserpent/seaserpent_teal.png");
    private static final ResourceLocation TEXTURE_TEAL_BLINK = new ResourceLocation("iceandfire:textures/models/seaserpent/seaserpent_teal_blink.png");

    public RenderSeaSerpent(ModelBase model) {
        super(model, 1.6F);
    }

    @Override
    protected void preRenderCallback(EntityLivingBase entity, float partialTickTime) {
        if (entity instanceof EntitySeaSerpent) {
            EntitySeaSerpent serpent = (EntitySeaSerpent) entity;
            float scale = serpent.getSeaSerpentScale();
            this.shadowSize = scale;
            GL11.glScalef(scale, scale, scale);
        }
    }



    @Override
    protected ResourceLocation getEntityTexture(Entity entity) {
        if (entity instanceof EntitySeaSerpent) {
            EntitySeaSerpent serpent = (EntitySeaSerpent) entity;
            int variant = serpent.getVariant();
            boolean blinking = serpent.isBlinking();
            switch (variant) {
                case 0: return blinking ? TEXTURE_BLUE_BLINK : TEXTURE_BLUE;
                case 1: return blinking ? TEXTURE_BRONZE_BLINK : TEXTURE_BRONZE;
                case 2: return blinking ? TEXTURE_DARKBLUE_BLINK : TEXTURE_DARKBLUE;
                case 3: return blinking ? TEXTURE_GREEN_BLINK : TEXTURE_GREEN;
                case 4: return blinking ? TEXTURE_PURPLE_BLINK : TEXTURE_PURPLE;
                case 5: return blinking ? TEXTURE_RED_BLINK : TEXTURE_RED;
                case 6: return blinking ? TEXTURE_TEAL_BLINK : TEXTURE_TEAL;
            }
        }
        return TEXTURE_BLUE;
    }
}
