package com.example.examplemod.item.artifacts;

import com.draco18s.artifacts.api.ArtifactsAPI;
import com.draco18s.artifacts.item.ItemArtifactArmor;
import com.example.examplemod.event.ArtifactLootHandler;
import com.example.examplemod.item.artifacts.ArtifactTiers.Quality;
import com.example.examplemod.packed.ExampleMod;
import cpw.mods.fml.common.FMLLog;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraftforge.common.MinecraftForge;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Adds a Unique Artifacts version of every Metallurgy metal.
 *
 * The Artifacts API has no way to register a material (wood/stone/iron/gold/diamond are hard-coded in its
 * factory), so Artifacts rolls the effects, name and icon as usual and we then stamp the metal on the result.
 *
 * Only touch this class when the "Artifacts" mod is loaded.
 */
public class MetalArtifacts {

    /** Which metal a tool artifact is made of. Saved by name because ToolMaterial ordinals change with the mod list. */
    static final String METAL_TAG = "junctionMetal";

    private static final String[] SLOT_NAMES = {"helmet", "chestplate", "leggings", "boots"};
    /** Artifacts' own numbering for its blank armor icons, in helmet/chestplate/leggings/boots order. */
    private static final int[] SLOT_ICONS = {2, 4, 5, 3};

    private static final Map<String, Metal> METALS = new LinkedHashMap<String, Metal>();

    public static Item metalArtifact;

    public static class Metal {
        public final String key;
        public final String displayName;
        public final Item.ToolMaterial toolMaterial;
        public final Item ingot;
        public final int color;
        /** Indexed by armor type (0 helmet - 3 boots), or null if the metal has no Metallurgy armor. */
        public ItemMetalArtifactArmor[] armor;

        Metal(String key, String displayName, Item.ToolMaterial toolMaterial, Item ingot, int color) {
            this.key = key;
            this.displayName = displayName;
            this.toolMaterial = toolMaterial;
            this.ingot = ingot;
            this.color = color;
        }
    }

