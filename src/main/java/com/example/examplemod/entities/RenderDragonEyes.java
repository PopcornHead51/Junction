package com.example.examplemod.entities;

import com.example.examplemod.enums.EnumDragonTextures;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderDragonEyes {

    public static void render(ModelBase model,
                              EntityDragonBase dragon,
                              float partialTicks) {

        if (!dragon.shouldRenderEyes()) {
            return;
        }

        ResourceLocation eyeTexture =
                EnumDragonTextures.getEyeTextureFromDragon(dragon);

        // Bind texture (1.7.10-safe)
        Minecraft.getMinecraft().getTextureManager().bindTexture(eyeTexture);

        // ----------------------------
        // Glow pass
        // ----------------------------

        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_ONE, GL11.GL_ONE);
        GL11.glDepthMask(!dragon.isInvisible());

        // Fullbright
        int fullBright = 0xF000F0; // 61680
        int low = fullBright & 65535;
        int high = fullBright >> 16;
        OpenGlHelper.setLightmapTextureCoords(
                OpenGlHelper.lightmapTexUnit,
                (float) low,
                (float) high
        );

        GL11.glColor4f(1F, 1F, 1F, 1F);

        // Render model again with eye texture
        model.render(
                dragon,
                0F, 0F,
                dragon.ticksExisted + partialTicks,
                0F, 0F,
                0.0625F
        );

        // Restore lightmap
        int i = dragon.getBrightnessForRender(partialTicks);
        low = i & 65535;
        high = i >> 16;
        OpenGlHelper.setLightmapTextureCoords(
                OpenGlHelper.lightmapTexUnit,
                (float) low,
                (float) high
        );

        // Cleanup
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glDepthMask(true);
    }
}
