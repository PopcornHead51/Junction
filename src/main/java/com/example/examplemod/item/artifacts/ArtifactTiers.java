package com.example.examplemod.item.artifacts;

import com.draco18s.artifacts.api.ArtifactsAPI;
import com.draco18s.artifacts.item.ItemArtifact;
import com.draco18s.artifacts.item.ItemArtifactArmor;
import com.example.examplemod.item.artifacts.MetalArtifacts.Metal;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Random;

/**
 * Which materials an artifact can be made of at each player level (0-4).
 * Materials and weights follow the WEAPON tables in DungeonChestLootReplacer / CQWorldLootHandler. Metals that
 * aren't in those tables, and Celenegil, are placed by their position on the ladder in ArmorBalance.zs.
 */
public class ArtifactTiers {

    private static class Entry {
        final String material;
        final int toolWeight;
        final int armorWeight;

        /** @param material a metal key from MetalArtifacts, or WOOD, STONE, LEATHER, IRON, DIAMOND */
        Entry(String material, int toolWeight, int armorWeight) {
            this.material = material;
            this.toolWeight = toolWeight;
            this.armorWeight = armorWeight;
        }
    }

    /** Each level is ordered worst to best, by total armor on the ladder in ArmorBalance.zs. Keep it that way. */
    private static final Entry[][] TIERS = {
            { // Level 0
                    new Entry("WOOD", 50, 0),
                    new Entry("LEATHER", 0, 100), // stands in for the bison armor
                    new Entry("STONE", 50, 0),
                    new Entry("COPPER", 70, 200),
                    new Entry("PROMETHEUM", 50, 60),
                    new Entry("BRASS", 70, 60),
                    new Entry("BRONZE", 30, 60),
                    new Entry("HEPATIZON", 70, 60),
            },
            { // Level 1
                    new Entry("SILVER", 70, 60),
                    new Entry("MIDASIUM", 70, 60),
                    new Entry("ELECTRUM", 70, 60),
                    new Entry("IRON", 50, 200),
                    new Entry("ANGMALLEN", 70, 60),
                    new Entry("DAMASCUS_STEEL", 70, 60),
                    new Entry("STEEL", 30, 60),
            },
            { // Level 2
                    new Entry("IGNATIUS", 70, 60),
                    new Entry("DEEP_IRON", 70, 60),
                    new Entry("ASTRAL_SILVER", 70, 60),
                    new Entry("CARMOT", 70, 60),
                    new Entry("PLATINUM", 30, 60),
                    new Entry("BLACK_STEEL", 70, 60),
            },
            { // Level 3
                    new Entry("DIAMOND", 70, 60),
                    new Entry("SHADOW_IRON", 70, 60),
                    new Entry("OURECLASE", 30, 60),
                    new Entry("CERUCLASE", 70, 60),
                    new Entry("SHADOW_STEEL", 70, 60),
                    new Entry("ORICHALCUM", 70, 60),
                    new Entry("VYROXERES", 70, 60),
                    new Entry("VULCANITE", 70, 60),
            },
            { // Level 4
                    new Entry("MITHRIL", 30, 60),
                    new Entry("EXIMITE", 70, 60),
                    new Entry("KALENDRITE", 70, 60),
                    new Entry("QUICKSILVER", 70, 60),
                    new Entry("HADEROTH", 70, 60),
                    new Entry("AMORDRINE", 70, 60),
                    new Entry("DESICHALKOS", 70, 60),
                    new Entry("INOLASHITE", 70, 60),
                    new Entry("ADAMANTINE", 70, 60),
                    new Entry("ATLARUS", 70, 60),
                    new Entry("CELENEGIL", 70, 60),
                    new Entry("SANGUINITE", 70, 60),
                    new Entry("TARTARITE", 70, 60),
            },
    };

    /** How often Gold gives something from the next level, and Bronze from the previous one. */
    private static final float NEIGHBOR_CHANCE = 0.25F;
    /** How many of the neighboring level's materials can come up that way. */
    private static final int NEIGHBOR_MATERIALS = 2;

    /**
     * BRONZE: the worst third of the level, sometimes the best of the previous level.
     * SILVER: the middle third.
     * GOLD: the best third, sometimes the worst of the next level.
     */
    public enum Quality {
        BRONZE("Bronze", 0xC87A3C),
        SILVER("Silver", 0xDDE3EE),
        GOLD("Gold", 0xFFD23F);

        public final String displayName;
        public final int color;

        Quality(String displayName, int color) {
            this.displayName = displayName;
            this.color = color;
        }
    }

    /** Rolls a random artifact (tool, trinket or armor) for the given player level. */
    public static ItemStack createArtifact(int level, Quality quality, Random rand) {
        if (level < 0 || level >= TIERS.length) level = 0;

        ItemStack stack = roll(pickRange(level, quality, rand), rand);
        // If none of those materials are installed, use the whole level
        if (stack == null) stack = roll(Arrays.asList(TIERS[level]), rand);
        // If the whole level is missing, an ordinary artifact
        return stack != null ? stack : ArtifactsAPI.artifacts.generateRandomArtifact();
    }