    /** Call from preInit, after the Metallurgy items have been looked up. */
    public static void init() {
        metalArtifact = new ItemMetalArtifact().setUnlocalizedName("metal_artifact");
        GameRegistry.registerItem(metalArtifact, "metal_artifact");

        // Colors are sampled from the matching shield textures.
        add("COPPER", "Copper", ExampleMod.itemCopper, ExampleMod.itemCopperHelmet, 0xE4661A);
        add("DEEP_IRON", "Deep Iron", ExampleMod.itemDeepIron, ExampleMod.itemDeepIronHelmet, 0x475865);
        add("DESICHALKOS", "Desichalkos", ExampleMod.itemdesichalkos, ExampleMod.itemDesichalkosHelmet, 0x9448B7);
        add("BRASS", "Brass", ExampleMod.itemBrass, ExampleMod.itemBrassHelmet, 0x8B8224);
        add("BRONZE", "Bronze", ExampleMod.itemBronze, ExampleMod.itemBronzeHelmet, 0xAB682B);
        add("ELECTRUM", "Electrum", ExampleMod.itemElectrum, ExampleMod.itemElectrumHelmet, 0xCE9D91);
        add("PROMETHEUM", "Prometheum", ExampleMod.itemPrometheum, ExampleMod.itemPrometheumHelmet, 0x63673D);
        add("HADEROTH", "Haderoth", ExampleMod.itemHaderoth, ExampleMod.itemHaderothHelmet, 0x753219);
        add("QUICKSILVER", "Quicksilver", ExampleMod.itemQuicksilver, ExampleMod.itemQuicksilverHelmet, 0x88CDC3);
        add("SILVER", "Silver", ExampleMod.itemSilver, ExampleMod.itemSilverHelmet, 0xC9CADF);
        add("STEEL", "Steel", ExampleMod.itemSteel, ExampleMod.itemSteelHelmet, 0x787878);
        add("DAMASCUS_STEEL", "Damascus Steel", ExampleMod.itemDamascusSteel, ExampleMod.itemDamascusSteelHelmet, 0x9A7559);
        add("ANGMALLEN", "Angmallen", ExampleMod.itemAngmallen, ExampleMod.itemAngmallenHelmet, 0xD8CC75);
        add("HEPATIZON", "Hepatizon", ExampleMod.itemHepatizon, ExampleMod.itemHepatizonHelmet, 0x4C3D4C);
        add("INOLASHITE", "Inolashite", ExampleMod.itemInolashite, ExampleMod.itemInolashiteHelmet, 0x3F916E);
        add("AMORDRINE", "Amordrine", ExampleMod.itemAmordrine, ExampleMod.itemAmordrineHelmet, 0x987BA0);
        add("MITHRIL", "Mithril", ExampleMod.itemMithril, ExampleMod.itemMithrilHelmet, 0x52CCD6);
        add("ADAMANTINE", "Adamantine", ExampleMod.itemAdamantine, ExampleMod.itemAdamantineHelmet, 0x861818);
        add("ATLARUS", "Atlarus", ExampleMod.itemAtlarus, ExampleMod.itemAtlarusHelmet, 0xAE9800);
        add("SHADOW_STEEL", "Shadow Steel", ExampleMod.itemShadowSteel, ExampleMod.itemShadowSteelHelmet, 0x78675A);
        add("BLACK_STEEL", "Black Steel", ExampleMod.itemBlacksteel, ExampleMod.itemBlacksteelHelmet, 0x4B6481);
        add("TARTARITE", "Tartarite", ExampleMod.itemTartarite, ExampleMod.itemTartariteHelmet, 0x6D5044);
        add("VULCANITE", "Vulcanite", ExampleMod.itemVulcanite, ExampleMod.itemVulcaniteHelmet, 0xF56D2B);
        add("CELENEGIL", "Celenegil", ExampleMod.itemCelenegil, ExampleMod.itemCelenegilHelmet, 0x89BC45);
        add("SANGUINITE", "Sanguinite", ExampleMod.itemSanguinite, ExampleMod.itemSanguiniteHelmet, 0xB54F09);
        add("KALENDRITE", "Kalendrite", ExampleMod.itemKalendrite, ExampleMod.itemKalendriteHelmet, 0x8F4F9F);
        add("VYROXERES", "Vyroxeres", ExampleMod.itemVyroxeres, ExampleMod.itemVyroxeresHelmet, 0x4FC30A);
        add("CERUCLASE", "Ceruclase", ExampleMod.itemCeruclase, ExampleMod.itemCeruclaseHelmet, 0x468096);
        add("OURECLASE", "Oureclase", ExampleMod.itemOureclase, ExampleMod.itemOureclaseHelmet, 0xA67C1A);
        add("ORICHALCUM", "Orichalcum", ExampleMod.itemOrichalcum, ExampleMod.itemOrichalcumHelmet, 0x59813B);
        add("IGNATIUS", "Ignatius", ExampleMod.itemIgnatius, ExampleMod.itemIgnatiusHelmet, 0xF2861A);
        add("MIDASIUM", "Midasium", ExampleMod.itemMidasium, ExampleMod.itemMidasiumHelmet, 0xDB8D1B);
        add("CARMOT", "Carmot", ExampleMod.itemCarmot, ExampleMod.itemCarmotHelmet, 0x9C8C39);
        add("ASTRAL_SILVER", "Astral Silver", ExampleMod.itemAstralSilver, ExampleMod.itemAstralSilverHelmet, 0x8AA5A7);
        add("PLATINUM", "Platinum", ExampleMod.itemPlatinum, ExampleMod.itemPlatinumHelmet, 0xA5E0E6);
        add("SHADOW_IRON", "Shadow Iron", ExampleMod.itemShadowIron, ExampleMod.itemShadowIronHelmet, 0x5D493C);
        add("EXIMITE", "Eximite", ExampleMod.itemEximite, ExampleMod.itemEximiteHelmet, 0x9A6AAD);

        ExampleMod.artifactLootBronze = registerLoot(Quality.BRONZE);
        ExampleMod.artifactLootSilver = registerLoot(Quality.SILVER);
        ExampleMod.artifactLootGold = registerLoot(Quality.GOLD);
        MinecraftForge.EVENT_BUS.register(new ArtifactLootHandler());
    }

    private static Item registerLoot(Quality quality) {
        String name = "artifactLoot" + quality.displayName;
        Item item = new ItemArtifactLoot(quality).setUnlocalizedName(name).setCreativeTab(ExampleMod.tabExampleMod);
        GameRegistry.registerItem(item, name);
        return item;
    }

