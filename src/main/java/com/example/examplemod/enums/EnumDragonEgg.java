package com.example.examplemod.enums;

import com.example.examplemod.entities.DragonType;
import com.google.common.collect.Maps;
import net.minecraft.util.EnumChatFormatting;

import java.util.Map;

public enum EnumDragonEgg {

    RED(0, EnumChatFormatting.DARK_RED, DragonType.FIRE),
    GREEN(1, EnumChatFormatting.DARK_GREEN, DragonType.FIRE),
    BRONZE(2, EnumChatFormatting.GOLD, DragonType.FIRE),
    GRAY(3, EnumChatFormatting.GRAY, DragonType.FIRE),

    BLUE(4, EnumChatFormatting.AQUA, DragonType.ICE),
    WHITE(5, EnumChatFormatting.WHITE, DragonType.ICE),
    SAPPHIRE(6, EnumChatFormatting.BLUE, DragonType.ICE),
    SILVER(7, EnumChatFormatting.DARK_GRAY, DragonType.ICE),

    ELECTRIC(8, EnumChatFormatting.DARK_BLUE, DragonType.LIGHTNING),
    AMYTHEST(9, EnumChatFormatting.LIGHT_PURPLE, DragonType.LIGHTNING),
    COPPER(10, EnumChatFormatting.GOLD, DragonType.LIGHTNING),
    BLACK(11, EnumChatFormatting.DARK_GRAY, DragonType.LIGHTNING);

    private static final Map<Integer, EnumDragonEgg> META_LOOKUP = Maps.newHashMap();

    static {
        for (EnumDragonEgg egg : values()) {
            META_LOOKUP.put(egg.meta, egg);
        }
    }

    public final int meta;
    public final EnumChatFormatting color;
    public final DragonType dragonType;

    EnumDragonEgg(int meta, EnumChatFormatting color, DragonType dragonType) {
        this.meta = meta;
        this.color = color;
        this.dragonType = dragonType;
    }

    public static EnumDragonEgg byMetadata(int meta) {
        EnumDragonEgg egg = META_LOOKUP.get(meta);
        return egg == null ? RED : egg;
    }
}
