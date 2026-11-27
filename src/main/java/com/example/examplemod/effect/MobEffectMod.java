package com.example.examplemod.effect;

import java.awt.Color;

import com.example.examplemod.packed.ExampleMod;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ResourceLocation;

public class MobEffectMod extends Potion {
    private final ResourceLocation iconTexture;

    /**
     * Constructor for Forge 1.7.10.
     *
     * @param id          The unique potion ID.
     * @param name        The name used for both display and texture lookup.
     * @param isBadEffect True if the effect is harmful.
     * @param red         Red component of the potion color.
     * @param green       Green component of the potion color.
     * @param blue        Blue component of the potion color.
     */
    public MobEffectMod(int id, String name, boolean isBadEffect, int red, int green, int blue) {
        super(id, isBadEffect, new Color(red, green, blue).getRGB());
        // In 1.7.10, we use setPotionName instead of a registry name.
        this.setPotionName("mob_effect." + ExampleMod.MODID + ":" + name);
        this.iconTexture = new ResourceLocation(ExampleMod.MODID.toLowerCase(), "textures/potions/" + name + ".png");
    }

    @Override
    public boolean hasStatusIcon() {
        return false;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void renderInventoryEffect(int x, int y, PotionEffect effect, Minecraft mc) {
        if (mc.currentScreen != null && mc.currentScreen instanceof Gui) {
            mc.getTextureManager().bindTexture(this.iconTexture);
            // Call the non-static method drawTexturedModalRect on the current screen's Gui instance.
            ((Gui)mc.currentScreen).drawTexturedModalRect(x + 6, y + 7, 0, 0, 18, 18);
        }
    }

    @SideOnly(Side.CLIENT)
    public void renderHUDEffect(int x, int y, PotionEffect effect, Minecraft mc, float alpha) {
        mc.getTextureManager().bindTexture(this.iconTexture);
        // For HUD rendering, attempt to use the current screen's GUI first; if not available, use the in-game GUI.
        if (mc.currentScreen != null && mc.currentScreen instanceof Gui) {
            ((Gui)mc.currentScreen).drawTexturedModalRect(x + 3, y + 3, 0, 0, 18, 18);
        } else if (mc.ingameGUI != null && mc.ingameGUI instanceof Gui) {
            ((Gui)mc.ingameGUI).drawTexturedModalRect(x + 3, y + 3, 0, 0, 18, 18);
        }
    }
}