    private static void add(String key, String displayName, Item ingot, Item helmet, int color) {
        Item.ToolMaterial toolMaterial = ExampleMod.getMetalMaterial(key);
        // getMetalMaterial falls back to iron, which would give us a mislabelled iron artifact
        if (ingot == null || !toolMaterial.name().equalsIgnoreCase(key)) {
            FMLLog.warning("[Junction] Metallurgy metal %s not found, skipping its artifacts", key);
            return;
        }

        Metal metal = new Metal(key, displayName, toolMaterial, ingot, color);
        METALS.put(key, metal);

        if (!(helmet instanceof ItemArmor)) {
            FMLLog.warning("[Junction] Metallurgy metal %s has no armor, skipping its artifact armor", key);
            return;
        }
        ItemArmor.ArmorMaterial armorMaterial = ((ItemArmor) helmet).getArmorMaterial();
        metal.armor = new ItemMetalArtifactArmor[4];
        for (int type = 0; type < 4; type++) {
            String name = "artifact_" + key.toLowerCase(Locale.ENGLISH) + "_" + SLOT_NAMES[type];
            metal.armor[type] = new ItemMetalArtifactArmor(metal, armorMaterial, SLOT_ICONS[type], type);
            metal.armor[type].setUnlocalizedName(name);
            GameRegistry.registerItem(metal.armor[type], name);
        }
    }

    // ---------------------------------------------------------------- lookup

    public static List<Metal> getMetals() {
        return new ArrayList<Metal>(METALS.values());
    }

    /** Looks a metal up by key, e.g. "DEEP_IRON". Null if Metallurgy doesn't have it. */
    public static Metal getMetal(String key) {
        return METALS.get(key);
    }

    /** The metal of a tool artifact, or null if it is blank or its metal no longer exists. */
    public static Metal getMetal(ItemStack stack) {
        return stack.stackTagCompound == null ? null : METALS.get(stack.stackTagCompound.getString(METAL_TAG));
    }

    // ------------------------------------------------------------ generation

    /** Turns a blank metal artifact into a random one (sword, ring, wand...) made of the given metal. */
    public static ItemStack applyTool(ItemStack stack, Metal metal) {
        stack = ArtifactsAPI.artifacts.applyRandomEffects(stack);
        NBTTagCompound tag = stack.stackTagCompound;
        setMaterialName(tag, metal.displayName);
        tag.setString(METAL_TAG, metal.key);
        // Artifacts' mining effects read this as an index into ToolMaterial.values()
        tag.setInteger("material", metal.toolMaterial.ordinal());

        addWeaponDamage(tag, metal.toolMaterial);
        return stack;
    }

    /** Creates a random piece of artifact armor. The effects decide which slot it is for. */
    public static ItemStack createArmor(Metal metal) {
        // Roll it as iron armor: Artifacts can only enchant and name armor materials it knows
        ItemStack iron = ArtifactsAPI.artifacts.applyRandomEffects(new ItemStack(ItemArtifactArmor.hiron));
        NBTTagCompound tag = iron.stackTagCompound;
        setMaterialName(tag, metal.displayName);
        ItemStack stack = new ItemStack(metal.armor[tag.getInteger("armorType")]);
        stack.stackTagCompound = tag;
        return stack;
    }

    static void setMaterialName(NBTTagCompound tag, String material) {
        tag.setString("matName", material);
        String name = tag.getString("preadj") + " " + material + " " + tag.getString("iconName") + " " + tag.getString("postadj");
        tag.setString("name", name.trim());
    }

    /** Artifacts gives every plain sword 4 damage; add the material's own, like a normal sword does. */
    static void addWeaponDamage(NBTTagCompound tag, Item.ToolMaterial material) {
        NBTTagList modifiers = tag.getTagList("AttributeModifiers", 10);
        for (int i = 0; i < modifiers.tagCount(); i++) {
            NBTTagCompound modifier = modifiers.getCompoundTagAt(i);
            if (modifier.getString("AttributeName").equals("generic.attackDamage")) {
                modifier.setDouble("Amount", modifier.getDouble("Amount") + material.getDamageVsEntity());
            }
        }
    }
}
