package com.example.examplemod.GUI;

import com.example.examplemod.packed.ExampleMod;
import cpw.mods.fml.client.config.GuiConfig;
import net.minecraft.client.gui.GuiScreen;
import net.minecraftforge.common.config.ConfigElement;

public class GuiIceAndFireConfig extends GuiConfig {
    public GuiIceAndFireConfig(GuiScreen parent) {
        super(parent, new ConfigElement(ExampleMod.config.getCategory("all")).getChildElements(), ExampleMod.MODID, false, false, "Ice And Fire Confg");
        titleLine2 = ExampleMod.config.getConfigFile().getAbsolutePath();
    }

    @Override
    public void onGuiClosed() {
        super.onGuiClosed();
    }
}