    private static List<Entry> pickRange(int level, Quality quality, Random rand) {
        List<Entry> tier = Arrays.asList(TIERS[level]);
        int third = Math.round(tier.size() / 3F);

        switch (quality) {
            case BRONZE:
                // Level 0 has no previous level
                if (level > 0 && rand.nextFloat() < NEIGHBOR_CHANCE) {
                    List<Entry> previous = Arrays.asList(TIERS[level - 1]);
                    return previous.subList(previous.size() - NEIGHBOR_MATERIALS, previous.size());
                }
                return tier.subList(0, third);
            case GOLD:
                // The last level has no next level
                if (level < TIERS.length - 1 && rand.nextFloat() < NEIGHBOR_CHANCE) {
                    return Arrays.asList(TIERS[level + 1]).subList(0, NEIGHBOR_MATERIALS);
                }
                return tier.subList(tier.size() - third, tier.size());
            default:
                return tier.subList(third, tier.size() - third);
        }
    }

    /** Weighted pick from the given entries, or null if none of their materials are installed. */
    private static ItemStack roll(List<Entry> entries, Random rand) {
        int total = 0;
        for (Entry entry : entries) {
            if (isAvailable(entry)) total += entry.toolWeight + entry.armorWeight;
        }
        if (total == 0) return null;

        int roll = rand.nextInt(total);
        for (Entry entry : entries) {
            if (!isAvailable(entry)) continue;
            if (roll < entry.toolWeight) return createTool(entry.material);
            roll -= entry.toolWeight;
            if (roll < entry.armorWeight) return createArmor(entry.material);
            roll -= entry.armorWeight;
        }
        return null;
    }

    /** Picks a metal of the given level for a blank metal artifact, or null if that level has none installed. */
    public static Metal randomToolMetal(int level, Random rand) {
        Entry[] tier = TIERS[level >= 0 && level < TIERS.length ? level : 0];

        int total = 0;
        for (Entry entry : tier) {
            if (MetalArtifacts.getMetal(entry.material) != null) total += entry.toolWeight;
        }
        if (total == 0) return null;

        int roll = rand.nextInt(total);
        for (Entry entry : tier) {
            Metal metal = MetalArtifacts.getMetal(entry.material);
            if (metal == null) continue;
            roll -= entry.toolWeight;
            if (roll < 0) return metal;
        }
        return null;
    }

    private static boolean isAvailable(Entry entry) {
        if (vanillaTool(entry.material) != null || vanillaArmor(entry.material) != null) return true;
        Metal metal = MetalArtifacts.getMetal(entry.material);
        return metal != null && metal.armor != null;
    }

    private static ItemStack createTool(String material) {
        Item.ToolMaterial vanilla = vanillaTool(material);
        if (vanilla == null) {
            return MetalArtifacts.applyTool(new ItemStack(MetalArtifacts.metalArtifact), MetalArtifacts.getMetal(material));
        }
        // Artifacts picks its own vanilla material, so overwrite it with the one we rolled
        ItemStack stack = ArtifactsAPI.artifacts.applyRandomEffects(new ItemStack(ItemArtifact.instance));
        NBTTagCompound tag = stack.stackTagCompound;
        MetalArtifacts.setMaterialName(tag, vanillaName(material));
        tag.setInteger("material", vanilla.ordinal());
        // Same rule as the metals, otherwise a diamond artifact sword would be weaker than a copper one
        MetalArtifacts.addWeaponDamage(tag, vanilla);
        return stack;
    }

    private static ItemStack createArmor(String material) {
        Item vanilla = vanillaArmor(material);
        if (vanilla == null) return MetalArtifacts.createArmor(MetalArtifacts.getMetal(material));
        return ArtifactsAPI.artifacts.applyRandomEffects(new ItemStack(vanilla));
    }

    private static Item.ToolMaterial vanillaTool(String material) {
        if (material.equals("WOOD")) return Item.ToolMaterial.WOOD;
        if (material.equals("STONE")) return Item.ToolMaterial.STONE;
        if (material.equals("IRON")) return Item.ToolMaterial.IRON;
        if (material.equals("DIAMOND")) return Item.ToolMaterial.EMERALD;
        return null;
    }

    private static Item vanillaArmor(String material) {
        if (material.equals("LEATHER")) return ItemArtifactArmor.hcloth;
        if (material.equals("IRON")) return ItemArtifactArmor.hiron;
        if (material.equals("DIAMOND")) return ItemArtifactArmor.hdiamond;
        return null;
    }

    /** WOOD -> Wood, matching the "mat.Wood" names in Artifacts' lang file. */
    private static String vanillaName(String material) {
        return material.charAt(0) + material.substring(1).toLowerCase(Locale.ENGLISH);
    }
}
