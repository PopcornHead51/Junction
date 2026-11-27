package com.example.examplemod.enums;

//import com.example.examplemod.item.ItemSeaSerpentArmor;
//import com.example.examplemod.item.ItemSeaSerpentScales;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.util.EnumChatFormatting;
import net.minecraftforge.common.util.EnumHelper;

public enum EnumSeaSerpent {
    BLUE(EnumChatFormatting.BLUE),
    BRONZE(EnumChatFormatting.GOLD),
    DEEPBLUE(EnumChatFormatting.DARK_BLUE),
    GREEN(EnumChatFormatting.DARK_GREEN),
    PURPLE(EnumChatFormatting.DARK_PURPLE),
    RED(EnumChatFormatting.DARK_RED),
    TEAL(EnumChatFormatting.AQUA);

    public String resourceName;
    public EnumChatFormatting color;
    public ItemArmor.ArmorMaterial armorMaterial;
    public Item scale;
    public Item helmet;
    public Item chestplate;
    public Item leggings;
    public Item boots;

    EnumSeaSerpent(EnumChatFormatting color) {
        this.resourceName = this.name().toLowerCase();
        this.color = color;
    }

    public static void initArmors() {
        for (EnumSeaSerpent color : EnumSeaSerpent.values()) {
            color.armorMaterial = EnumHelper.addArmorMaterial(
                    "SeaSerpentScales" + color.resourceName,
                    30,
                    new int[]{4, 8, 7, 4},
                    25
            );

           // color.scale = new ItemSeaSerpentScales(color.resourceName, color.color);
            color.scale.setUnlocalizedName("sea_serpent_scale_" + color.resourceName);
            GameRegistry.registerItem(color.scale, "sea_serpent_scale_" + color.resourceName);

//            color.helmet = new ItemSeaSerpentArmor(color, color.armorMaterial, 0).setUnlocalizedName("tide_" + color.resourceName + "_helmet");
//            color.chestplate = new ItemSeaSerpentArmor(color, color.armorMaterial, 1).setUnlocalizedName("tide_" + color.resourceName + "_chestplate");
//            color.leggings = new ItemSeaSerpentArmor(color, color.armorMaterial, 2).setUnlocalizedName("tide_" + color.resourceName + "_leggings");
//            color.boots = new ItemSeaSerpentArmor(color, color.armorMaterial, 3).setUnlocalizedName("tide_" + color.resourceName + "_boots");

            GameRegistry.registerItem(color.helmet, "tide_" + color.resourceName + "_helmet");
            GameRegistry.registerItem(color.chestplate, "tide_" + color.resourceName + "_chestplate");
            GameRegistry.registerItem(color.leggings, "tide_" + color.resourceName + "_leggings");
            GameRegistry.registerItem(color.boots, "tide_" + color.resourceName + "_boots");
        }
    }
}
