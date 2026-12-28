package com.example.examplemod.packed;


import baubles.api.BaublesApi;
import baubles.api.expanded.BaubleExpandedSlots;

import com.chocolate.chocolateQuest.items.swords.ItemBaseDagger;
import com.chocolate.chocolateQuest.items.swords.ItemBigSwordArea;
import com.example.examplemod.GUI.GuiHandler;
import com.example.examplemod.World.WorldGenBedrockVent;
import com.example.examplemod.World.WorldGenPitTower;
import com.example.examplemod.World.WorldGenRoofVent;
import com.example.examplemod.block.*;
import com.example.examplemod.client.BaubleRenderHandler;
import com.example.examplemod.client.EntityLayerRenderer;
import com.example.examplemod.client.audio.WyrmMusicHandler;
import com.example.examplemod.dimension.*;
import com.example.examplemod.dimension.biome.*;
import com.example.examplemod.enums.EnumSkullType;
import com.example.examplemod.enums.EnumTroll;
import com.example.examplemod.event.*;
import com.example.examplemod.item.*;
import com.example.examplemod.item.artifacts.MetalArtifacts;

//import com.example.examplemod.item.expArmory.MetallurgyIntegration;
//import com.example.examplemod.item.expArmory.MetallurgyIntegration;
//import com.example.examplemod.item.expArmory.MetallurgyIntegration;
import com.example.examplemod.item.expArmory.MetallurgyIntegration;
import com.example.examplemod.message.*;
import com.example.examplemod.movement.PlayerMovementHandler;
import com.example.examplemod.network.ModNetwork;
import com.gildedgames.the_aether.Aether;
import com.gildedgames.the_aether.api.accessories.AccessoryType;
import com.gildedgames.the_aether.api.accessories.DegradationRate;
import com.gildedgames.the_aether.items.accessories.ItemAccessory;
import com.teammetallurgy.metallurgy.ItemList;
import com.teammetallurgy.metallurgy.Metallurgy;
import com.teammetallurgy.metallurgy.metals.MetalItem;
import cpw.mods.fml.common.*;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.registry.EntityRegistry;
import cpw.mods.fml.common.registry.GameRegistry;
import erebus.item.ItemMaterials;
import erebus.recipes.OfferingAltarRecipe;
import iDiamondhunter.morebows.CustomBow;
import iDiamondhunter.morebows.MoreBows;
import ivorius.yegamolchattels.blocks.BlockStatue;
import ivorius.yegamolchattels.blocks.YGCBlocks;
import ivorius.yegamolchattels.items.ItemStatue;
import ivorius.yegamolchattels.tabs.YGCCreativeTabs;
import mods.battlegear2.api.shield.ShieldType;
import mods.battlegear2.items.ItemShield;
import net.ilexiconn.llibrary.server.network.NetworkWrapper;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.*;
import net.minecraft.block.Block ;

import net.minecraft.util.*;
import net.minecraft.world.World;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.DimensionManager;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.util.EnumHelper;


import com.example.examplemod.proxy.CommonProxy;

import cpw.mods.fml.common.Mod.EventHandler;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerStartingEvent;
import cpw.mods.fml.common.event.FMLServerAboutToStartEvent;
import cpw.mods.fml.common.event.FMLServerStoppedEvent;
import com.example.examplemod.immersive.PortalGadget;
import com.example.examplemod.immersive.VentPortals;
import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;
import thebetweenlands.items.misc.ItemGeneric;
import twilightforest.item.TFItems;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Random;

import static com.gildedgames.the_aether.items.ItemsAether.elysian_core;
import static com.gildedgames.the_aether.items.ItemsAether.register;

@Mod(modid = ExampleMod.MODID, version = ExampleMod.VERSION, name = ExampleMod.NAME, dependencies = ExampleMod.DEPS)
public class ExampleMod {
    public static final String MODID = "junction";
    public static final String NAME = "Junction";
    public static final String VERSION = "0.0.1";
    public static final String DEPS = "required-after:MoreBows;after:nova_craft;after:Metallurgy;after:Artifacts;after:erebus;after:thebetweenlands;after:thebetweenlands;after:BiomesOPlenty;after:ipclassic";

    @Mod.Instance
    public static ExampleMod instance ;


    @NetworkWrapper({MessageStoneStatue.class, MessageDragonControl.class, MessageHippogryphArmor.class, MessageDeathWormHitbox.class, MessagePlayerHitMultipart.class, MessageMultipartInteract.class
    })
    public static SimpleNetworkWrapper NETWORK_WRAPPER;

    public static final Item.ToolMaterial BEDROCK_BREAKER = EnumHelper.addToolMaterial("bedrock_breaker", 3, 30, 6.0F, 2.5F, 10);
    public static final Item.ToolMaterial GOBLIN_METAL = EnumHelper.addToolMaterial("goblin_metal", 2, 400, 6.0F, 2.5F, 10);
    public static Item.ToolMaterial trollWeapon = EnumHelper.addToolMaterial("trollWeapon", 2, 300, 11.0F, 1.0F, 1);

    public static final ItemArmor.ArmorMaterial SHEEP_DISGUISE = EnumHelper.addArmorMaterial(
            "SHEEP_DISGUISE", 5, new int[] { 1, 3, 2, 1 }, 15
    );

    public static final ItemArmor.ArmorMaterial troll_mountain = EnumHelper.addArmorMaterial(
            "TROLL_MOUNTAIN", 20, new int[] { 2, 5, 7, 3 }, 10
    );
    public static final ItemArmor.ArmorMaterial troll_forest = EnumHelper.addArmorMaterial(
            "TROLL_FOREST", 20, new int[] { 2, 5, 7, 3 }, 10
    );
    public static final ItemArmor.ArmorMaterial troll_frost = EnumHelper.addArmorMaterial(
            "TROLL_FROST", 20, new int[] { 2, 5, 7, 3 }, 10
    );

    public static ItemArmor.ArmorMaterial yellow_deathworm = EnumHelper.addArmorMaterial("YELLOW_DEATHWORM", 15, new int[]{2, 5, 7, 3}, 5);
    public static ItemArmor.ArmorMaterial white_deathworm  = EnumHelper.addArmorMaterial("WHITE_DEATHWORM",  15, new int[]{2, 5, 7, 3}, 5);
    public static ItemArmor.ArmorMaterial red_deathworm    = EnumHelper.addArmorMaterial("RED_DEATHWORM",    15, new int[]{2, 5, 7, 3}, 5);






    public static DamageSource gorgon;

    public static final int dimensionIDVoid = 40 ;
    public static final int dimensionIDDepths = 41 ;
    public static final int dimensionIDInferno = 42 ;
    public static final int dimensionIDAbyss = 43 ;
    public static final int dimensionIDPit = 44 ;



    public static Configuration config = new Configuration();

    public static BiomeGenBase biomeLushCave;
    public static BiomeGenBase biomeDesertCave;
    public static BiomeGenBase biomeCavern;
    public static BiomeGenBase biomeCavernInferno,biomeCavernDepths,biomeCavernNearVoid,biomeCavernPit, biomeThePit;
    public static BiomeGenBase biomeMushroomCave;
    public static BiomeGenBase biomePermafrost;
    public static BiomeGenBase biomeCrystal;
    public static BiomeGenBase biomeLava;
    public static BiomeGenBase biomeRift;
    public static BiomeGenBase biomeRedstoneCave;
    public static BiomeGenBase biomeAcidCave;
    public static BiomeGenBase biomeFlooded;
    public static BiomeGenBase biomeSpirit;

    public static Fluid acidFluid = new Fluid("acid");
    public static BlockAcid acidBlock;

    public static Item itemTestSpawner;

    //Chests

    public static Item chocChests;
    public static Item chocFood;
    public static Item chocOres;
    public static Item chocTreasures;
    public static Item chocWeapons;
    /** These turn into random artifacts. Null if the Artifacts mod is not installed. */
    public static Item artifactLootBronze;
    public static Item artifactLootSilver;
    public static Item artifactLootGold;

    public static Item pickaxeBedrockBreaker;

    public static Item sheepDisguiseHelmet;
    public static Item sheepDisguiseChestplate;
    public static Item sheepDisguiseLeggings;
    public static Item sheepDisguiseBoots;
    public static Item earplugs;
    public static Item shinyScales;
    public static Item sirenTear;
    public static Item sirenFlute;
    public static Item hippoFin;
    public static Item hippoSlapper;

    // ── Dragon egg and meal ───────────────────────────────────────────────
    public static Item spawnEggItem;

    // ── Dragon skull items ────────────────────────────────────────────────
    public static Item itemFireDragonSkull;
    public static Item itemIceDragonSkull;
    public static Item itemLightningDragonSkull;

    // ── Fire dragon items ──────────────────────────────────────────────────
    // Fire dragon armor items (placed in dragon inventory GUI, slot 1-4)

    // Fire dragon scale variants (mirrors I&F dragonscales_red/green/bronze/gray)
    // Fire dragon scale player armor
    public static net.minecraft.item.ItemArmor.ArmorMaterial fireScaleArmorMaterial;
    // Red
    public static Item fireScaleHelmetRed, fireScaleChestRed, fireScaleLegsRed, fireScaleBootsRed;
    // Green
    public static Item fireScaleHelmetGreen, fireScaleChestGreen, fireScaleLegsGreen, fireScaleBootsGreen;
    // Bronze
    public static Item fireScaleHelmetBronze, fireScaleChestBronze, fireScaleLogsBronze, fireScaleBootsBronze;
    // Gray
    public static Item fireScaleHelmetGray, fireScaleChestGray, fireScaleLegsGray, fireScaleBootsGray;
    public static Item firedragonScales;       // red (default)
    public static Item firedragonScalesGreen;
    public static Item firedragonScalesBronze;
    public static Item firedragonScalesGray;
    public static Item dragonBone;
    // Dragon bone tools & weapons
    public static Item.ToolMaterial boneTools;
    public static Item.ToolMaterial fireBoneTools;
    public static Item itemDragonboneSword;
    public static Item itemDragonboneFireSword;
    public static Item itemDragonbonePickaxe;
    public static Item itemDragonboneAxe;
    public static Item itemDragonboneShovel;
    public static Item itemDragonboneHoe;
    public static Item itemDragonboneArrow;
    public static Item itemDragonboneBow;
    public static Item firedragonBlood;
    public static Item firedragonHeart;
    public static Item firedragonFlesh;

    // ── Dragon blocks ──────────────────────────────────────────────────────
    public static net.minecraft.block.Block blockDragonBone;
    // Fire scale blocks (4 colors)
    public static net.minecraft.block.Block blockFireScalesRed, blockFireScalesGreen,
            blockFireScalesBronze, blockFireScalesGray;
    // Ice scale blocks (4 colors)
    public static net.minecraft.block.Block blockIceScalesBlue, blockIceScalesWhite,
            blockIceScalesSapphire, blockIceScalesSilver;
    // Lightning scale blocks (4 colors)
    public static net.minecraft.block.Block blockLightningScalesElectric, blockLightningScalesAmethyst,
            blockLightningScalesCopper, blockLightningScalesBlack;

    public static Item trollTusk;
    public static Item itemDeathwormEgg;
    public static Item hippogryphEgg;
    public static Item itemDeathwormChitenY;
    public static Item itemDeathwormChitenW;
    public static Item itemDeathwormChitenR;


    public static Item testStatureSpawner;
    public static Item itemStructureSpawner ;
    public static Item testWand;
    public static Item WormSummon;
    public static Item WormSword;
    public static Item DepthGem;
    public static Item wyrmMirror;


    public static Block blockGoldPile;
    // Lightning dragon blocks
    public static net.minecraft.block.Block blockCrackledGrass;
    public static net.minecraft.block.Block blockCrackledDirt;
    public static net.minecraft.block.Block blockCrackledStone;
    public static net.minecraft.block.Block blockCrackledCobblestone;
    public static net.minecraft.block.Block blockCrackledGravel;
    // Lightning dragon items
    public static Item lightningdragonScales;
    public static Item lightningdragonScalesAmethyst;
    public static Item lightningdragonScalesCopper;
    public static Item lightningdragonScalesBlack;
    public static Item lightningdragonFlesh;
    public static Item lightningdragonBlood;
    public static Item lightningdragonHeart;
    // Lightning dragon scale player armor
    public static net.minecraft.item.ItemArmor.ArmorMaterial lightningScaleArmorMaterial;
    public static Item lgScaleHelmetElectric,lgScaleChestElectric,lgScaleLegsElectric,lgScaleBootsElectric;
    public static Item lgScaleHelmetAmethyst,lgScaleChestAmethyst,lgScaleLegsAmethyst,lgScaleBootsAmethyst;
    public static Item lgScaleHelmetCopper,lgScaleChestCopper,lgScaleLegsCopper,lgScaleBootsCopper;
    public static Item lgScaleHelmetBlack,lgScaleChestBlack,lgScaleLegsBlack,lgScaleBootsBlack;
    // Ice dragon blocks
    public static net.minecraft.block.Block blockFrozenGrass;
    public static net.minecraft.block.Block blockFrozenDirt;
    public static net.minecraft.block.Block blockFrozenStone;
    public static net.minecraft.block.Block blockFrozenCobblestone;
    public static net.minecraft.block.Block blockFrozenGravel;
    public static net.minecraft.block.Block blockFrozenSplinters;
    public static net.minecraft.block.Block blockDragonIce;
    public static net.minecraft.block.Block blockSilverPile;
    public static net.minecraft.block.Block blockIceSpikes;
    // Ice dragon items
    public static Item icedragonScales;
    public static Item icedragonScalesWhite;
    public static Item icedragonScalesSapphire;
    public static Item icedragonScalesSilver;
    public static Item icedragonFlesh;
    public static Item icedragonBlood;
    public static Item icedragonHeart;
    // Ice dragon scale player armor
    public static net.minecraft.item.ItemArmor.ArmorMaterial iceScaleArmorMaterial;
    public static Item iceScaleHelmetBlue,    iceScaleChestBlue,    iceScaleLegsBlue,    iceScaleBootsBlue;
    public static Item iceScaleHelmetWhite,   iceScaleChestWhite,   iceScaleLegsWhite,   iceScaleBootsWhite;
    public static Item iceScaleHelmetSapphire,iceScaleChestSapphire,iceScaleLegssSapphire,iceScaleBootsSapphire;
    public static Item iceScaleHelmetSilver,  iceScaleChestSilver,  iceScaleLegs_Silver,  iceScaleBootsSilver;
    // Fire dragon roost blocks
    public static Block blockCharedGrass;
    public static Block blockCharedDirt;
    public static Block blockCharedStone;
    public static Block blockCharedCobblestone;
    public static Block blockCharedGravel;
    public static Block blockAsh;
    public static Block boneBlock;
    public static Block magmaBlock;

    public static Block blockEctoplasm;

    public static Block Copartz, Tsasvorokite, Larimar, Echo;

    public static Block BOPGem;

    public static Block Amethyst;

    public static Item itemMutton;
    public static Item rabbit;
    public static Item rabbitStew;
    public static Item itemCookedMutton;
    public static Item prismarineShard;
    public static Item prismarineCrystal;

    public static Item itemJade;
    public static Item itemCopper;
    public static Item itemDeepIron;
    public static Item itemdesichalkos;
    public static Item itemBrass;
    public static Item itemBronze;
    public static Item itemElectrum;
    public static Item itemPrometheum;
    public static Item itemHaderoth;
    public static Item itemQuicksilver;
    public static Item itemSilver;
    public static Item itemSteel;
    public static Item itemDamascusSteel;
    public static Item itemAngmallen;
    public static Item itemHepatizon;
    public static Item itemInolashite;
    public static Item itemAmordrine;
    public static Item itemMithril;
    public static Item itemAdamantine;
    public static Item itemAtlarus;
    public static Item itemShadowSteel;
    public static Item itemBlacksteel;
    public static Item itemTartarite;
    public static Item itemVulcanite;
    public static Item itemCelenegil;
    public static Item itemSanguinite;
    public static Item itemKalendrite;
    public static Item itemVyroxeres;
    public static Item itemCeruclase;
    public static Item itemOureclase;
    public static Item itemOrichalcum;
    public static Item itemIgnatius;
    public static Item itemMidasium;
    public static Item itemCarmot;
    public static Item itemAstralSilver;
    public static Item itemPlatinum;
    public static Item itemShadowIron;
    public static Item itemEximite;

    public static Item itemCopperHelmet;
    public static Item itemDeepIronHelmet;
    public static Item itemDesichalkosHelmet;
    public static Item itemBrassHelmet;
    public static Item itemBronzeHelmet;
    public static Item itemElectrumHelmet;
    public static Item itemPrometheumHelmet;
    public static Item itemHaderothHelmet;
    public static Item itemQuicksilverHelmet;
    public static Item itemSilverHelmet;
    public static Item itemSteelHelmet;
    public static Item itemDamascusSteelHelmet;
    public static Item itemAngmallenHelmet;
    public static Item itemHepatizonHelmet;
    public static Item itemInolashiteHelmet;
    public static Item itemAmordrineHelmet;
    public static Item itemMithrilHelmet;
    public static Item itemAdamantineHelmet;
    public static Item itemAtlarusHelmet;
    public static Item itemShadowSteelHelmet;
    public static Item itemBlacksteelHelmet;
    public static Item itemTartariteHelmet;
    public static Item itemVulcaniteHelmet;
    public static Item itemCelenegilHelmet;
    public static Item itemSanguiniteHelmet;
    public static Item itemKalendriteHelmet;
    public static Item itemVyroxeresHelmet;
    public static Item itemCeruclaseHelmet;
    public static Item itemOureclaseHelmet;
    public static Item itemOrichalcumHelmet;
    public static Item itemIgnatiusHelmet;
    public static Item itemMidasiumHelmet;
    public static Item itemCarmotHelmet;
    public static Item itemAstralSilverHelmet;
    public static Item itemPlatinumHelmet;
    public static Item itemShadowIronHelmet;
    public static Item itemEximiteHelmet;

    public static Item itemCopperChestplate;
    public static Item itemDeepIronChestplate;
    public static Item itemDesichalkosChestplate;
    public static Item itemBrassChestplate;
    public static Item itemBronzeChestplate;
    public static Item itemElectrumChestplate;
    public static Item itemPrometheumChestplate;
    public static Item itemHaderothChestplate;
    public static Item itemQuicksilverChestplate;
    public static Item itemSilverChestplate;
    public static Item itemSteelChestplate;
    public static Item itemDamascusSteelChestplate;
    public static Item itemAngmallenChestplate;
    public static Item itemHepatizonChestplate;
    public static Item itemInolashiteChestplate;
    public static Item itemAmordrineChestplate;
    public static Item itemMithrilChestplate;
    public static Item itemAdamantineChestplate;
    public static Item itemAtlarusChestplate;
    public static Item itemShadowSteelChestplate;
    public static Item itemBlacksteelChestplate;
    public static Item itemTartariteChestplate;
    public static Item itemVulcaniteChestplate;
    public static Item itemCelenegilChestplate;
    public static Item itemSanguiniteChestplate;
    public static Item itemKalendriteChestplate;
    public static Item itemVyroxeresChestplate;
    public static Item itemCeruclaseChestplate;
    public static Item itemOureclaseChestplate;
    public static Item itemOrichalcumChestplate;
    public static Item itemIgnatiusChestplate;
    public static Item itemMidasiumChestplate;
    public static Item itemCarmotChestplate;
    public static Item itemAstralSilverChestplate;
    public static Item itemPlatinumChestplate;
    public static Item itemShadowIronChestplate;
    public static Item itemEximiteChestplate;

    public static Item itemCopperLeggings;
    public static Item itemDeepIronLeggings;
    public static Item itemDesichalkosLeggings;
    public static Item itemBrassLeggings;
    public static Item itemBronzeLeggings;
    public static Item itemElectrumLeggings;
    public static Item itemPrometheumLeggings;
    public static Item itemHaderothLeggings;
    public static Item itemQuicksilverLeggings;
    public static Item itemSilverLeggings;
    public static Item itemSteelLeggings;
    public static Item itemDamascusSteelLeggings;
    public static Item itemAngmallenLeggings;
    public static Item itemHepatizonLeggings;
    public static Item itemInolashiteLeggings;
    public static Item itemAmordrineLeggings;
    public static Item itemMithrilLeggings;
    public static Item itemAdamantineLeggings;
    public static Item itemAtlarusLeggings;
    public static Item itemShadowSteelLeggings;
    public static Item itemBlacksteelLeggings;
    public static Item itemTartariteLeggings;
    public static Item itemVulcaniteLeggings;
    public static Item itemCelenegilLeggings;
    public static Item itemSanguiniteLeggings;
    public static Item itemKalendriteLeggings;
    public static Item itemVyroxeresLeggings;
    public static Item itemCeruclaseLeggings;
    public static Item itemOureclaseLeggings;
    public static Item itemOrichalcumLeggings;
    public static Item itemIgnatiusLeggings;
    public static Item itemMidasiumLeggings;
    public static Item itemCarmotLeggings;
    public static Item itemAstralSilverLeggings;
    public static Item itemPlatinumLeggings;
    public static Item itemShadowIronLeggings;
    public static Item itemEximiteLeggings;

    public static Item itemCopperBoots;
    public static Item itemDeepIronBoots;
    public static Item itemDesichalkosBoots;
    public static Item itemBrassBoots;
    public static Item itemBronzeBoots;
    public static Item itemElectrumBoots;
    public static Item itemPrometheumBoots;
    public static Item itemHaderothBoots;
    public static Item itemQuicksilverBoots;
    public static Item itemSilverBoots;
    public static Item itemSteelBoots;
    public static Item itemDamascusSteelBoots;
    public static Item itemAngmallenBoots;
    public static Item itemHepatizonBoots;
    public static Item itemInolashiteBoots;
    public static Item itemAmordrineBoots;
    public static Item itemMithrilBoots;
    public static Item itemAdamantineBoots;
    public static Item itemAtlarusBoots;
    public static Item itemShadowSteelBoots;
    public static Item itemBlacksteelBoots;
    public static Item itemTartariteBoots;
    public static Item itemVulcaniteBoots;
    public static Item itemCelenegilBoots;
    public static Item itemSanguiniteBoots;
    public static Item itemKalendriteBoots;
    public static Item itemVyroxeresBoots;
    public static Item itemCeruclaseBoots;
    public static Item itemOureclaseBoots;
    public static Item itemOrichalcumBoots;
    public static Item itemIgnatiusBoots;
    public static Item itemMidasiumBoots;
    public static Item itemCarmotBoots;
    public static Item itemAstralSilverBoots;
    public static Item itemPlatinumBoots;
    public static Item itemShadowIronBoots;
    public static Item itemEximiteBoots;

    public static Item itemCopperbigsword;
    public static Item itemDeepIronbigsword;
    public static Item itemDesichalkosbigsword;
    public static Item itemBrassbigsword;
    public static Item itemBronzebigsword;
    public static Item itemElectrumbigsword;
    public static Item itemPrometheumbigsword;
    public static Item itemHaderothbigsword;
    public static Item itemQuicksilverbigsword;
    public static Item itemSilverbigsword;
    public static Item itemSteelbigsword;
    public static Item itemDamascusSteelbigsword;
    public static Item itemAngmallenbigsword;
    public static Item itemHepatizonbigsword;
    public static Item itemInolashitebigsword;
    public static Item itemAmordrinebigsword;
    public static Item itemMithrilbigsword;
    public static Item itemAdamantinebigsword;
    public static Item itemAtlarusbigsword;
    public static Item itemShadowSteelbigsword;
    public static Item itemBlacksteelbigsword;
    public static Item itemTartaritebigsword;
    public static Item itemVulcanitebigsword;
    public static Item itemCelenegilbigsword;
    public static Item itemSanguinitebigsword;
    public static Item itemKalendritebigsword;
    public static Item itemVyroxeresbigsword;
    public static Item itemCeruclasebigsword;
    public static Item itemOureclasebigsword;
    public static Item itemOrichalcumbigsword;
    public static Item itemIgnatiusbigsword;
    public static Item itemMidasiumbigsword;
    public static Item itemCarmotbigsword;
    public static Item itemAstralSilverbigsword;
    public static Item itemPlatinumbigsword;
    public static Item itemShadowIronbigsword;
    public static Item itemEximitebigsword;

    public static Item copperDaggar;
    public static Item deepIronDaggar;
    public static Item desichalkosDaggar;
    public static Item brassDaggar;
    public static Item bronzeDaggar;
    public static Item electrumDaggar;
    public static Item prometheumDaggar;
    public static Item haderothDaggar;
    public static Item quicksilverDaggar;
    public static Item silverDaggar;
    public static Item steelDaggar;
    public static Item damascusSteelDaggar;
    public static Item angmallenDaggar;
    public static Item hepatizonDaggar;
    public static Item inolashiteDaggar;
    public static Item amordrineDaggar;
    public static Item mithrilDaggar;
    public static Item adamantineDaggar;
    public static Item atlarusDaggar;
    public static Item shadowSteelDaggar;
    public static Item blacksteelDaggar;
    public static Item tartariteDaggar;
    public static Item vulcaniteDaggar;
    public static Item celenegilDaggar;
    public static Item sanguiniteDaggar;
    public static Item kalendriteDaggar;
    public static Item vyroxeresDaggar;
    public static Item ceruclaseDaggar;
    public static Item oureclaseDaggar;
    public static Item orichalcumDaggar;
    public static Item ignatiusDaggar;
    public static Item midasiumDaggar;
    public static Item carmotDaggar;
    public static Item astralSilverDaggar;
    public static Item platinumDaggar;
    public static Item shadowIronDaggar;
    public static Item eximiteDaggar;

    public static Item itemCoppersword;
    public static Item itemDeepIronsword;
    public static Item itemDesichalkossword;
    public static Item itemBrasssword;
    public static Item itemBronzesword;
    public static Item itemElectrumsword;
    public static Item itemPrometheumsword;
    public static Item itemHaderothsword;
    public static Item itemQuicksilversword;
    public static Item itemSilversword;
    public static Item itemSteelsword;
    public static Item itemDamascusSteelsword;
    public static Item itemAngmallensword;
    public static Item itemHepatizonsword;
    public static Item itemInolashitesword;
    public static Item itemAmordrinesword;
    public static Item itemMithrilsword;
    public static Item itemAdamantinesword;
    public static Item itemAtlarussword;
    public static Item itemShadowSteelsword;
    public static Item itemBlacksteelsword;
    public static Item itemTartaritesword;
    public static Item itemVulcanitesword;
    public static Item itemCelenegilsword;
    public static Item itemSanguinitesword;
    public static Item itemKalendritesword;
    public static Item itemVyroxeressword;
    public static Item itemCeruclasesword;
    public static Item itemOureclasesword;
    public static Item itemOrichalcumsword;
    public static Item itemIgnatiussword;
    public static Item itemMidasiumsword;
    public static Item itemCarmotsword;
    public static Item itemAstralSilversword;
    public static Item itemPlatinumsword;
    public static Item itemShadowIronsword;
    public static Item itemEximitesword;


    //    public static Item spawnHuman ;
//    public static Item spawnBison ;
//    public static Item spawnFoglet ;
//    public static Item spawnGoblin ;
//    public static Item spawnWendigo ;
//    public static Item spawnTroll ;
//    public static Item spawnVoidEye ;
//    public static Item spawnLilSludge ;
//    public static Item spawnSludgeLord ;
//    public static Item spawnUndertaker ;
//    public static Item spawnBoneWorm ;
//    public static Item spawnUnburied ;
//    public static Item spawnDemonEye ;
//    public static Item spawnScarecrow ;
//    public static Item spawnBanshee ;
//    public static Item spawnAvaton ;
//    public static Item spawnPingu ;
//    public static Item spawnSeaHag ;
//    public static Item spawnYeti ;
//    public static Item spawnGorilla ;
//    public static Item spawnWeta ;
//    public static Item spawnCactyrant ;
    public static Item goblinMace ;
    public static Item hotKnife ;
    public static Item stopSign ;
    public static Item mace ;
    public static Item fireThing;
    //    public static Item spawnImp;
//    public static Item spawnTarantulaHawk;
    public static Item dimItem;
    public static Item DinoPlacer ;
    public static Item bannana ;
    public static Item tntLauncher ;
    public static Item flightChestPlate;
    public static Item luckyHorshoe;
    public static Item bezoar;
    public static Item cloudInABottle;
    public static Item vitamins;
    public static Item gravityBelt ;
    public static Item panicNecklace;
    public static Item flamePendant;
    public static Item thornPendant;
    public static Item voidCharm;
    public static Item overclockRing;
    public static Item ringFree;
    public static Item forbiddenFruit;
//    public static Item deathWormSpawner;
//    public static Item gorgonSpawner ;
//    public static Item trollSpawner;
//    public static Item cyclopsSpawner;
//    public static Item hippocampusSpawner;
//    public static Item hydraSpawner;
//    public static Item sirenSpawner;
//    public static Item seaSerpentSpawner;

    public static Item clearWand;

    public static Item adamantineBow, amordrineBow, angmallenBow, astralSilverBow, atlarusBow,
            blackSteelBow, brassBow, bronzeBow, carmotBow, celenegilBow, ceruclaseBow, copperBow,
            damascusSteelBow, deepIronBow, desichalkosBow, electrumBow, eximiteBow, haderothBow,
            hepatizonBow, ignatiusBow, inolashiteBow, kalendriteBow, midasiumBow, mithrilBow,
            orichalcumBow, oureclaseBow, platinumBow, prometheumBow, quicksilverBow, sanguiniteBow,
            shadowIronBow, shadowSteelBow, silverBow, steelBow, tartariteBow, vulcaniteBow, vyroxeresBow;


    public static Block lockBlock ;
    public static Block blockTeleporter ;
    public static Block crumblingBedrock ;
    public static Block fracturedBedrock;
    public static Block newTeleporter;
    public static Block depthsTeleporter;
    public static Block TeleporterOverworld;
    public static Block upToVoid;
    public static Block suctionTest;
    public static Block blockDownToInferno;
    public static Block blockUpToDepths;
    public static Block crackedBedrock;
    public static Block blockUpToInferno;
    public static Block downToAbyss;
    public static Block dintedBedrock;
    public static Block glowingFungus ;
    public static Block growthCrystal;
    public static Block GlowingLichen;
    public static Block BlueLightCrystal, PurpleLightCrystal, RedLightCrystal, YellowLightCrystal, GreenLightCrystal;
    public static Block UnstablePortal;
    public static Block timedPortal;



    public static Item itemVoidPowder ;
    public static Item glowingFungalChunk;

    public static Item mummyDrop;
    public static Item spiritDrop;
    public static Item primordialDrop;
    public static Item valkrieDrop;
    public static Item twilightDrop;
    public static Item ikonDrop;
    public static Item sliderDrop;
    public static Item witherDrop;
    public static Item motherDrop;
    public static Item antlionDrop;
    public static Item crushDrop;

    public static Item forbodingSkull;

    public static Item dimensionalSkull;

    public static Item jade_ring,jade_gloves,jade_pendant ;

    public static Item ironwood_gloves;
    public static Item steeleaf_gloves;
    public static Item knightmetal_gloves;
    public static Item fiery_gloves;
    public static Item arctic_gloves;
    public static Item phantom_gloves;
    public static Item yeti_gloves;
    public static Item ironwood_ring;
    public static Item ironwood_pendant;
    public static Item steeleaf_ring;
    public static Item steeleaf_pendant;
    public static Item knightmetal_ring;
    public static Item knightmetal_pendant;
    public static Item fiery_ring;
    public static Item fiery_pendant;
    public static Item phantom_ring;
    public static Item phantom_pendant;

    public static Item bone_ring;
    public static Item bone_gloves;
    public static Item bone_pendant;

    public static Item valonite_ring;
    public static Item valonite_gloves;
    public static Item valonite_pendant;

    public static Item lurker_gloves;

    public static Item syrmorite_ring;
    public static Item syrmorite_gloves;
    public static Item syrmorite_pendant;

    public static Item CyclopsEye;
    public static Item gorgonHead;
    public static Item blindfold;

    public static Item test_cape ;
    public static Item piston_cape ;
    public static Item torn_cape ;
    public static Item regal_cape;
    public static Item mutant_creeper_cape;
    public static Item OneUpCape ;
    public static Item AbstractCape;
    public static Item AlphaCape ;
    public static Item AmethystCape;
    public static Item BakedCape;
    public static Item BambooCape;
    public static Item BarrierCape;
    public static Item BattleCape;
    public static Item BearCape;
    public static Item BeeCape ;
    public static Item BlazeCape;
    public static Item BlocksCape;
    public static Item BloodMoonCape;
    public static Item GildedBlueCape;
    public static Item BowCape;
    public static Item BurntCape;
    public static Item BzombieCape;
    public static Item CakeCape;
    public static Item CandyCape;
    public static Item ExclamationCape;
    public static Item CardCape;
    public static Item CherryCape;
    public static Item ChestCape;
    public static Item ChickenCape ;
    public static Item ChorusCape;
    public static Item CobaltCape;
    public static Item CogCape;
    public static Item CommandCape;
    public static Item CookieCape;
    public static Item CoolCape;
    public static Item CowCape;
    public static Item CrossCape;
    public static Item CrownCape;
    public static Item DarkCape;
    public static Item DawnCape;
    public static Item DiamondPickCape;
    public static Item DiamondSwordCape;
    public static Item DungeonsCape;
    public static Item EmeraldCape;
    public static Item EndCape;
    public static Item EnderCape;
    public static Item EndermanCape;
    public static Item FeatherCape;
    public static Item FireCape;
    public static Item FishCape;
    public static Item FishingCape;
    public static Item FossilCape;
    public static Item FoxCape;
    public static Item FreedomCape, GappleCape, GildedCape,GlowsquidCape,GoldPickCape,GolemCape,GrassCape,Gildedblackcape,GuardianCape,HammerCape,HardcoreCape,HollowCape,HoneycomeCape,HypixelCape,IceCape,JCape,JollyCape,KermitCape,KirbyKape,LlamaCape,MagmaCubeCape,MinecoinCape,MoonCape,MountainCape,NetherPortalCape,NightCape,OldOneCape,OmegaCape,OverworldCape,PandaCape,ParrotCape,PenguinCape,PepeCape,PigCape,PikaCape,PirateCape,PotionCape,Pumpkape,PurpleGuyCape,QuestionCape,RacoonCape,RainCape,RedstoneCape,RoseCape,ScarabCape,SkulkCape,SkullCape,SlimeCape,SlimeyCape,SnowballCape,SnowmanCape,SpiderCape,StinkyCape,StormCape,StrawberryCape,SunsetCape,SusCape,TaoCape,TempleCape,TigerCape,TNTCape,TransformationCape,TwilightCape,WardenCape,WatermelonCape,WitherCape,WitherskullCape,XmassCape,YourCape;
    public static ItemAccessory TrollCape ;
    public static Block blockCyclopsSkull;

    public static Item carmot_gloves;
    public static Item carmot_pendant;
    public static Item carmot_ring;

    public static Item silver_gloves;
    public static Item silver_pendant;
    public static Item silver_ring;

    public static Item deepiron_gloves;
    public static Item deepiron_pendant;
    public static Item deepiron_ring;

    public static Item astralsilver_gloves;
    public static Item astralsilver_pendant;
    public static Item astralsilver_ring;

    public static Item platinum_gloves;
    public static Item platinum_pendant;
    public static Item platinum_ring;

    public static Item oureclase_gloves;
    public static Item oureclase_pendant;
    public static Item oureclase_ring;

    public static Item shadowiron_gloves;
    public static Item shadowiron_pendant;
    public static Item shadowiron_ring;

    public static Item orichalcum_gloves;
    public static Item orichalcum_pendant;
    public static Item orichalcum_ring;

    public static Item ignatius_gloves;
    public static Item ignatius_pendant;
    public static Item ignatius_ring;

    public static Item midasium_gloves;
    public static Item midasium_pendant;
    public static Item midasium_ring;

    public static Item vyroxeres_gloves;
    public static Item vyroxeres_pendant;
    public static Item vyroxeres_ring;

    public static Item ceruclase_gloves;
    public static Item ceruclase_pendant;
    public static Item ceruclase_ring;

    public static Item sanguinite_gloves;
    public static Item sanguinite_pendant;
    public static Item sanguinite_ring;

    public static Item kalendrite_gloves;
    public static Item kalendrite_pendant;
    public static Item kalendrite_ring;

    public static Item copper_gloves;
    public static Item copper_pendant;
    public static Item copper_ring;

    public static Item brass_gloves;
    public static Item brass_pendant;
    public static Item brass_ring;

    public static Item bronze_gloves;
    public static Item bronze_pendant;
    public static Item bronze_ring;

    public static Item electrum_gloves;
    public static Item electrum_pendant;
    public static Item electrum_ring;

    public static Item prometheum_gloves;
    public static Item prometheum_pendant;
    public static Item prometheum_ring;

    public static Item quicksilver_gloves;
    public static Item quicksilver_pendant;
    public static Item quicksilver_ring;

    public static Item steel_gloves;
    public static Item steel_pendant;
    public static Item steel_ring;

    public static Item damascusSteel_gloves;
    public static Item damascusSteel_pendant;
    public static Item damascusSteel_ring;

    public static Item angmallen_gloves;
    public static Item angmallen_pendant;
    public static Item angmallen_ring;

    public static Item hepatizon_gloves;
    public static Item hepatizon_pendant;
    public static Item hepatizon_ring;

    public static Item celenegil_gloves;
    public static Item celenegil_pendant;
    public static Item celenegil_ring;

    public static Item haderoth_gloves;
    public static Item haderoth_pendant;
    public static Item haderoth_ring;

    public static Item eximite_gloves;
    public static Item eximite_pendant;
    public static Item eximite_ring;

    public static Item desichalkos_gloves;
    public static Item desichalkos_pendant;
    public static Item desichalkos_ring;


    public static Item inolashite_gloves;
    public static Item inolashite_pendant;
    public static Item inolashite_ring;

    public static Item amordrine_gloves;
    public static Item amordrine_pendant;
    public static Item amordrine_ring;

    public static Item mithril_gloves;
    public static Item mithril_pendant;
    public static Item mithril_ring;

    public static Item adamantine_gloves;
    public static Item adamantine_pendant;
    public static Item adamantine_ring;

    public static Item atlarus_gloves;
    public static Item atlarus_pendant;
    public static Item atlarus_ring;

    public static Item shadowSteel_gloves;
    public static Item shadowSteel_pendant;
    public static Item shadowSteel_ring;

    public static Item blacksteel_gloves;
    public static Item blacksteel_pendant;
    public static Item blacksteel_ring;

    public static Item tartarite_gloves;
    public static Item tartarite_pendant;
    public static Item tartarite_ring;

    public static Item vulcanite_gloves;
    public static Item vulcanite_pendant;
    public static Item vulcanite_ring;


    public static Item obsidianSkull;
    public static Item sunGlasses;
    public static Item crossNecklace;
    public static Item balloon;

    public static Item itemCyclopsSkull;

    public static Item deathworm_yellow_helmet;
    public static Item deathworm_yellow_chestplate;
    public static Item deathworm_yellow_leggings;
    public static Item deathworm_yellow_boots;

    public static Item deathworm_white_helmet;
    public static Item deathworm_white_chestplate;
    public static Item deathworm_white_leggings;
    public static Item deathworm_white_boots;

    public static Item deathworm_red_helmet;
    public static Item deathworm_red_chestplate;
    public static Item deathworm_red_leggings;
    public static Item deathworm_red_boots;

    public static Item swampEffigy;
    public static Item twilightStar;
    public static Item demonicOffering;

    public static Item camara;


    public static Block RandomStatue;

    public static Block smokeVent;

    public static ShieldType typeCopper;
    public static ItemShield  shieldCopper;
    public static ShieldType typePrometheum;
    public static ItemShield  shieldPrometheum;
    public static ShieldType typeBrass;
    public static ItemShield  shieldBrass;
    public static ShieldType typeBronze;
    public static ItemShield  shieldBronze;
    public static ShieldType typeHepatizon;
    public static ItemShield  shieldHepatizon;
    public static ShieldType typeSilver;
    public static ItemShield  shieldSilver;
    public static ShieldType typeMidasium;
    public static ItemShield  shieldMidasium;
    public static ShieldType typeElectrum;
    public static ItemShield  shieldElectrum;
    public static ShieldType typeAngmallen;
    public static ItemShield  shieldAngmallen;
    public static ShieldType typeDamascussteel;
    public static ItemShield  shieldDamascussteel;
    public static ShieldType typeSteel;
    public static ItemShield  shieldSteel;
    public static ShieldType typeIgnatius;
    public static ItemShield  shieldIgnatius;
    public static ShieldType typeDeepiron;
    public static ItemShield  shieldDeepiron;
    public static ShieldType typeAstralsilver;
    public static ItemShield  shieldAstralsilver;
    public static ShieldType typeCarmot;
    public static ItemShield  shieldCarmot;
    public static ShieldType typePlatinum;
    public static ItemShield  shieldPlatinum;
    public static ShieldType typeBlacksteel;
    public static ItemShield  shieldBlacksteel;
    public static ShieldType typeShadowiron;
    public static ItemShield  shieldShadowiron;
    public static ShieldType typeOureclase;
    public static ItemShield  shieldOureclase;
    public static ShieldType typeCeruclase;
    public static ItemShield  shieldCeruclase;
    public static ShieldType typeShadowsteel;
    public static ItemShield  shieldShadowsteel;
    public static ShieldType typeOrichalcum;
    public static ItemShield  shieldOrichalcum;
    public static ShieldType typeVyroxeres;
    public static ItemShield  shieldVyroxeres;
    public static ShieldType typeVulcanite;
    public static ItemShield  shieldVulcanite;
    public static ShieldType typeMithril;
    public static ItemShield  shieldMithril;
    public static ShieldType typeEximite;
    public static ItemShield  shieldEximite;
    public static ShieldType typeKalendrite;
    public static ItemShield  shieldKalendrite;
    public static ShieldType typeQuicksilver;
    public static ItemShield  shieldQuicksilver;
    public static ShieldType typeHaderoth;
    public static ItemShield  shieldHaderoth;
    public static ShieldType typeAmordrine;
    public static ItemShield  shieldAmordrine;
    public static ShieldType typeDesichalkos;
    public static ItemShield  shieldDesichalkos;
    public static ShieldType typeInolashite;
    public static ItemShield  shieldInolashite;
    public static ShieldType typeAdamantine;
    public static ItemShield  shieldAdamantine;
    public static ShieldType typeAtlarus;
    public static ItemShield  shieldAtlarus;
    public static ShieldType typeCelenegil;
    public static ItemShield  shieldCelenegil;
    public static ShieldType typeSanguinite;
    public static ItemShield  shieldSanguinite;
    public static ShieldType typeTartarite;
    public static ItemShield  shieldTartarite;

    public static ShieldType typeChainmail;
    public static ItemShield  shieldChainmail;
    public static ShieldType typeDragonscale;
    public static ItemShield  shieldDragonscale;
    public static ShieldType typeExoskeleton;
    public static ItemShield  shieldExoskeleton;
    public static ShieldType typeJade;
    public static ItemShield  shieldJade;
    public static ShieldType typeReinforcedexo;
    public static ItemShield  shieldReinforcedexo;
    public static ShieldType typeBone;
    public static ItemShield  shieldBone;
//    public static ShieldType typeSyrmorite;
//    public static ItemShield  shieldSyrmorite;
//    public static ShieldType typeValonite;
//    public static ItemShield  shieldValonite;
    public static ShieldType typeEfrine;
    public static ItemShield  shieldEfrine;
    public static ShieldType typeNetherite;
    public static ItemShield  shieldNetherite;
    public static ShieldType typeZanite;
    public static ItemShield  shieldZanite;
    public static ShieldType typeArkenium;
    public static ItemShield  shieldArkenium;
    public static ShieldType typeGravitite;
    public static ItemShield  shieldGravitite;
    public static ShieldType typeNeptune;
    public static ItemShield  shieldNeptune;
    public static ShieldType typePhoenix;
    public static ItemShield  shieldPhoenix;
    public static ShieldType typeObsidian;
    public static ItemShield  shieldObsidian;
    public static ShieldType typeContinuum;
    public static ItemShield  shieldContinuum;
    public static ShieldType typeValkyrie;
    public static ItemShield  shieldValkyrie;
    public static ShieldType typeElysian;
    public static ItemShield  shieldElysian;
    public static ShieldType typeDivineral;
    public static ItemShield  shieldDivineral;
    public static ShieldType typeIronwood;
    public static ItemShield  shieldIronwood;
    public static ShieldType typeNagascale;
    public static ItemShield  shieldNagascale;
    public static ShieldType typeYeti;
    public static ItemShield  shieldYeti;
    public static ShieldType typeKnightly;
    public static ItemShield  shieldKnightly;
    public static ShieldType typeFiery;
    public static ItemShield  shieldFiery;
    public static ShieldType typeTfdragon;
    public static ItemShield  shieldTfdragon;

    public static SimpleNetworkWrapper packetHandler;

    @SidedProxy(clientSide = "com.example.examplemod.proxy.ClientProxy", serverSide = "com.example.examplemod.proxy.CommonProxy")
    public static CommonProxy proxy;

    //public static final Logger logger = LogManager.getLogger("ExampleMod");
    public static final int howCoolAmI = Integer.MAX_VALUE;

    @EventHandler
    public void load(FMLInitializationEvent event) {
        proxy.registerRenderers();
    }



    @EventHandler
    public void serverLoad(FMLServerStartingEvent event) {
        // NO-OP
    }

    @EventHandler
    public void serverAboutToStart(FMLServerAboutToStartEvent event) {
        com.example.examplemod.World.PitWorldGenGuard.install();
    }

    @EventHandler
    public void serverStopped(FMLServerStoppedEvent event) {
        VentPortals.serverStopped();
    }

    @EventHandler
    public void preInit(FMLPreInitializationEvent event) {

        config = new Configuration(event.getSuggestedConfigurationFile());
        VentPortals.loadConfig(config);
        PortalGadget.loadConfig(config);
        com.example.examplemod.World.PitWorldGenGuard.loadConfig(config);

        System.out.println("\n                                                                                                                                                  \n" +
                "                                                                                                                                                  \n" +
                "                                                                                                                                                  \n" +
                "                                                                                                                                                  \n" +
                "                                                                     .......                                                                      \n" +
                "                                                             ...:::::::::::::::::..                                                               \n" +
                "                                                          .:::::::...........::::::::..                                                           \n" +
                "                                                       .:::::......................:::::.                                                         \n" +
                "                                                     .::::............................:::::                                                       \n" +
                "                                                    ::::.................................:::.                                                     \n" +
                "                                                  .:::..............................  .. .::::                                                    \n" +
                "                                                 .:::......................                .:::                                                   \n" +
                "                                         ......:::::..................                  .   .:::                                                  \n" +
                "                                    ..:::::::::::::...............      .                 .  .::.                                                 \n" +
                "                                 .:::::::......:::.............                              .:::.....                                            \n" +
                "                              .:::::..........:::............       .  .               ....:::::::::::::::.                                       \n" +
                "                            .::::.........................                      . .  ..::::::...........::::::.                                   \n" +
                "                           .:::..........................                          ..::::..               ..:::::                                 \n" +
                "                          ::::.........................   .                     ...::::.  . ..       .       ..::::.                              \n" +
                "                         :::..........................                          .::::.                .  .      .::::                             \n" +
                "                        .::..........................  ..  ..   .  .:=++=:.     ..:.  .        .    .  .    ..   ..:::.                           \n" +
                "                       .:::............         ....          . .#@@@#****#*.       .            :*****=.          .:::.                          \n" +
                "                       :::............  .             .       .%@@*.          ..  .   .         .*++**%@@@+. .  .. ..:::                          \n" +
                "                      .::............       . ..    .    .   :@@@:       .                     .        *@@@-     .  .::.                         \n" +
                "                      :::............   ..       . . ... ... *@%    .                                 .  .%@@=    .  .::.                         \n" +
                "                      :::............     .:::::::..............      .                               .   .#@@:    . .:::                         \n" +
                "                      :::............  .  ..::::::::::.............   .                                  . .=- ..    .:::                         \n" +
                "                      :::............   .       ...::::::..........                                     .         .  .:::                         \n" +
                "                      .::............      .         ..:::::........  .*@@+      .. .           .  .  .   .   .      .::.                         \n" +
                "                       :::............                  ..::::........@@@@@-...:::::  .                -@@*.    .    .::.                         \n" +
                "                       .:::...........  .           .     ..::::.....=@@@@@@::::::..                  =@@@@% .    . .:::                          \n" +
                "                        .:::..........                 .    .::::....%@@@@@@....     ..              .@@@@@@.      ..::.                          \n" +
                "                         .:::..........   .                .  .:::.::%@@@@@%            ..  .::::::::-@@@@@@:  .  ..:::                           \n" +
                "                          .:::..........                     . .:::::%@@@@@-   .             ::::::::=@@@@@@:.     :::.                           \n" +
                "                           :::::.........                    ..::::...@@@@%  .             .         .@@@@@@:::.  :::.            .               \n" +
                "                          ::::::::........                . .::::.    :%%*                  .   .    .%@@@@::::::.:::           -@@*              \n" +
                "                         :::...::::........          .  . ..:::....:::..   ..   .  .  .               .*@%.  ..:::::           %@@@*              \n" +
                "                        .::.............           .     .:::=#@@@@@@@@@@@%+.                                  .:::           @@@@@:              \n" +
                "                       .:::..........              .   ..:=%@@%%%%%%%%%%%%%@@@=.    .  .              .    .    .:::         @@@@+                \n" +
                "                       :::........                   . :-@@@%%%%%%%%%%%%%%%%%%@@-                       .     .  :::.         @@%                 \n" +
                "                      .::........                    .:*@#+=+**#%%%%%%%%%%%%%%%@@*..  .                          .:::         *@@                 \n" +
                "                      :::.......   .                 .*@*========+#%%%%%%%%%%%%%%@+ .                            .:::         #@%                 \n" +
                "                     :::.......  .                 . *@#+==========+%%%%%%%%%%%%%@@.  .                       .  .:::         @@-                 \n" +
                "                     :::.......  .                   .=*%@@@%*+=====+#%%%%%%%%%%%%@*                             .:::        %@*                  \n" +
                "                     :::........   .                       .-*#@@@%#+*%%%%%%%%%%%%@@ .                         . .:::       @@=                   \n" +
                "                     :::.........                                .:+*%@@@@@%%%%%%%@%                         .   .:::     *@#                     \n" +
                "                     :::..........  .                         .        ..=*%@@@@@%@=  .                          .::.  =%@*                       \n" +
                "                     :::............                        .     .  .       ..=*#@.                            .:::+%*=                          \n" +
                "                     :::..................................                              .  .                 .  .:::                              \n" +
                "                     .:::.................................                                    .                .:::                               \n" +
                "                      .:::.................................                            ..:. .                ..:::.                               \n" +
                "                       .:::........%*......................                            .:::.  .              .:::.                                \n" +
                "                        .::::......@*......................  .  .               .  .   .:::.  .    .  ..   ..:::.                                 \n" +
                "                          .:::::..:@*................::::...   .                       .:::          .   ..::::                                   \n" +
                "                            .:::::=@#............:::::::.....   .                 .   ..::.  .    ......:::::.                                    \n" +
                "                                ..=@%::::::::::::::::.........                   .    ..:::::::::::::::::..                                       \n" +
                "                                  :@#  ..........::::..........        .    .  .   .. .::::::::::::...                                            \n" +
                "                                  -@*             .::::......... .  ..   .           .:::                                                         \n" +
                "                                  =@*               .:::::.......          . .  . ..::::                                                          \n" +
                "                                  +@#                  .::::::::.....    .   ....:::::.                                                           \n" +
                "                                  *@#                      ::::::::::::::::::::::::.                                                              \n" +
                "                                :%@@@#                     %@@   ........:...:+-                                                                  \n" +
                "                               %@@@@@@@:                   %@@               *@*                                                                  \n" +
                "                               @@@@@@@@=                   %@@               %@*                                                                  \n" +
                "                               *@@@@@@@.                   @@@               @@*                                                                  \n" +
                "                                 *%%%=                     @@@              :@@*                                                                  \n" +
                "                                                          :@@@              :@@*                                                                  \n" +
                "                                                          -@@@              -@@*                                                                  \n" +
                "                                                          *@@@              =@@*                                                                  \n" +
                "                                                          *@@@              =@@#                                                                  \n" +
                "                                                          #@@@              +@@#                                                                  \n" +
                "                                               :*%@@@@@@%#@@@%              *@@@#%@@@@@@@*:                                                       \n" +
                "                                             =@@@@@@@@@@@@@@@%             .%@@@@@@@@@@@@@@@=                                                     \n" +
                "                                    ..:::::-@@@@@@@@@@@@@@@@@@:::::::::::::-@@@@@@@@@@@@@@@@@@:::::::::::::...                                    \n" +
                "                            :::::::::::::::%@@@@@@@@@@@@@@@@@@:::::::::::::=@@@@@@@@@@@@@@@@@@+::::::::::::::::::::::.                            \n" +
                "                                   ..:::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::::...                                   \n" +
                "                                                                  .. .. .. .  .                                                                   \n" +
                "                                                                                                                                                  \n" +
                "                                                                                                                                                  \n" +
                "                                                                                                                                                  ");

        GameRegistry.registerWorldGenerator(new WorldGenIceandFire(),0);
        cpw.mods.fml.common.registry.EntityRegistry.registerModEntity(
                com.example.examplemod.entities.EntityDragonArrow.class,
                "EntityDragonArrow", 210, instance, 64, 10, true);
        GameRegistry.registerWorldGenerator(new WorldGenBedrockVent(), 0);
        GameRegistry.registerWorldGenerator(new WorldGenRoofVent(), 0);
        GameRegistry.registerWorldGenerator(new WorldGenPitTower(), 0);


        BaubleExpandedSlots.tryAssignSlotsUpToMinimum(BaubleExpandedSlots.wingsType, 1);
        BaubleExpandedSlots.tryAssignSlotsUpToMinimum(BaubleExpandedSlots.charmType, 1);

        proxy.registerRenderers();
        proxy.registerEntities();

//        RandomStatue = (new BlockStatue()).setHardness(2.0F).setStepSound(Block.soundTypeStone).setBlockName("randomStatue").setBlockTextureName("statue").setCreativeTab(tabExampleMod);
//        GameRegistry.registerBlock(RandomStatue, RandomStatue.class, "RandomStatue", new Object[]{0});


        // ── Cheese Caves (armor tiers 8+) ──
        // copper — tier 8, 1.25s block, 44 durability
        typeCopper = new ShieldType("copper", 0.04000F, 0.05F, 44, 14, 0xFFFFFF)
                .setRepair(new ItemStack(itemCopper), ShieldType.IDSensible.INSTANCE);
        shieldCopper = new ItemShield(typeCopper);
        // prometheum — tier 9, 1.50s block, 48 durability
        typePrometheum = new ShieldType("prometheum", 0.03333F, 0.05F, 48, 13, 0xFFFFFF)
                .setRepair(new ItemStack(itemPrometheum), ShieldType.IDSensible.INSTANCE);
        shieldPrometheum = new ItemShield(typePrometheum);
        // brass — tier 10, 1.75s block, 52 durability
        typeBrass = new ShieldType("brass", 0.02857F, 0.05F, 52, 12, 0xFFFFFF)
                .setRepair(new ItemStack(itemBrass), ShieldType.IDSensible.INSTANCE);
        shieldBrass = new ItemShield(typeBrass);
        // bronze — tier 11, 2.00s block, 56 durability
        typeBronze = new ShieldType("bronze", 0.02500F, 0.05F, 56, 11, 0xFFFFFF)
                .setRepair(new ItemStack(itemBronze), ShieldType.IDSensible.INSTANCE);
        shieldBronze = new ItemShield(typeBronze);
        // hepatizon — tier 12, 2.17s block, 67 durability
        typeHepatizon = new ShieldType("hepatizon", 0.02308F, 0.05F, 67, 10, 0xFFFFFF)
                .setRepair(new ItemStack(itemHepatizon), ShieldType.IDSensible.INSTANCE);
        shieldHepatizon = new ItemShield(typeHepatizon);

        // ── Greg Caverns / mid-early (armor tiers 14+) ──
        // silver — tier 14, 2.50s block, 88 durability
        typeSilver = new ShieldType("silver", 0.02000F, 0.05F, 88, 9, 0xFFFFFF)
                .setRepair(new ItemStack(itemSilver), ShieldType.IDSensible.INSTANCE);
        shieldSilver = new ItemShield(typeSilver);
        // midasium — tier 15, 2.67s block, 99 durability
        typeMidasium = new ShieldType("midasium", 0.01875F, 0.05F, 99, 9, 0xFFFFFF)
                .setRepair(new ItemStack(itemMidasium), ShieldType.IDSensible.INSTANCE);
        shieldMidasium = new ItemShield(typeMidasium);
        // electrum — tier 16, 2.83s block, 109 durability
        typeElectrum = new ShieldType("electrum", 0.01765F, 0.05F, 109, 9, 0xFFFFFF)
                .setRepair(new ItemStack(itemElectrum), ShieldType.IDSensible.INSTANCE);
        shieldElectrum = new ItemShield(typeElectrum);
        // angmallen — tier 18, 3.12s block, 129 durability
        typeAngmallen = new ShieldType("angmallen", 0.01600F, 0.05F, 129, 9, 0xFFFFFF)
                .setRepair(new ItemStack(itemAngmallen), ShieldType.IDSensible.INSTANCE);
        shieldAngmallen = new ItemShield(typeAngmallen);
        // damascussteel — tier 19, 3.25s block, 138 durability
        typeDamascussteel = new ShieldType("damascussteel", 0.01538F, 0.05F, 138, 9, 0xFFFFFF)
                .setRepair(new ItemStack(itemDamascusSteel), ShieldType.IDSensible.INSTANCE);
        shieldDamascussteel = new ItemShield(typeDamascussteel);
        // steel — tier 20, 3.38s block, 147 durability
        typeSteel = new ShieldType("steel", 0.01481F, 0.05F, 147, 8, 0xFFFFFF)
                .setRepair(new ItemStack(itemSteel), ShieldType.IDSensible.INSTANCE);
        shieldSteel = new ItemShield(typeSteel);

        // ── Worley Depths (armor tiers 24+) ──
        // ignatius — tier 24, 3.88s block, 183 durability
        typeIgnatius = new ShieldType("ignatius", 0.01290F, 0.05F, 183, 8, 0xFFFFFF)
                .setRepair(new ItemStack(itemIgnatius), ShieldType.IDSensible.INSTANCE);
        shieldIgnatius = new ItemShield(typeIgnatius);
        // deepiron — tier 25, 4.00s block, 192 durability
        typeDeepiron = new ShieldType("deepiron", 0.01250F, 0.05F, 192, 8, 0xFFFFFF)
                .setRepair(new ItemStack(itemDeepIron), ShieldType.IDSensible.INSTANCE);
        shieldDeepiron = new ItemShield(typeDeepiron);
        // astralsilver — tier 26, 4.12s block, 200 durability
        typeAstralsilver = new ShieldType("astralsilver", 0.01212F, 0.05F, 200, 8, 0xFFFFFF)
                .setRepair(new ItemStack(itemAstralSilver), ShieldType.IDSensible.INSTANCE);
        shieldAstralsilver = new ItemShield(typeAstralsilver);
        // carmot — tier 27, 4.25s block, 209 durability
        typeCarmot = new ShieldType("carmot", 0.01176F, 0.05F, 209, 8, 0xFFFFFF)
                .setRepair(new ItemStack(itemCarmot), ShieldType.IDSensible.INSTANCE);
        shieldCarmot = new ItemShield(typeCarmot);
        // platinum — tier 28, 4.38s block, 218 durability
        typePlatinum = new ShieldType("platinum", 0.01143F, 0.05F, 218, 8, 0xFFFFFF)
                .setRepair(new ItemStack(itemPlatinum), ShieldType.IDSensible.INSTANCE);
        shieldPlatinum = new ItemShield(typePlatinum);
        // blacksteel — tier 29, 4.50s block, 227 durability
        typeBlacksteel = new ShieldType("blacksteel", 0.01111F, 0.05F, 227, 8, 0xFFFFFF)
                .setRepair(new ItemStack(itemBlacksteel), ShieldType.IDSensible.INSTANCE);
        shieldBlacksteel = new ItemShield(typeBlacksteel);

        // ── Better Inferno / Nether (armor tiers 34+) ──
        // shadowiron — tier 34, 5.12s block, 273 durability
        typeShadowiron = new ShieldType("shadowiron", 0.00976F, 0.05F, 273, 9, 0xFFFFFF)
                .setRepair(new ItemStack(itemShadowIron), ShieldType.IDSensible.INSTANCE);
        shieldShadowiron = new ItemShield(typeShadowiron);
        // oureclase — tier 35, 5.24s block, 283 durability
        typeOureclase = new ShieldType("oureclase", 0.00954F, 0.05F, 283, 9, 0xFFFFFF)
                .setRepair(new ItemStack(itemOureclase), ShieldType.IDSensible.INSTANCE);
        shieldOureclase = new ItemShield(typeOureclase);
        // ceruclase — tier 36, 5.36s block, 294 durability
        typeCeruclase = new ShieldType("ceruclase", 0.00932F, 0.05F, 294, 9, 0xFFFFFF)
                .setRepair(new ItemStack(itemCeruclase), ShieldType.IDSensible.INSTANCE);
        shieldCeruclase = new ItemShield(typeCeruclase);
        // shadowsteel — tier 37, 5.48s block, 304 durability
        typeShadowsteel = new ShieldType("shadowsteel", 0.00912F, 0.05F, 304, 8, 0xFFFFFF)
                .setRepair(new ItemStack(itemShadowSteel), ShieldType.IDSensible.INSTANCE);
        shieldShadowsteel = new ItemShield(typeShadowsteel);
        // orichalcum — tier 38, 5.61s block, 314 durability
        typeOrichalcum = new ShieldType("orichalcum", 0.00892F, 0.05F, 314, 8, 0xFFFFFF)
                .setRepair(new ItemStack(itemOrichalcum), ShieldType.IDSensible.INSTANCE);
        shieldOrichalcum = new ItemShield(typeOrichalcum);
        // vyroxeres — tier 39, 5.73s block, 324 durability
        typeVyroxeres = new ShieldType("vyroxeres", 0.00873F, 0.05F, 324, 8, 0xFFFFFF)
                .setRepair(new ItemStack(itemVyroxeres), ShieldType.IDSensible.INSTANCE);
        shieldVyroxeres = new ItemShield(typeVyroxeres);
        // vulcanite — tier 40, 5.85s block, 334 durability
        typeVulcanite = new ShieldType("vulcanite", 0.00855F, 0.05F, 334, 8, 0xFFFFFF)
                .setRepair(new ItemStack(itemVulcanite), ShieldType.IDSensible.INSTANCE);
        shieldVulcanite = new ItemShield(typeVulcanite);
        // mithril — tier 43, 6.21s block, 365 durability
        typeMithril = new ShieldType("mithril", 0.00805F, 0.05F, 365, 8, 0xFFFFFF)
                .setRepair(new ItemStack(itemMithril), ShieldType.IDSensible.INSTANCE);
        shieldMithril = new ItemShield(typeMithril);
        // eximite — tier 44, 6.33s block, 375 durability
        typeEximite = new ShieldType("eximite", 0.00789F, 0.05F, 375, 8, 0xFFFFFF)
                .setRepair(new ItemStack(itemEximite), ShieldType.IDSensible.INSTANCE);
        shieldEximite = new ItemShield(typeEximite);
        // kalendrite — tier 45, 6.45s block, 386 durability
        typeKalendrite = new ShieldType("kalendrite", 0.00775F, 0.05F, 386, 8, 0xFFFFFF)
                .setRepair(new ItemStack(itemKalendrite), ShieldType.IDSensible.INSTANCE);
        shieldKalendrite = new ItemShield(typeKalendrite);
        // quicksilver — tier 46, 6.58s block, 396 durability
        typeQuicksilver = new ShieldType("quicksilver", 0.00760F, 0.05F, 396, 8, 0xFFFFFF)
                .setRepair(new ItemStack(itemQuicksilver), ShieldType.IDSensible.INSTANCE);
        shieldQuicksilver = new ItemShield(typeQuicksilver);
        // haderoth — tier 47, 6.70s block, 406 durability
        typeHaderoth = new ShieldType("haderoth", 0.00747F, 0.05F, 406, 8, 0xFFFFFF)
                .setRepair(new ItemStack(itemHaderoth), ShieldType.IDSensible.INSTANCE);
        shieldHaderoth = new ItemShield(typeHaderoth);
        // amordrine — tier 48, 6.82s block, 416 durability
        typeAmordrine = new ShieldType("amordrine", 0.00733F, 0.05F, 416, 8, 0xFFFFFF)
                .setRepair(new ItemStack(itemAmordrine), ShieldType.IDSensible.INSTANCE);
        shieldAmordrine = new ItemShield(typeAmordrine);
        // desichalkos — tier 49, 6.94s block, 426 durability
        typeDesichalkos = new ShieldType("desichalkos", 0.00721F, 0.05F, 426, 8, 0xFFFFFF)
                .setRepair(new ItemStack(itemdesichalkos), ShieldType.IDSensible.INSTANCE);
        shieldDesichalkos = new ItemShield(typeDesichalkos);
        // inolashite — tier 50, 7.06s block, 437 durability
        typeInolashite = new ShieldType("inolashite", 0.00708F, 0.05F, 437, 8, 0xFFFFFF)
                .setRepair(new ItemStack(itemInolashite), ShieldType.IDSensible.INSTANCE);
        shieldInolashite = new ItemShield(typeInolashite);

        // ── Abyss / Pit (armor tiers 61+) ──
        // adamantine — tier 61, 8.39s block, 549 durability
        typeAdamantine = new ShieldType("adamantine", 0.00596F, 0.05F, 549, 7, 0xFFFFFF)
                .setRepair(new ItemStack(itemAdamantine), ShieldType.IDSensible.INSTANCE);
        shieldAdamantine = new ItemShield(typeAdamantine);
        // atlarus — tier 62, 8.52s block, 559 durability
        typeAtlarus = new ShieldType("atlarus", 0.00587F, 0.05F, 559, 7, 0xFFFFFF)
                .setRepair(new ItemStack(itemAtlarus), ShieldType.IDSensible.INSTANCE);
        shieldAtlarus = new ItemShield(typeAtlarus);
        // celenegil — tier 63, 8.64s block, 569 durability
        typeCelenegil = new ShieldType("celenegil", 0.00579F, 0.05F, 569, 7, 0xFFFFFF)
                .setRepair(new ItemStack(itemCelenegil), ShieldType.IDSensible.INSTANCE);
        shieldCelenegil = new ItemShield(typeCelenegil);
        // sanguinite — tier 64, 8.76s block, 580 durability
        typeSanguinite = new ShieldType("sanguinite", 0.00571F, 0.05F, 580, 7, 0xFFFFFF)
                .setRepair(new ItemStack(itemSanguinite), ShieldType.IDSensible.INSTANCE);
        shieldSanguinite = new ItemShield(typeSanguinite);
        // tartarite — tier 66, 9.00s block, 600 durability
        typeTartarite = new ShieldType("tartarite", 0.00556F, 0.05F, 600, 7, 0xFFFFFF)
                .setRepair(new ItemStack(itemTartarite), ShieldType.IDSensible.INSTANCE);
        shieldTartarite = new ItemShield(typeTartarite);



        // ── Greg Caverns / mid-early ──
        // exoskeleton — tier 21, 3.50s block, 156 durability
//        typeExoskeleton = new ShieldType("exoskeleton", 0.01429F, 0.05F, 156, 9, 0xFFFFFF)
//                .setRepair(new ItemStack(Items.iron_ingot), ShieldType.IDSensible.INSTANCE); // TODO: repair material
//        shieldExoskeleton = new ItemShield(typeExoskeleton);
//        addShieldRecipe(shieldExoskeleton, Items.iron_ingot); // TODO: recipe material

        // ── Worley Depths / Betweenlands ──
        // jade — tier 22, 3.62s block, 165 durability
        typeJade = new ShieldType("jade", 0.01379F, 0.05F, 165, 9, 0xFFFFFF)
                .setRepair(new ItemStack(ExampleMod.itemJade), ShieldType.IDSensible.INSTANCE); // TODO: repair material
        shieldJade = new ItemShield(typeJade);
        // reinforcedexo — tier 23, 3.75s block, 174 durability
//        typeReinforcedexo = new ShieldType("reinforcedexo", 0.01333F, 0.05F, 174, 9, 0xFFFFFF)
//                .setRepair(new ItemStack(Items.iron_ingot), ShieldType.IDSensible.INSTANCE); // TODO: repair material
//        shieldReinforcedexo = new ItemShield(typeReinforcedexo);
//        addShieldRecipe(shieldReinforcedexo, Items.iron_ingot); // TODO: recipe material
        // bone — tier 30, 4.62s block, 236 durability
        typeBone = new ShieldType("bone", 0.01081F, 0.05F, 236, 8, 0xFFFFFF)
                .setRepair(new ItemStack(Items.iron_ingot), ShieldType.IDSensible.INSTANCE); // TODO: repair material
        shieldBone = new ItemShield(typeBone);

//        // ── Better Inferno / Nether ──
//        // syrmorite — tier 31, 4.75s block, 245 durability
//        typeSyrmorite = new ShieldType("syrmorite", 0.01053F, 0.05F, 245, 8, 0xFFFFFF)
//                .setRepair(new ItemStack(Items.iron_ingot), ShieldType.IDSensible.INSTANCE);
//        shieldSyrmorite = new ItemShield(typeSyrmorite);
//        // valonite — tier 32, 4.88s block, 254 durability
//        typeValonite = new ShieldType("valonite", 0.01026F, 0.05F, 254, 8, 0xFFFFFF)
//                .setRepair(new ItemStack(Items.iron_ingot), ShieldType.IDSensible.INSTANCE);
//        shieldValonite = new ItemShield(typeValonite);
//        // efrine — tier 41, 5.97s block, 345 durability
        typeEfrine = new ShieldType("efrine", 0.00838F, 0.05F, 345, 8, 0xFFFFFF)
                .setRepair(new ItemStack(Items.iron_ingot), ShieldType.IDSensible.INSTANCE); // TODO: repair material
        shieldEfrine = new ItemShield(typeEfrine);
        // netherite — tier 42, 6.09s block, 355 durability
        typeNetherite = new ShieldType("netherite", 0.00821F, 0.05F, 355, 8, 0xFFFFFF)
                .setRepair(new ItemStack(Items.iron_ingot), ShieldType.IDSensible.INSTANCE); // TODO: repair material
        shieldNetherite = new ItemShield(typeNetherite);
        // zanite — tier 51, 7.18s block, 447 durability
        typeZanite = new ShieldType("zanite", 0.00696F, 0.05F, 447, 8, 0xFFFFFF)
                .setRepair(new ItemStack(Items.iron_ingot), ShieldType.IDSensible.INSTANCE); // TODO: repair material
        shieldZanite = new ItemShield(typeZanite);

        // ── Aether ──
        // arkenium — tier 52, 7.30s block, 457 durability
        typeArkenium = new ShieldType("arkenium", 0.00685F, 0.05F, 457, 8, 0xFFFFFF)
                .setRepair(new ItemStack(Items.iron_ingot), ShieldType.IDSensible.INSTANCE); // TODO: repair material
        shieldArkenium = new ItemShield(typeArkenium);
        // gravitite — tier 53, 7.42s block, 467 durability
        typeGravitite = new ShieldType("gravitite", 0.00673F, 0.05F, 467, 8, 0xFFFFFF)
                .setRepair(new ItemStack(Items.iron_ingot), ShieldType.IDSensible.INSTANCE); // TODO: repair material
        shieldGravitite = new ItemShield(typeGravitite);
        // neptune — tier 54, 7.55s block, 477 durability
          typeContinuum = new ShieldType("continuum", 0.00632F, 0.05F, 508, 8, 0xFFFFFF)
                .setRepair(new ItemStack(Items.iron_ingot), ShieldType.IDSensible.INSTANCE); // TODO: repair material
        shieldContinuum = new ItemShield(typeContinuum);
           // divineral — tier 60, 8.27s block, 539 durability
        typeDivineral = new ShieldType("divineral", 0.00604F, 0.05F, 539, 8, 0xFFFFFF)
                .setRepair(new ItemStack(Items.iron_ingot), ShieldType.IDSensible.INSTANCE); // TODO: repair material
        shieldDivineral = new ItemShield(typeDivineral);
        // ironwood — tier 67, 9.17s block, 617 durability
        typeIronwood = new ShieldType("ironwood", 0.00545F, 0.05F, 617, 7, 0xFFFFFF)
                .setRepair(new ItemStack(Items.iron_ingot), ShieldType.IDSensible.INSTANCE); // TODO: repair material
        shieldIronwood = new ItemShield(typeIronwood);

        // ── Twilight Forest ──
        // nagascale — tier 69, 9.50s block, 650 durability
        typeNagascale = new ShieldType("nagascale", 0.00526F, 0.05F, 650, 7, 0xFFFFFF)
                .setRepair(new ItemStack(Items.iron_ingot), ShieldType.IDSensible.INSTANCE); // TODO: repair material
        shieldNagascale = new ItemShield(typeNagascale);
        // yeti — tier 70, 9.67s block, 667 durability
        typeYeti = new ShieldType("yeti", 0.00517F, 0.05F, 667, 7, 0xFFFFFF)
                .setRepair(new ItemStack(Items.iron_ingot), ShieldType.IDSensible.INSTANCE); // TODO: repair material
        shieldYeti = new ItemShield(typeYeti);
        // knightly — tier 71, 9.83s block, 683 durability
        typeKnightly = new ShieldType("knightly", 0.00508F, 0.05F, 683, 7, 0xFFFFFF)
                .setRepair(new ItemStack(Items.iron_ingot), ShieldType.IDSensible.INSTANCE); // TODO: repair material
        shieldKnightly = new ItemShield(typeKnightly);
        // fiery — tier 73, 10.17s block, 717 durability
        typeFiery = new ShieldType("fiery", 0.00492F, 0.05F, 717, 7, 0xFFFFFF)
                .setRepair(new ItemStack(Items.iron_ingot), ShieldType.IDSensible.INSTANCE); // TODO: repair material
        shieldFiery = new ItemShield(typeFiery);


        magmaBlock = GameRegistry.findBlock("etfuturum", "magma");
        boneBlock = GameRegistry.findBlock("etfuturum", "bone");
        Amethyst = GameRegistry.findBlock("etfuturum","amethyst_block");
        itemMutton = GameRegistry.findItem("etfuturum", "mutton_raw");
        itemCookedMutton = GameRegistry.findItem("etfuturum", "mutton_cooked");
        rabbit = GameRegistry.findItem("etfuturum", "rabbit_raw");
        rabbitStew = GameRegistry.findItem("etfuturum", "rabbit_stew");

        prismarineCrystal = GameRegistry.findItem("etfuturum","prismarine_crystals");
        prismarineShard = GameRegistry.findItem("etfuturum", "prismarine_shard");


        itemJade = GameRegistry.findItem("erebus","materials");
        itemCopper = GameRegistry.findItem("Metallurgy", "copper.ingot");
        itemdesichalkos = GameRegistry.findItem("Metallurgy", "desichalkos.ingot");
        itemBrass = GameRegistry.findItem("Metallurgy", "brass.ingot");
        itemDeepIron = GameRegistry.findItem("Metallurgy", "deep.iron.ingot");
        itemBronze = GameRegistry.findItem("Metallurgy", "bronze.ingot");
        itemElectrum = GameRegistry.findItem("Metallurgy", "electrum.ingot");
        itemPrometheum = GameRegistry.findItem("Metallurgy", "prometheum.ingot");
        itemQuicksilver = GameRegistry.findItem("Metallurgy", "quicksilver.ingot");
        itemHaderoth = GameRegistry.findItem("Metallurgy", "haderoth.ingot");
        itemSteel = GameRegistry.findItem("Metallurgy", "steel.ingot");
        itemSilver = GameRegistry.findItem("Metallurgy", "silver.ingot");
        itemDamascusSteel = GameRegistry.findItem("Metallurgy", "damascus.steel.ingot");
        itemAngmallen = GameRegistry.findItem("Metallurgy", "angmallen.ingot");
        itemHepatizon = GameRegistry.findItem("Metallurgy", "hepatizon.ingot");
        itemInolashite = GameRegistry.findItem("Metallurgy", "inolashite.ingot");
        itemAmordrine = GameRegistry.findItem("Metallurgy", "amordrine.ingot");
        itemMithril = GameRegistry.findItem("Metallurgy", "mithril.ingot");
        itemAdamantine = GameRegistry.findItem("Metallurgy", "adamantine.ingot");
        itemAtlarus = GameRegistry.findItem("Metallurgy", "atlarus.ingot");
        itemShadowSteel = GameRegistry.findItem("Metallurgy", "shadow.steel.ingot");
        itemBlacksteel = GameRegistry.findItem("Metallurgy", "black.steel.ingot");
        itemTartarite = GameRegistry.findItem("Metallurgy", "tartarite.ingot");
        itemVulcanite = GameRegistry.findItem("Metallurgy", "vulcanite.ingot");
        itemCelenegil = GameRegistry.findItem("Metallurgy", "celenegil.ingot");
        itemSanguinite = GameRegistry.findItem("Metallurgy", "sanguinite.ingot");
        itemKalendrite = GameRegistry.findItem("Metallurgy", "kalendrite.ingot");
        itemVyroxeres = GameRegistry.findItem("Metallurgy", "vyroxeres.ingot");
        itemCeruclase = GameRegistry.findItem("Metallurgy", "ceruclase.ingot");
        itemOureclase = GameRegistry.findItem("Metallurgy", "oureclase.ingot");
        itemOrichalcum = GameRegistry.findItem("Metallurgy", "orichalcum.ingot");
        itemIgnatius = GameRegistry.findItem("Metallurgy", "ignatius.ingot");
        itemMidasium = GameRegistry.findItem("Metallurgy", "midasium.ingot");
        itemCarmot = GameRegistry.findItem("Metallurgy", "carmot.ingot");
        itemAstralSilver = GameRegistry.findItem("Metallurgy", "astral.silver.ingot");
        itemPlatinum = GameRegistry.findItem("Metallurgy", "platinum.ingot");
        itemShadowIron = GameRegistry.findItem("Metallurgy", "shadow.iron.ingot");
        itemEximite = GameRegistry.findItem("Metallurgy", "eximite.ingot");

        itemCopperHelmet = GameRegistry.findItem("Metallurgy", "metallurgy.copper.helmet");
        itemDeepIronHelmet = GameRegistry.findItem("Metallurgy", "metallurgy.deep.iron.helmet");
        itemDesichalkosHelmet = GameRegistry.findItem("Metallurgy", "metallurgy.desichalkos.helmet");
        itemBrassHelmet = GameRegistry.findItem("Metallurgy", "metallurgy.brass.helmet");
        itemBronzeHelmet = GameRegistry.findItem("Metallurgy", "metallurgy.bronze.helmet");
        itemElectrumHelmet = GameRegistry.findItem("Metallurgy", "metallurgy.electrum.helmet");
        itemPrometheumHelmet = GameRegistry.findItem("Metallurgy", "metallurgy.prometheum.helmet");
        itemHaderothHelmet = GameRegistry.findItem("Metallurgy", "metallurgy.haderoth.helmet");
        itemQuicksilverHelmet = GameRegistry.findItem("Metallurgy", "metallurgy.quicksilver.helmet");
        itemSilverHelmet = GameRegistry.findItem("Metallurgy", "metallurgy.silver.helmet");
        itemSteelHelmet = GameRegistry.findItem("Metallurgy", "metallurgy.steel.helmet");
        itemDamascusSteelHelmet = GameRegistry.findItem("Metallurgy", "metallurgy.damascus.steel.helmet");
        itemAngmallenHelmet = GameRegistry.findItem("Metallurgy", "metallurgy.angmallen.helmet");
        itemHepatizonHelmet = GameRegistry.findItem("Metallurgy", "metallurgy.hepatizon.helmet");
        itemInolashiteHelmet = GameRegistry.findItem("Metallurgy", "metallurgy.inolashite.helmet");
        itemAmordrineHelmet = GameRegistry.findItem("Metallurgy", "metallurgy.amordrine.helmet");
        itemMithrilHelmet = GameRegistry.findItem("Metallurgy", "metallurgy.mithril.helmet");
        itemAdamantineHelmet = GameRegistry.findItem("Metallurgy", "metallurgy.adamantine.helmet");
        itemAtlarusHelmet = GameRegistry.findItem("Metallurgy", "metallurgy.atlarus.helmet");
        itemShadowSteelHelmet = GameRegistry.findItem("Metallurgy", "metallurgy.shadow.steel.helmet");
        itemBlacksteelHelmet = GameRegistry.findItem("Metallurgy", "metallurgy.black.steel.helmet");
        itemTartariteHelmet = GameRegistry.findItem("Metallurgy", "metallurgy.tartarite.helmet");
        itemVulcaniteHelmet = GameRegistry.findItem("Metallurgy", "metallurgy.vulcanite.helmet");
        itemCelenegilHelmet = GameRegistry.findItem("Metallurgy", "metallurgy.celenegil.helmet");
        itemSanguiniteHelmet = GameRegistry.findItem("Metallurgy", "metallurgy.sanguinite.helmet");
        itemKalendriteHelmet = GameRegistry.findItem("Metallurgy", "metallurgy.kalendrite.helmet");
        itemVyroxeresHelmet = GameRegistry.findItem("Metallurgy", "metallurgy.vyroxeres.helmet");
        itemCeruclaseHelmet = GameRegistry.findItem("Metallurgy", "metallurgy.ceruclase.helmet");
        itemOureclaseHelmet = GameRegistry.findItem("Metallurgy", "metallurgy.oureclase.helmet");
        itemOrichalcumHelmet = GameRegistry.findItem("Metallurgy", "metallurgy.orichalcum.helmet");
        itemIgnatiusHelmet = GameRegistry.findItem("Metallurgy", "metallurgy.ignatius.helmet");
        itemMidasiumHelmet = GameRegistry.findItem("Metallurgy", "metallurgy.midasium.helmet");
        itemCarmotHelmet = GameRegistry.findItem("Metallurgy", "metallurgy.carmot.helmet");
        itemAstralSilverHelmet = GameRegistry.findItem("Metallurgy", "metallurgy.astral.silver.helmet");
        itemPlatinumHelmet = GameRegistry.findItem("Metallurgy", "metallurgy.platinum.helmet");
        itemShadowIronHelmet = GameRegistry.findItem("Metallurgy", "metallurgy.shadow.iron.helmet");
        itemEximiteHelmet = GameRegistry.findItem("Metallurgy", "metallurgy.eximite.helmet");

        itemCopperChestplate = GameRegistry.findItem("Metallurgy", "metallurgy.copper.chestplate");
        itemDeepIronChestplate = GameRegistry.findItem("Metallurgy", "metallurgy.deep.iron.chestplate");
        itemDesichalkosChestplate = GameRegistry.findItem("Metallurgy", "metallurgy.desichalkos.chestplate");
        itemBrassChestplate = GameRegistry.findItem("Metallurgy", "metallurgy.brass.chestplate");
        itemBronzeChestplate = GameRegistry.findItem("Metallurgy", "metallurgy.bronze.chestplate");
        itemElectrumChestplate = GameRegistry.findItem("Metallurgy", "metallurgy.electrum.chestplate");
        itemPrometheumChestplate = GameRegistry.findItem("Metallurgy", "metallurgy.prometheum.chestplate");
        itemHaderothChestplate = GameRegistry.findItem("Metallurgy", "metallurgy.haderoth.chestplate");
        itemQuicksilverChestplate = GameRegistry.findItem("Metallurgy", "metallurgy.quicksilver.chestplate");
        itemSilverChestplate = GameRegistry.findItem("Metallurgy", "metallurgy.silver.chestplate");
        itemSteelChestplate = GameRegistry.findItem("Metallurgy", "metallurgy.steel.chestplate");
        itemDamascusSteelChestplate = GameRegistry.findItem("Metallurgy", "metallurgy.damascus.steel.chestplate");
        itemAngmallenChestplate = GameRegistry.findItem("Metallurgy", "metallurgy.angmallen.chestplate");
        itemHepatizonChestplate = GameRegistry.findItem("Metallurgy", "metallurgy.hepatizon.chestplate");
        itemInolashiteChestplate = GameRegistry.findItem("Metallurgy", "metallurgy.inolashite.chestplate");
        itemAmordrineChestplate = GameRegistry.findItem("Metallurgy", "metallurgy.amordrine.chestplate");
        itemMithrilChestplate = GameRegistry.findItem("Metallurgy", "metallurgy.mithril.chestplate");
        itemAdamantineChestplate = GameRegistry.findItem("Metallurgy", "metallurgy.adamantine.chestplate");
        itemAtlarusChestplate = GameRegistry.findItem("Metallurgy", "metallurgy.atlarus.chestplate");
        itemShadowSteelChestplate = GameRegistry.findItem("Metallurgy", "metallurgy.shadow.steel.chestplate");
        itemBlacksteelChestplate = GameRegistry.findItem("Metallurgy", "metallurgy.black.steel.chestplate");
        itemTartariteChestplate = GameRegistry.findItem("Metallurgy", "metallurgy.tartarite.chestplate");
        itemVulcaniteChestplate = GameRegistry.findItem("Metallurgy", "metallurgy.vulcanite.chestplate");
        itemCelenegilChestplate = GameRegistry.findItem("Metallurgy", "metallurgy.celenegil.chestplate");
        itemSanguiniteChestplate = GameRegistry.findItem("Metallurgy", "metallurgy.sanguinite.chestplate");
        itemKalendriteChestplate = GameRegistry.findItem("Metallurgy", "metallurgy.kalendrite.chestplate");
        itemVyroxeresChestplate = GameRegistry.findItem("Metallurgy", "metallurgy.vyroxeres.chestplate");
        itemCeruclaseChestplate = GameRegistry.findItem("Metallurgy", "metallurgy.ceruclase.chestplate");
        itemOureclaseChestplate = GameRegistry.findItem("Metallurgy", "metallurgy.oureclase.chestplate");
        itemOrichalcumChestplate = GameRegistry.findItem("Metallurgy", "metallurgy.orichalcum.chestplate");
        itemIgnatiusChestplate = GameRegistry.findItem("Metallurgy", "metallurgy.ignatius.chestplate");
        itemMidasiumChestplate = GameRegistry.findItem("Metallurgy", "metallurgy.midasium.chestplate");
        itemCarmotChestplate = GameRegistry.findItem("Metallurgy", "metallurgy.carmot.chestplate");
        itemAstralSilverChestplate = GameRegistry.findItem("Metallurgy", "metallurgy.astral.silver.chestplate");
        itemPlatinumChestplate = GameRegistry.findItem("Metallurgy", "metallurgy.platinum.chestplate");
        itemShadowIronChestplate = GameRegistry.findItem("Metallurgy", "metallurgy.shadow.iron.chestplate");
        itemEximiteChestplate = GameRegistry.findItem("Metallurgy", "metallurgy.eximite.chestplate");

        itemCopperLeggings = GameRegistry.findItem("Metallurgy", "metallurgy.copper.leggings");
        itemDeepIronLeggings = GameRegistry.findItem("Metallurgy", "metallurgy.deep.iron.leggings");
        itemDesichalkosLeggings = GameRegistry.findItem("Metallurgy", "metallurgy.desichalkos.leggings");
        itemBrassLeggings = GameRegistry.findItem("Metallurgy", "metallurgy.brass.leggings");
        itemBronzeLeggings = GameRegistry.findItem("Metallurgy", "metallurgy.bronze.leggings");
        itemElectrumLeggings = GameRegistry.findItem("Metallurgy", "metallurgy.electrum.leggings");
        itemPrometheumLeggings = GameRegistry.findItem("Metallurgy", "metallurgy.prometheum.leggings");
        itemHaderothLeggings = GameRegistry.findItem("Metallurgy", "metallurgy.haderoth.leggings");
        itemQuicksilverLeggings = GameRegistry.findItem("Metallurgy", "metallurgy.quicksilver.leggings");
        itemSilverLeggings = GameRegistry.findItem("Metallurgy", "metallurgy.silver.leggings");
        itemSteelLeggings = GameRegistry.findItem("Metallurgy", "metallurgy.steel.leggings");
        itemDamascusSteelLeggings = GameRegistry.findItem("Metallurgy", "metallurgy.damascus.steel.leggings");
        itemAngmallenLeggings = GameRegistry.findItem("Metallurgy", "metallurgy.angmallen.leggings");
        itemHepatizonLeggings = GameRegistry.findItem("Metallurgy", "metallurgy.hepatizon.leggings");
        itemInolashiteLeggings = GameRegistry.findItem("Metallurgy", "metallurgy.inolashite.leggings");
        itemAmordrineLeggings = GameRegistry.findItem("Metallurgy", "metallurgy.amordrine.leggings");
        itemMithrilLeggings = GameRegistry.findItem("Metallurgy", "metallurgy.mithril.leggings");
        itemAdamantineLeggings = GameRegistry.findItem("Metallurgy", "metallurgy.adamantine.leggings");
        itemAtlarusLeggings = GameRegistry.findItem("Metallurgy", "metallurgy.atlarus.leggings");
        itemShadowSteelLeggings = GameRegistry.findItem("Metallurgy", "metallurgy.shadow.steel.leggings");
        itemBlacksteelLeggings = GameRegistry.findItem("Metallurgy", "metallurgy.black.steel.leggings");
        itemTartariteLeggings = GameRegistry.findItem("Metallurgy", "metallurgy.tartarite.leggings");
        itemVulcaniteLeggings = GameRegistry.findItem("Metallurgy", "metallurgy.vulcanite.leggings");
        itemCelenegilLeggings = GameRegistry.findItem("Metallurgy", "metallurgy.celenegil.leggings");
        itemSanguiniteLeggings = GameRegistry.findItem("Metallurgy", "metallurgy.sanguinite.leggings");
        itemKalendriteLeggings = GameRegistry.findItem("Metallurgy", "metallurgy.kalendrite.leggings");
        itemVyroxeresLeggings = GameRegistry.findItem("Metallurgy", "metallurgy.vyroxeres.leggings");
        itemCeruclaseLeggings = GameRegistry.findItem("Metallurgy", "metallurgy.ceruclase.leggings");
        itemOureclaseLeggings = GameRegistry.findItem("Metallurgy", "metallurgy.oureclase.leggings");
        itemOrichalcumLeggings = GameRegistry.findItem("Metallurgy", "metallurgy.orichalcum.leggings");
        itemIgnatiusLeggings = GameRegistry.findItem("Metallurgy", "metallurgy.ignatius.leggings");
        itemMidasiumLeggings = GameRegistry.findItem("Metallurgy", "metallurgy.midasium.leggings");
        itemCarmotLeggings = GameRegistry.findItem("Metallurgy", "metallurgy.carmot.leggings");
        itemAstralSilverLeggings = GameRegistry.findItem("Metallurgy", "metallurgy.astral.silver.leggings");
        itemPlatinumLeggings = GameRegistry.findItem("Metallurgy", "metallurgy.platinum.leggings");
        itemShadowIronLeggings = GameRegistry.findItem("Metallurgy", "metallurgy.shadow.iron.leggings");
        itemEximiteLeggings = GameRegistry.findItem("Metallurgy", "metallurgy.eximite.leggings");

        itemCopperBoots = GameRegistry.findItem("Metallurgy", "metallurgy.copper.boots");
        itemDeepIronBoots = GameRegistry.findItem("Metallurgy", "metallurgy.deep.iron.boots");
        itemDesichalkosBoots = GameRegistry.findItem("Metallurgy", "metallurgy.desichalkos.boots");
        itemBrassBoots = GameRegistry.findItem("Metallurgy", "metallurgy.brass.boots");
        itemBronzeBoots = GameRegistry.findItem("Metallurgy", "metallurgy.bronze.boots");
        itemElectrumBoots = GameRegistry.findItem("Metallurgy", "metallurgy.electrum.boots");
        itemPrometheumBoots = GameRegistry.findItem("Metallurgy", "metallurgy.prometheum.boots");
        itemHaderothBoots = GameRegistry.findItem("Metallurgy", "metallurgy.haderoth.boots");
        itemQuicksilverBoots = GameRegistry.findItem("Metallurgy", "metallurgy.quicksilver.boots");
        itemSilverBoots = GameRegistry.findItem("Metallurgy", "metallurgy.silver.boots");
        itemSteelBoots = GameRegistry.findItem("Metallurgy", "metallurgy.steel.boots");
        itemDamascusSteelBoots = GameRegistry.findItem("Metallurgy", "metallurgy.damascus.steel.boots");
        itemAngmallenBoots = GameRegistry.findItem("Metallurgy", "metallurgy.angmallen.boots");
        itemHepatizonBoots = GameRegistry.findItem("Metallurgy", "metallurgy.hepatizon.boots");
        itemInolashiteBoots = GameRegistry.findItem("Metallurgy", "metallurgy.inolashite.boots");
        itemAmordrineBoots = GameRegistry.findItem("Metallurgy", "metallurgy.amordrine.boots");
        itemMithrilBoots = GameRegistry.findItem("Metallurgy", "metallurgy.mithril.boots");
        itemAdamantineBoots = GameRegistry.findItem("Metallurgy", "metallurgy.adamantine.boots");
        itemAtlarusBoots = GameRegistry.findItem("Metallurgy", "metallurgy.atlarus.boots");
        itemShadowSteelBoots = GameRegistry.findItem("Metallurgy", "metallurgy.shadow.steel.boots");
        itemBlacksteelBoots = GameRegistry.findItem("Metallurgy", "metallurgy.black.steel.boots");
        itemTartariteBoots = GameRegistry.findItem("Metallurgy", "metallurgy.tartarite.boots");
        itemVulcaniteBoots = GameRegistry.findItem("Metallurgy", "metallurgy.vulcanite.boots");
        itemCelenegilBoots = GameRegistry.findItem("Metallurgy", "metallurgy.celenegil.boots");
        itemSanguiniteBoots = GameRegistry.findItem("Metallurgy", "metallurgy.sanguinite.boots");
        itemKalendriteBoots = GameRegistry.findItem("Metallurgy", "metallurgy.kalendrite.boots");
        itemVyroxeresBoots = GameRegistry.findItem("Metallurgy", "metallurgy.vyroxeres.boots");
        itemCeruclaseBoots = GameRegistry.findItem("Metallurgy", "metallurgy.ceruclase.boots");
        itemOureclaseBoots = GameRegistry.findItem("Metallurgy", "metallurgy.oureclase.boots");
        itemOrichalcumBoots = GameRegistry.findItem("Metallurgy", "metallurgy.orichalcum.boots");
        itemIgnatiusBoots = GameRegistry.findItem("Metallurgy", "metallurgy.ignatius.boots");
        itemMidasiumBoots = GameRegistry.findItem("Metallurgy", "metallurgy.midasium.boots");
        itemCarmotBoots = GameRegistry.findItem("Metallurgy", "metallurgy.carmot.boots");
        itemAstralSilverBoots = GameRegistry.findItem("Metallurgy", "metallurgy.astral.silver.boots");
        itemPlatinumBoots = GameRegistry.findItem("Metallurgy", "metallurgy.platinum.boots");
        itemShadowIronBoots = GameRegistry.findItem("Metallurgy", "metallurgy.shadow.iron.boots");
        itemEximiteBoots = GameRegistry.findItem("Metallurgy", "metallurgy.eximite.boots");

        itemCoppersword = GameRegistry.findItem("Metallurgy", "copper.sword");
        itemDeepIronsword = GameRegistry.findItem("Metallurgy", "deep.iron.sword");
        itemDesichalkossword = GameRegistry.findItem("Metallurgy", "desichalkos.sword");
        itemBrasssword = GameRegistry.findItem("Metallurgy", "brass.sword");
        itemBronzesword = GameRegistry.findItem("Metallurgy", "bronze.sword");
        itemElectrumsword = GameRegistry.findItem("Metallurgy", "electrum.sword");
        itemPrometheumsword = GameRegistry.findItem("Metallurgy", "prometheum.sword");
        itemHaderothsword = GameRegistry.findItem("Metallurgy", "haderoth.sword");
        itemQuicksilversword = GameRegistry.findItem("Metallurgy", "quicksilver.sword");
        itemSilversword = GameRegistry.findItem("Metallurgy", "silver.sword");
        itemSteelsword = GameRegistry.findItem("Metallurgy", "steel.sword");
        itemDamascusSteelsword = GameRegistry.findItem("Metallurgy", "damascus.steel.sword");
        itemAngmallensword = GameRegistry.findItem("Metallurgy", "angmallen.sword");
        itemHepatizonsword = GameRegistry.findItem("Metallurgy", "hepatizon.sword");
        itemInolashitesword = GameRegistry.findItem("Metallurgy", "inolashite.sword");
        itemAmordrinesword = GameRegistry.findItem("Metallurgy", "amordrine.sword");
        itemMithrilsword = GameRegistry.findItem("Metallurgy", "mithril.sword");
        itemAdamantinesword = GameRegistry.findItem("Metallurgy", "adamantine.sword");
        itemAtlarussword = GameRegistry.findItem("Metallurgy", "atlarus.sword");
        itemShadowSteelsword = GameRegistry.findItem("Metallurgy", "shadow.steel.sword");
        itemBlacksteelsword = GameRegistry.findItem("Metallurgy", "black.steel.sword");
        itemTartaritesword = GameRegistry.findItem("Metallurgy", "tartarite.sword");
        itemVulcanitesword = GameRegistry.findItem("Metallurgy", "vulcanite.sword");
        itemCelenegilsword = GameRegistry.findItem("Metallurgy", "celenegil.sword");
        itemSanguinitesword = GameRegistry.findItem("Metallurgy", "sanguinite.sword");
        itemKalendritesword = GameRegistry.findItem("Metallurgy", "kalendrite.sword");
        itemVyroxeressword = GameRegistry.findItem("Metallurgy", "vyroxeres.sword");
        itemCeruclasesword = GameRegistry.findItem("Metallurgy", "ceruclase.sword");
        itemOureclasesword = GameRegistry.findItem("Metallurgy", "oureclase.sword");
        itemOrichalcumsword = GameRegistry.findItem("Metallurgy", "orichalcum.sword");
        itemIgnatiussword = GameRegistry.findItem("Metallurgy", "ignatius.sword");
        itemMidasiumsword = GameRegistry.findItem("Metallurgy", "midasium.sword");
        itemCarmotsword = GameRegistry.findItem("Metallurgy", "carmot.sword");
        itemAstralSilversword = GameRegistry.findItem("Metallurgy", "astral.silver.sword");
        itemPlatinumsword = GameRegistry.findItem("Metallurgy", "platinum.sword");
        itemShadowIronsword = GameRegistry.findItem("Metallurgy", "shadow.iron.sword");
        itemEximitesword = GameRegistry.findItem("Metallurgy", "eximite.sword");


        Copartz = GameRegistry.findBlock("nova_craft", "copartz_block");
        Larimar = GameRegistry.findBlock("nova_craft","larimar_block");
        Tsasvorokite = GameRegistry.findBlock("nova_craft","tsavorokite_block");
        Echo = GameRegistry.findBlock("nova_craft","aether_block");




        BOPGem = GameRegistry.findBlock("BiomesOPlenty", "gemOre");



        itemDeepIronbigsword = (new ItemBigSwordArea(Item.ToolMaterial.valueOf("DEEP_IRON"), "deepIron_bigSwordIron", 16)).setCreativeTab(tabExampleMod).setUnlocalizedName("bigSwordDeepIron");
        GameRegistry.registerItem(itemDeepIronbigsword, itemDeepIronbigsword.getUnlocalizedName().substring(5));

        itemDesichalkosbigsword = (new ItemBigSwordArea(Item.ToolMaterial.valueOf("DESICHALKOS"), "desichalkos_bigSwordIron", 31.5F)).setCreativeTab(tabExampleMod).setUnlocalizedName("bigSwordDesichalkos");
        GameRegistry.registerItem(itemDesichalkosbigsword, itemDesichalkosbigsword.getUnlocalizedName().substring(5));

        itemBrassbigsword = (new ItemBigSwordArea(Item.ToolMaterial.valueOf("BRASS"), "brass_bigSwordIron", 7)).setCreativeTab(tabExampleMod).setUnlocalizedName("bigSwordBrass");
        GameRegistry.registerItem(itemBrassbigsword, itemBrassbigsword.getUnlocalizedName().substring(5));


        itemElectrumbigsword = (new ItemBigSwordArea(Item.ToolMaterial.valueOf("ELECTRUM"), "electrum_bigSwordIron", 7)).setCreativeTab(tabExampleMod).setUnlocalizedName("bigSwordElectrum");
        GameRegistry.registerItem(itemElectrumbigsword, itemElectrumbigsword.getUnlocalizedName().substring(5));

        itemPrometheumbigsword = (new ItemBigSwordArea(Item.ToolMaterial.valueOf("PROMETHEUM"), "prometheum_bigSwordIron", 7)).setCreativeTab(tabExampleMod).setUnlocalizedName("bigSwordPrometheum");
        GameRegistry.registerItem(itemPrometheumbigsword, itemPrometheumbigsword.getUnlocalizedName().substring(5));

        itemHaderothbigsword = (new ItemBigSwordArea(Item.ToolMaterial.valueOf("HADEROTH"), "haderoth_bigSwordIron", 31.5F)).setCreativeTab(tabExampleMod).setUnlocalizedName("bigSwordHaderoth");
        GameRegistry.registerItem(itemHaderothbigsword, itemHaderothbigsword.getUnlocalizedName().substring(5));

        itemQuicksilverbigsword = (new ItemBigSwordArea(Item.ToolMaterial.valueOf("QUICKSILVER"), "quicksilver_bigSwordIron", 31.5F)).setCreativeTab(tabExampleMod).setUnlocalizedName("bigSwordQuicksilver");
        GameRegistry.registerItem(itemQuicksilverbigsword, itemQuicksilverbigsword.getUnlocalizedName().substring(5));

        itemSilverbigsword = (new ItemBigSwordArea(Item.ToolMaterial.valueOf("SILVER"), "silver_bigSwordIron", 9)).setCreativeTab(tabExampleMod).setUnlocalizedName("bigSwordSilver");
        GameRegistry.registerItem(itemSilverbigsword, itemSilverbigsword.getUnlocalizedName().substring(5));

        itemSteelbigsword = (new ItemBigSwordArea(Item.ToolMaterial.valueOf("STEEL"), "steel_bigSwordIron", 9)).setCreativeTab(tabExampleMod).setUnlocalizedName("bigSwordSteel");
        GameRegistry.registerItem(itemSteelbigsword, itemSteelbigsword.getUnlocalizedName().substring(5));

        itemDamascusSteelbigsword = (new ItemBigSwordArea(Item.ToolMaterial.valueOf("DAMASCUS_STEEL"), "damascusSteel_bigSwordIron", 8)).setCreativeTab(tabExampleMod).setUnlocalizedName("bigSwordDamascusSteel");
        GameRegistry.registerItem(itemDamascusSteelbigsword, itemDamascusSteelbigsword.getUnlocalizedName().substring(5));

        itemAngmallenbigsword = (new ItemBigSwordArea(Item.ToolMaterial.valueOf("ANGMALLEN"), "angmallen_bigSwordIron", 7)).setCreativeTab(tabExampleMod).setUnlocalizedName("bigSwordAngmallen");
        GameRegistry.registerItem(itemAngmallenbigsword, itemAngmallenbigsword.getUnlocalizedName().substring(5));

        itemHepatizonbigsword = (new ItemBigSwordArea(Item.ToolMaterial.valueOf("HEPATIZON"), "hepatizon_bigSwordIron", 7)).setCreativeTab(tabExampleMod).setUnlocalizedName("bigSwordHepatizon");
        GameRegistry.registerItem(itemHepatizonbigsword, itemHepatizonbigsword.getUnlocalizedName().substring(5));

        itemInolashitebigsword = (new ItemBigSwordArea(Item.ToolMaterial.valueOf("INOLASHITE"), "inolashite_bigSwordIron", 9)).setCreativeTab(tabExampleMod).setUnlocalizedName("bigSwordInolashite");
        GameRegistry.registerItem(itemInolashitebigsword, itemInolashitebigsword.getUnlocalizedName().substring(5));

        itemAmordrinebigsword = (new ItemBigSwordArea(Item.ToolMaterial.valueOf("AMORDRINE"), "amordrine_bigSwordIron", 34.5F)).setCreativeTab(tabExampleMod).setUnlocalizedName("bigSwordAmordrine");
        GameRegistry.registerItem(itemAmordrinebigsword, itemAmordrinebigsword.getUnlocalizedName().substring(5));

        itemMithrilbigsword = (new ItemBigSwordArea(Item.ToolMaterial.valueOf("MITHRIL"), "mithril_bigSwordIron", 30)).setCreativeTab(tabExampleMod).setUnlocalizedName("bigSwordMithril");
        GameRegistry.registerItem(itemMithrilbigsword, itemMithrilbigsword.getUnlocalizedName().substring(5));

        itemAdamantinebigsword = (new ItemBigSwordArea(Item.ToolMaterial.valueOf("ADAMANTINE"), "adamantine_bigSwordIron", 31)).setCreativeTab(tabExampleMod).setUnlocalizedName("bigSwordAdamantine");
        GameRegistry.registerItem(itemAdamantinebigsword, itemAdamantinebigsword.getUnlocalizedName().substring(5));

        itemAtlarusbigsword = (new ItemBigSwordArea(Item.ToolMaterial.valueOf("ATLARUS"), "atlarus_bigSwordIron", 31)).setCreativeTab(tabExampleMod).setUnlocalizedName("bigSwordAtlarus");
        GameRegistry.registerItem(itemAtlarusbigsword, itemAtlarusbigsword.getUnlocalizedName().substring(5));

        itemShadowSteelbigsword = (new ItemBigSwordArea(Item.ToolMaterial.valueOf("SHADOW_STEEL"), "shadowSteel_bigSwordIron", 9)).setCreativeTab(tabExampleMod).setUnlocalizedName("bigSwordShadowSteel");
        GameRegistry.registerItem(itemShadowSteelbigsword, itemShadowSteelbigsword.getUnlocalizedName().substring(5));

        itemBlacksteelbigsword = (new ItemBigSwordArea(Item.ToolMaterial.valueOf("BLACK_STEEL"), "blackSteel_bigSwordIron", 17)).setCreativeTab(tabExampleMod).setUnlocalizedName("bigSwordBlacksteel");
        GameRegistry.registerItem(itemBlacksteelbigsword, itemBlacksteelbigsword.getUnlocalizedName().substring(5));

        itemTartaritebigsword = (new ItemBigSwordArea(Item.ToolMaterial.valueOf("TARTARITE"), "tartarite_bigSwordIron", 32)).setCreativeTab(tabExampleMod).setUnlocalizedName("bigSwordTartarite");
        GameRegistry.registerItem(itemTartaritebigsword, itemTartaritebigsword.getUnlocalizedName().substring(5));

        itemVulcanitebigsword = (new ItemBigSwordArea(Item.ToolMaterial.valueOf("VULCANITE"), "vulcanite_bigSwordIron", 9)).setCreativeTab(tabExampleMod).setUnlocalizedName("bigSwordVulcanite");
        GameRegistry.registerItem(itemVulcanitebigsword, itemVulcanitebigsword.getUnlocalizedName().substring(5));

        itemCelenegilbigsword = (new ItemBigSwordArea(Item.ToolMaterial.valueOf("CELENEGIL"), "celenegil_bigSwordIron", 31)).setCreativeTab(tabExampleMod).setUnlocalizedName("bigSwordCelenegil");
        GameRegistry.registerItem(itemCelenegilbigsword, itemCelenegilbigsword.getUnlocalizedName().substring(5));

        itemSanguinitebigsword = (new ItemBigSwordArea(Item.ToolMaterial.valueOf("SANGUINITE"), "sanguinite_bigSwordIron", 26)).setCreativeTab(tabExampleMod).setUnlocalizedName("bigSwordSanguinite");
        GameRegistry.registerItem(itemSanguinitebigsword, itemSanguinitebigsword.getUnlocalizedName().substring(5));

        itemKalendritebigsword = (new ItemBigSwordArea(Item.ToolMaterial.valueOf("KALENDRITE"), "kalendrite_bigSwordIron", 26)).setCreativeTab(tabExampleMod).setUnlocalizedName("bigSwordKalendrite");
        GameRegistry.registerItem(itemKalendritebigsword, itemKalendritebigsword.getUnlocalizedName().substring(5));

        itemVyroxeresbigsword = (new ItemBigSwordArea(Item.ToolMaterial.valueOf("VYROXERES"), "vyroxeres_bigSwordIron", 25.5F)).setCreativeTab(tabExampleMod).setUnlocalizedName("bigSwordVyroxeres");
        GameRegistry.registerItem(itemVyroxeresbigsword, itemVyroxeresbigsword.getUnlocalizedName().substring(5));

        itemCeruclasebigsword = (new ItemBigSwordArea(Item.ToolMaterial.valueOf("CERUCLASE"), "ceruclase_bigSwordIron", 25.5F)).setCreativeTab(tabExampleMod).setUnlocalizedName("bigSwordCeruclase");
        GameRegistry.registerItem(itemCeruclasebigsword, itemCeruclasebigsword.getUnlocalizedName().substring(5));

        itemOureclasebigsword = (new ItemBigSwordArea(Item.ToolMaterial.valueOf("OURECLASE"), "oureclase_bigSwordIron", 21.5F)).setCreativeTab(tabExampleMod).setUnlocalizedName("bigSwordOureclase");
        GameRegistry.registerItem(itemOureclasebigsword, itemOureclasebigsword.getUnlocalizedName().substring(5));

        itemOrichalcumbigsword = (new ItemBigSwordArea(Item.ToolMaterial.valueOf("ORICHALCUM"), "orichalcum_bigSwordIron", 23)).setCreativeTab(tabExampleMod).setUnlocalizedName("bigSwordOrichalcum");
        GameRegistry.registerItem(itemOrichalcumbigsword, itemOrichalcumbigsword.getUnlocalizedName().substring(5));

        itemIgnatiusbigsword = (new ItemBigSwordArea(Item.ToolMaterial.valueOf("IGNATIUS"), "ignatius_bigSwordIron", Item.ToolMaterial.valueOf("IGNATIUS").getDamageVsEntity() + 5)).setCreativeTab(tabExampleMod).setUnlocalizedName("bigSwordIgnatius");
        GameRegistry.registerItem(itemIgnatiusbigsword, itemIgnatiusbigsword.getUnlocalizedName().substring(5));

        itemMidasiumbigsword = (new ItemBigSwordArea(Item.ToolMaterial.valueOf("MIDASIUM"), "midasium_bigSwordIron", Item.ToolMaterial.valueOf("MIDASIUM").getDamageVsEntity() + 5)).setCreativeTab(tabExampleMod).setUnlocalizedName("bigSwordMidasium");
        GameRegistry.registerItem(itemMidasiumbigsword, itemMidasiumbigsword.getUnlocalizedName().substring(5));

        itemCarmotbigsword = (new ItemBigSwordArea(Item.ToolMaterial.valueOf("CARMOT"), "carmot_bigSwordIron", 9.5F)).setCreativeTab(tabExampleMod).setUnlocalizedName("bigSwordCarmot");
        GameRegistry.registerItem(itemCarmotbigsword, itemCarmotbigsword.getUnlocalizedName().substring(5));

        itemAstralSilverbigsword = (new ItemBigSwordArea(Item.ToolMaterial.valueOf("ASTRAL_SILVER"), "astralSilver_bigSwordIron", 17)).setCreativeTab(tabExampleMod).setUnlocalizedName("bigSwordAstralSilver");
        GameRegistry.registerItem(itemAstralSilverbigsword, itemAstralSilverbigsword.getUnlocalizedName().substring(5));

        itemPlatinumbigsword = (new ItemBigSwordArea(Item.ToolMaterial.valueOf("PLATINUM"), "platinum_bigSwordIron", 18)).setCreativeTab(tabExampleMod).setUnlocalizedName("bigSwordPlatinum");
        GameRegistry.registerItem(itemPlatinumbigsword, itemPlatinumbigsword.getUnlocalizedName().substring(5));

        itemShadowIronbigsword = (new ItemBigSwordArea(Item.ToolMaterial.valueOf("SHADOW_IRON"), "shadowIron_bigSwordIron", 22)).setCreativeTab(tabExampleMod).setUnlocalizedName("bigSwordShadowIron");
        GameRegistry.registerItem(itemShadowIronbigsword, itemShadowIronbigsword.getUnlocalizedName().substring(5));

        itemEximitebigsword = (new ItemBigSwordArea(Item.ToolMaterial.valueOf("EXIMITE"), "eximite_bigSwordIron", Item.ToolMaterial.valueOf("EXIMITE").getDamageVsEntity() + 5)).setCreativeTab(tabExampleMod).setUnlocalizedName("bigSwordEximite");
        GameRegistry.registerItem(itemEximitebigsword, itemEximitebigsword.getUnlocalizedName().substring(5));



        deepIronDaggar = (new ItemBaseDagger(Item.ToolMaterial.valueOf("DEEP_IRON"), "deepIron_daggerIron")).setCreativeTab(tabExampleMod).setUnlocalizedName("daggerDeepIron");
        GameRegistry.registerItem(deepIronDaggar, deepIronDaggar.getUnlocalizedName().substring(5));

        desichalkosDaggar = (new ItemBaseDagger(Item.ToolMaterial.valueOf("DESICHALKOS"), "desichalkos_daggerIron")).setCreativeTab(tabExampleMod).setUnlocalizedName("daggerDesichalkos");
        GameRegistry.registerItem(desichalkosDaggar, desichalkosDaggar.getUnlocalizedName().substring(5));

        brassDaggar = (new ItemBaseDagger(Item.ToolMaterial.valueOf("BRASS"), "brass_daggerIron")).setCreativeTab(tabExampleMod).setUnlocalizedName("daggerBrass");
        GameRegistry.registerItem(brassDaggar, brassDaggar.getUnlocalizedName().substring(5));


        electrumDaggar = (new ItemBaseDagger(Item.ToolMaterial.valueOf("ELECTRUM"), "electrum_daggerIron")).setCreativeTab(tabExampleMod).setUnlocalizedName("daggerElectrum");
        GameRegistry.registerItem(electrumDaggar, electrumDaggar.getUnlocalizedName().substring(5));

        prometheumDaggar = (new ItemBaseDagger(Item.ToolMaterial.valueOf("PROMETHEUM"), "prometheum_daggerIron")).setCreativeTab(tabExampleMod).setUnlocalizedName("daggerPrometheum");
        GameRegistry.registerItem(prometheumDaggar, prometheumDaggar.getUnlocalizedName().substring(5));

        haderothDaggar = (new ItemBaseDagger(Item.ToolMaterial.valueOf("HADEROTH"), "haderoth_daggerIron")).setCreativeTab(tabExampleMod).setUnlocalizedName("daggerHaderoth");
        GameRegistry.registerItem(haderothDaggar, haderothDaggar.getUnlocalizedName().substring(5));

        quicksilverDaggar = (new ItemBaseDagger(Item.ToolMaterial.valueOf("QUICKSILVER"), "quicksilver_daggerIron")).setCreativeTab(tabExampleMod).setUnlocalizedName("daggerQuicksilver");
        GameRegistry.registerItem(quicksilverDaggar, quicksilverDaggar.getUnlocalizedName().substring(5));

        silverDaggar = (new ItemBaseDagger(Item.ToolMaterial.valueOf("SILVER"), "silver_daggerIron")).setCreativeTab(tabExampleMod).setUnlocalizedName("daggerSilver");
        GameRegistry.registerItem(silverDaggar, silverDaggar.getUnlocalizedName().substring(5));

        steelDaggar = (new ItemBaseDagger(Item.ToolMaterial.valueOf("STEEL"), "steel_daggerIron")).setCreativeTab(tabExampleMod).setUnlocalizedName("daggerSteel");
        GameRegistry.registerItem(steelDaggar, steelDaggar.getUnlocalizedName().substring(5));

        damascusSteelDaggar = (new ItemBaseDagger(Item.ToolMaterial.valueOf("DAMASCUS_STEEL"), "damascusSteel_daggerIron")).setCreativeTab(tabExampleMod).setUnlocalizedName("daggerDamascusSteel");
        GameRegistry.registerItem(damascusSteelDaggar, damascusSteelDaggar.getUnlocalizedName().substring(5));

        angmallenDaggar = (new ItemBaseDagger(Item.ToolMaterial.valueOf("ANGMALLEN"), "angmallen_daggerIron")).setCreativeTab(tabExampleMod).setUnlocalizedName("daggerAngmallen");
        GameRegistry.registerItem(angmallenDaggar, angmallenDaggar.getUnlocalizedName().substring(5));

        hepatizonDaggar = (new ItemBaseDagger(Item.ToolMaterial.valueOf("HEPATIZON"), "hepatizon_daggerIron")).setCreativeTab(tabExampleMod).setUnlocalizedName("daggerHepatizon");
        GameRegistry.registerItem(hepatizonDaggar, hepatizonDaggar.getUnlocalizedName().substring(5));

        inolashiteDaggar = (new ItemBaseDagger(Item.ToolMaterial.valueOf("INOLASHITE"), "inolashite_daggerIron")).setCreativeTab(tabExampleMod).setUnlocalizedName("daggerInolashite");
        GameRegistry.registerItem(inolashiteDaggar, inolashiteDaggar.getUnlocalizedName().substring(5));

        amordrineDaggar = (new ItemBaseDagger(Item.ToolMaterial.valueOf("AMORDRINE"), "amordrine_daggerIron")).setCreativeTab(tabExampleMod).setUnlocalizedName("daggerAmordrine");
        GameRegistry.registerItem(amordrineDaggar, amordrineDaggar.getUnlocalizedName().substring(5));

        mithrilDaggar = (new ItemBaseDagger(Item.ToolMaterial.valueOf("MITHRIL"), "mithril_daggerIron")).setCreativeTab(tabExampleMod).setUnlocalizedName("daggerMithril");
        GameRegistry.registerItem(mithrilDaggar, mithrilDaggar.getUnlocalizedName().substring(5));

        adamantineDaggar = (new ItemBaseDagger(Item.ToolMaterial.valueOf("ADAMANTINE"), "adamantine_daggerIron")).setCreativeTab(tabExampleMod).setUnlocalizedName("daggerAdamantine");
        GameRegistry.registerItem(adamantineDaggar, adamantineDaggar.getUnlocalizedName().substring(5));

        atlarusDaggar = (new ItemBaseDagger(Item.ToolMaterial.valueOf("ATLARUS"), "atlarus_daggerIron")).setCreativeTab(tabExampleMod).setUnlocalizedName("daggerAtlarus");
        GameRegistry.registerItem(atlarusDaggar, atlarusDaggar.getUnlocalizedName().substring(5));

        shadowSteelDaggar = (new ItemBaseDagger(Item.ToolMaterial.valueOf("SHADOW_STEEL"), "shadowSteel_daggerIron")).setCreativeTab(tabExampleMod).setUnlocalizedName("daggerShadowSteel");
        GameRegistry.registerItem(shadowSteelDaggar, shadowSteelDaggar.getUnlocalizedName().substring(5));

        blacksteelDaggar = (new ItemBaseDagger(Item.ToolMaterial.valueOf("BLACK_STEEL"), "blackSteel_daggerIron")).setCreativeTab(tabExampleMod).setUnlocalizedName("daggerBlacksteel");
        GameRegistry.registerItem(blacksteelDaggar, blacksteelDaggar.getUnlocalizedName().substring(5));

        tartariteDaggar = (new ItemBaseDagger(Item.ToolMaterial.valueOf("TARTARITE"), "tartarite_daggerIron")).setCreativeTab(tabExampleMod).setUnlocalizedName("daggerTartarite");
        GameRegistry.registerItem(tartariteDaggar, tartariteDaggar.getUnlocalizedName().substring(5));

        vulcaniteDaggar = (new ItemBaseDagger(Item.ToolMaterial.valueOf("VULCANITE"), "vulcanite_daggerIron")).setCreativeTab(tabExampleMod).setUnlocalizedName("daggerVulcanite");
        GameRegistry.registerItem(vulcaniteDaggar, vulcaniteDaggar.getUnlocalizedName().substring(5));

        celenegilDaggar = (new ItemBaseDagger(Item.ToolMaterial.valueOf("CELENEGIL"), "celenegil_daggerIron")).setCreativeTab(tabExampleMod).setUnlocalizedName("daggerCelenegil");
        GameRegistry.registerItem(celenegilDaggar, celenegilDaggar.getUnlocalizedName().substring(5));

        sanguiniteDaggar = (new ItemBaseDagger(Item.ToolMaterial.valueOf("SANGUINITE"), "sanguinite_daggerIron")).setCreativeTab(tabExampleMod).setUnlocalizedName("daggerSanguinite");
        GameRegistry.registerItem(sanguiniteDaggar, sanguiniteDaggar.getUnlocalizedName().substring(5));

        kalendriteDaggar = (new ItemBaseDagger(Item.ToolMaterial.valueOf("KALENDRITE"), "kalendrite_daggerIron")).setCreativeTab(tabExampleMod).setUnlocalizedName("daggerKalendrite");
        GameRegistry.registerItem(kalendriteDaggar, kalendriteDaggar.getUnlocalizedName().substring(5));

        vyroxeresDaggar = (new ItemBaseDagger(Item.ToolMaterial.valueOf("VYROXERES"), "vyroxeres_daggerIron")).setCreativeTab(tabExampleMod).setUnlocalizedName("daggerVyroxeres");
        GameRegistry.registerItem(vyroxeresDaggar, vyroxeresDaggar.getUnlocalizedName().substring(5));

        ceruclaseDaggar = (new ItemBaseDagger(Item.ToolMaterial.valueOf("CERUCLASE"), "ceruclase_daggerIron")).setCreativeTab(tabExampleMod).setUnlocalizedName("daggerCeruclase");
        GameRegistry.registerItem(ceruclaseDaggar, ceruclaseDaggar.getUnlocalizedName().substring(5));

        oureclaseDaggar = (new ItemBaseDagger(Item.ToolMaterial.valueOf("OURECLASE"), "oureclase_daggerIron")).setCreativeTab(tabExampleMod).setUnlocalizedName("daggerOureclase");
        GameRegistry.registerItem(oureclaseDaggar, oureclaseDaggar.getUnlocalizedName().substring(5));

        orichalcumDaggar = (new ItemBaseDagger(Item.ToolMaterial.valueOf("ORICHALCUM"), "orichalcum_daggerIron")).setCreativeTab(tabExampleMod).setUnlocalizedName("daggerOrichalcum");
        GameRegistry.registerItem(orichalcumDaggar, orichalcumDaggar.getUnlocalizedName().substring(5));

        ignatiusDaggar = (new ItemBaseDagger(Item.ToolMaterial.valueOf("IGNATIUS"), "ignatius_daggerIron")).setCreativeTab(tabExampleMod).setUnlocalizedName("daggerIgnatius");
        GameRegistry.registerItem(ignatiusDaggar, ignatiusDaggar.getUnlocalizedName().substring(5));

        midasiumDaggar = (new ItemBaseDagger(Item.ToolMaterial.valueOf("MIDASIUM"), "midasium_daggerIron")).setCreativeTab(tabExampleMod).setUnlocalizedName("daggerMidasium");
        GameRegistry.registerItem(midasiumDaggar, midasiumDaggar.getUnlocalizedName().substring(5));

        carmotDaggar = (new ItemBaseDagger(Item.ToolMaterial.valueOf("CARMOT"), "carmot_daggerIron")).setCreativeTab(tabExampleMod).setUnlocalizedName("daggerCarmot");
        GameRegistry.registerItem(carmotDaggar, carmotDaggar.getUnlocalizedName().substring(5));

        astralSilverDaggar = (new ItemBaseDagger(Item.ToolMaterial.valueOf("ASTRAL_SILVER"), "astralSilver_daggerIron")).setCreativeTab(tabExampleMod).setUnlocalizedName("daggerAstralSilver");
        GameRegistry.registerItem(astralSilverDaggar, astralSilverDaggar.getUnlocalizedName().substring(5));

        platinumDaggar = (new ItemBaseDagger(Item.ToolMaterial.valueOf("PLATINUM"), "platinum_daggerIron")).setCreativeTab(tabExampleMod).setUnlocalizedName("daggerPlatinum");
        GameRegistry.registerItem(platinumDaggar, platinumDaggar.getUnlocalizedName().substring(5));

        shadowIronDaggar = (new ItemBaseDagger(Item.ToolMaterial.valueOf("SHADOW_IRON"), "shadowIron_daggerIron")).setCreativeTab(tabExampleMod).setUnlocalizedName("daggerShadowIron");
        GameRegistry.registerItem(shadowIronDaggar, shadowIronDaggar.getUnlocalizedName().substring(5));

        eximiteDaggar = (new ItemBaseDagger(Item.ToolMaterial.valueOf("EXIMITE"), "eximite_daggerIron")).setCreativeTab(tabExampleMod).setUnlocalizedName("daggerEximite");
        GameRegistry.registerItem(eximiteDaggar, eximiteDaggar.getUnlocalizedName().substring(5));



        smokeVent = new BlockSmokeVent();
        GameRegistry.registerBlock(smokeVent,smokeVent.getUnlocalizedName());
        blockGoldPile = new BlockGoldPile().setBlockName("blockGoldPile");
        GameRegistry.registerBlock(blockGoldPile,blockGoldPile.getUnlocalizedName().substring(5));
        // ── Lightning dragon blocks ──────────────────────────────────────────
        blockCrackledGrass = new com.example.examplemod.block.BlockCrackledGround(
                net.minecraft.block.material.Material.grass, "crackled_grass",
                net.minecraft.init.Blocks.grass, 0, 0.6F, 0F);
        GameRegistry.registerBlock(blockCrackledGrass, "crackled_grass");
        blockCrackledDirt = new com.example.examplemod.block.BlockCrackledGround(
                net.minecraft.block.material.Material.ground, "crackled_dirt",
                net.minecraft.init.Blocks.dirt, 0, 0.5F, 0F);
        GameRegistry.registerBlock(blockCrackledDirt, "crackled_dirt");
        blockCrackledStone = new com.example.examplemod.block.BlockCrackledGround(
                net.minecraft.block.material.Material.rock, "crackled_stone",
                net.minecraft.init.Blocks.stone, 0, 1.5F, 10F);
        GameRegistry.registerBlock(blockCrackledStone, "crackled_stone");
        blockCrackledCobblestone = new com.example.examplemod.block.BlockCrackledGround(
                net.minecraft.block.material.Material.rock, "crackled_cobblestone",
                net.minecraft.init.Blocks.cobblestone, 0, 2F, 10F);
        GameRegistry.registerBlock(blockCrackledCobblestone, "crackled_cobblestone");
        blockCrackledGravel = new com.example.examplemod.block.BlockCrackledGravel();
        GameRegistry.registerBlock(blockCrackledGravel, "crackled_gravel");
        blockAsh = new com.example.examplemod.block.BlockAsh() {
            { setBlockName("ash"); setBlockTextureName("examplemod:ash"); }
        };
        GameRegistry.registerBlock(blockAsh, "ash");
        // Lightning dragon items
        lightningdragonScales = new com.example.examplemod.item.ItemFireDragonScales("dragonscales_electric", "electric");
        GameRegistry.registerItem(lightningdragonScales, "dragonscales_electric");
        lightningdragonScalesAmethyst = new com.example.examplemod.item.ItemFireDragonScales("dragonscales_amethyst", "amythest");
        GameRegistry.registerItem(lightningdragonScalesAmethyst, "dragonscales_amethyst");
        lightningdragonScalesCopper = new com.example.examplemod.item.ItemFireDragonScales("dragonscales_copper", "copper");
        GameRegistry.registerItem(lightningdragonScalesCopper, "dragonscales_copper");
        lightningdragonScalesBlack = new com.example.examplemod.item.ItemFireDragonScales("dragonscales_black", "black");
        GameRegistry.registerItem(lightningdragonScalesBlack, "dragonscales_black");
        lightningdragonFlesh = new com.example.examplemod.item.ItemIceDragonFlesh() {
            { setUnlocalizedName("lightning_dragon_flesh"); setTextureName("examplemod:lightning_dragon_meat"); }
        };
        GameRegistry.registerItem(lightningdragonFlesh, "lightning_dragon_flesh");
        lightningdragonBlood = new net.minecraft.item.Item();
        lightningdragonBlood.setUnlocalizedName("lightning_dragon_blood");
        lightningdragonBlood.setTextureName("examplemod:lightning_dragon_blood");
        lightningdragonBlood.setCreativeTab(tabExampleMod);
        GameRegistry.registerItem(lightningdragonBlood, "lightning_dragon_blood");
        lightningdragonHeart = new net.minecraft.item.Item();
        lightningdragonHeart.setUnlocalizedName("lightning_dragon_heart");
        lightningdragonHeart.setTextureName("examplemod:lightning_dragon_heart");
        lightningdragonHeart.setCreativeTab(tabExampleMod);
        GameRegistry.registerItem(lightningdragonHeart, "lightning_dragon_heart");
        itemLightningDragonSkull = new com.example.examplemod.item.ItemDragonSkull(2, "dragon_skull_lightning");
        GameRegistry.registerItem(itemLightningDragonSkull, "lightning_dragon_skull");
        lightningScaleArmorMaterial = net.minecraftforge.common.util.EnumHelper.addArmorMaterial(
                "LightningDragonScales", 36, new int[]{5, 7, 9, 5}, 15);
        lgScaleHelmetElectric  = new com.example.examplemod.item.ItemDragonScaleArmor(lightningScaleArmorMaterial,16,0,"lightning","electric");
        GameRegistry.registerItem(lgScaleHelmetElectric,  "lg_scale_helmet_electric");
        lgScaleChestElectric   = new com.example.examplemod.item.ItemDragonScaleArmor(lightningScaleArmorMaterial,16,1,"lightning","electric");
        GameRegistry.registerItem(lgScaleChestElectric,   "lg_scale_chest_electric");
        lgScaleLegsElectric    = new com.example.examplemod.item.ItemDragonScaleArmor(lightningScaleArmorMaterial,16,2,"lightning","electric");
        GameRegistry.registerItem(lgScaleLegsElectric,    "lg_scale_legs_electric");
        lgScaleBootsElectric   = new com.example.examplemod.item.ItemDragonScaleArmor(lightningScaleArmorMaterial,16,3,"lightning","electric");
        GameRegistry.registerItem(lgScaleBootsElectric,   "lg_scale_boots_electric");
        lgScaleHelmetAmethyst  = new com.example.examplemod.item.ItemDragonScaleArmor(lightningScaleArmorMaterial,16,0,"lightning","amythest");
        GameRegistry.registerItem(lgScaleHelmetAmethyst,  "lg_scale_helmet_amethyst");
        lgScaleChestAmethyst   = new com.example.examplemod.item.ItemDragonScaleArmor(lightningScaleArmorMaterial,16,1,"lightning","amythest");
        GameRegistry.registerItem(lgScaleChestAmethyst,   "lg_scale_chest_amethyst");
        lgScaleLegsAmethyst    = new com.example.examplemod.item.ItemDragonScaleArmor(lightningScaleArmorMaterial,16,2,"lightning","amythest");
        GameRegistry.registerItem(lgScaleLegsAmethyst,    "lg_scale_legs_amethyst");
        lgScaleBootsAmethyst   = new com.example.examplemod.item.ItemDragonScaleArmor(lightningScaleArmorMaterial,16,3,"lightning","amythest");
        GameRegistry.registerItem(lgScaleBootsAmethyst,   "lg_scale_boots_amethyst");
        lgScaleHelmetCopper    = new com.example.examplemod.item.ItemDragonScaleArmor(lightningScaleArmorMaterial,0,0,"lightning","copper");
        GameRegistry.registerItem(lgScaleHelmetCopper,    "lg_scale_helmet_copper");
        lgScaleChestCopper     = new com.example.examplemod.item.ItemDragonScaleArmor(lightningScaleArmorMaterial,0,1,"lightning","copper");
        GameRegistry.registerItem(lgScaleChestCopper,     "lg_scale_chest_copper");
        lgScaleLegsCopper      = new com.example.examplemod.item.ItemDragonScaleArmor(lightningScaleArmorMaterial,0,2,"lightning","copper");
        GameRegistry.registerItem(lgScaleLegsCopper,      "lg_scale_legs_copper");
        lgScaleBootsCopper     = new com.example.examplemod.item.ItemDragonScaleArmor(lightningScaleArmorMaterial,0,3,"lightning","copper");
        GameRegistry.registerItem(lgScaleBootsCopper,     "lg_scale_boots_copper");
        lgScaleHelmetBlack     = new com.example.examplemod.item.ItemDragonScaleArmor(lightningScaleArmorMaterial,0,0,"lightning","black");
        GameRegistry.registerItem(lgScaleHelmetBlack,     "lg_scale_helmet_black");
        lgScaleChestBlack      = new com.example.examplemod.item.ItemDragonScaleArmor(lightningScaleArmorMaterial,0,1,"lightning","black");
        GameRegistry.registerItem(lgScaleChestBlack,      "lg_scale_chest_black");
        lgScaleLegsBlack       = new com.example.examplemod.item.ItemDragonScaleArmor(lightningScaleArmorMaterial,0,2,"lightning","black");
        GameRegistry.registerItem(lgScaleLegsBlack,       "lg_scale_legs_black");
        lgScaleBootsBlack      = new com.example.examplemod.item.ItemDragonScaleArmor(lightningScaleArmorMaterial,0,3,"lightning","black");
        GameRegistry.registerItem(lgScaleBootsBlack,      "lg_scale_boots_black");
        cpw.mods.fml.common.registry.EntityRegistry.registerModEntity(
                com.example.examplemod.entities.EntityLightningDragon.class,
                "EntityLightningDragon", 213, instance, 200, 3, true);
        cpw.mods.fml.common.registry.EntityRegistry.registerModEntity(
                com.example.examplemod.entities.EntityDragonLightningCharge.class,
                "EntityDragonLightningCharge", 214, instance, 64, 10, true);
        cpw.mods.fml.common.registry.EntityRegistry.registerModEntity(
                com.example.examplemod.entities.EntityDragonLightningBolt.class,
                "EntityDragonLightningBolt", 215, instance, 64, 1, true);

        // ── Ice dragon blocks ──────────────────────────────────────────────
        blockFrozenGrass = new com.example.examplemod.block.BlockFrozenGround(
                net.minecraft.block.material.Material.grass, "frozen_grass",
                net.minecraft.init.Blocks.grass, 0, 0.6F, 0F);
        GameRegistry.registerBlock(blockFrozenGrass, "frozen_grass");
        blockFrozenDirt = new com.example.examplemod.block.BlockFrozenGround(
                net.minecraft.block.material.Material.ground, "frozen_dirt",
                net.minecraft.init.Blocks.dirt, 0, 0.5F, 0F);
        GameRegistry.registerBlock(blockFrozenDirt, "frozen_dirt");
        blockFrozenStone = new com.example.examplemod.block.BlockFrozenGround(
                net.minecraft.block.material.Material.rock, "frozen_stone",
                net.minecraft.init.Blocks.stone, 0, 1.5F, 10F);
        GameRegistry.registerBlock(blockFrozenStone, "frozen_stone");
        blockFrozenCobblestone = new com.example.examplemod.block.BlockFrozenGround(
                net.minecraft.block.material.Material.rock, "frozen_cobblestone",
                net.minecraft.init.Blocks.cobblestone, 0, 2F, 10F);
        GameRegistry.registerBlock(blockFrozenCobblestone, "frozen_cobblestone");
        blockFrozenGravel = new com.example.examplemod.block.BlockFrozenGravel();
        GameRegistry.registerBlock(blockFrozenGravel, "frozen_gravel");
        blockFrozenSplinters = new com.example.examplemod.block.BlockFrozenSplinters();
        GameRegistry.registerBlock(blockFrozenSplinters, "frozen_splinters");
        blockDragonIce = new com.example.examplemod.block.BlockDragonIce();
        GameRegistry.registerBlock(blockDragonIce, "dragon_ice");
        blockSilverPile = new com.example.examplemod.block.BlockSilverPile();
        GameRegistry.registerBlock(blockSilverPile, "silverpile");
        blockIceSpikes = new com.example.examplemod.block.BlockIceSpikes();
        GameRegistry.registerBlock(blockIceSpikes, "dragon_ice_spikes");

        // ── Ice dragon items ────────────────────────────────────────────────
        icedragonScales = new com.example.examplemod.item.ItemFireDragonScales("dragonscales_blue", "blue");
        GameRegistry.registerItem(icedragonScales, "dragonscales_blue");
        icedragonScalesWhite = new com.example.examplemod.item.ItemFireDragonScales("dragonscales_white", "white");
        GameRegistry.registerItem(icedragonScalesWhite, "dragonscales_white");
        icedragonScalesSapphire = new com.example.examplemod.item.ItemFireDragonScales("dragonscales_sapphire", "sapphire");
        GameRegistry.registerItem(icedragonScalesSapphire, "dragonscales_sapphire");
        icedragonScalesSilver = new com.example.examplemod.item.ItemFireDragonScales("dragonscales_silver", "silver");
        GameRegistry.registerItem(icedragonScalesSilver, "dragonscales_silver");
        icedragonFlesh = new com.example.examplemod.item.ItemIceDragonFlesh();
        GameRegistry.registerItem(icedragonFlesh, "ice_dragon_flesh");
        icedragonBlood = new net.minecraft.item.Item();
        icedragonBlood.setUnlocalizedName("ice_dragon_blood");
        icedragonBlood.setTextureName("examplemod:ice_dragon_blood");
        icedragonBlood.setCreativeTab(tabExampleMod);
        GameRegistry.registerItem(icedragonBlood, "ice_dragon_blood");
        icedragonHeart = new net.minecraft.item.Item();
        icedragonHeart.setUnlocalizedName("ice_dragon_heart");
        icedragonHeart.setTextureName("examplemod:ice_dragon_heart");
        icedragonHeart.setCreativeTab(tabExampleMod);
        GameRegistry.registerItem(icedragonHeart, "ice_dragon_heart");
        // Ice dragon scale player armor
        iceScaleArmorMaterial = net.minecraftforge.common.util.EnumHelper.addArmorMaterial(
                "IceDragonScales", 36, new int[]{5, 7, 9, 5}, 15);
        iceScaleHelmetBlue    = new com.example.examplemod.item.ItemDragonScaleArmor(iceScaleArmorMaterial,0,0,"ice","blue");
        GameRegistry.registerItem(iceScaleHelmetBlue,    "ice_scale_helmet_blue");
        iceScaleChestBlue     = new com.example.examplemod.item.ItemDragonScaleArmor(iceScaleArmorMaterial,0,1,"ice","blue");
        GameRegistry.registerItem(iceScaleChestBlue,     "ice_scale_chest_blue");
        iceScaleLegsBlue      = new com.example.examplemod.item.ItemDragonScaleArmor(iceScaleArmorMaterial,0,2,"ice","blue");
        GameRegistry.registerItem(iceScaleLegsBlue,      "ice_scale_legs_blue");
        iceScaleBootsBlue     = new com.example.examplemod.item.ItemDragonScaleArmor(iceScaleArmorMaterial,0,3,"ice","blue");
        GameRegistry.registerItem(iceScaleBootsBlue,     "ice_scale_boots_blue");
        iceScaleHelmetWhite   = new com.example.examplemod.item.ItemDragonScaleArmor(iceScaleArmorMaterial,0,0,"ice","white");
        GameRegistry.registerItem(iceScaleHelmetWhite,   "ice_scale_helmet_white");
        iceScaleChestWhite    = new com.example.examplemod.item.ItemDragonScaleArmor(iceScaleArmorMaterial,0,1,"ice","white");
        GameRegistry.registerItem(iceScaleChestWhite,    "ice_scale_chest_white");
        iceScaleLegsWhite     = new com.example.examplemod.item.ItemDragonScaleArmor(iceScaleArmorMaterial,0,2,"ice","white");
        GameRegistry.registerItem(iceScaleLegsWhite,     "ice_scale_legs_white");
        iceScaleBootsWhite    = new com.example.examplemod.item.ItemDragonScaleArmor(iceScaleArmorMaterial,0,3,"ice","white");
        GameRegistry.registerItem(iceScaleBootsWhite,    "ice_scale_boots_white");
        iceScaleHelmetSapphire= new com.example.examplemod.item.ItemDragonScaleArmor(iceScaleArmorMaterial,0,0,"ice","sapphire");
        GameRegistry.registerItem(iceScaleHelmetSapphire,"ice_scale_helmet_sapphire");
        iceScaleChestSapphire = new com.example.examplemod.item.ItemDragonScaleArmor(iceScaleArmorMaterial,0,1,"ice","sapphire");
        GameRegistry.registerItem(iceScaleChestSapphire, "ice_scale_chest_sapphire");
        iceScaleLegssSapphire = new com.example.examplemod.item.ItemDragonScaleArmor(iceScaleArmorMaterial,0,2,"ice","sapphire");
        GameRegistry.registerItem(iceScaleLegssSapphire, "ice_scale_legs_sapphire");
        iceScaleBootsSapphire = new com.example.examplemod.item.ItemDragonScaleArmor(iceScaleArmorMaterial,0,3,"ice","sapphire");
        GameRegistry.registerItem(iceScaleBootsSapphire, "ice_scale_boots_sapphire");
        iceScaleHelmetSilver  = new com.example.examplemod.item.ItemDragonScaleArmor(iceScaleArmorMaterial,0,0,"ice","silver");
        GameRegistry.registerItem(iceScaleHelmetSilver,  "ice_scale_helmet_silver");
        iceScaleChestSilver   = new com.example.examplemod.item.ItemDragonScaleArmor(iceScaleArmorMaterial,0,1,"ice","silver");
        GameRegistry.registerItem(iceScaleChestSilver,   "ice_scale_chest_silver");
        iceScaleLegs_Silver   = new com.example.examplemod.item.ItemDragonScaleArmor(iceScaleArmorMaterial,0,2,"ice","silver");
        GameRegistry.registerItem(iceScaleLegs_Silver,   "ice_scale_legs_silver");
        iceScaleBootsSilver   = new com.example.examplemod.item.ItemDragonScaleArmor(iceScaleArmorMaterial,0,3,"ice","silver");
        GameRegistry.registerItem(iceScaleBootsSilver,   "ice_scale_boots_silver");
        // Register EntityIceDragon, EntityDragonIceCharge
        cpw.mods.fml.common.registry.EntityRegistry.registerModEntity(
                com.example.examplemod.entities.EntityIceDragon.class,
                "EntityIceDragon", 211, instance, 200, 3, true);
        cpw.mods.fml.common.registry.EntityRegistry.registerModEntity(
                com.example.examplemod.entities.EntityDragonIceCharge.class,
                "EntityDragonIceCharge", 212, instance, 64, 10, true);

        // Fire dragon roost blocks
        blockCharedGrass = new com.example.examplemod.block.BlockCharedGround(
                net.minecraft.block.material.Material.grass, "chared_grass",
                net.minecraft.init.Blocks.grass, 0, 0.6F, 0F);
        GameRegistry.registerBlock(blockCharedGrass, "chared_grass");
        blockCharedDirt = new com.example.examplemod.block.BlockCharedGround(
                net.minecraft.block.material.Material.ground, "chared_dirt",
                net.minecraft.init.Blocks.dirt, 0, 0.5F, 0F);
        GameRegistry.registerBlock(blockCharedDirt, "chared_dirt");
        blockCharedStone = new com.example.examplemod.block.BlockCharedGround(
                net.minecraft.block.material.Material.rock, "chared_stone",
                net.minecraft.init.Blocks.stone, 0, 1.5F, 10F);
        GameRegistry.registerBlock(blockCharedStone, "chared_stone");
        blockCharedCobblestone = new com.example.examplemod.block.BlockCharedGround(
                net.minecraft.block.material.Material.rock, "chared_cobblestone",
                net.minecraft.init.Blocks.cobblestone, 0, 2F, 10F);
        GameRegistry.registerBlock(blockCharedCobblestone, "chared_cobblestone");
        blockCharedGravel = new com.example.examplemod.block.BlockCharedGravel();
        GameRegistry.registerBlock(blockCharedGravel, "chared_gravel");
        blockEctoplasm = new BlockEctoplasm().setBlockName("ectoplasm");
        GameRegistry.registerBlock(blockEctoplasm,blockEctoplasm.getUnlocalizedName().substring(5));
        EnumSkullType.initItems();
        itemCyclopsSkull = GameRegistry.findItem("examplemod","cyclops_skull");
        itemStructureSpawner = new ItemStructureSpawner() ;
        GameRegistry.registerItem(itemStructureSpawner,itemStructureSpawner.getUnlocalizedName().substring(5));
        testWand = new TestWand() ;
        GameRegistry.registerItem(testWand,testWand.getUnlocalizedName().substring(5));

        WormSummon = new ItemWyrmSummon() ;
        WormSummon.setTextureName("examplemod:idol_sprite_32");
        WormSummon.setUnlocalizedName("ItemWormSummon");
        GameRegistry.registerItem(WormSummon,WormSummon.getUnlocalizedName().substring(5));

        WormSword = new ItemWyrmBlade(Item.ToolMaterial.valueOf("TARTARITE")) ;
        WormSword.setUnlocalizedName("ItemWyrmBlade");
        GameRegistry.registerItem(WormSword,WormSword.getUnlocalizedName().substring(5));

        DepthGem = new Item();
        DepthGem.setUnlocalizedName("ItemDepthGem");
        DepthGem.setTextureName("examplemod:vulcan");
        GameRegistry.registerItem(DepthGem,DepthGem.getUnlocalizedName().substring(5));

        wyrmMirror = new ItemSurfaceRecall();
        wyrmMirror.setUnlocalizedName("wyrmMirror");
        wyrmMirror.setTextureName("examplemod:wyrm_mirror");
        GameRegistry.registerItem(wyrmMirror,wyrmMirror.getUnlocalizedName().substring(5));

        testStatureSpawner = new TestStatueSpawner();
        GameRegistry.registerItem(testStatureSpawner, testStatureSpawner.getUnlocalizedName().substring(5));

        demonicOffering = new Item().setCreativeTab(tabExampleMod).setTextureName("examplemod:demonic_offering").setUnlocalizedName("demonic_offering");
        GameRegistry.registerItem(demonicOffering,demonicOffering.getUnlocalizedName().substring(5));
        swampEffigy = new Item().setCreativeTab(tabExampleMod).setTextureName("examplemod:swamp_effigy").setUnlocalizedName("swamp_effigy");
        GameRegistry.registerItem(swampEffigy,swampEffigy.getUnlocalizedName().substring(5));
        twilightStar = new Item().setCreativeTab(tabExampleMod).setTextureName("examplemod:twilight_star").setUnlocalizedName("twilight_star");
        GameRegistry.registerItem(twilightStar,twilightStar.getUnlocalizedName().substring(5));


        shinyScales = new Item().setCreativeTab(tabExampleMod).setTextureName("examplemod:shiny_scales").setUnlocalizedName("shiny_scales");
        GameRegistry.registerItem(shinyScales,shinyScales.getUnlocalizedName().substring(5));
        sirenTear = new Item().setCreativeTab(tabExampleMod).setTextureName("examplemod:siren_tear").setUnlocalizedName("siren_tear");
        GameRegistry.registerItem(sirenTear,sirenTear.getUnlocalizedName().substring(5));
        hippoFin = new Item().setCreativeTab(tabExampleMod).setTextureName("examplemod:hippocampus_fin").setUnlocalizedName("hippocampus_fin");
        GameRegistry.registerItem(hippoFin,hippoFin.getUnlocalizedName().substring(5));
        hippoSlapper = new ItemHippocampusSlapper().setCreativeTab(tabExampleMod).setTextureName("examplemod:hippocampus_slapper").setUnlocalizedName("hippocampus_slapper");
        GameRegistry.registerItem(hippoSlapper,hippoSlapper.getUnlocalizedName().substring(5));
        //sirenFlute = new SirenFlute().setCreativeTab(tabExampleMod);
        // GameRegistry.registerItem(sirenFlute,sirenFlute.getUnlocalizedName().substring(5));
        trollTusk = new Item().setCreativeTab(tabExampleMod).setTextureName("examplemod:troll_tusk").setUnlocalizedName("troll_tusk");
        GameRegistry.registerItem(trollTusk,trollTusk.getUnlocalizedName().substring(5));


        sheepDisguiseHelmet = new ItemSheepDisguise(SHEEP_DISGUISE, 0, 0)
                .setUnlocalizedName("sheepDisguiseHelmet")
                .setTextureName("examplemod" + ":sheep_helmet");
        sheepDisguiseChestplate = new ItemSheepDisguise(SHEEP_DISGUISE, 0, 1)
                .setUnlocalizedName("sheepDisguiseChestplate")
                .setTextureName("examplemod" + ":sheep_chestplate");
        sheepDisguiseLeggings = new ItemSheepDisguise(SHEEP_DISGUISE, 2, 2)
                .setUnlocalizedName("sheepDisguiseLeggings")
                .setTextureName("examplemod" + ":sheep_leggings");
        sheepDisguiseBoots = new ItemSheepDisguise(SHEEP_DISGUISE, 0, 3)
                .setUnlocalizedName("sheepDisguiseBoots")
                .setTextureName("examplemod" + ":sheep_boots");

        // Register the armor items with the GameRegistry
        GameRegistry.registerItem(sheepDisguiseHelmet, "sheepDisguiseHelmet");
        GameRegistry.registerItem(sheepDisguiseChestplate, "sheepDisguiseChestplate");
        GameRegistry.registerItem(sheepDisguiseLeggings, "sheepDisguiseLeggings");
        GameRegistry.registerItem(sheepDisguiseBoots, "sheepDisguiseBoots");



        // --- Tier 1: Very Low (common) – Slowest draws (~25–26F) ---
        brassBow = new CustomBow(450, MoreBows.ARROW_TYPE_NOT_CUSTOM, 1.0, false, 26.0F, EnumRarity.common,
                GameRegistry.findItemStack("Metallurgy", "metallurgy.ingotBrass", 1))
                .setCreativeTab(tabExampleMod)
                .setTextureName("examplemod:bow/brass_Bow")
                .setUnlocalizedName("brass_bow");
        GameRegistry.registerItem(brassBow, brassBow.getUnlocalizedName().substring(5));

        silverBow = new CustomBow(460, MoreBows.ARROW_TYPE_NOT_CUSTOM, 1.05, false, 25.0F, EnumRarity.common,
                GameRegistry.findItemStack("Metallurgy", "ingotSilver", 1))
                .setCreativeTab(tabExampleMod)
                .setTextureName("examplemod:bow/silver_Bow")
                .setUnlocalizedName("silver_bow");
        GameRegistry.registerItem(silverBow, silverBow.getUnlocalizedName().substring(5));

        midasiumBow = new CustomBow(470, MoreBows.ARROW_TYPE_NOT_CUSTOM, 1.1, false, 25.0F, EnumRarity.common,
                GameRegistry.findItemStack("Metallurgy", "ingotMidasium", 1))
                .setCreativeTab(tabExampleMod)
                .setTextureName("examplemod:bow/midasium_Bow")
                .setUnlocalizedName("midasium_bow");
        GameRegistry.registerItem(midasiumBow, midasiumBow.getUnlocalizedName().substring(5));

        electrumBow = new CustomBow(480, MoreBows.ARROW_TYPE_NOT_CUSTOM, 1.1, false, 24.0F, EnumRarity.common,
                GameRegistry.findItemStack("Metallurgy", "ingotElectrum", 1))
                .setCreativeTab(tabExampleMod)
                .setTextureName("examplemod:bow/electrum_Bow")
                .setUnlocalizedName("electrum_bow");
        GameRegistry.registerItem(electrumBow, electrumBow.getUnlocalizedName().substring(5));

        prometheumBow = new CustomBow(480, MoreBows.ARROW_TYPE_NOT_CUSTOM, 1.05, false, 25.0F, EnumRarity.common,
                GameRegistry.findItemStack("Metallurgy", "ingotPrometheum", 1))
                .setCreativeTab(tabExampleMod)
                .setTextureName("examplemod:bow/prometheum_Bow")
                .setUnlocalizedName("prometheum_bow");
        GameRegistry.registerItem(prometheumBow, prometheumBow.getUnlocalizedName().substring(5));

        // --- Tier 2: Low–Mid (uncommon) – Faster draws (~18.0–16.0F) ---
        copperBow = new CustomBow(550, MoreBows.ARROW_TYPE_NOT_CUSTOM, 1.15, false, 18.0F, EnumRarity.uncommon,
                GameRegistry.findItemStack("Metallurgy", "ingotCopper", 1))
                .setCreativeTab(tabExampleMod)
                .setTextureName("examplemod:bow/copper_Bow")
                .setUnlocalizedName("copper_bow");
        GameRegistry.registerItem(copperBow, copperBow.getUnlocalizedName().substring(5));

        astralSilverBow = new CustomBow(560, MoreBows.ARROW_TYPE_NOT_CUSTOM, 1.15, false, 18.0F, EnumRarity.uncommon,
                GameRegistry.findItemStack("Metallurgy", "ingotAstralSilver", 1))
                .setCreativeTab(tabExampleMod)
                .setTextureName("examplemod:bow/astralSilver_Bow")
                .setUnlocalizedName("astralSilver_bow");
        GameRegistry.registerItem(astralSilverBow, astralSilverBow.getUnlocalizedName().substring(5));

        platinumBow = new CustomBow(570, MoreBows.ARROW_TYPE_NOT_CUSTOM, 1.2, false, 17.5F, EnumRarity.uncommon,
                GameRegistry.findItemStack("Metallurgy", "ingotPlatinum", 1))
                .setCreativeTab(tabExampleMod)
                .setTextureName("examplemod:bow/platinum_Bow")
                .setUnlocalizedName("platinum_bow");
        GameRegistry.registerItem(platinumBow, platinumBow.getUnlocalizedName().substring(5));

        bronzeBow = new CustomBow(580, MoreBows.ARROW_TYPE_NOT_CUSTOM, 1.2, false, 17.0F, EnumRarity.uncommon,
                GameRegistry.findItemStack("Metallurgy", "ingotBronze", 1))
                .setCreativeTab(tabExampleMod)
                .setTextureName("examplemod:bow/bronze_Bow")
                .setUnlocalizedName("bronze_bow");
        GameRegistry.registerItem(bronzeBow, bronzeBow.getUnlocalizedName().substring(5));

        deepIronBow = new CustomBow(590, MoreBows.ARROW_TYPE_NOT_CUSTOM, 1.25, false, 16.5F, EnumRarity.uncommon,
                GameRegistry.findItemStack("Metallurgy", "ingotDeepIron", 1))
                .setCreativeTab(tabExampleMod)
                .setTextureName("examplemod:bow/deepIron_Bow")
                .setUnlocalizedName("deepIron_bow");
        GameRegistry.registerItem(deepIronBow, deepIronBow.getUnlocalizedName().substring(5));

        hepatizonBow = new CustomBow(600, MoreBows.ARROW_TYPE_NOT_CUSTOM, 1.25, false, 16.5F, EnumRarity.uncommon,
                GameRegistry.findItemStack("Metallurgy", "ingotHepatizon", 1))
                .setCreativeTab(tabExampleMod)
                .setTextureName("examplemod:bow/hepatizon_Bow")
                .setUnlocalizedName("hepatizon_bow");
        GameRegistry.registerItem(hepatizonBow, hepatizonBow.getUnlocalizedName().substring(5));

        ignatiusBow = new CustomBow(600, MoreBows.ARROW_TYPE_NOT_CUSTOM, 1.3, false, 16.0F, EnumRarity.uncommon,
                GameRegistry.findItemStack("Metallurgy", "ingotIgnatius", 1))
                .setCreativeTab(tabExampleMod)
                .setTextureName("examplemod:bow/ignatius_Bow")
                .setUnlocalizedName("ignatius_bow");
        GameRegistry.registerItem(ignatiusBow, ignatiusBow.getUnlocalizedName().substring(5));

        // Missing entries added here:
        blackSteelBow = new CustomBow(600, MoreBows.ARROW_TYPE_NOT_CUSTOM, 1.3, false, 16.0F, EnumRarity.uncommon,
                GameRegistry.findItemStack("Metallurgy", "ingotBlackSteel", 1))
                .setCreativeTab(tabExampleMod)
                .setTextureName("examplemod:bow/blackSteel_Bow")
                .setUnlocalizedName("blackSteel_bow");
        GameRegistry.registerItem(blackSteelBow, blackSteelBow.getUnlocalizedName().substring(5));

        carmotBow = new CustomBow(575, MoreBows.ARROW_TYPE_NOT_CUSTOM, 1.2, false, 17.0F, EnumRarity.uncommon,
                GameRegistry.findItemStack("Metallurgy", "ingotCarmot", 1))
                .setCreativeTab(tabExampleMod)
                .setTextureName("examplemod:bow/carmot_Bow")
                .setUnlocalizedName("carmot_bow");
        GameRegistry.registerItem(carmotBow, carmotBow.getUnlocalizedName().substring(5));

        shadowIronBow = new CustomBow(610, MoreBows.ARROW_TYPE_NOT_CUSTOM, 1.3, false, 16.0F, EnumRarity.uncommon,
                GameRegistry.findItemStack("Metallurgy", "ingotShadowIron", 1))
                .setCreativeTab(tabExampleMod)
                .setTextureName("examplemod:bow/shadowIron_Bow")
                .setUnlocalizedName("shadowIron_bow");
        GameRegistry.registerItem(shadowIronBow, shadowIronBow.getUnlocalizedName().substring(5));

        // --- Tier 3: Mid (rare) – Faster draws (~12.0–10.5F) ---
        angmallenBow = new CustomBow(700, MoreBows.ARROW_TYPE_NOT_CUSTOM, 1.6, false, 12.0F, EnumRarity.rare,
                GameRegistry.findItemStack("Metallurgy", "ingotAngmallen", 1))
                .setCreativeTab(tabExampleMod)
                .setTextureName("examplemod:bow/angmallen_Bow")
                .setUnlocalizedName("angmallen_bow");
        GameRegistry.registerItem(angmallenBow, angmallenBow.getUnlocalizedName().substring(5));

        damascusSteelBow = new CustomBow(720, MoreBows.ARROW_TYPE_NOT_CUSTOM, 1.7, true, 11.0F, EnumRarity.rare,
                GameRegistry.findItemStack("Metallurgy", "ingotDamascusSteel", 1))
                .setCreativeTab(tabExampleMod)
                .setTextureName("examplemod:bow/damascusSteel_Bow")
                .setUnlocalizedName("damascusSteel_bow");
        GameRegistry.registerItem(damascusSteelBow, damascusSteelBow.getUnlocalizedName().substring(5));

        shadowSteelBow = new CustomBow(730, MoreBows.ARROW_TYPE_NOT_CUSTOM, 1.7, true, 11.0F, EnumRarity.rare,
                GameRegistry.findItemStack("Metallurgy", "ingotShadowSteel", 1))
                .setCreativeTab(tabExampleMod)
                .setTextureName("examplemod:bow/shadowSteel_Bow")
                .setUnlocalizedName("shadowSteel_bow");
        GameRegistry.registerItem(shadowSteelBow, shadowSteelBow.getUnlocalizedName().substring(5));

        steelBow = new CustomBow(740, MoreBows.ARROW_TYPE_NOT_CUSTOM, 1.75, false, 10.5F, EnumRarity.rare,
                GameRegistry.findItemStack("Metallurgy", "ingotSteel", 1))
                .setCreativeTab(tabExampleMod)
                .setTextureName("examplemod:bow/steel_Bow")
                .setUnlocalizedName("steel_bow");
        GameRegistry.registerItem(steelBow, steelBow.getUnlocalizedName().substring(5));

        oureclaseBow = new CustomBow(750, MoreBows.ARROW_TYPE_NOT_CUSTOM, 1.75, false, 10.5F, EnumRarity.rare,
                GameRegistry.findItemStack("Metallurgy", "ingotOureclase", 1))
                .setCreativeTab(tabExampleMod)
                .setTextureName("examplemod:bow/oureclase_Bow")
                .setUnlocalizedName("oureclase_bow");
        GameRegistry.registerItem(oureclaseBow, oureclaseBow.getUnlocalizedName().substring(5));

        vyroxeresBow = new CustomBow(760, MoreBows.ARROW_TYPE_NOT_CUSTOM, 1.8, false, 10.5F, EnumRarity.rare,
                GameRegistry.findItemStack("Metallurgy", "ingotVyroxeres", 1))
                .setCreativeTab(tabExampleMod)
                .setTextureName("examplemod:bow/vyroxeres_Bow")
                .setUnlocalizedName("vyroxeres_bow");
        GameRegistry.registerItem(vyroxeresBow, vyroxeresBow.getUnlocalizedName().substring(5));



        // --- Tier 4: High (epic) – Faster still (~6.0–5.0F) ---
        eximiteBow = new CustomBow(900, MoreBows.ARROW_TYPE_NOT_CUSTOM, 2.2, true, 6.0F, EnumRarity.epic,
                GameRegistry.findItemStack("Metallurgy", "ingotEximite", 1))
                .setCreativeTab(tabExampleMod)
                .setTextureName("examplemod:bow/eximite_Bow")
                .setUnlocalizedName("eximite_bow");
        GameRegistry.registerItem(eximiteBow, eximiteBow.getUnlocalizedName().substring(5));

        ceruclaseBow = new CustomBow(920, MoreBows.ARROW_TYPE_NOT_CUSTOM, 2.2, false, 6.0F, EnumRarity.epic,
                GameRegistry.findItemStack("Metallurgy", "ingotCeruclase", 1))
                .setCreativeTab(tabExampleMod)
                .setTextureName("examplemod:bow/ceruclase_Bow")
                .setUnlocalizedName("ceruclase_bow");
        GameRegistry.registerItem(ceruclaseBow, ceruclaseBow.getUnlocalizedName().substring(5));

        kalendriteBow = new CustomBow(930, MoreBows.ARROW_TYPE_NOT_CUSTOM, 2.3, false, 5.5F, EnumRarity.epic,
                GameRegistry.findItemStack("Metallurgy", "ingotKalendrite", 1))
                .setCreativeTab(tabExampleMod)
                .setTextureName("examplemod:bow/kalendrite_Bow")
                .setUnlocalizedName("kalendrite_bow");
        GameRegistry.registerItem(kalendriteBow, kalendriteBow.getUnlocalizedName().substring(5));

        mithrilBow = new CustomBow(940, MoreBows.ARROW_TYPE_NOT_CUSTOM, 2.3, false, 5.5F, EnumRarity.epic,
                GameRegistry.findItemStack("Metallurgy", "ingotMithril", 1))
                .setCreativeTab(tabExampleMod)
                .setTextureName("examplemod:bow/mithril_Bow")
                .setUnlocalizedName("mithril_bow");
        GameRegistry.registerItem(mithrilBow, mithrilBow.getUnlocalizedName().substring(5));

        desichalkosBow = new CustomBow(950, MoreBows.ARROW_TYPE_NOT_CUSTOM, 2.4, true, 5.0F, EnumRarity.epic,
                GameRegistry.findItemStack("Metallurgy", "ingotDesichalkos", 1))
                .setCreativeTab(tabExampleMod)
                .setTextureName("examplemod:bow/desichalkos_Bow")
                .setUnlocalizedName("desichalkos_bow");
        GameRegistry.registerItem(desichalkosBow, desichalkosBow.getUnlocalizedName().substring(5));

        inolashiteBow = new CustomBow(960, MoreBows.ARROW_TYPE_NOT_CUSTOM, 2.4, false, 5.0F, EnumRarity.epic,
                GameRegistry.findItemStack("Metallurgy", "ingotInolashite", 1))
                .setCreativeTab(tabExampleMod)
                .setTextureName("examplemod:bow/inolashite_Bow")
                .setUnlocalizedName("inolashite_bow");
        GameRegistry.registerItem(inolashiteBow, inolashiteBow.getUnlocalizedName().substring(5));

        quicksilverBow = new CustomBow(970, MoreBows.ARROW_TYPE_NOT_CUSTOM, 2.45, false, 5.0F, EnumRarity.epic,
                GameRegistry.findItemStack("Metallurgy", "ingotQuicksilver", 1))
                .setCreativeTab(tabExampleMod)
                .setTextureName("examplemod:bow/quicksilver_Bow")
                .setUnlocalizedName("quicksilver_bow");
        GameRegistry.registerItem(quicksilverBow, quicksilverBow.getUnlocalizedName().substring(5));

        // --- Tier 5: Top (epic) – Very Fast draws (range from ~4.5F to as low as 0.5F) ---
        orichalcumBow = new CustomBow(1200, MoreBows.ARROW_TYPE_NOT_CUSTOM, 3.2, true, 4.0F, EnumRarity.epic,
                GameRegistry.findItemStack("Metallurgy", "ingotOrichalcum", 1))
                .setCreativeTab(tabExampleMod)
                .setTextureName("examplemod:bow/orichalcum_Bow")
                .setUnlocalizedName("orichalcum_bow");
        GameRegistry.registerItem(orichalcumBow, orichalcumBow.getUnlocalizedName().substring(5));

        celenegilBow = new CustomBow(1220, MoreBows.ARROW_TYPE_NOT_CUSTOM, 3.3, true, 4.5F, EnumRarity.epic,
                GameRegistry.findItemStack("Metallurgy", "ingotCelenegil", 1))
                .setCreativeTab(tabExampleMod)
                .setTextureName("examplemod:bow/celenegil_Bow")
                .setUnlocalizedName("celenegil_bow");
        GameRegistry.registerItem(celenegilBow, celenegilBow.getUnlocalizedName().substring(5));

        sanguiniteBow = new CustomBow(1240, MoreBows.ARROW_TYPE_NOT_CUSTOM, 3.3, true, 4.0F, EnumRarity.epic,
                GameRegistry.findItemStack("Metallurgy", "ingotSanguinite", 1))
                .setCreativeTab(tabExampleMod)
                .setTextureName("examplemod:bow/sanguinite_Bow")
                .setUnlocalizedName("sanguinite_bow");
        GameRegistry.registerItem(sanguiniteBow, sanguiniteBow.getUnlocalizedName().substring(5));

        vulcaniteBow = new CustomBow(1210, MoreBows.ARROW_TYPE_NOT_CUSTOM, 3.25, true, 4.5F, EnumRarity.epic,
                GameRegistry.findItemStack("Metallurgy", "ingotVulcanite", 1))
                .setCreativeTab(tabExampleMod)
                .setTextureName("examplemod:bow/vulcanite_Bow")
                .setUnlocalizedName("vulcanite_bow");
        GameRegistry.registerItem(vulcaniteBow, vulcaniteBow.getUnlocalizedName().substring(5));

        amordrineBow = new CustomBow(1180, MoreBows.ARROW_TYPE_NOT_CUSTOM, 3.1, true, 2.0F, EnumRarity.epic,
                GameRegistry.findItemStack("Metallurgy", "ingotAmordrine", 1))
                .setCreativeTab(tabExampleMod)
                .setTextureName("examplemod:bow/amordrine_Bow")
                .setUnlocalizedName("amordrine_bow");
        GameRegistry.registerItem(amordrineBow, amordrineBow.getUnlocalizedName().substring(5));

        haderothBow = new CustomBow(1190, MoreBows.ARROW_TYPE_NOT_CUSTOM, 3.1, true, 1.0F, EnumRarity.epic,
                GameRegistry.findItemStack("Metallurgy", "ingotHaderoth", 1))
                .setCreativeTab(tabExampleMod)
                .setTextureName("examplemod:bow/haderoth_Bow")
                .setUnlocalizedName("haderoth_bow");
        GameRegistry.registerItem(haderothBow, haderothBow.getUnlocalizedName().substring(5));

        adamantineBow = new CustomBow(1250, MoreBows.ARROW_TYPE_NOT_CUSTOM, 3.4, true, 1.5F, EnumRarity.epic,
                GameRegistry.findItemStack("Metallurgy", "ingotAdamantine", 1))
                .setCreativeTab(tabExampleMod)
                .setTextureName("examplemod:bow/adamantine_Bow")
                .setUnlocalizedName("adamantine_bow");
        GameRegistry.registerItem(adamantineBow, adamantineBow.getUnlocalizedName().substring(5));

        atlarusBow = new CustomBow(1270, MoreBows.ARROW_TYPE_NOT_CUSTOM, 3.5, true, 3.0F, EnumRarity.epic,
                GameRegistry.findItemStack("Metallurgy", "ingotAtlarus", 1))
                .setCreativeTab(tabExampleMod)
                .setTextureName("examplemod:bow/atlarus_Bow")
                .setUnlocalizedName("atlarus_bow");
        GameRegistry.registerItem(atlarusBow, atlarusBow.getUnlocalizedName().substring(5));

        tartariteBow = new CustomBow(1300, MoreBows.ARROW_TYPE_NOT_CUSTOM, 3.5, true, 4.0F, EnumRarity.epic,
                GameRegistry.findItemStack("Metallurgy", "ingotTartarite", 1))
                .setCreativeTab(tabExampleMod)
                .setTextureName("examplemod:bow/tartarite_Bow")
                .setUnlocalizedName("tartarite_bow");
        GameRegistry.registerItem(tartariteBow, tartariteBow.getUnlocalizedName().substring(5));


//        spawnHuman = new HumanSpawner();
//        GameRegistry.registerItem(spawnHuman,spawnHuman.getUnlocalizedName().substring(5));
//        spawnHuman.setCreativeTab(tabExampleMod) ;
//        spawnFoglet = new FogletSpawner() ;
//        GameRegistry.registerItem(spawnFoglet,spawnFoglet.getUnlocalizedName().substring(5));
//        spawnFoglet.setCreativeTab(tabExampleMod) ;
//        spawnGoblin = new GoblinSpawner();
//        spawnGoblin.setCreativeTab(tabExampleMod) ;
//        GameRegistry.registerItem(spawnGoblin,spawnGoblin.getUnlocalizedName().substring(5));
//        spawnWendigo = new WendigoSpawner() ;
//        spawnWendigo.setCreativeTab(tabExampleMod) ;
//        GameRegistry.registerItem(spawnWendigo,spawnWendigo.getUnlocalizedName().substring(5));
//        spawnTroll = new TrollSpawner() ;
//        spawnTroll.setCreativeTab(tabExampleMod) ;
//        GameRegistry.registerItem(spawnTroll,spawnTroll.getUnlocalizedName().substring(5));
//        spawnVoidEye = new VoidEyeSpawner() ;
//        GameRegistry.registerItem(spawnVoidEye,spawnVoidEye.getUnlocalizedName().substring(5));
//        spawnLilSludge = new LilSludgeSpawner() ;
//        spawnLilSludge.setCreativeTab(tabExampleMod) ;
//        GameRegistry.registerItem(spawnLilSludge,spawnLilSludge.getUnlocalizedName().substring(5));
//        spawnSludgeLord = new SludgeLordSpawner() ;
//        spawnSludgeLord.setCreativeTab(tabExampleMod) ;
//        GameRegistry.registerItem(spawnSludgeLord,spawnSludgeLord.getUnlocalizedName().substring(5));
//        spawnUndertaker = new UndertakerSpawner() ;
//        GameRegistry.registerItem(spawnUndertaker,spawnUndertaker.getUnlocalizedName().substring(5));
//        spawnUndertaker.setCreativeTab(tabExampleMod) ;
//        spawnBoneWorm = new BoneWormSpawner() ;
//        GameRegistry.registerItem(spawnBoneWorm,spawnBoneWorm.getUnlocalizedName().substring(5));
//        spawnBoneWorm.setCreativeTab(tabExampleMod) ;
//        spawnUnburied = new UnburiedSpawner() ;
//        GameRegistry.registerItem(spawnUnburied,spawnUnburied.getUnlocalizedName().substring(5));
//        spawnUnburied.setCreativeTab(tabExampleMod) ;
//        spawnDemonEye = new DemonEyeSpawner() ;
//        GameRegistry.registerItem(spawnDemonEye,spawnDemonEye.getUnlocalizedName().substring(5));
//        spawnDemonEye.setCreativeTab(tabExampleMod) ;
//        spawnScarecrow = new ScarecrowSpawner() ;
//        GameRegistry.registerItem(spawnScarecrow,spawnScarecrow.getUnlocalizedName().substring(5));
//        spawnScarecrow.setCreativeTab(tabExampleMod);
//        spawnBanshee = new BansheeSpawner() ;
//        GameRegistry.registerItem(spawnBanshee,spawnBanshee.getUnlocalizedName().substring(5));
//        spawnBanshee.setCreativeTab(tabExampleMod);
//        spawnAvaton = new AvatonSpawner() ;
//        GameRegistry.registerItem(spawnAvaton,spawnAvaton.getUnlocalizedName().substring(5));
//        spawnAvaton.setCreativeTab(tabExampleMod);
//        spawnPingu = new PinguSpawner() ;
//        GameRegistry.registerItem(spawnPingu,spawnPingu.getUnlocalizedName().substring(5));
//        spawnPingu.setCreativeTab(tabExampleMod);
//        spawnSeaHag = new SeaHagSpawner();
//        GameRegistry.registerItem(spawnSeaHag,spawnSeaHag.getUnlocalizedName().substring(5));
//        spawnSeaHag.setCreativeTab(tabExampleMod);
//        spawnYeti = new YetiSpawner();
//        GameRegistry.registerItem(spawnYeti,spawnYeti.getUnlocalizedName().substring(5));
//        spawnYeti.setCreativeTab(tabExampleMod);
//        spawnGorilla = new GorillaSpawner();
//        GameRegistry.registerItem(spawnGorilla,spawnGorilla.getUnlocalizedName().substring(5));
//        spawnGorilla.setCreativeTab(tabExampleMod);
//        spawnWeta = new wetaSpawner();
//        GameRegistry.registerItem(spawnWeta,spawnWeta.getUnlocalizedName().substring(5));
//        spawnWeta.setCreativeTab(tabExampleMod);
//        spawnCactyrant = new CactyrantSpawner();
//        GameRegistry.registerItem(spawnCactyrant,spawnCactyrant.getUnlocalizedName().substring(5));
//        spawnCactyrant.setCreativeTab(tabExampleMod);
//        spawnImp = new ImpSpawner();
//        GameRegistry.registerItem(spawnImp,spawnImp.getUnlocalizedName().substring(5));
//        spawnImp.setCreativeTab(tabExampleMod);
//        spawnTarantulaHawk = new TarantulaHawkSpawner();
//        GameRegistry.registerItem(spawnTarantulaHawk, spawnTarantulaHawk.getUnlocalizedName().substring(5));
//        spawnTarantulaHawk.setCreativeTab(tabExampleMod);
//        deathWormSpawner = new DeathWormSpawner();
//        GameRegistry.registerItem(deathWormSpawner,deathWormSpawner.getUnlocalizedName().substring(5));
//        deathWormSpawner.setCreativeTab(tabExampleMod);
//        gorgonSpawner = new GorgonSpawner();
//        GameRegistry.registerItem(gorgonSpawner,gorgonSpawner.getUnlocalizedName().substring(5));
//        gorgonSpawner.setCreativeTab(tabExampleMod);
//        trollSpawner = new IFTrollSpawner();
//        GameRegistry.registerItem(trollSpawner,trollSpawner.getUnlocalizedName().substring(5));
//        trollSpawner.setCreativeTab(tabExampleMod);
//        cyclopsSpawner = new CyclopsSpawner();
//        GameRegistry.registerItem(cyclopsSpawner,cyclopsSpawner.getUnlocalizedName().substring(5));
//        cyclopsSpawner.setCreativeTab(tabExampleMod);
//        hippocampusSpawner = new HippocampusSpawner();
//        GameRegistry.registerItem(hippocampusSpawner, hippocampusSpawner.getUnlocalizedName().substring(5));
//        hippocampusSpawner.setCreativeTab(tabExampleMod);
//        hydraSpawner = new HydraSpawner() ;
//        GameRegistry.registerItem(hydraSpawner, hydraSpawner.getUnlocalizedName().substring(5));
//        hydraSpawner.setCreativeTab(tabExampleMod);
//        sirenSpawner = new SirenSpawner();
//        GameRegistry.registerItem(sirenSpawner, sirenSpawner.getUnlocalizedName().substring(5));
//        sirenSpawner.setCreativeTab(tabExampleMod);
//        itemTestSpawner = new TestSpawner();
//        GameRegistry.registerItem(itemTestSpawner, itemTestSpawner.getUnlocalizedName().substring(5));
//        itemTestSpawner.setCreativeTab(tabExampleMod);
//        seaSerpentSpawner = new SeaSerpentSpawner();
//        GameRegistry.registerItem(seaSerpentSpawner, seaSerpentSpawner.getUnlocalizedName().substring(5));
//        seaSerpentSpawner.setCreativeTab(tabExampleMod);
        // DinoPlacer = new DinoPlacer();
//        GameRegistry.registerItem(DinoPlacer, DinoPlacer.getUnlocalizedName().substring(5));
        // DinoPlacer.setCreativeTab(tabExampleMod);

        clearWand = new ItemClearArea();
        GameRegistry.registerItem(clearWand,clearWand.getUnlocalizedName());


        CyclopsEye = new CyclopsEye().setUnlocalizedName("ItemCyclopsEye").setTextureName("examplemod:cyclops_eye").setCreativeTab(tabExampleMod);
        GameRegistry.registerItem(CyclopsEye,CyclopsEye.getUnlocalizedName());
        gorgonHead = new ItemGorgonHead();
        GameRegistry.registerItem(gorgonHead,gorgonHead.getUnlocalizedName().substring(5));
        itemDeathwormEgg = new ItemDeathwormEgg();
        GameRegistry.registerItem(itemDeathwormEgg,itemDeathwormEgg.getUnlocalizedName().substring(5));

        // ── Fire dragon items ──────────────────────────────────────────────
        // Scale variants — texture names match I&F: dragonscales_red/green/bronze/gray
        // ── Fire dragon scale PLAYER armor ───────────────────────────────
        // ArmorMaterial: durability=36, reduction=[5,7,9,5], enchantability=15, toughness=2
        // 1.7.10 addArmorMaterial: name, textureName, durability, reductions[4], enchantability
        // (no toughness param in 1.7.10)
        // 1.7.10 addArmorMaterial: (name, durability, reductions[4], enchantability)
        fireScaleArmorMaterial = net.minecraftforge.common.util.EnumHelper.addArmorMaterial(
                "FireDragonScales", 36, new int[]{5, 7, 9, 5}, 15);
        // Red
        fireScaleHelmetRed    = new com.example.examplemod.item.ItemDragonScaleArmor(fireScaleArmorMaterial,0,0,"fire","red");
        GameRegistry.registerItem(fireScaleHelmetRed,    "fire_scale_helmet_red");
        fireScaleChestRed     = new com.example.examplemod.item.ItemDragonScaleArmor(fireScaleArmorMaterial,0,1,"fire","red");
        GameRegistry.registerItem(fireScaleChestRed,     "fire_scale_chest_red");
        fireScaleLegsRed      = new com.example.examplemod.item.ItemDragonScaleArmor(fireScaleArmorMaterial,0,2,"fire","red");
        GameRegistry.registerItem(fireScaleLegsRed,      "fire_scale_legs_red");
        fireScaleBootsRed     = new com.example.examplemod.item.ItemDragonScaleArmor(fireScaleArmorMaterial,0,3,"fire","red");
        GameRegistry.registerItem(fireScaleBootsRed,     "fire_scale_boots_red");
        // Green
        fireScaleHelmetGreen  = new com.example.examplemod.item.ItemDragonScaleArmor(fireScaleArmorMaterial,0,0,"fire","green");
        GameRegistry.registerItem(fireScaleHelmetGreen,  "fire_scale_helmet_green");
        fireScaleChestGreen   = new com.example.examplemod.item.ItemDragonScaleArmor(fireScaleArmorMaterial,0,1,"fire","green");
        GameRegistry.registerItem(fireScaleChestGreen,   "fire_scale_chest_green");
        fireScaleLegsGreen    = new com.example.examplemod.item.ItemDragonScaleArmor(fireScaleArmorMaterial,0,2,"fire","green");
        GameRegistry.registerItem(fireScaleLegsGreen,    "fire_scale_legs_green");
        fireScaleBootsGreen   = new com.example.examplemod.item.ItemDragonScaleArmor(fireScaleArmorMaterial,0,3,"fire","green");
        GameRegistry.registerItem(fireScaleBootsGreen,   "fire_scale_boots_green");
        // Bronze
        fireScaleHelmetBronze = new com.example.examplemod.item.ItemDragonScaleArmor(fireScaleArmorMaterial,0,0,"fire","bronze");
        GameRegistry.registerItem(fireScaleHelmetBronze, "fire_scale_helmet_bronze");
        fireScaleChestBronze  = new com.example.examplemod.item.ItemDragonScaleArmor(fireScaleArmorMaterial,0,1,"fire","bronze");
        GameRegistry.registerItem(fireScaleChestBronze,  "fire_scale_chest_bronze");
        fireScaleLogsBronze   = new com.example.examplemod.item.ItemDragonScaleArmor(fireScaleArmorMaterial,0,2,"fire","bronze");
        GameRegistry.registerItem(fireScaleLogsBronze,   "fire_scale_legs_bronze");
        fireScaleBootsBronze  = new com.example.examplemod.item.ItemDragonScaleArmor(fireScaleArmorMaterial,0,3,"fire","bronze");
        GameRegistry.registerItem(fireScaleBootsBronze,  "fire_scale_boots_bronze");
        // Gray
        fireScaleHelmetGray   = new com.example.examplemod.item.ItemDragonScaleArmor(fireScaleArmorMaterial,0,0,"fire","gray");
        GameRegistry.registerItem(fireScaleHelmetGray,   "fire_scale_helmet_gray");
        fireScaleChestGray    = new com.example.examplemod.item.ItemDragonScaleArmor(fireScaleArmorMaterial,0,1,"fire","gray");
        GameRegistry.registerItem(fireScaleChestGray,    "fire_scale_chest_gray");
        fireScaleLegsGray     = new com.example.examplemod.item.ItemDragonScaleArmor(fireScaleArmorMaterial,0,2,"fire","gray");
        GameRegistry.registerItem(fireScaleLegsGray,     "fire_scale_legs_gray");
        fireScaleBootsGray    = new com.example.examplemod.item.ItemDragonScaleArmor(fireScaleArmorMaterial,0,3,"fire","gray");
        GameRegistry.registerItem(fireScaleBootsGray,    "fire_scale_boots_gray");
        firedragonScales       = new com.example.examplemod.item.ItemFireDragonScales("dragonscales_red",    "red");
        GameRegistry.registerItem(firedragonScales, "dragonscales_red");
        firedragonScalesGreen  = new com.example.examplemod.item.ItemFireDragonScales("dragonscales_green",  "green");
        GameRegistry.registerItem(firedragonScalesGreen, "dragonscales_green");
        firedragonScalesBronze = new com.example.examplemod.item.ItemFireDragonScales("dragonscales_bronze", "bronze");
        GameRegistry.registerItem(firedragonScalesBronze, "dragonscales_bronze");
        firedragonScalesGray   = new com.example.examplemod.item.ItemFireDragonScales("dragonscales_gray",   "gray");
        GameRegistry.registerItem(firedragonScalesGray, "dragonscales_gray");
        dragonBone = new com.example.examplemod.item.ItemDragonBone();
        GameRegistry.registerItem(dragonBone, "dragon_bone");
        // Dragon bone tools
        boneTools = net.minecraftforge.common.util.EnumHelper.addToolMaterial(
                "Dragonbone", 4, 1660, 10.0F, 4.0F, 22);
        fireBoneTools = net.minecraftforge.common.util.EnumHelper.addToolMaterial(
                "FireDragonbone", 4, 2000, 10.0F, 5.5F, 22);
        itemDragonboneSword = new com.example.examplemod.item.ItemDragonboneSword(boneTools);
        GameRegistry.registerItem(itemDragonboneSword, "dragonbone_sword");
        itemDragonboneFireSword = new com.example.examplemod.item.ItemDragonboneFireSword(fireBoneTools);
        GameRegistry.registerItem(itemDragonboneFireSword, "dragonbone_sword_fire");
        itemDragonbonePickaxe = new com.example.examplemod.item.ItemDragonbonePickaxe(boneTools);
        GameRegistry.registerItem(itemDragonbonePickaxe, "dragonbone_pickaxe");
        itemDragonboneAxe = new com.example.examplemod.item.ItemDragonboneAxe(boneTools);
        GameRegistry.registerItem(itemDragonboneAxe, "dragonbone_axe");
        itemDragonboneShovel = new com.example.examplemod.item.ItemDragonboneShovel(boneTools);
        GameRegistry.registerItem(itemDragonboneShovel, "dragonbone_shovel");
        itemDragonboneHoe = new com.example.examplemod.item.ItemDragonboneHoe(boneTools);
        GameRegistry.registerItem(itemDragonboneHoe, "dragonbone_hoe");
        itemDragonboneArrow = new com.example.examplemod.item.ItemDragonboneArrow();
        GameRegistry.registerItem(itemDragonboneArrow, "dragonbone_arrow");
        itemDragonboneBow = new com.example.examplemod.item.ItemDragonboneBow();
      //  GameRegistry.registerItem(itemDragonboneBow, "dragonbone_bow");

        firedragonBlood = new com.example.examplemod.item.ItemFireDragonBlood();
        GameRegistry.registerItem(firedragonBlood, "fire_dragon_blood");
        firedragonHeart = new com.example.examplemod.item.ItemFireDragonHeart();
        GameRegistry.registerItem(firedragonHeart, "fire_dragon_heart");
        firedragonFlesh = new com.example.examplemod.item.ItemFireDragonFlesh();
        GameRegistry.registerItem(firedragonFlesh, "fire_dragon_flesh");

        // ── Dragon blocks ──────────────────────────────────────────────────
        // ── Dragon egg and meal ───────────────────────────────────────────────
        spawnEggItem = new com.example.examplemod.item.ItemExampleModSpawnEgg();
        GameRegistry.registerItem(spawnEggItem, "spawn_egg");

        // ── Dragon skull items ────────────────────────────────────────────────
        itemFireDragonSkull       = new com.example.examplemod.item.ItemDragonSkull(0, "dragon_skull_fire");
        GameRegistry.registerItem(itemFireDragonSkull, "dragon_skull_fire");
        // Dragon armor items for the dragon's own inventory GUI
        itemIceDragonSkull        = new com.example.examplemod.item.ItemDragonSkull(1, "dragon_skull_ice");
        GameRegistry.registerItem(itemIceDragonSkull, "dragon_skull_ice");

        blockDragonBone = new com.example.examplemod.block.BlockDragonBone();
        GameRegistry.registerBlock(blockDragonBone, "dragon_bone_block");
        // ── Dragon scale blocks (4 colors × 3 dragon types) ───────────────────
//        blockFireScalesRed    = new com.example.examplemod.block.BlockDragonScales("fire","red");
//        GameRegistry.registerBlock(blockFireScalesRed,    "dragonscales_fire_red");
//        blockFireScalesGreen  = new com.example.examplemod.block.BlockDragonScales("fire","green");
//        GameRegistry.registerBlock(blockFireScalesGreen,  "dragonscales_fire_green");
//        blockFireScalesBronze = new com.example.examplemod.block.BlockDragonScales("fire","bronze");
//        GameRegistry.registerBlock(blockFireScalesBronze, "dragonscales_fire_bronze");
//        blockFireScalesGray   = new com.example.examplemod.block.BlockDragonScales("fire","gray");
//        GameRegistry.registerBlock(blockFireScalesGray,   "dragonscales_fire_gray");
//        blockIceScalesBlue     = new com.example.examplemod.block.BlockDragonScales("ice","blue");
//        GameRegistry.registerBlock(blockIceScalesBlue,     "dragonscales_ice_blue");
//        blockIceScalesWhite    = new com.example.examplemod.block.BlockDragonScales("ice","white");
//        GameRegistry.registerBlock(blockIceScalesWhite,    "dragonscales_ice_white");
//        blockIceScalesSapphire = new com.example.examplemod.block.BlockDragonScales("ice","sapphire");
//        GameRegistry.registerBlock(blockIceScalesSapphire, "dragonscales_ice_sapphire");
//        blockIceScalesSilver   = new com.example.examplemod.block.BlockDragonScales("ice","silver");
//        GameRegistry.registerBlock(blockIceScalesSilver,   "dragonscales_ice_silver");
//        blockLightningScalesElectric = new com.example.examplemod.block.BlockDragonScales("lightning","electric");
//        GameRegistry.registerBlock(blockLightningScalesElectric, "dragonscales_lightning_electric");
//        blockLightningScalesAmethyst = new com.example.examplemod.block.BlockDragonScales("lightning","amythest");
//        GameRegistry.registerBlock(blockLightningScalesAmethyst, "dragonscales_lightning_amethyst");
//        blockLightningScalesCopper   = new com.example.examplemod.block.BlockDragonScales("lightning","copper");
//        GameRegistry.registerBlock(blockLightningScalesCopper,   "dragonscales_lightning_copper");
//        blockLightningScalesBlack    = new com.example.examplemod.block.BlockDragonScales("lightning","black");
//        GameRegistry.registerBlock(blockLightningScalesBlack,    "dragonscales_lightning_black");

        hippogryphEgg = new ItemHippogryphEgg();
        GameRegistry.registerItem(hippogryphEgg,hippogryphEgg.getUnlocalizedName().substring(5));
        itemDeathwormChitenY = new Item().setUnlocalizedName("itemChittenYellow").setTextureName("iceandfire:deathworm_chitin_yellow").setCreativeTab(tabExampleMod) ;
        GameRegistry.registerItem(itemDeathwormChitenY,itemDeathwormChitenY.getUnlocalizedName().substring(5));
// White Chitin
        itemDeathwormChitenW = new Item()
                .setUnlocalizedName("itemChitenWhite")
                .setTextureName("iceandfire:deathworm_chitin_white")
                .setCreativeTab(tabExampleMod);
        GameRegistry.registerItem(itemDeathwormChitenW, itemDeathwormChitenW.getUnlocalizedName().substring(5));

// Red Chitin
        itemDeathwormChitenR = new Item()
                .setUnlocalizedName("itemChitenRed")
                .setTextureName("iceandfire:deathworm_chitin_red")
                .setCreativeTab(tabExampleMod);
        GameRegistry.registerItem(itemDeathwormChitenR, itemDeathwormChitenR.getUnlocalizedName().substring(5));

        // Yellow Armor
        deathworm_yellow_helmet = new ItemDeathwormArmor(this.yellow_deathworm, 0, 0, "deathworm_yellow_helmet", "deathworm_yellow_helmet");
        GameRegistry.registerItem(deathworm_yellow_helmet, deathworm_yellow_helmet.getUnlocalizedName().substring(5));

        deathworm_yellow_chestplate = new ItemDeathwormArmor(this.yellow_deathworm, 0, 1, "deathworm_yellow_chestplate", "deathworm_yellow_chestplate");
        GameRegistry.registerItem(deathworm_yellow_chestplate, deathworm_yellow_chestplate.getUnlocalizedName().substring(5));

        deathworm_yellow_leggings = new ItemDeathwormArmor(this.yellow_deathworm, 0, 2, "deathworm_yellow_leggings", "deathworm_yellow_leggings");
        GameRegistry.registerItem(deathworm_yellow_leggings, deathworm_yellow_leggings.getUnlocalizedName().substring(5));

        deathworm_yellow_boots = new ItemDeathwormArmor(this.yellow_deathworm, 0, 3, "deathworm_yellow_boots", "deathworm_yellow_boots");
        GameRegistry.registerItem(deathworm_yellow_boots, deathworm_yellow_boots.getUnlocalizedName().substring(5));

        // White Armor
        deathworm_white_helmet = new ItemDeathwormArmor(this.white_deathworm, 0, 0, "deathworm_white_helmet", "deathworm_white_helmet");
        GameRegistry.registerItem(deathworm_white_helmet, deathworm_white_helmet.getUnlocalizedName().substring(5));

        deathworm_white_chestplate = new ItemDeathwormArmor(this.white_deathworm, 0, 1, "deathworm_white_chestplate", "deathworm_white_chestplate");
        GameRegistry.registerItem(deathworm_white_chestplate, deathworm_white_chestplate.getUnlocalizedName().substring(5));

        deathworm_white_leggings = new ItemDeathwormArmor(this.white_deathworm, 0, 2, "deathworm_white_leggings", "deathworm_white_leggings");
        GameRegistry.registerItem(deathworm_white_leggings, deathworm_white_leggings.getUnlocalizedName().substring(5));

        deathworm_white_boots = new ItemDeathwormArmor(this.white_deathworm, 0, 3, "deathworm_white_boots", "deathworm_white_boots");
        GameRegistry.registerItem(deathworm_white_boots, deathworm_white_boots.getUnlocalizedName().substring(5));

        // Red Armor
        deathworm_red_helmet = new ItemDeathwormArmor(this.red_deathworm, 0, 0, "deathworm_red_helmet", "deathworm_red_helmet");
        GameRegistry.registerItem(deathworm_red_helmet, deathworm_red_helmet.getUnlocalizedName().substring(5));

        deathworm_red_chestplate = new ItemDeathwormArmor(this.red_deathworm, 0, 1, "deathworm_red_chestplate", "deathworm_red_chestplate");
        GameRegistry.registerItem(deathworm_red_chestplate, deathworm_red_chestplate.getUnlocalizedName().substring(5));

        deathworm_red_leggings = new ItemDeathwormArmor(this.red_deathworm, 0, 2, "deathworm_red_leggings", "deathworm_red_leggings");
        GameRegistry.registerItem(deathworm_red_leggings, deathworm_red_leggings.getUnlocalizedName().substring(5));

        deathworm_red_boots = new ItemDeathwormArmor(this.red_deathworm, 0, 3, "deathworm_red_boots", "deathworm_red_boots");
        GameRegistry.registerItem(deathworm_red_boots, deathworm_red_boots.getUnlocalizedName().substring(5));

        camara = new ItemPanoramaCamera().setUnlocalizedName("camara").setTextureName("stick");
        GameRegistry.registerItem(camara,camara.getUnlocalizedName().substring(5));

        // =========================
// Yellow Armor Recipes
// =========================
        GameRegistry.addRecipe(new ItemStack(deathworm_yellow_helmet),
                "XXX",
                "X X",
                'X', new ItemStack(itemDeathwormChitenY));

        GameRegistry.addRecipe(new ItemStack(deathworm_yellow_chestplate),
                "X X",
                "XXX",
                "XXX",
                'X', new ItemStack(itemDeathwormChitenY));

        GameRegistry.addRecipe(new ItemStack(deathworm_yellow_leggings),
                "XXX",
                "X X",
                "X X",
                'X', new ItemStack(itemDeathwormChitenY));

        GameRegistry.addRecipe(new ItemStack(deathworm_yellow_boots),
                "X X",
                "X X",
                'X', new ItemStack(itemDeathwormChitenY));


// =========================
// White Armor Recipes
// =========================
        GameRegistry.addRecipe(new ItemStack(deathworm_white_helmet),
                "XXX",
                "X X",
                'X', new ItemStack(itemDeathwormChitenW));

        GameRegistry.addRecipe(new ItemStack(deathworm_white_chestplate),
                "X X",
                "XXX",
                "XXX",
                'X', new ItemStack(itemDeathwormChitenW));

        GameRegistry.addRecipe(new ItemStack(deathworm_white_leggings),
                "XXX",
                "X X",
                "X X",
                'X', new ItemStack(itemDeathwormChitenW));

        GameRegistry.addRecipe(new ItemStack(deathworm_white_boots),
                "X X",
                "X X",
                'X', new ItemStack(itemDeathwormChitenW));


// =========================
// Red Armor Recipes
// =========================
        GameRegistry.addRecipe(new ItemStack(deathworm_red_helmet),
                "XXX",
                "X X",
                'X', new ItemStack(itemDeathwormChitenR));

        GameRegistry.addRecipe(new ItemStack(deathworm_red_chestplate),
                "X X",
                "XXX",
                "XXX",
                'X', new ItemStack(itemDeathwormChitenR));

        GameRegistry.addRecipe(new ItemStack(deathworm_red_leggings),
                "XXX",
                "X X",
                "X X",
                'X', new ItemStack(itemDeathwormChitenR));

        GameRegistry.addRecipe(new ItemStack(deathworm_red_boots),
                "X X",
                "X X",
                'X', new ItemStack(itemDeathwormChitenR));


        goblinMace = new GoblinMace(GOBLIN_METAL).setUnlocalizedName("ItemGoblinMace").setTextureName("examplemod:goblin_mace") ;
        GameRegistry.registerItem(goblinMace,goblinMace.getUnlocalizedName().substring(5));
        goblinMace.setCreativeTab(tabExampleMod) ;
        hotKnife = new HotKnife(Item.ToolMaterial.IRON).setUnlocalizedName("HotKnife").setTextureName("examplemod:hot_knife") ;
        GameRegistry.registerItem(hotKnife,hotKnife.getUnlocalizedName().substring(5));
        hotKnife.setCreativeTab(tabExampleMod) ;
        stopSign = new StopSign(Item.ToolMaterial.STONE).setUnlocalizedName("StopSign").setTextureName("examplemod:sign_stop") ;
        GameRegistry.registerItem(stopSign,stopSign.getUnlocalizedName().substring(5));
        stopSign.setCreativeTab(tabExampleMod) ;
        mace = new Mace(Item.ToolMaterial.IRON).setUnlocalizedName("mace").setTextureName("examplemod:mace") ;
        GameRegistry.registerItem(mace,mace.getUnlocalizedName().substring(5));
        mace.setCreativeTab(tabExampleMod) ;
        bannana = new Bannana(5,6,false).setUnlocalizedName("Bannana").setTextureName("examplemod:banana") ;
        GameRegistry.registerItem(bannana, bannana.getUnlocalizedName().substring(5));
        bannana.setCreativeTab(tabExampleMod) ;
        tntLauncher = new TNTLauncher().setUnlocalizedName("TnTLauncher").setTextureName("examplemod:rocket-launcher-panda") ;
        GameRegistry.registerItem(tntLauncher,tntLauncher.getUnlocalizedName().substring(5));
        tntLauncher.setCreativeTab(tabExampleMod) ;
        flightChestPlate = new ItemFlightWings(60, 0.15, 0.7, 0.1,0.5).setUnlocalizedName("FlightChestplate").setTextureName("examplemod:angel_wings");
        GameRegistry.registerItem(flightChestPlate, flightChestPlate.getUnlocalizedName().substring(5));
        flightChestPlate.setCreativeTab(tabExampleMod);
        luckyHorshoe = new ItemLuckyHorseshoe();
        GameRegistry.registerItem(luckyHorshoe, luckyHorshoe.getUnlocalizedName().substring(5));
        bezoar = new ItemBezoar();
        GameRegistry.registerItem(bezoar, bezoar.getUnlocalizedName().substring(5));
        cloudInABottle = new ItemCloudInABottle();
        GameRegistry.registerItem(cloudInABottle, cloudInABottle.getUnlocalizedName().substring(5));
        cloudInABottle.setCreativeTab(tabExampleMod);
        vitamins = new ItemVitamins();
        GameRegistry.registerItem(vitamins,vitamins.getUnlocalizedName().substring(5));
        vitamins.setCreativeTab(tabExampleMod);
        gravityBelt = new ItemGravityBelt();
        GameRegistry.registerItem(gravityBelt,gravityBelt.getUnlocalizedName().substring(5));
        gravityBelt.setCreativeTab(tabExampleMod);
        overclockRing = new ItemRingOverclocking() ;
        forbiddenFruit = new ItemForbiddenFruit();
        obsidianSkull = new ItemObsidianSkull();
        sunGlasses = new ItemSunglasses(ItemArmor.ArmorMaterial.CHAIN);
        crossNecklace = new ItemCrossNecklace();
        balloon = new ItemBalloon();
        panicNecklace = new ItemPanicNecklace();
        flamePendant = new ItemFlamePendant();
        GameRegistry.registerItem(flamePendant,flamePendant.getUnlocalizedName().substring(5));
        flamePendant.setCreativeTab(tabExampleMod);
        thornPendant = new ItemThornPendant();
        GameRegistry.registerItem(thornPendant,thornPendant.getUnlocalizedName().substring(5));
        voidCharm = new voidCharm();
        GameRegistry.registerItem(voidCharm,voidCharm.getUnlocalizedName().substring(5));
        thornPendant.setCreativeTab(tabExampleMod);
//        ringFree = new ItemRingOfFreeAction();
//        GameRegistry.registerItem(ringFree,ringFree.getUnlocalizedName().substring(5));

        //luckyHorshoe.setTextureName("examplemod:trinket_lucky_horseshoe").setCreativeTab(tabExampleMod);

        itemCopperbigsword = (new ItemBigSwordArea(getMetalMaterial("COPPER"), "copper_bigSwordIron", 7)).setCreativeTab(tabExampleMod).setUnlocalizedName("bigSwordCopper");
        GameRegistry.registerItem(itemCopperbigsword, itemCopperbigsword.getUnlocalizedName().substring(5));
        copperDaggar = (new ItemBaseDagger(getMetalMaterial("COPPER"), "copper_daggerIron")).setCreativeTab(tabExampleMod).setUnlocalizedName("daggerCopper");
        GameRegistry.registerItem(copperDaggar, copperDaggar.getUnlocalizedName().substring(5));
        itemBronzebigsword = (new ItemBigSwordArea(getMetalMaterial("BRONZE"), "bronze_bigSwordIron", 7)).setCreativeTab(tabExampleMod).setUnlocalizedName("bigSwordBronze");
        GameRegistry.registerItem(itemBronzebigsword, itemBronzebigsword.getUnlocalizedName().substring(5));
        bronzeDaggar = (new ItemBaseDagger(getMetalMaterial("BRONZE"), "bronze_daggerIron")).setCreativeTab(tabExampleMod).setUnlocalizedName("daggerBronze");
        GameRegistry.registerItem(bronzeDaggar, bronzeDaggar.getUnlocalizedName().substring(5));


        // --- Twilight Forest Gloves ---

// Ironwood
        ironwood_gloves = register("ironwood_gloves",
                new ItemAccessory(AccessoryType.GLOVES)
                        .setTexture("ironwood").setDegradationRate(DegradationRate.SLOW)
                        .setMaxDamage(180).setTextureName("examplemod:ironwood_gloves")).setCreativeTab(tabExampleMod);
        GameRegistry.addRecipe(new ItemStack(ironwood_gloves),
                "   ",
                "X X",
                "   ",
                'X', new ItemStack(TFItems.ironwoodIngot));

// Steeleaf
        steeleaf_gloves = register("steeleaf_gloves",
                new ItemAccessory(AccessoryType.GLOVES)
                        .setTexture("steeleaf").setDegradationRate(DegradationRate.SLOW)
                        .setMaxDamage(196).setTextureName("examplemod:steeleaf_gloves")).setCreativeTab(tabExampleMod);
        GameRegistry.addRecipe(new ItemStack(steeleaf_gloves),
                "   ",
                "X X",
                "   ",
                'X', new ItemStack(TFItems.steeleafIngot));

// Knightmetal
        knightmetal_gloves = register("knightmetal_gloves",
                new ItemAccessory(AccessoryType.GLOVES)
                        .setTexture("knightmetal").setDegradationRate(DegradationRate.SLOW)
                        .setMaxDamage(220).setTextureName("examplemod:knightmetal_gloves")).setCreativeTab(tabExampleMod);
        GameRegistry.addRecipe(new ItemStack(knightmetal_gloves),
                "   ",
                "X X",
                "   ",
                'X', new ItemStack(TFItems.knightMetal));

// Fiery
        fiery_gloves = register("fiery_gloves",
                new ItemAccessory(AccessoryType.GLOVES)
                        .setTexture("fiery").setDegradationRate(DegradationRate.SLOW)
                        .setMaxDamage(220).setTextureName("examplemod:fiery_gloves")).setCreativeTab(tabExampleMod);
        GameRegistry.addRecipe(new ItemStack(fiery_gloves),
                "   ",
                "X X",
                "   ",
                'X', new ItemStack(TFItems.fieryIngot));

// Arctic
        arctic_gloves = register("arctic_gloves",
                new ItemAccessory(AccessoryType.GLOVES)
                        .setTexture("arctic").setDegradationRate(DegradationRate.SLOW)
                        .setMaxDamage(180).setTextureName("examplemod:arctic_gloves")).setCreativeTab(tabExampleMod);
        GameRegistry.addRecipe(new ItemStack(arctic_gloves),
                "   ",
                "X X",
                "   ",
                'X', new ItemStack(TFItems.arcticFur));

// Phantom
        phantom_gloves = register("phantom_gloves",
                new ItemAccessory(AccessoryType.GLOVES)
                        .setTexture("phantom").setDegradationRate(DegradationRate.SLOW)
                        .setMaxDamage(160).setTextureName("examplemod:phantom_gloves")).setCreativeTab(tabExampleMod);

// Yeti
        yeti_gloves = register("yeti_gloves",
                new ItemAccessory(AccessoryType.GLOVES)
                        .setTexture("yeti").setDegradationRate(DegradationRate.SLOW)
                        .setMaxDamage(220).setTextureName("examplemod:yeti_gloves")).setCreativeTab(tabExampleMod);
        GameRegistry.addRecipe(new ItemStack(yeti_gloves),
                "   ",
                "X X",
                "   ",
                'X', new ItemStack(TFItems.alphaFur));

        // --- Ironwood ---
        ironwood_ring = register("ironwood_ring",
                new ItemAccessory(AccessoryType.RING)
                        .setDegradationRate(DegradationRate.SLOW)
                        .setMaxDamage(180).setTextureName("examplemod:ironwood_ring")).setCreativeTab(tabExampleMod);
        ironwood_pendant = register("ironwood_pendant",
                new ItemAccessory(AccessoryType.PENDANT)
                        .setTexture("ironwood").setDegradationRate(DegradationRate.SLOW)
                        .setMaxDamage(180).setTextureName("examplemod:ironwood_pendant")).setCreativeTab(tabExampleMod);
        GameRegistry.addRecipe(new ItemStack(ironwood_ring),
                " X ",
                "X X",
                " X ",
                'X', new ItemStack(TFItems.ironwoodIngot));
        GameRegistry.addRecipe(new ItemStack(ironwood_pendant),
                "SSS",
                "S S",
                " J ",
                'J', new ItemStack(TFItems.ironwoodIngot), 'S', new ItemStack(Items.string));

// --- Steeleaf ---
        steeleaf_ring = register("steeleaf_ring",
                new ItemAccessory(AccessoryType.RING)
                        .setDegradationRate(DegradationRate.SLOW)
                        .setMaxDamage(196).setTextureName("examplemod:steeleaf_ring")).setCreativeTab(tabExampleMod);
        steeleaf_pendant = register("steeleaf_pendant",
                new ItemAccessory(AccessoryType.PENDANT)
                        .setTexture("steeleaf").setDegradationRate(DegradationRate.SLOW)
                        .setMaxDamage(196).setTextureName("examplemod:steeleaf_pendant")).setCreativeTab(tabExampleMod);
        GameRegistry.addRecipe(new ItemStack(steeleaf_ring),
                " X ",
                "X X",
                " X ",
                'X', new ItemStack(TFItems.steeleafIngot));
        GameRegistry.addRecipe(new ItemStack(steeleaf_pendant),
                "SSS",
                "S S",
                " J ",
                'J', new ItemStack(TFItems.steeleafIngot), 'S', new ItemStack(Items.string));

// --- Knightmetal ---
        knightmetal_ring = register("knightmetal_ring",
                new ItemAccessory(AccessoryType.RING)
                        .setDegradationRate(DegradationRate.SLOW)
                        .setMaxDamage(220).setTextureName("examplemod:knightmetal_ring")).setCreativeTab(tabExampleMod);
        knightmetal_pendant = register("knightmetal_pendant",
                new ItemAccessory(AccessoryType.PENDANT)
                        .setTexture("knightly").setDegradationRate(DegradationRate.SLOW)
                        .setMaxDamage(220).setTextureName("examplemod:knightmetal_pendant")).setCreativeTab(tabExampleMod);
        GameRegistry.addRecipe(new ItemStack(knightmetal_ring),
                " X ",
                "X X",
                " X ",
                'X', new ItemStack(TFItems.knightMetal));
        GameRegistry.addRecipe(new ItemStack(knightmetal_pendant),
                "SSS",
                "S S",
                " J ",
                'J', new ItemStack(TFItems.knightMetal), 'S', new ItemStack(Items.string));

// --- Fiery ---
        fiery_ring = register("fiery_ring",
                new ItemAccessory(AccessoryType.RING)
                        .setDegradationRate(DegradationRate.SLOW)
                        .setMaxDamage(220).setTextureName("examplemod:fiery_ring")).setCreativeTab(tabExampleMod);
        fiery_pendant = register("fiery_pendant",
                new ItemAccessory(AccessoryType.PENDANT)
                        .setTexture("fiery").setDegradationRate(DegradationRate.SLOW)
                        .setMaxDamage(220).setTextureName("examplemod:fiery_pendant")).setCreativeTab(tabExampleMod);
        GameRegistry.addRecipe(new ItemStack(fiery_ring),
                " X ",
                "X X",
                " X ",
                'X', new ItemStack(TFItems.fieryIngot));
        GameRegistry.addRecipe(new ItemStack(fiery_pendant),
                "SSS",
                "S S",
                " J ",
                'J', new ItemStack(TFItems.fieryIngot), 'S', new ItemStack(Items.string));

// --- Phantom ---
        phantom_ring = register("phantom_ring",
                new ItemAccessory(AccessoryType.RING)
                        .setDegradationRate(DegradationRate.SLOW)
                        .setMaxDamage(160).setTextureName("examplemod:phantom_ring")).setCreativeTab(tabExampleMod);
        phantom_pendant = register("phantom_pendant",
                new ItemAccessory(AccessoryType.PENDANT)
                        .setTexture("phantom").setDegradationRate(DegradationRate.SLOW)
                        .setMaxDamage(160).setTextureName("examplemod:phantom_pendant")).setCreativeTab(tabExampleMod);



        jade_ring = register("jade_ring", new ItemAccessory(AccessoryType.RING).setDegradationRate(DegradationRate.SLOW).setMaxDamage(196).setTextureName("examplemod:jade_ring")).setCreativeTab(tabExampleMod);
        jade_gloves = register("jade_gloves",new ItemAccessory(AccessoryType.GLOVES).setTexture("jade").setDegradationRate(DegradationRate.SLOW).setMaxDamage(196).setTextureName("examplemod:jade_gloves")).setCreativeTab(tabExampleMod);
        jade_pendant = register("jade_pendant",new ItemAccessory(AccessoryType.PENDANT).setTexture("jade").setDegradationRate(DegradationRate.SLOW).setMaxDamage(196).setTextureName("examplemod:jade_pendant")).setCreativeTab(tabExampleMod);
        GameRegistry.addRecipe(new ItemStack(jade_gloves),
                "   ",
                "X X",
                "   ",
                'X', new ItemStack(itemJade, 1, 1));

        GameRegistry.addRecipe(new ItemStack(jade_ring),
                " X ",
                "X X",
                " X ",
                'X', new ItemStack(itemJade, 1, 1));
        GameRegistry.addRecipe(new ItemStack(jade_pendant),
                "SSS",
                "S S",
                " J ",
                'J', new ItemStack(itemJade, 1, 1),'S', new ItemStack(Items.string));


        // --- Bone (stone equivalent) ---
        bone_gloves = register("bone_gloves",
                new ItemAccessory(AccessoryType.GLOVES)
                        .setTexture("bone").setDegradationRate(DegradationRate.SLOW)
                        .setMaxDamage(131).setTextureName("examplemod:bone_gloves")).setCreativeTab(tabExampleMod);

        bone_pendant = register("bone_pendant",
                new ItemAccessory(AccessoryType.PENDANT)
                        .setTexture("bone").setDegradationRate(DegradationRate.SLOW)
                        .setMaxDamage(131).setTextureName("examplemod:bone_pendant")).setCreativeTab(tabExampleMod);

        bone_ring = register("bone_ring",
                new ItemAccessory(AccessoryType.RING)
                        .setDegradationRate(DegradationRate.SLOW)
                        .setMaxDamage(131).setTextureName("examplemod:bone_ring")).setCreativeTab(tabExampleMod);

        GameRegistry.addRecipe(new ItemStack(bone_gloves),
                "   ",
                "X X",
                "   ",
                'X', ItemGeneric.createStack(ItemGeneric.EnumItemGeneric.SLIMY_BONE));
        GameRegistry.addRecipe(new ItemStack(bone_ring),
                " X ",
                "X X",
                " X ",
                'X', ItemGeneric.createStack(ItemGeneric.EnumItemGeneric.SLIMY_BONE));
        GameRegistry.addRecipe(new ItemStack(bone_pendant),
                "SSS",
                "S S",
                " J ",
                'J', ItemGeneric.createStack(ItemGeneric.EnumItemGeneric.SLIMY_BONE), 'S', new ItemStack(Items.string));

// --- Valonite (iron equivalent) ---
        valonite_gloves = register("valonite_gloves",
                new ItemAccessory(AccessoryType.GLOVES)
                        .setTexture("valonite").setDegradationRate(DegradationRate.SLOW)
                        .setMaxDamage(180).setTextureName("examplemod:valonite_gloves")).setCreativeTab(tabExampleMod);

        valonite_pendant = register("valonite_pendant",
                new ItemAccessory(AccessoryType.PENDANT)
                        .setTexture("valonite").setDegradationRate(DegradationRate.SLOW)
                        .setMaxDamage(180).setTextureName("examplemod:valonite_pendant")).setCreativeTab(tabExampleMod);

        valonite_ring = register("valonite_ring",
                new ItemAccessory(AccessoryType.RING)
                        .setDegradationRate(DegradationRate.SLOW)
                        .setMaxDamage(180).setTextureName("examplemod:valonite_ring")).setCreativeTab(tabExampleMod);

        GameRegistry.addRecipe(new ItemStack(valonite_gloves),
                "   ",
                "X X",
                "   ",
                'X', ItemGeneric.createStack(ItemGeneric.EnumItemGeneric.VALONITE_SHARD));
        GameRegistry.addRecipe(new ItemStack(valonite_ring),
                " X ",
                "X X",
                " X ",
                'X', ItemGeneric.createStack(ItemGeneric.EnumItemGeneric.VALONITE_SHARD));
        GameRegistry.addRecipe(new ItemStack(valonite_pendant),
                "SSS",
                "S S",
                " J ",
                'J', ItemGeneric.createStack(ItemGeneric.EnumItemGeneric.VALONITE_SHARD), 'S', new ItemStack(Items.string));

        lurker_gloves = register("lurker_gloves",
                new ItemAccessory(AccessoryType.GLOVES)
                        .setTexture("lurker").setDegradationRate(DegradationRate.FAST)
                        .setMaxDamage(196).setTextureName("examplemod:lurker_gloves")).setCreativeTab(tabExampleMod);

        GameRegistry.addRecipe(new ItemStack(lurker_gloves),
                "   ",
                "X X",
                "   ",
                'X', ItemGeneric.createStack(ItemGeneric.EnumItemGeneric.LURKER_SKIN));
// --- Syrmorite (diamond equivalent) ---
        syrmorite_gloves = register("syrmorite_gloves",
                new ItemAccessory(AccessoryType.GLOVES)
                        .setTexture("syrmorite").setDegradationRate(DegradationRate.SLOW)
                        .setMaxDamage(196).setTextureName("examplemod:syrmorite_gloves")).setCreativeTab(tabExampleMod);

        syrmorite_pendant = register("syrmorite_pendant",
                new ItemAccessory(AccessoryType.PENDANT)
                        .setTexture("syrmorite").setDegradationRate(DegradationRate.SLOW)
                        .setMaxDamage(196).setTextureName("examplemod:syrmorite_pendant")).setCreativeTab(tabExampleMod);

        syrmorite_ring = register("syrmorite_ring",
                new ItemAccessory(AccessoryType.RING)
                        .setDegradationRate(DegradationRate.SLOW)
                        .setMaxDamage(196).setTextureName("examplemod:syrmorite_ring")).setCreativeTab(tabExampleMod);

        GameRegistry.addRecipe(new ItemStack(syrmorite_gloves),
                "   ",
                "X X",
                "   ",
                'X', ItemGeneric.createStack(ItemGeneric.EnumItemGeneric.SYRMORITE_INGOT));
        GameRegistry.addRecipe(new ItemStack(syrmorite_ring),
                " X ",
                "X X",
                " X ",
                'X', ItemGeneric.createStack(ItemGeneric.EnumItemGeneric.SYRMORITE_INGOT));
        GameRegistry.addRecipe(new ItemStack(syrmorite_pendant),
                "SSS",
                "S S",
                " J ",
                'J', ItemGeneric.createStack(ItemGeneric.EnumItemGeneric.SYRMORITE_INGOT), 'S', new ItemStack(Items.string));






        {
            // Tier 1 - early / iron-ish
            carmot_gloves = register("carmot_gloves",
                    new ItemAccessory(AccessoryType.GLOVES)
                            .setTexture("carmot").setDegradationRate(DegradationRate.SLOW)
                            .setMaxDamage(180).setTextureName("examplemod:carmot_gloves")).setCreativeTab(tabExampleMod);

            carmot_pendant = register("carmot_pendant",
                    new ItemAccessory(AccessoryType.PENDANT)
                            .setTexture("carmot").setDegradationRate(DegradationRate.SLOW)
                            .setMaxDamage(180).setTextureName("examplemod:carmot_pendant")).setCreativeTab(tabExampleMod);

            carmot_ring = register("carmot_ring",
                    new ItemAccessory(AccessoryType.RING)
                            .setTexture("carmot").setDegradationRate(DegradationRate.SLOW)
                            .setMaxDamage(180).setTextureName("examplemod:carmot_ring")).setCreativeTab(tabExampleMod);

            silver_gloves = register("silver_gloves",
                    new ItemAccessory(AccessoryType.GLOVES)
                            .setTexture("silver").setDegradationRate(DegradationRate.SLOW)
                            .setMaxDamage(170).setTextureName("examplemod:silver_gloves")).setCreativeTab(tabExampleMod);

            silver_pendant = register("silver_pendant",
                    new ItemAccessory(AccessoryType.PENDANT)
                            .setTexture("silver").setDegradationRate(DegradationRate.SLOW)
                            .setMaxDamage(170).setTextureName("examplemod:silver_pendant")).setCreativeTab(tabExampleMod);

            silver_ring = register("silver_ring",
                    new ItemAccessory(AccessoryType.RING)
                            .setTexture("silver").setDegradationRate(DegradationRate.SLOW)
                            .setMaxDamage(170).setTextureName("examplemod:silver_ring")).setCreativeTab(tabExampleMod);

            // Tier 2 - mid metals
            deepiron_gloves = register("deepiron_gloves",
                    new ItemAccessory(AccessoryType.GLOVES)
                            .setTexture("deepIron").setDegradationRate(DegradationRate.SLOW)
                            .setMaxDamage(240).setTextureName("examplemod:deepIron_gloves")).setCreativeTab(tabExampleMod);

            deepiron_pendant = register("deepiron_pendant",
                    new ItemAccessory(AccessoryType.PENDANT)
                            .setTexture("deepIron").setDegradationRate(DegradationRate.SLOW)
                            .setMaxDamage(240).setTextureName("examplemod:deepIron_pendant")).setCreativeTab(tabExampleMod);

            deepiron_ring = register("deepiron_ring",
                    new ItemAccessory(AccessoryType.RING)
                            .setTexture("deepIron").setDegradationRate(DegradationRate.SLOW)
                            .setMaxDamage(240).setTextureName("examplemod:deepIron_ring")).setCreativeTab(tabExampleMod);

            astralsilver_gloves = register("astralsilver_gloves",
                    new ItemAccessory(AccessoryType.GLOVES)
                            .setTexture("astralSilver").setDegradationRate(DegradationRate.SLOW)
                            .setMaxDamage(250).setTextureName("examplemod:astralSilver_gloves")).setCreativeTab(tabExampleMod);

            astralsilver_pendant = register("astralsilver_pendant",
                    new ItemAccessory(AccessoryType.PENDANT)
                            .setTexture("astralSilver").setDegradationRate(DegradationRate.SLOW)
                            .setMaxDamage(250).setTextureName("examplemod:astralSilver_pendant")).setCreativeTab(tabExampleMod);

            astralsilver_ring = register("astralsilver_ring",
                    new ItemAccessory(AccessoryType.RING)
                            .setTexture("astralSilver").setDegradationRate(DegradationRate.SLOW)
                            .setMaxDamage(250).setTextureName("examplemod:astralSilver_ring")).setCreativeTab(tabExampleMod);

            platinum_gloves = register("platinum_gloves",
                    new ItemAccessory(AccessoryType.GLOVES)
                            .setTexture("platinum").setDegradationRate(DegradationRate.SLOW)
                            .setMaxDamage(260).setTextureName("examplemod:platinum_gloves")).setCreativeTab(tabExampleMod);

            platinum_pendant = register("platinum_pendant",
                    new ItemAccessory(AccessoryType.PENDANT)
                            .setTexture("platinum").setDegradationRate(DegradationRate.SLOW)
                            .setMaxDamage(260).setTextureName("examplemod:platinum_pendant")).setCreativeTab(tabExampleMod);

            platinum_ring = register("platinum_ring",
                    new ItemAccessory(AccessoryType.RING)
                            .setTexture("platinum").setDegradationRate(DegradationRate.SLOW)
                            .setMaxDamage(260).setTextureName("examplemod:platinum_ring")).setCreativeTab(tabExampleMod);

            // Tier 3 - high / diamond-like
            oureclase_gloves = register("oureclase_gloves",
                    new ItemAccessory(AccessoryType.GLOVES)
                            .setTexture("oureclase").setDegradationRate(DegradationRate.FAST)
                            .setMaxDamage(310).setTextureName("examplemod:oureclase_gloves")).setCreativeTab(tabExampleMod);

            oureclase_pendant = register("oureclase_pendant",
                    new ItemAccessory(AccessoryType.PENDANT)
                            .setTexture("oureclase").setDegradationRate(DegradationRate.FAST)
                            .setMaxDamage(310).setTextureName("examplemod:oureclase_pendant")).setCreativeTab(tabExampleMod);

            oureclase_ring = register("oureclase_ring",
                    new ItemAccessory(AccessoryType.RING)
                            .setTexture("oureclase").setDegradationRate(DegradationRate.FAST)
                            .setMaxDamage(310).setTextureName("examplemod:oureclase_ring")).setCreativeTab(tabExampleMod);

            shadowiron_gloves = register("shadowiron_gloves",
                    new ItemAccessory(AccessoryType.GLOVES)
                            .setTexture("shadowIron").setDegradationRate(DegradationRate.FAST)
                            .setMaxDamage(315).setTextureName("examplemod:shadowIron_gloves")).setCreativeTab(tabExampleMod);

            shadowiron_pendant = register("shadowiron_pendant",
                    new ItemAccessory(AccessoryType.PENDANT)
                            .setTexture("shadowIron").setDegradationRate(DegradationRate.FAST)
                            .setMaxDamage(315).setTextureName("examplemod:shadowIron_pendant")).setCreativeTab(tabExampleMod);

            shadowiron_ring = register("shadowiron_ring",
                    new ItemAccessory(AccessoryType.RING)
                            .setTexture("shadowIron").setDegradationRate(DegradationRate.FAST)
                            .setMaxDamage(315).setTextureName("examplemod:shadowIron_ring")).setCreativeTab(tabExampleMod);

            orichalcum_gloves = register("orichalcum_gloves",
                    new ItemAccessory(AccessoryType.GLOVES)
                            .setTexture("orichalcum").setDegradationRate(DegradationRate.FAST)
                            .setMaxDamage(325).setTextureName("examplemod:orichalcum_gloves")).setCreativeTab(tabExampleMod);

            orichalcum_pendant = register("orichalcum_pendant",
                    new ItemAccessory(AccessoryType.PENDANT)
                            .setTexture("orichalcum").setDegradationRate(DegradationRate.FAST)
                            .setMaxDamage(325).setTextureName("examplemod:orichalcum_pendant")).setCreativeTab(tabExampleMod);

            orichalcum_ring = register("orichalcum_ring",
                    new ItemAccessory(AccessoryType.RING)
                            .setTexture("orichalcum").setDegradationRate(DegradationRate.FAST)
                            .setMaxDamage(325).setTextureName("examplemod:orichalcum_ring")).setCreativeTab(tabExampleMod);

            ignatius_gloves = register("ignatius_gloves",
                    new ItemAccessory(AccessoryType.GLOVES)
                            .setTexture("ignatius").setDegradationRate(DegradationRate.FAST)
                            .setMaxDamage(335).setTextureName("examplemod:ignatius_gloves")).setCreativeTab(tabExampleMod);

            ignatius_pendant = register("ignatius_pendant",
                    new ItemAccessory(AccessoryType.PENDANT)
                            .setTexture("ignatius").setDegradationRate(DegradationRate.FAST)
                            .setMaxDamage(335).setTextureName("examplemod:ignatius_pendant")).setCreativeTab(tabExampleMod);

            ignatius_ring = register("ignatius_ring",
                    new ItemAccessory(AccessoryType.RING)
                            .setTexture("ignatius").setDegradationRate(DegradationRate.FAST)
                            .setMaxDamage(335).setTextureName("examplemod:ignatius_ring")).setCreativeTab(tabExampleMod);

            midasium_gloves = register("midasium_gloves",
                    new ItemAccessory(AccessoryType.GLOVES)
                            .setTexture("midasium").setDegradationRate(DegradationRate.FAST)
                            .setMaxDamage(345).setTextureName("examplemod:midasium_gloves")).setCreativeTab(tabExampleMod);

            midasium_pendant = register("midasium_pendant",
                    new ItemAccessory(AccessoryType.PENDANT)
                            .setTexture("midasium").setDegradationRate(DegradationRate.FAST)
                            .setMaxDamage(345).setTextureName("examplemod:midasium_pendant")).setCreativeTab(tabExampleMod);

            midasium_ring = register("midasium_ring",
                    new ItemAccessory(AccessoryType.RING)
                            .setTexture("midasium").setDegradationRate(DegradationRate.FAST)
                            .setMaxDamage(345).setTextureName("examplemod:midasium_ring")).setCreativeTab(tabExampleMod);

            // Tier 4 - late / endgame
            vyroxeres_gloves = register("vyroxeres_gloves",
                    new ItemAccessory(AccessoryType.GLOVES)
                            .setTexture("vyroxeres").setDegradationRate(DegradationRate.FAST)
                            .setMaxDamage(460).setTextureName("examplemod:vyroxeres_gloves")).setCreativeTab(tabExampleMod);

            vyroxeres_pendant = register("vyroxeres_pendant",
                    new ItemAccessory(AccessoryType.PENDANT)
                            .setTexture("vyroxeres").setDegradationRate(DegradationRate.FAST)
                            .setMaxDamage(460).setTextureName("examplemod:vyroxeres_pendant")).setCreativeTab(tabExampleMod);

            vyroxeres_ring = register("vyroxeres_ring",
                    new ItemAccessory(AccessoryType.RING)
                            .setTexture("vyroxeres").setDegradationRate(DegradationRate.FAST)
                            .setMaxDamage(460).setTextureName("examplemod:vyroxeres_ring")).setCreativeTab(tabExampleMod);

            ceruclase_gloves = register("ceruclase_gloves",
                    new ItemAccessory(AccessoryType.GLOVES)
                            .setTexture("ceruclase").setDegradationRate(DegradationRate.FAST)
                            .setMaxDamage(460).setTextureName("examplemod:ceruclase_gloves")).setCreativeTab(tabExampleMod);

            ceruclase_pendant = register("ceruclase_pendant",
                    new ItemAccessory(AccessoryType.PENDANT)
                            .setTexture("ceruclase").setDegradationRate(DegradationRate.FAST)
                            .setMaxDamage(460).setTextureName("examplemod:ceruclase_pendant")).setCreativeTab(tabExampleMod);

            ceruclase_ring = register("ceruclase_ring",
                    new ItemAccessory(AccessoryType.RING)
                            .setTexture("ceruclase").setDegradationRate(DegradationRate.FAST)
                            .setMaxDamage(460).setTextureName("examplemod:ceruclase_ring")).setCreativeTab(tabExampleMod);

            sanguinite_gloves = register("sanguinite_gloves",
                    new ItemAccessory(AccessoryType.GLOVES)
                            .setTexture("sanguinite").setDegradationRate(DegradationRate.VERY_SLOW)
                            .setMaxDamage(480).setTextureName("examplemod:sanguinite_gloves")).setCreativeTab(tabExampleMod);

            sanguinite_pendant = register("sanguinite_pendant",
                    new ItemAccessory(AccessoryType.PENDANT)
                            .setTexture("sanguinite").setDegradationRate(DegradationRate.VERY_SLOW)
                            .setMaxDamage(480).setTextureName("examplemod:sanguinite_pendant")).setCreativeTab(tabExampleMod);

            sanguinite_ring = register("sanguinite_ring",
                    new ItemAccessory(AccessoryType.RING)
                            .setTexture("sanguinite").setDegradationRate(DegradationRate.VERY_SLOW)
                            .setMaxDamage(480).setTextureName("examplemod:sanguinite_ring")).setCreativeTab(tabExampleMod);

            kalendrite_gloves = register("kalendrite_gloves",
                    new ItemAccessory(AccessoryType.GLOVES)
                            .setTexture("kalendrite").setDegradationRate(DegradationRate.VERY_SLOW)
                            .setMaxDamage(480).setTextureName("examplemod:kalendrite_gloves")).setCreativeTab(tabExampleMod);

            kalendrite_pendant = register("kalendrite_pendant",
                    new ItemAccessory(AccessoryType.PENDANT)
                            .setTexture("kalendrite").setDegradationRate(DegradationRate.VERY_SLOW)
                            .setMaxDamage(480).setTextureName("examplemod:kalendrite_pendant")).setCreativeTab(tabExampleMod);

            kalendrite_ring = register("kalendrite_ring",
                    new ItemAccessory(AccessoryType.RING)
                            .setTexture("kalendrite").setDegradationRate(DegradationRate.VERY_SLOW)
                            .setMaxDamage(480).setTextureName("examplemod:kalendrite_ring")).setCreativeTab(tabExampleMod);

            // Lower / early metals
            copper_gloves = register("copper_gloves",
                    new ItemAccessory(AccessoryType.GLOVES)
                            .setTexture("copper").setDegradationRate(DegradationRate.SLOW)
                            .setMaxDamage(150).setTextureName("examplemod:copper_gloves")).setCreativeTab(tabExampleMod);

            copper_pendant = register("copper_pendant",
                    new ItemAccessory(AccessoryType.PENDANT)
                            .setTexture("copper").setDegradationRate(DegradationRate.SLOW)
                            .setMaxDamage(150).setTextureName("examplemod:copper_pendant")).setCreativeTab(tabExampleMod);

            copper_ring = register("copper_ring",
                    new ItemAccessory(AccessoryType.RING)
                            .setTexture("copper").setDegradationRate(DegradationRate.SLOW)
                            .setMaxDamage(150).setTextureName("examplemod:copper_ring")).setCreativeTab(tabExampleMod);

            brass_gloves = register("brass_gloves",
                    new ItemAccessory(AccessoryType.GLOVES)
                            .setTexture("brass").setDegradationRate(DegradationRate.SLOW)
                            .setMaxDamage(155).setTextureName("examplemod:brass_gloves")).setCreativeTab(tabExampleMod);

            brass_pendant = register("brass_pendant",
                    new ItemAccessory(AccessoryType.PENDANT)
                            .setTexture("brass").setDegradationRate(DegradationRate.SLOW)
                            .setMaxDamage(155).setTextureName("examplemod:brass_pendant")).setCreativeTab(tabExampleMod);

            brass_ring = register("brass_ring",
                    new ItemAccessory(AccessoryType.RING)
                            .setTexture("brass").setDegradationRate(DegradationRate.SLOW)
                            .setMaxDamage(155).setTextureName("examplemod:brass_ring")).setCreativeTab(tabExampleMod);

            bronze_gloves = register("bronze_gloves",
                    new ItemAccessory(AccessoryType.GLOVES)
                            .setTexture("bronze").setDegradationRate(DegradationRate.SLOW)
                            .setMaxDamage(165).setTextureName("examplemod:bronze_gloves")).setCreativeTab(tabExampleMod);

            bronze_pendant = register("bronze_pendant",
                    new ItemAccessory(AccessoryType.PENDANT)
                            .setTexture("bronze").setDegradationRate(DegradationRate.SLOW)
                            .setMaxDamage(165).setTextureName("examplemod:bronze_pendant")).setCreativeTab(tabExampleMod);

            bronze_ring = register("bronze_ring",
                    new ItemAccessory(AccessoryType.RING)
                            .setTexture("bronze").setDegradationRate(DegradationRate.SLOW)
                            .setMaxDamage(165).setTextureName("examplemod:bronze_ring")).setCreativeTab(tabExampleMod);

            electrum_gloves = register("electrum_gloves",
                    new ItemAccessory(AccessoryType.GLOVES)
                            .setTexture("electrum").setDegradationRate(DegradationRate.SLOW)
                            .setMaxDamage(170).setTextureName("examplemod:electrum_gloves")).setCreativeTab(tabExampleMod);

            electrum_pendant = register("electrum_pendant",
                    new ItemAccessory(AccessoryType.PENDANT)
                            .setTexture("electrum").setDegradationRate(DegradationRate.SLOW)
                            .setMaxDamage(170).setTextureName("examplemod:electrum_pendant")).setCreativeTab(tabExampleMod);

            electrum_ring = register("electrum_ring",
                    new ItemAccessory(AccessoryType.RING)
                            .setTexture("electrum").setDegradationRate(DegradationRate.SLOW)
                            .setMaxDamage(170).setTextureName("examplemod:electrum_ring")).setCreativeTab(tabExampleMod);

            prometheum_gloves = register("prometheum_gloves",
                    new ItemAccessory(AccessoryType.GLOVES)
                            .setTexture("prometheum").setDegradationRate(DegradationRate.SLOW)
                            .setMaxDamage(180).setTextureName("examplemod:prometheum_gloves")).setCreativeTab(tabExampleMod);

            prometheum_pendant = register("prometheum_pendant",
                    new ItemAccessory(AccessoryType.PENDANT)
                            .setTexture("prometheum").setDegradationRate(DegradationRate.SLOW)
                            .setMaxDamage(180).setTextureName("examplemod:prometheum_pendant")).setCreativeTab(tabExampleMod);

            prometheum_ring = register("prometheum_ring",
                    new ItemAccessory(AccessoryType.RING)
                            .setTexture("prometheum").setDegradationRate(DegradationRate.SLOW)
                            .setMaxDamage(180).setTextureName("examplemod:prometheum_ring")).setCreativeTab(tabExampleMod);

            quicksilver_gloves = register("quicksilver_gloves",
                    new ItemAccessory(AccessoryType.GLOVES)
                            .setTexture("quicksilver").setDegradationRate(DegradationRate.SLOW)
                            .setMaxDamage(170).setTextureName("examplemod:quicksilver_gloves")).setCreativeTab(tabExampleMod);

            quicksilver_pendant = register("quicksilver_pendant",
                    new ItemAccessory(AccessoryType.PENDANT)
                            .setTexture("quicksilver").setDegradationRate(DegradationRate.SLOW)
                            .setMaxDamage(170).setTextureName("examplemod:quicksilver_pendant")).setCreativeTab(tabExampleMod);

            quicksilver_ring = register("quicksilver_ring",
                    new ItemAccessory(AccessoryType.RING)
                            .setTexture("quicksilver").setDegradationRate(DegradationRate.SLOW)
                            .setMaxDamage(170).setTextureName("examplemod:quicksilver_ring")).setCreativeTab(tabExampleMod);

            // Mid-tier / alloy and fantasy metals
            steel_gloves = register("steel_gloves",
                    new ItemAccessory(AccessoryType.GLOVES)
                            .setTexture("steel").setDegradationRate(DegradationRate.SLOW)
                            .setMaxDamage(200).setTextureName("examplemod:steel_gloves")).setCreativeTab(tabExampleMod);

            steel_pendant = register("steel_pendant",
                    new ItemAccessory(AccessoryType.PENDANT)
                            .setTexture("steel").setDegradationRate(DegradationRate.SLOW)
                            .setMaxDamage(200).setTextureName("examplemod:steel_pendant")).setCreativeTab(tabExampleMod);

            steel_ring = register("steel_ring",
                    new ItemAccessory(AccessoryType.RING)
                            .setTexture("steel").setDegradationRate(DegradationRate.SLOW)
                            .setMaxDamage(200).setTextureName("examplemod:steel_ring")).setCreativeTab(tabExampleMod);

            damascusSteel_gloves = register("damascusSteel_gloves",
                    new ItemAccessory(AccessoryType.GLOVES)
                            .setTexture("damascusSteel").setDegradationRate(DegradationRate.SLOW)
                            .setMaxDamage(220).setTextureName("examplemod:damascusSteel_gloves")).setCreativeTab(tabExampleMod);

            damascusSteel_pendant = register("damascusSteel_pendant",
                    new ItemAccessory(AccessoryType.PENDANT)
                            .setTexture("damascusSteel").setDegradationRate(DegradationRate.SLOW)
                            .setMaxDamage(220).setTextureName("examplemod:damascusSteel_pendant")).setCreativeTab(tabExampleMod);

            damascusSteel_ring = register("damascusSteel_ring",
                    new ItemAccessory(AccessoryType.RING)
                            .setTexture("damascusSteel").setDegradationRate(DegradationRate.SLOW)
                            .setMaxDamage(220).setTextureName("examplemod:damascusSteel_ring")).setCreativeTab(tabExampleMod);

            angmallen_gloves = register("angmallen_gloves",
                    new ItemAccessory(AccessoryType.GLOVES)
                            .setTexture("angmallen").setDegradationRate(DegradationRate.SLOW)
                            .setMaxDamage(210).setTextureName("examplemod:angmallen_gloves")).setCreativeTab(tabExampleMod);

            angmallen_pendant = register("angmallen_pendant",
                    new ItemAccessory(AccessoryType.PENDANT)
                            .setTexture("angmallen").setDegradationRate(DegradationRate.SLOW)
                            .setMaxDamage(210).setTextureName("examplemod:angmallen_pendant")).setCreativeTab(tabExampleMod);

            angmallen_ring = register("angmallen_ring",
                    new ItemAccessory(AccessoryType.RING)
                            .setTexture("angmallen").setDegradationRate(DegradationRate.SLOW)
                            .setMaxDamage(210).setTextureName("examplemod:angmallen_ring")).setCreativeTab(tabExampleMod);

            hepatizon_gloves = register("hepatizon_gloves",
                    new ItemAccessory(AccessoryType.GLOVES)
                            .setTexture("hepatizon").setDegradationRate(DegradationRate.SLOW)
                            .setMaxDamage(200).setTextureName("examplemod:hepatizon_gloves")).setCreativeTab(tabExampleMod);

            hepatizon_pendant = register("hepatizon_pendant",
                    new ItemAccessory(AccessoryType.PENDANT)
                            .setTexture("hepatizon").setDegradationRate(DegradationRate.SLOW)
                            .setMaxDamage(200).setTextureName("examplemod:hepatizon_pendant")).setCreativeTab(tabExampleMod);

            hepatizon_ring = register("hepatizon_ring",
                    new ItemAccessory(AccessoryType.RING)
                            .setTexture("hepatizon").setDegradationRate(DegradationRate.SLOW)
                            .setMaxDamage(200).setTextureName("examplemod:hepatizon_ring")).setCreativeTab(tabExampleMod);

            celenegil_gloves = register("celenegil_gloves",
                    new ItemAccessory(AccessoryType.GLOVES)
                            .setTexture("celenegil").setDegradationRate(DegradationRate.FAST)
                            .setMaxDamage(330).setTextureName("examplemod:celenegil_gloves")).setCreativeTab(tabExampleMod);

            celenegil_pendant = register("celenegil_pendant",
                    new ItemAccessory(AccessoryType.PENDANT)
                            .setTexture("celenegil").setDegradationRate(DegradationRate.FAST)
                            .setMaxDamage(330).setTextureName("examplemod:celenegil_pendant")).setCreativeTab(tabExampleMod);

            celenegil_ring = register("celenegil_ring",
                    new ItemAccessory(AccessoryType.RING)
                            .setTexture("celenegil").setDegradationRate(DegradationRate.FAST)
                            .setMaxDamage(330).setTextureName("examplemod:celenegil_ring")).setCreativeTab(tabExampleMod);

            haderoth_gloves = register("haderoth_gloves",
                    new ItemAccessory(AccessoryType.GLOVES)
                            .setTexture("haderoth").setDegradationRate(DegradationRate.FAST)
                            .setMaxDamage(320).setTextureName("examplemod:haderoth_gloves")).setCreativeTab(tabExampleMod);

            haderoth_pendant = register("haderoth_pendant",
                    new ItemAccessory(AccessoryType.PENDANT)
                            .setTexture("haderoth").setDegradationRate(DegradationRate.FAST)
                            .setMaxDamage(320).setTextureName("examplemod:haderoth_pendant")).setCreativeTab(tabExampleMod);

            haderoth_ring = register("haderoth_ring",
                    new ItemAccessory(AccessoryType.RING)
                            .setTexture("haderoth").setDegradationRate(DegradationRate.FAST)
                            .setMaxDamage(320).setTextureName("examplemod:haderoth_ring")).setCreativeTab(tabExampleMod);

            eximite_gloves = register("eximite_gloves",
                    new ItemAccessory(AccessoryType.GLOVES)
                            .setTexture("eximite").setDegradationRate(DegradationRate.FAST)
                            .setMaxDamage(340).setTextureName("examplemod:eximite_gloves")).setCreativeTab(tabExampleMod);

            eximite_pendant = register("eximite_pendant",
                    new ItemAccessory(AccessoryType.PENDANT)
                            .setTexture("eximite").setDegradationRate(DegradationRate.FAST)
                            .setMaxDamage(340).setTextureName("examplemod:eximite_pendant")).setCreativeTab(tabExampleMod);

            eximite_ring = register("eximite_ring",
                    new ItemAccessory(AccessoryType.RING)
                            .setTexture("eximite").setDegradationRate(DegradationRate.FAST)
                            .setMaxDamage(340).setTextureName("examplemod:eximite_ring")).setCreativeTab(tabExampleMod);


            desichalkos_gloves = register("desichalkos_gloves",
                    new ItemAccessory(AccessoryType.GLOVES)
                            .setTexture("desichalkos").setDegradationRate(DegradationRate.SLOW)
                            .setMaxDamage(340).setTextureName("examplemod:desichalkos_gloves")).setCreativeTab(tabExampleMod);

            desichalkos_pendant = register("desichalkos_pendant",
                    new ItemAccessory(AccessoryType.PENDANT)
                            .setTexture("desichalkos").setDegradationRate(DegradationRate.SLOW)
                            .setMaxDamage(340).setTextureName("examplemod:desichalkos_pendant")).setCreativeTab(tabExampleMod);

            desichalkos_ring = register("desichalkos_ring",
                    new ItemAccessory(AccessoryType.RING)
                            .setTexture("desichalkos").setDegradationRate(DegradationRate.SLOW)
                            .setMaxDamage(340).setTextureName("examplemod:desichalkos_ring")).setCreativeTab(tabExampleMod);


            inolashite_gloves = register("inolashite_gloves",
                    new ItemAccessory(AccessoryType.GLOVES)
                            .setTexture("inolashite").setDegradationRate(DegradationRate.FAST)
                            .setMaxDamage(260).setTextureName("examplemod:inolashite_gloves")).setCreativeTab(tabExampleMod);

            inolashite_pendant = register("inolashite_pendant",
                    new ItemAccessory(AccessoryType.PENDANT)
                            .setTexture("inolashite").setDegradationRate(DegradationRate.FAST)
                            .setMaxDamage(260).setTextureName("examplemod:inolashite_pendant")).setCreativeTab(tabExampleMod);

            inolashite_ring = register("inolashite_ring",
                    new ItemAccessory(AccessoryType.RING)
                            .setTexture("inolashite").setDegradationRate(DegradationRate.FAST)
                            .setMaxDamage(260).setTextureName("examplemod:inolashite_ring")).setCreativeTab(tabExampleMod);

            amordrine_gloves = register("amordrine_gloves",
                    new ItemAccessory(AccessoryType.GLOVES)
                            .setTexture("amordrine").setDegradationRate(DegradationRate.FAST)
                            .setMaxDamage(300).setTextureName("examplemod:amordrine_gloves")).setCreativeTab(tabExampleMod);

            amordrine_pendant = register("amordrine_pendant",
                    new ItemAccessory(AccessoryType.PENDANT)
                            .setTexture("amordrine").setDegradationRate(DegradationRate.FAST)
                            .setMaxDamage(300).setTextureName("examplemod:amordrine_pendant")).setCreativeTab(tabExampleMod);

            amordrine_ring = register("amordrine_ring",
                    new ItemAccessory(AccessoryType.RING)
                            .setTexture("amordrine").setDegradationRate(DegradationRate.FAST)
                            .setMaxDamage(300).setTextureName("examplemod:amordrine_ring")).setCreativeTab(tabExampleMod);

            // High / endgame metals
            mithril_gloves = register("mithril_gloves",
                    new ItemAccessory(AccessoryType.GLOVES)
                            .setTexture("mithril").setDegradationRate(DegradationRate.FAST)
                            .setMaxDamage(320).setTextureName("examplemod:mithril_gloves")).setCreativeTab(tabExampleMod);

            mithril_pendant = register("mithril_pendant",
                    new ItemAccessory(AccessoryType.PENDANT)
                            .setTexture("mithril").setDegradationRate(DegradationRate.FAST)
                            .setMaxDamage(320).setTextureName("examplemod:mithril_pendant")).setCreativeTab(tabExampleMod);

            mithril_ring = register("mithril_ring",
                    new ItemAccessory(AccessoryType.RING)
                            .setTexture("mithril").setDegradationRate(DegradationRate.FAST)
                            .setMaxDamage(320).setTextureName("examplemod:mithril_ring")).setCreativeTab(tabExampleMod);

            adamantine_gloves = register("adamantine_gloves",
                    new ItemAccessory(AccessoryType.GLOVES)
                            .setTexture("adamantine").setDegradationRate(DegradationRate.VERY_SLOW)
                            .setMaxDamage(300).setTextureName("examplemod:adamantine_gloves")).setCreativeTab(tabExampleMod);

            adamantine_pendant = register("adamantine_pendant",
                    new ItemAccessory(AccessoryType.PENDANT)
                            .setTexture("adamantine").setDegradationRate(DegradationRate.VERY_SLOW)
                            .setMaxDamage(300).setTextureName("examplemod:adamantine_pendant")).setCreativeTab(tabExampleMod);

            adamantine_ring = register("adamantine_ring",
                    new ItemAccessory(AccessoryType.RING)
                            .setTexture("adamantine").setDegradationRate(DegradationRate.VERY_SLOW)
                            .setMaxDamage(300).setTextureName("examplemod:adamantine_ring")).setCreativeTab(tabExampleMod);

            atlarus_gloves = register("atlarus_gloves",
                    new ItemAccessory(AccessoryType.GLOVES)
                            .setTexture("atlarus").setDegradationRate(DegradationRate.FAST)
                            .setMaxDamage(420).setTextureName("examplemod:atlarus_gloves")).setCreativeTab(tabExampleMod);

            atlarus_pendant = register("atlarus_pendant",
                    new ItemAccessory(AccessoryType.PENDANT)
                            .setTexture("atlarus").setDegradationRate(DegradationRate.FAST)
                            .setMaxDamage(420).setTextureName("examplemod:atlarus_pendant")).setCreativeTab(tabExampleMod);

            atlarus_ring = register("atlarus_ring",
                    new ItemAccessory(AccessoryType.RING)
                            .setTexture("atlarus").setDegradationRate(DegradationRate.FAST)
                            .setMaxDamage(420).setTextureName("examplemod:atlarus_ring")).setCreativeTab(tabExampleMod);

            shadowSteel_gloves = register("shadowSteel_gloves",
                    new ItemAccessory(AccessoryType.GLOVES)
                            .setTexture("shadowSteel").setDegradationRate(DegradationRate.FAST)
                            .setMaxDamage(360).setTextureName("examplemod:shadowSteel_gloves")).setCreativeTab(tabExampleMod);

            shadowSteel_pendant = register("shadowSteel_pendant",
                    new ItemAccessory(AccessoryType.PENDANT)
                            .setTexture("shadowSteel").setDegradationRate(DegradationRate.FAST)
                            .setMaxDamage(360).setTextureName("examplemod:shadowSteel_pendant")).setCreativeTab(tabExampleMod);

            shadowSteel_ring = register("shadowSteel_ring",
                    new ItemAccessory(AccessoryType.RING)
                            .setTexture("shadowSteel").setDegradationRate(DegradationRate.FAST)
                            .setMaxDamage(360).setTextureName("examplemod:shadowSteel_ring")).setCreativeTab(tabExampleMod);

            blacksteel_gloves = register("blacksteel_gloves",
                    new ItemAccessory(AccessoryType.GLOVES)
                            .setTexture("blackSteel").setDegradationRate(DegradationRate.FAST)
                            .setMaxDamage(300).setTextureName("examplemod:blacksteel_gloves")).setCreativeTab(tabExampleMod);

            blacksteel_pendant = register("blacksteel_pendant",
                    new ItemAccessory(AccessoryType.PENDANT)
                            .setTexture("blackSteel").setDegradationRate(DegradationRate.FAST)
                            .setMaxDamage(300).setTextureName("examplemod:blackSteel_pendant")).setCreativeTab(tabExampleMod);

            blacksteel_ring = register("blacksteel_ring",
                    new ItemAccessory(AccessoryType.RING)
                            .setTexture("blackSteel").setDegradationRate(DegradationRate.FAST)
                            .setMaxDamage(300).setTextureName("examplemod:blackSteel_ring")).setCreativeTab(tabExampleMod);

            tartarite_gloves = register("tartarite_gloves",
                    new ItemAccessory(AccessoryType.GLOVES)
                            .setTexture("tartarite").setDegradationRate(DegradationRate.VERY_SLOW)
                            .setMaxDamage(480).setTextureName("examplemod:tartarite_gloves")).setCreativeTab(tabExampleMod);

            tartarite_pendant = register("tartarite_pendant",
                    new ItemAccessory(AccessoryType.PENDANT)
                            .setTexture("tartarite").setDegradationRate(DegradationRate.VERY_SLOW)
                            .setMaxDamage(480).setTextureName("examplemod:tartarite_pendant")).setCreativeTab(tabExampleMod);

            tartarite_ring = register("tartarite_ring",
                    new ItemAccessory(AccessoryType.RING)
                            .setTexture("tartarite").setDegradationRate(DegradationRate.VERY_SLOW)
                            .setMaxDamage(480).setTextureName("examplemod:tartarite_ring")).setCreativeTab(tabExampleMod);

            vulcanite_gloves = register("vulcanite_gloves",
                    new ItemAccessory(AccessoryType.GLOVES)
                            .setTexture("vulcanite").setDegradationRate(DegradationRate.VERY_SLOW)
                            .setMaxDamage(480).setTextureName("examplemod:vulcanite_gloves")).setCreativeTab(tabExampleMod);

            vulcanite_pendant = register("vulcanite_pendant",
                    new ItemAccessory(AccessoryType.PENDANT)
                            .setTexture("vulcanite").setDegradationRate(DegradationRate.VERY_SLOW)
                            .setMaxDamage(480).setTextureName("examplemod:vulcanite_pendant")).setCreativeTab(tabExampleMod);

            vulcanite_ring = register("vulcanite_ring",
                    new ItemAccessory(AccessoryType.RING)
                            .setTexture("vulcanite").setDegradationRate(DegradationRate.VERY_SLOW)
                            .setMaxDamage(480).setTextureName("examplemod:vulcanite_ring")).setCreativeTab(tabExampleMod);
        }



        registerAccessoryRecipes(copper_gloves, copper_ring, copper_pendant, itemCopper);
        registerAccessoryRecipes(brass_gloves, brass_ring, brass_pendant, itemBrass);
        registerAccessoryRecipes(bronze_gloves, bronze_ring, bronze_pendant, itemBronze);
        registerAccessoryRecipes(deepiron_gloves, deepiron_ring, deepiron_pendant, itemDeepIron);
        registerAccessoryRecipes(electrum_gloves, electrum_ring, electrum_pendant, itemElectrum);
        registerAccessoryRecipes(prometheum_gloves, prometheum_ring, prometheum_pendant, itemPrometheum);
        registerAccessoryRecipes(quicksilver_gloves, quicksilver_ring, quicksilver_pendant, itemQuicksilver);
        registerAccessoryRecipes(silver_gloves, silver_ring, silver_pendant, itemSilver);
        registerAccessoryRecipes(steel_gloves, steel_ring, steel_pendant, itemSteel);
        registerAccessoryRecipes(haderoth_gloves, haderoth_ring, haderoth_pendant, itemHaderoth);
        registerAccessoryRecipes(damascusSteel_gloves, damascusSteel_ring, damascusSteel_pendant, itemDamascusSteel);
        registerAccessoryRecipes(angmallen_gloves, angmallen_ring, angmallen_pendant, itemAngmallen);
        registerAccessoryRecipes(hepatizon_gloves, hepatizon_ring, hepatizon_pendant, itemHepatizon);
        registerAccessoryRecipes(inolashite_gloves, inolashite_ring, inolashite_pendant, itemInolashite);
        registerAccessoryRecipes(amordrine_gloves, amordrine_ring, amordrine_pendant, itemAmordrine);
        registerAccessoryRecipes(mithril_gloves, mithril_ring, mithril_pendant, itemMithril);
        registerAccessoryRecipes(adamantine_gloves, adamantine_ring, adamantine_pendant, itemAdamantine);
        registerAccessoryRecipes(atlarus_gloves, atlarus_ring, atlarus_pendant, itemAtlarus);
        registerAccessoryRecipes(shadowSteel_gloves, shadowSteel_ring, shadowSteel_pendant, itemShadowSteel);
        registerAccessoryRecipes(blacksteel_gloves, blacksteel_ring, blacksteel_pendant, itemBlacksteel);
        registerAccessoryRecipes(tartarite_gloves, tartarite_ring, tartarite_pendant, itemTartarite);
        registerAccessoryRecipes(vulcanite_gloves, vulcanite_ring, vulcanite_pendant, itemVulcanite);
        registerAccessoryRecipes(celenegil_gloves, celenegil_ring, celenegil_pendant, itemCelenegil);
        registerAccessoryRecipes(sanguinite_gloves, sanguinite_ring, sanguinite_pendant, itemSanguinite);
        registerAccessoryRecipes(kalendrite_gloves, kalendrite_ring, kalendrite_pendant, itemKalendrite);
        registerAccessoryRecipes(vyroxeres_gloves, vyroxeres_ring, vyroxeres_pendant, itemVyroxeres);
        registerAccessoryRecipes(ceruclase_gloves, ceruclase_ring, ceruclase_pendant, itemCeruclase);
        registerAccessoryRecipes(oureclase_gloves, oureclase_ring, oureclase_pendant, itemOureclase);
        registerAccessoryRecipes(orichalcum_gloves, orichalcum_ring, orichalcum_pendant, itemOrichalcum);
        registerAccessoryRecipes(ignatius_gloves, ignatius_ring, ignatius_pendant, itemIgnatius);
        registerAccessoryRecipes(midasium_gloves, midasium_ring, midasium_pendant, itemMidasium);
        registerAccessoryRecipes(carmot_gloves, carmot_ring, carmot_pendant, itemCarmot);
        registerAccessoryRecipes(astralsilver_gloves, astralsilver_ring, astralsilver_pendant, itemAstralSilver);
        registerAccessoryRecipes(platinum_gloves, platinum_ring, platinum_pendant, itemPlatinum);
        registerAccessoryRecipes(shadowiron_gloves, shadowiron_ring, shadowiron_pendant, itemShadowIron);
        registerAccessoryRecipes(eximite_gloves, eximite_ring, eximite_pendant, itemEximite);
        registerAccessoryRecipes(desichalkos_gloves, desichalkos_ring, desichalkos_pendant, itemdesichalkos);

        {

            registerBowRecipe(adamantineBow, itemAdamantine);
            registerBowRecipe(amordrineBow, itemAmordrine);
            registerBowRecipe(angmallenBow, itemAngmallen);
            registerBowRecipe(astralSilverBow, itemAstralSilver);
            registerBowRecipe(atlarusBow, itemAtlarus);

            registerBowRecipe(blackSteelBow, itemBlacksteel);
            registerBowRecipe(brassBow, itemBrass);
            registerBowRecipe(bronzeBow, itemBronze);

            registerBowRecipe(carmotBow, itemCarmot);
            registerBowRecipe(celenegilBow, itemCelenegil);
            registerBowRecipe(ceruclaseBow, itemCeruclase);
            registerBowRecipe(copperBow, itemCopper);

            registerBowRecipe(damascusSteelBow, itemDamascusSteel);
            registerBowRecipe(deepIronBow, itemDeepIron);
            registerBowRecipe(desichalkosBow, itemdesichalkos);

            registerBowRecipe(electrumBow, itemElectrum);
            registerBowRecipe(eximiteBow, itemEximite);

            registerBowRecipe(haderothBow, itemHaderoth);
            registerBowRecipe(hepatizonBow, itemHepatizon);

            registerBowRecipe(ignatiusBow, itemIgnatius);
            registerBowRecipe(inolashiteBow, itemInolashite);

            registerBowRecipe(kalendriteBow, itemKalendrite);

            registerBowRecipe(midasiumBow, itemMidasium);
            registerBowRecipe(mithrilBow, itemMithril);

            registerBowRecipe(orichalcumBow, itemOrichalcum);
            registerBowRecipe(oureclaseBow, itemOureclase);

            registerBowRecipe(platinumBow, itemPlatinum);

            registerBowRecipe(prometheumBow, itemPrometheum);
            registerBowRecipe(quicksilverBow, itemQuicksilver);

            registerBowRecipe(sanguiniteBow, itemSanguinite);
            registerBowRecipe(shadowIronBow, itemShadowIron);
            registerBowRecipe(shadowSteelBow, itemShadowSteel);
            registerBowRecipe(silverBow, itemSilver);
            registerBowRecipe(steelBow, itemSteel);

            registerBowRecipe(tartariteBow, itemTartarite);
            registerBowRecipe(vulcaniteBow, itemVulcanite);
            registerBowRecipe(vyroxeresBow, itemVyroxeres);
        }


        test_cape = register("test_cape", new ItemAccessory(AccessoryType.CAPE).setTexture("obamacape").setTextureName("examplemod:excalibur"));
        test_cape.setCreativeTab(tabExampleMod);
        piston_cape = register("piston_cape", new ItemAccessory(AccessoryType.CAPE).setTexture("pistoncape").setTextureName("examplemod:pistoncapeitem"));
        piston_cape.setCreativeTab(tabExampleMod);
        torn_cape = register("GreasyCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("torncape").setTextureName(Aether.find("accessories/accessory_torncape"))).setCreativeTab(tabExampleMod);

        regal_cape = register("RegalCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("regalcape").setTextureName(Aether.find("accessories/accessory_regalcape"))).setCreativeTab(tabExampleMod);

        mutant_creeper_cape = register("CreeperCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("MCreeperCape").setTextureName(Aether.find("accessories/accessory_MCreeperCape"))).setCreativeTab(tabExampleMod);

        OneUpCape = register("1UpCape", new ItemAccessory(AccessoryType.CAPE) {
            @Override
            @SideOnly(Side.CLIENT)
            public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean advanced) {
                tooltip.add("Saves the wearer from dying... once");
                super.addInformation(stack,player,tooltip,false);
            }
        }.setTexture("1UpCape").setTextureName(Aether.find("accessories/accessory_1UpCape"))).setCreativeTab(tabExampleMod);

        AbstractCape = register("AbstractCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("AbstractCape").setTextureName(Aether.find("accessories/accessory_AbstractCape"))).setCreativeTab(tabExampleMod);

        AlphaCape = register("AlphaCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("AlphaCape").setTextureName(Aether.find("accessories/accessory_AlphaCape"))).setCreativeTab(tabExampleMod);

        AmethystCape = register("AmethystCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("AmethystCape").setTextureName(Aether.find("accessories/accessory_AmethystCape"))).setCreativeTab(tabExampleMod);

        BakedCape = register("BakedCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("BakedCape").setTextureName(Aether.find("accessories/accessory_BakedCape"))).setCreativeTab(tabExampleMod);

        BambooCape = register("BambooCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("BambooCape").setTextureName(Aether.find("accessories/accessory_BambooCape"))).setCreativeTab(tabExampleMod);

        BarrierCape = register("BarrierCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("BarrierCape").setTextureName(Aether.find("accessories/accessory_BarrierCape"))).setCreativeTab(tabExampleMod);

        BattleCape = register("BattleCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("BattleCape").setTextureName(Aether.find("accessories/accessory_BattleCape"))).setCreativeTab(tabExampleMod);

        BearCape = register("BearCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("BearCape").setTextureName(Aether.find("accessories/accessory_BearCape"))).setCreativeTab(tabExampleMod);

        BeeCape = register("BeeCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("BeeCape").setTextureName(Aether.find("accessories/accessory_BeeCape"))).setCreativeTab(tabExampleMod);

        BlazeCape = register("BlazeCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("BlazePowderCape").setTextureName(Aether.find("accessories/accessory_BlazePowderCape"))).setCreativeTab(tabExampleMod);

        BlocksCape = register("BlocksCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("BlocksCape").setTextureName(Aether.find("accessories/accessory_BlocksCape"))).setCreativeTab(tabExampleMod);

        BloodMoonCape = register("BloodMoonCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("BloodMoonCape").setTextureName(Aether.find("accessories/accessory_BloodMoonCape"))).setCreativeTab(tabExampleMod);

        GildedBlueCape = register("GildedBlueCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("BlueMCape").setTextureName(Aether.find("accessories/accessory_BlueMCape"))).setCreativeTab(tabExampleMod);

        BowCape = register("BowCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("BowCape").setTextureName(Aether.find("accessories/accessory_BowCape"))).setCreativeTab(tabExampleMod);

        BurntCape = register("BurntCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("BurntCape").setTextureName(Aether.find("accessories/accessory_BurntCape"))).setCreativeTab(tabExampleMod);

        BzombieCape = register("BzombieCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("BzombieCape").setTextureName(Aether.find("accessories/accessory_BzombieCape"))).setCreativeTab(tabExampleMod);

        CakeCape = register("CakeCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("CakeCape").setTextureName(Aether.find("accessories/accessory_CakeCape"))).setCreativeTab(tabExampleMod);

        CandyCape = register("CandyCake", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("CandyCape").setTextureName(Aether.find("accessories/accessory_CandyCape"))).setCreativeTab(tabExampleMod);

        ExclamationCape = register("Cape!", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("Cape!").setTextureName(Aether.find("accessories/accessory_Cape!"))).setCreativeTab(tabExampleMod);

        CardCape = register("CardCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("CardCape").setTextureName(Aether.find("accessories/accessory_CardCape"))).setCreativeTab(tabExampleMod);

        CherryCape = register("CherryCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("CherryCape").setTextureName(Aether.find("accessories/accessory_CherryCape"))).setCreativeTab(tabExampleMod);

        ChestCape = register("ChestCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("ChestCape").setTextureName(Aether.find("accessories/accessory_ChestCape"))).setCreativeTab(tabExampleMod);

        ChickenCape = register("ChickenCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("ChickenCape").setTextureName(Aether.find("accessories/accessory_ChickenCape"))).setCreativeTab(tabExampleMod);

        ChorusCape = register("ChorusCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("ChorusCape").setTextureName(Aether.find("accessories/accessory_ChorusCape"))).setCreativeTab(tabExampleMod);

        CobaltCape = register("CobaltCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("CobaltCape").setTextureName(Aether.find("accessories/accessory_CobaltCape"))).setCreativeTab(tabExampleMod);

        CogCape = register("CogCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("CogCape").setTextureName(Aether.find("accessories/accessory_CogCape"))).setCreativeTab(tabExampleMod);

        CommandCape = register("CommandCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("CommandCape").setTextureName(Aether.find("accessories/accessory_CommandCape"))).setCreativeTab(tabExampleMod);

        CookieCape = register("CookieCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("CookieCape").setTextureName(Aether.find("accessories/accessory_CookieCape"))).setCreativeTab(tabExampleMod);

        CoolCape = register("CoolCape", new ItemAccessory(AccessoryType.CAPE) {
            @Override
            @SideOnly(Side.CLIENT)
            public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean advanced) {
                tooltip.add("\"Everyone was ripping ferda chants\"");
                super.addInformation(stack,player,tooltip,false);
            }
        }.setTexture("CoolCape").setTextureName(Aether.find("accessories/accessory_CoolCape"))).setCreativeTab(tabExampleMod);

        CowCape = register("CowCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("CowCape").setTextureName(Aether.find("accessories/accessory_CowCape"))).setCreativeTab(tabExampleMod);

        CrossCape = register("CrossCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("CrossCape").setTextureName(Aether.find("accessories/accessory_CrossCape"))).setCreativeTab(tabExampleMod);

        CrownCape = register("CrownCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("CrownCape").setTextureName(Aether.find("accessories/accessory_CrownCape"))).setCreativeTab(tabExampleMod);

        DarkCape = register("DarkCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("DarkCreep").setTextureName(Aether.find("accessories/accessory_DarkCreep"))).setCreativeTab(tabExampleMod);

        DawnCape = register("DawnCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("DawnCape").setTextureName(Aether.find("accessories/accessory_DawnCape"))).setCreativeTab(tabExampleMod);

        DiamondPickCape = register("DiamondPickCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("DiamondPickaxeCape").setTextureName(Aether.find("accessories/accessory_DiamondPickaxeCape"))).setCreativeTab(tabExampleMod);

        DiamondSwordCape = register("DiamondSwordCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("DiamondSwordCape").setTextureName(Aether.find("accessories/accessory_DiamondSwordCape"))).setCreativeTab(tabExampleMod);

        DungeonsCape = register("DungeonsCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("DungeonsCape").setTextureName(Aether.find("accessories/accessory_DungeonsCape"))).setCreativeTab(tabExampleMod);

        EmeraldCape = register("EmeraldCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("EmeraldCape").setTextureName(Aether.find("accessories/accessory_EmeraldCape"))).setCreativeTab(tabExampleMod);

        EndCape = register("EndCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("EndCape").setTextureName(Aether.find("accessories/accessory_EndCape"))).setCreativeTab(tabExampleMod);

        EnderCape = register("EnderCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("EnderCape").setTextureName(Aether.find("accessories/accessory_EnderCape"))).setCreativeTab(tabExampleMod);

        EndermanCape = register("EndermanCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("EndermanCape").setTextureName(Aether.find("accessories/accessory_EndermanCape"))).setCreativeTab(tabExampleMod);

        FeatherCape = register("FeatherCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("FeatherCape").setTextureName(Aether.find("accessories/accessory_FeatherCape"))).setCreativeTab(tabExampleMod);

        FireCape = register("FireCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("FireCape").setTextureName(Aether.find("accessories/accessory_FireCape"))).setCreativeTab(tabExampleMod);

        FishCape = register("FishCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("FishCape").setTextureName(Aether.find("accessories/accessory_FishCape"))).setCreativeTab(tabExampleMod);

        FishingCape = register("FishingCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("FishingCape").setTextureName(Aether.find("accessories/accessory_FishingCape"))).setCreativeTab(tabExampleMod);

        FossilCape = register("FossilCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("FossilCape").setTextureName(Aether.find("accessories/accessory_FossilCape"))).setCreativeTab(tabExampleMod);

        FoxCape = register("FoxCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("FoxCape").setTextureName(Aether.find("accessories/accessory_FoxCape"))).setCreativeTab(tabExampleMod);

        FreedomCape = register("FreedomCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("FreedomCape").setTextureName(Aether.find("accessories/accessory_FreedomCape"))).setCreativeTab(tabExampleMod);

        GappleCape = register("GappleCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("GappleCape").setTextureName(Aether.find("accessories/accessory_GappleCape"))).setCreativeTab(tabExampleMod);

        GildedCape = register("GildedCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("GildedCape").setTextureName(Aether.find("accessories/accessory_GildedCape"))).setCreativeTab(tabExampleMod);

        GlowsquidCape = register("GlowsquidCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("GlowsquidCape").setTextureName(Aether.find("accessories/accessory_GlowsquidCape"))).setCreativeTab(tabExampleMod);

        GoldPickCape = register("GoldPickCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("GoldPickCape").setTextureName(Aether.find("accessories/accessory_GoldPickCape"))).setCreativeTab(tabExampleMod);

        GolemCape = register("GolemCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("GolemCape").setTextureName(Aether.find("accessories/accessory_GolemCape"))).setCreativeTab(tabExampleMod);

        GrassCape = register("GrassCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("GrassCape").setTextureName(Aether.find("accessories/accessory_GrassCape"))).setCreativeTab(tabExampleMod);

        Gildedblackcape = register("Gildedblackcape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("GreyMCape").setTextureName(Aether.find("accessories/accessory_GreyMCape"))).setCreativeTab(tabExampleMod);

        GuardianCape = register("GuardianCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("GuardianCape").setTextureName(Aether.find("accessories/accessory_GuardianCape"))).setCreativeTab(tabExampleMod);

        HammerCape = register("HammerCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("HammerCap").setTextureName(Aether.find("accessories/accessory_HammerCap"))).setCreativeTab(tabExampleMod);

        HardcoreCape = register("HardcoreCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("HardcoreCape").setTextureName(Aether.find("accessories/accessory_HardcoreCape"))).setCreativeTab(tabExampleMod);

        HollowCape = register("HollowCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("HollowCape").setTextureName(Aether.find("accessories/accessory_HollowCape"))).setCreativeTab(tabExampleMod);

        HoneycomeCape = register("HoneycomeCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("HoneycomeCape").setTextureName(Aether.find("accessories/accessory_HoneycomeCape"))).setCreativeTab(tabExampleMod);

        HypixelCape = register("HypixelCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("HypizelCape").setTextureName(Aether.find("accessories/accessory_HypizelCape"))).setCreativeTab(tabExampleMod);

        IceCape = register("IceCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("IceCape").setTextureName(Aether.find("accessories/accessory_IceCape"))).setCreativeTab(tabExampleMod);

        JCape = register("JCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("JCape").setTextureName(Aether.find("accessories/accessory_JCape"))).setCreativeTab(tabExampleMod);

        JollyCape = register("JollyCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("JollyCape").setTextureName(Aether.find("accessories/accessory_JollyCape"))).setCreativeTab(tabExampleMod);

        KermitCape = register("KermitCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("KermitCape").setTextureName(Aether.find("accessories/accessory_KermitCape"))).setCreativeTab(tabExampleMod);

        KirbyKape = register("KirbyCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("KirbyCape").setTextureName(Aether.find("accessories/accessory_KirbyCape"))).setCreativeTab(tabExampleMod);

        LlamaCape = register("BunnyCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("LlamaCape").setTextureName(Aether.find("accessories/accessory_LlamaCape"))).setCreativeTab(tabExampleMod);

        MagmaCubeCape = register("MagmaCubeCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("MagmacubeCape").setTextureName(Aether.find("accessories/accessory_MagmacubeCape"))).setCreativeTab(tabExampleMod);

        MinecoinCape = register("MinecoinCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("MinecoinCape").setTextureName(Aether.find("accessories/accessory_MinecoinCape"))).setCreativeTab(tabExampleMod);

        MoonCape = register("MoonCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("MoonCape").setTextureName(Aether.find("accessories/accessory_MoonCape"))).setCreativeTab(tabExampleMod);

        MountainCape = register("MountainCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("MountainCape").setTextureName(Aether.find("accessories/accessory_MountainCape"))).setCreativeTab(tabExampleMod);

        NetherPortalCape = register("NetherPortalCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("NetherPortalCape").setTextureName(Aether.find("accessories/accessory_NetherPortalCape"))).setCreativeTab(tabExampleMod);

        NightCape = register("NightCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("NightCape").setTextureName(Aether.find("accessories/accessory_NightCape"))).setCreativeTab(tabExampleMod);

        OldOneCape = register("OldOneCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("OldOneCape").setTextureName(Aether.find("accessories/accessory_OldOneCape"))).setCreativeTab(tabExampleMod);

        OmegaCape = register("OmegaCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("OmegaCape").setTextureName(Aether.find("accessories/accessory_OmegaCape"))).setCreativeTab(tabExampleMod);

        OverworldCape = register("OverworldCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("OverworldCape").setTextureName(Aether.find("accessories/accessory_OverworldCape"))).setCreativeTab(tabExampleMod);

        PandaCape = register("PandaCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("PandaCape").setTextureName(Aether.find("accessories/accessory_PandaCape"))).setCreativeTab(tabExampleMod);

        ParrotCape = register("ParrotCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("ParrotCape").setTextureName(Aether.find("accessories/accessory_ParrotCape"))).setCreativeTab(tabExampleMod);

        PenguinCape = register("PenguinCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("PenguinCape").setTextureName(Aether.find("accessories/accessory_PenguinCape"))).setCreativeTab(tabExampleMod);

        PepeCape = register("PepeCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("PepeCape").setTextureName(Aether.find("accessories/accessory_PepeCape"))).setCreativeTab(tabExampleMod);

        PigCape = register("PigCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("PigCape").setTextureName(Aether.find("accessories/accessory_PigCape"))).setCreativeTab(tabExampleMod);

        PikaCape = register("PikaCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("Pikacape").setTextureName(Aether.find("accessories/accessory_Pikacape"))).setCreativeTab(tabExampleMod);

        PirateCape = register("PirateCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("PirateCape").setTextureName(Aether.find("accessories/accessory_PirateCape"))).setCreativeTab(tabExampleMod);

        PotionCape = register("PotionCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("PotionCape").setTextureName(Aether.find("accessories/accessory_PotionCape"))).setCreativeTab(tabExampleMod);

        Pumpkape = register("Pumpkape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("Pumpkape").setTextureName(Aether.find("accessories/accessory_Pumpkape"))).setCreativeTab(tabExampleMod);

        PurpleGuyCape = register("PurpleGuyCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("PurpleGuyCape").setTextureName(Aether.find("accessories/accessory_PurpleGuyCape"))).setCreativeTab(tabExampleMod);

        QuestionCape = register("Cape?", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("QuestionCape").setTextureName(Aether.find("accessories/accessory_QuestionCape"))).setCreativeTab(tabExampleMod);

        RacoonCape = register("RacoonCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("RacoonCape").setTextureName(Aether.find("accessories/accessory_RacoonCape"))).setCreativeTab(tabExampleMod);

        RainCape = register("RainCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("RainCape").setTextureName(Aether.find("accessories/accessory_RainCape"))).setCreativeTab(tabExampleMod);

        RedstoneCape = register("RedstoneCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("RedstoneCape").setTextureName(Aether.find("accessories/accessory_RedstoneCape"))).setCreativeTab(tabExampleMod);

        RoseCape = register("RoseCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("RoseCape").setTextureName(Aether.find("accessories/accessory_RoseCape"))).setCreativeTab(tabExampleMod);

        ScarabCape = register("ScarabCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("ScarabCape").setTextureName(Aether.find("accessories/accessory_ScarabCape"))).setCreativeTab(tabExampleMod);

        SkulkCape = register("SkulkCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("SkulkCape").setTextureName(Aether.find("accessories/accessory_SkulkCape"))).setCreativeTab(tabExampleMod);

        SkullCape = register("SkullCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("SkullCape").setTextureName(Aether.find("accessories/accessory_SkullCape"))).setCreativeTab(tabExampleMod);

        SlimeCape = register("SlimeCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("SlimeCape").setTextureName(Aether.find("accessories/accessory_SlimeCape"))).setCreativeTab(tabExampleMod);

        SlimeyCape = register("SlimeyCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("SlimeyCape").setTextureName(Aether.find("accessories/accessory_SlimeyCape"))).setCreativeTab(tabExampleMod);

        SnowballCape = register("SnowballCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("SnowballCape").setTextureName(Aether.find("accessories/accessory_SnowballCape"))).setCreativeTab(tabExampleMod);

        SnowmanCape = register("SnowmanCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("SnowmanCape").setTextureName(Aether.find("accessories/accessory_SnowmanCape"))).setCreativeTab(tabExampleMod);

        SpiderCape = register("SpiderCape", new ItemAccessory(AccessoryType.CAPE)
                .setTexture("SpiderCape").setTextureName(Aether.find("accessories/accessory_SpiderCape"))).setCreativeTab(tabExampleMod);
        //StinkyCape = register("StinkyCape", new ItemAccessory(AccessoryType.CAPE).setTexture("StinkyCape").setTextureName(Aether.find("accessories/limecape"))).setCreativeTab(tabExampleMod);
        StormCape = register("StormCape",
                new ItemAccessory(AccessoryType.CAPE)
                        .setTexture("StormCape")
                        .setTextureName(Aether.find("accessories/accessory_StormCape")))
                .setCreativeTab(tabExampleMod);

        StrawberryCape = register("StrawberryCape",
                new ItemAccessory(AccessoryType.CAPE)
                        .setTexture("StrawberryCape")
                        .setTextureName(Aether.find("accessories/accessory_StrawberryCape")))
                .setCreativeTab(tabExampleMod);

        SunsetCape = register("SunsetCape",
                new ItemAccessory(AccessoryType.CAPE)
                        .setTexture("SunsetCaoe")
                        .setTextureName(Aether.find("accessories/accessory_SunsetCaoe")))
                .setCreativeTab(tabExampleMod);

        SusCape = register("SusCape",
                new ItemAccessory(AccessoryType.CAPE)
                        .setTexture("SusCape")
                        .setTextureName(Aether.find("accessories/accessory_SusCape")))
                .setCreativeTab(tabExampleMod);

        TaoCape = register("TaoCape",
                new ItemAccessory(AccessoryType.CAPE)
                        .setTexture("TaoCape")
                        .setTextureName(Aether.find("accessories/accessory_TaoCape")))
                .setCreativeTab(tabExampleMod);

        TempleCape = register("TempleCape",
                new ItemAccessory(AccessoryType.CAPE)
                        .setTexture("TempleCape")
                        .setTextureName(Aether.find("accessories/accessory_TempleCape")))
                .setCreativeTab(tabExampleMod);

        TigerCape = register("TigerCape",
                new ItemAccessory(AccessoryType.CAPE)
                        .setTexture("TigerCape")
                        .setTextureName(Aether.find("accessories/accessory_TigerCape")))
                .setCreativeTab(tabExampleMod);

        TNTCape = register("TNTCape",
                new ItemAccessory(AccessoryType.CAPE)
                        .setTexture("TNTCape")
                        .setTextureName(Aether.find("accessories/accessory_TNTCape")))
                .setCreativeTab(tabExampleMod);

        TransformationCape = register("TransformationCape",
                new ItemAccessory(AccessoryType.CAPE)
                        .setTexture("TransformationCape")
                        .setTextureName(Aether.find("accessories/accessory_TransformationCape")))
                .setCreativeTab(tabExampleMod);

        TrollCape = (ItemAccessory) register("TrollCape",
                new ItemAccessory(AccessoryType.CAPE) {
                    @Override
                    public boolean canUnequip(ItemStack itemstack, EntityLivingBase player) {
                        return false;
                    }
                }.setTexture("TrollCape")
                        .setTextureName(Aether.find("accessories/accessory_TrollCape")))
                .setCreativeTab(tabExampleMod);

        TwilightCape = register("TwilightCape",
                new ItemAccessory(AccessoryType.CAPE)
                        .setTexture("TwilightCape")
                        .setTextureName(Aether.find("accessories/accessory_TwilightCape")))
                .setCreativeTab(tabExampleMod);

        WardenCape = register("WardenCape",
                new ItemAccessory(AccessoryType.CAPE)
                        .setTexture("WardenCape")
                        .setTextureName(Aether.find("accessories/accessory_WardenCape")))
                .setCreativeTab(tabExampleMod);

        WatermelonCape = register("WatermelonCape",
                new ItemAccessory(AccessoryType.CAPE)
                        .setTexture("WatermelonCape")
                        .setTextureName(Aether.find("accessories/accessory_WatermelonCape")))
                .setCreativeTab(tabExampleMod);

        WitherCape = register("WitherCape",
                new ItemAccessory(AccessoryType.CAPE)
                        .setTexture("WitherCape")
                        .setTextureName(Aether.find("accessories/accessory_WitherCape")))
                .setCreativeTab(tabExampleMod);

        WitherskullCape = register("WitherskullCape",
                new ItemAccessory(AccessoryType.CAPE)
                        .setTexture("WitherskullCape")
                        .setTextureName(Aether.find("accessories/accessory_WitherskullCape")))
                .setCreativeTab(tabExampleMod);

//        XmassCape = register("XmasCape",
//                new ItemAccessory(AccessoryType.CAPE)
//                        .setTexture("XmassCape")
//                        .setTextureName(Aether.find("accessories/accessory_XmassCape")))
//                .setCreativeTab(tabExampleMod);

        YourCape = register("YourCape",
                new ItemAccessory(AccessoryType.CAPE) {
                    @Override
                    @SideOnly(Side.CLIENT)
                    public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean advanced) {
                        tooltip.add("You Deserve It...");
                        super.addInformation(stack, player, tooltip, false);
                    }
                }.setTexture("YourCape")
                        .setTextureName(Aether.find("accessories/accessory_YourCape")))
                .setCreativeTab(tabExampleMod);


        fireThing = new FireThing().setUnlocalizedName("firething").setTextureName("examplemod:dark-fire-staff");
        GameRegistry.registerItem(fireThing, fireThing.getUnlocalizedName().substring(5));
        fireThing.setCreativeTab(tabExampleMod);

        dimItem = new DimItem().setUnlocalizedName("DimItem");
        GameRegistry.registerItem(dimItem, dimItem.getUnlocalizedName().substring(5));
        dimItem.setCreativeTab(tabExampleMod);

        blockTeleporter = new BlockTeleporter().setBlockName("teleporterBlock") ;
        GameRegistry.registerBlock(blockTeleporter,"teleporterBlock");
        crumblingBedrock = new BlockCrumblingBedrock(1);
        GameRegistry.registerBlock(crumblingBedrock, "crumblingBedrock");
        crumblingBedrock.setBlockName("crumbling_bedrock");
        fracturedBedrock = new BlockCrumblingBedrock(3);
        fracturedBedrock.setBlockName("fractured_bedrock").setBlockTextureName("examplemod:fracturedBedrock");
        GameRegistry.registerBlock(fracturedBedrock, "fracturedBedrock");
        crackedBedrock = new BlockCrumblingBedrock(4);
        crackedBedrock.setBlockName("cracked_bedrock").setBlockTextureName("examplemod:crackedBedrock");
        GameRegistry.registerBlock(crackedBedrock,"crackBedrock");
        dintedBedrock = new BlockCrumblingBedrock(5);
        GameRegistry.registerBlock(dintedBedrock,"dintedBedrock");
        dintedBedrock.setBlockTextureName("examplemod:dintedBedrock").setBlockName("dinted_bedrock");
        newTeleporter = new BlockDimensionPortal(ExampleMod.dimensionIDVoid);
        GameRegistry.registerBlock(newTeleporter, "dimensionPortal");
        depthsTeleporter = new BlockTeleporterDepths(ExampleMod.dimensionIDDepths,"blockDownToDepths");
        GameRegistry.registerBlock(depthsTeleporter, "depthsPortal");
        TeleporterOverworld = new OverworldPortal(0);
        GameRegistry.registerBlock(TeleporterOverworld, "OverworldPortal");
        upToVoid = new BlockUpToVoid(ExampleMod.dimensionIDVoid,"blockUpToVoid");
        GameRegistry.registerBlock(upToVoid, "upToVoidPortal");
        blockDownToInferno = new BlockTeleporterDepths(this.dimensionIDInferno,"blockDownToInferno");
        GameRegistry.registerBlock(blockDownToInferno,"blockDownToInferno");
        blockUpToInferno = new BlockUpToVoid(dimensionIDInferno,"blockUpToInferno");
        GameRegistry.registerBlock(blockUpToInferno,"blockUpToInferno");
        downToAbyss = new BlockTeleporterDepths(dimensionIDAbyss,"blockDownToAbyss");
        GameRegistry.registerBlock(downToAbyss,"downToAbyss");
        blockUpToDepths = new BlockUpToVoid(this.dimensionIDDepths,"blockUpToDepths");
        GameRegistry.registerBlock(blockUpToDepths,"blockUpToDepths");
        suctionTest = new BlockPlayerSuction();
        GameRegistry.registerBlock(suctionTest,suctionTest.getUnlocalizedName().substring(5));
        growthCrystal = new BlockGrowthCrystal();
        GameRegistry.registerBlock(growthCrystal,growthCrystal.getUnlocalizedName().substring(5));
        glowingFungus = new shroomlight();
        GameRegistry.registerBlock(glowingFungus,glowingFungus.getUnlocalizedName().substring(5));
        GlowingLichen = new BlockGlowingLichen();
        GameRegistry.registerBlock(GlowingLichen,GlowingLichen.getUnlocalizedName().substring(5));
        BlueLightCrystal = new BlockLightCrystal("blue_light");
        GameRegistry.registerBlock(BlueLightCrystal,BlueLightCrystal.getUnlocalizedName().substring(5));
        YellowLightCrystal = new BlockLightCrystal("yellow_light");
        GameRegistry.registerBlock(YellowLightCrystal,YellowLightCrystal.getUnlocalizedName().substring(5));
        RedLightCrystal = new BlockLightCrystal("red_light");
        GameRegistry.registerBlock(RedLightCrystal,RedLightCrystal.getUnlocalizedName().substring(5));
        PurpleLightCrystal = new BlockLightCrystal("purple_light");
        GameRegistry.registerBlock(PurpleLightCrystal,PurpleLightCrystal.getUnlocalizedName().substring(5));
        GreenLightCrystal = new BlockLightCrystal("green_light");
        GameRegistry.registerBlock(GreenLightCrystal,GreenLightCrystal.getUnlocalizedName().substring(5));
        UnstablePortal = new BlockUnstablePortal(-1);
        GameRegistry.registerBlock(UnstablePortal,UnstablePortal.getUnlocalizedName().substring(5));
        timedPortal = new BlockUnstablePortal(40);
        timedPortal.setBlockName("timedPortal");
        GameRegistry.registerBlock(timedPortal,timedPortal.getUnlocalizedName().substring(5));

        blockTeleporter.setCreativeTab(tabExampleMod);
        itemVoidPowder = new ItemVoidPowder().setUnlocalizedName("voidPowder").setTextureName("examplemod:poisonspore");
        GameRegistry.registerItem(itemVoidPowder, itemVoidPowder.getUnlocalizedName().substring(5));
        itemVoidPowder.setCreativeTab(tabExampleMod);
        glowingFungalChunk = new fungalchunk();
        GameRegistry.registerItem(glowingFungalChunk,glowingFungalChunk.getUnlocalizedName().substring(5));
        DimensionManager.registerProviderType(dimensionIDVoid, WorldProviderVoid.class, false);
        DimensionManager.registerDimension(dimensionIDVoid,dimensionIDVoid);

        witherDrop = new Item();
        witherDrop.setUnlocalizedName("witherHeart").setTextureName("examplemod:withered_heart");
        GameRegistry.registerItem(witherDrop,witherDrop.getUnlocalizedName().substring(5));
        spiritDrop = new Item();
        spiritDrop.setUnlocalizedName("eternalFlame").setTextureName("examplemod:eternal_flame");
        GameRegistry.registerItem(spiritDrop,spiritDrop.getUnlocalizedName().substring(5));
        valkrieDrop = new Item();
        valkrieDrop.setUnlocalizedName("valkrieHalo").setTextureName("examplemod:valkyrie_halo");
        GameRegistry.registerItem(valkrieDrop,valkrieDrop.getUnlocalizedName().substring(5));
        twilightDrop = new Item();
        twilightDrop.setUnlocalizedName("twilightCrown").setTextureName("examplemod:twilight_crown");
        GameRegistry.registerItem(twilightDrop,twilightDrop.getUnlocalizedName().substring(5));
        mummyDrop = new Item();
        mummyDrop.setUnlocalizedName("dreadfulTongue").setTextureName("examplemod:dreadful_tongue");
        GameRegistry.registerItem(mummyDrop,mummyDrop.getUnlocalizedName().substring(5));
        primordialDrop = new Item();
        primordialDrop.setUnlocalizedName("primordial_eye").setTextureName("examplemod:primordial_eye");
        GameRegistry.registerItem(primordialDrop,primordialDrop.getUnlocalizedName().substring(5));
        sliderDrop = new Item();
        sliderDrop.setUnlocalizedName("slider_eye").setTextureName("examplemod:slider_eye");
        GameRegistry.registerItem(sliderDrop,sliderDrop.getUnlocalizedName().substring(5));
        ikonDrop = new Item();
        ikonDrop.setUnlocalizedName("iconOfSin").setTextureName("examplemod:icon_of_sin");
        GameRegistry.registerItem(ikonDrop,ikonDrop.getUnlocalizedName().substring(5));
        motherDrop = new Item();
        motherDrop.setUnlocalizedName("broodmother_silk").setTextureName("examplemod:broodmother_silk");
        GameRegistry.registerItem(motherDrop,motherDrop.getUnlocalizedName().substring(5));
        antlionDrop = new Item();
        antlionDrop.setUnlocalizedName("antlion_mandibles").setTextureName("examplemod:antlion_mandibles");
        GameRegistry.registerItem(antlionDrop,antlionDrop.getUnlocalizedName().substring(5));
        crushDrop = new Item();
        crushDrop.setUnlocalizedName("crushroom_spores").setTextureName("examplemod:crushroom_spores");
        GameRegistry.registerItem(crushDrop,crushDrop.getUnlocalizedName().substring(5));

        dimensionalSkull = new Item() {
            @Override
            @SideOnly(Side.CLIENT)
            public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean advanced) {
                tooltip.add("Unlocks the End Portal");
                super.addInformation(stack, player, tooltip, false);
            }
        };
        dimensionalSkull.setUnlocalizedName("dimensional_skull").setTextureName("examplemod:dimensional_skull");
        GameRegistry.registerItem(dimensionalSkull,dimensionalSkull.getUnlocalizedName().substring(5));

        forbodingSkull = new Item();
        forbodingSkull.setUnlocalizedName("forboding_skull").setTextureName("examplemod:forboding_skull");
        GameRegistry.registerItem(forbodingSkull,forbodingSkull.getUnlocalizedName().substring(5));


        DimensionManager.registerProviderType(dimensionIDDepths, WorldProviderDepths.class, false);
        DimensionManager.registerDimension(dimensionIDDepths,dimensionIDDepths);

        DimensionManager.registerProviderType(dimensionIDInferno, WorldProviderInferno.class, false);
        DimensionManager.registerDimension(dimensionIDInferno,dimensionIDInferno);

        DimensionManager.registerProviderType(dimensionIDAbyss, WorldProviderNearVoid.class, false);
        DimensionManager.registerDimension(dimensionIDAbyss,dimensionIDAbyss);

        DimensionManager.registerProviderType(dimensionIDPit, WorldProviderPit.class, false);
        DimensionManager.registerDimension(dimensionIDPit,dimensionIDPit);

        lockBlock = new LockBlock();
        GameRegistry.registerBlock(lockBlock,"LockBlock");
        lockBlock.setCreativeTab(tabExampleMod);
        lockBlock.setBlockName("lockblock");

        blockCyclopsSkull = new BlockCyclopsSkull().setCreativeTab(tabExampleMod) ;
        GameRegistry.registerBlock(blockCyclopsSkull, blockCyclopsSkull.getUnlocalizedName().substring(5));

        if (Loader.isModLoaded("Artifacts")) {
            MetalArtifacts.init();
        }
    }

    @EventHandler
    public void Init(FMLInitializationEvent event) {

        addShieldRecipe(shieldCopper, itemCopper);
        addShieldRecipe(shieldPrometheum, itemPrometheum);
        addShieldRecipe(shieldBrass, itemBrass);
        addShieldRecipe(shieldBronze, itemBronze);
        addShieldRecipe(shieldHepatizon, itemHepatizon);
        addShieldRecipe(shieldSilver, itemSilver);
        addShieldRecipe(shieldMidasium, itemMidasium);
        addShieldRecipe(shieldElectrum, itemElectrum);
        addShieldRecipe(shieldAngmallen, itemAngmallen);
        addShieldRecipe(shieldDamascussteel, itemDamascusSteel);
        addShieldRecipe(shieldSteel, itemSteel);
        addShieldRecipe(shieldIgnatius, itemIgnatius);
        addShieldRecipe(shieldDeepiron, itemDeepIron);
        addShieldRecipe(shieldAstralsilver, itemAstralSilver);
        addShieldRecipe(shieldCarmot, itemCarmot);
        addShieldRecipe(shieldPlatinum, itemPlatinum);
        addShieldRecipe(shieldBlacksteel, itemBlacksteel);
        addShieldRecipe(shieldShadowiron, itemShadowIron);
        addShieldRecipe(shieldOureclase, itemOureclase);
        addShieldRecipe(shieldCeruclase, itemCeruclase);
        addShieldRecipe(shieldShadowsteel, itemShadowSteel);
        addShieldRecipe(shieldOrichalcum, itemOrichalcum);
        addShieldRecipe(shieldVyroxeres, itemVyroxeres);
        addShieldRecipe(shieldVulcanite, itemVulcanite);
        addShieldRecipe(shieldMithril, itemMithril);
        addShieldRecipe(shieldEximite, itemEximite);
        addShieldRecipe(shieldKalendrite, itemKalendrite);
        addShieldRecipe(shieldQuicksilver, itemQuicksilver);
        addShieldRecipe(shieldHaderoth, itemHaderoth);
        addShieldRecipe(shieldAmordrine, itemAmordrine);
        addShieldRecipe(shieldDesichalkos, itemdesichalkos);
        addShieldRecipe(shieldInolashite, itemInolashite);
        addShieldRecipe(shieldAdamantine, itemAdamantine);
        addShieldRecipe(shieldAtlarus, itemAtlarus);
        addShieldRecipe(shieldCelenegil, itemCelenegil);
        addShieldRecipe(shieldSanguinite, itemSanguinite);
        addShieldRecipe(shieldTartarite, itemTartarite);
        addShieldRecipe(shieldJade, itemJade);

        GameRegistry.addShapelessRecipe(new ItemStack(this.forbodingSkull),
                new ItemStack(this.ikonDrop),
                new ItemStack(this.witherDrop),
                new ItemStack(this.crushDrop),
                new ItemStack(this.motherDrop)


                );

        GameRegistry.addShapelessRecipe(new ItemStack(this.dimensionalSkull),
                new ItemStack(this.mummyDrop),
                new ItemStack(this.primordialDrop),
                new ItemStack(this.sliderDrop),
                new ItemStack(this.valkrieDrop),
                new ItemStack(this.twilightDrop),
                new ItemStack(this.spiritDrop),
                new ItemStack(this.forbodingSkull),
                new ItemStack(this.antlionDrop)

                );


        ModLevels.init();

        MetallurgyIntegration.initMetallurgy();

        OfferingAltarRecipe.addRecipe(ItemMaterials.DATA.GAEAN_GEM.makeStack(), new Object[]{new ItemStack(Items.iron_ingot), "gemEmerald", new ItemStack(GameRegistry.findItem("farlanders","Endumium Crystal"))});

        ModNetwork.init();
        VentPortals.init();
        PortalGadget.init();

        // FMLCommonHandler.instance().bus().register(new PlayerMovementHandler());
        EntityLayerRenderer layerRenderer = new EntityLayerRenderer();
        MinecraftForge.EVENT_BUS.register(layerRenderer);
        cpw.mods.fml.common.FMLCommonHandler.instance().bus().register(layerRenderer);
        WyrmMusicHandler wyrmMusicHandler = new WyrmMusicHandler();
        MinecraftForge.EVENT_BUS.register(wyrmMusicHandler);       // for PlaySoundEvent17
        FMLCommonHandler.instance().bus().register(wyrmMusicHandler); // for ClientTickEvent
        MinecraftForge.EVENT_BUS.register(new BaubleRenderHandler());
        PanoramaCaptureHandler handler = new PanoramaCaptureHandler();
        FMLCommonHandler.instance().bus().register(handler);
        MinecraftForge.EVENT_BUS.register(handler);        MinecraftForge.EVENT_BUS.register(new UndyingCharmEventHandler());
        MinecraftForge.EVENT_BUS.register(new FluteHandler());  // Register the event handler
        NetworkRegistry.INSTANCE.registerGuiHandler(instance, new GuiHandler());
        MinecraftForge.EVENT_BUS.register(new ServerEvents());
        MinecraftForge.EVENT_BUS.register(new FlamePendantHandler());
        MinecraftForge.EVENT_BUS.register(new ThornPendantHandler());
        MinecraftForge.EVENT_BUS.register(new VoidCharmHandler());
        MinecraftForge.EVENT_BUS.register(new CQSpawnHandler());
        MinecraftForge.EVENT_BUS.register(new CQWorldLootHandler());
        MinecraftForge.EVENT_BUS.register(new EventBlockItems());
        MinecraftForge.EVENT_BUS.register(new PlayerLevelEventHandler());
        MinecraftForge.EVENT_BUS.register(new DungeonChestLootReplacer());
        MinecraftForge.EVENT_BUS.register(new WormChunkUnloadHandler());

        FMLCommonHandler.instance().bus().register(new PlayerLevelEventHandler());


        GameRegistry.registerTileEntity(TileEntityVoidPortal.class, "tile_void_portal");


        if (!FluidRegistry.isFluidRegistered("acid")) {
            FluidRegistry.registerFluid(acidFluid);
        } else {
            acidFluid = FluidRegistry.getFluid("acid");
        }
        acidBlock = new BlockAcid(acidFluid);
        acidFluid.setBlock(acidBlock);

        GameRegistry.registerBlock(acidBlock, "acid");

        chocTreasures = new Item().setUnlocalizedName("chocTreasutes");
        GameRegistry.registerItem(chocTreasures,chocTreasures.getUnlocalizedName().substring(5));
        chocChests = new Item().setUnlocalizedName("chocChests");
        GameRegistry.registerItem(chocChests,chocChests.getUnlocalizedName().substring(5));
        chocFood = new Item().setUnlocalizedName("chocFood");
        GameRegistry.registerItem(chocFood,chocFood.getUnlocalizedName().substring(5));
        chocOres = new Item().setUnlocalizedName("chocOres");
        GameRegistry.registerItem(chocOres, chocOres.getUnlocalizedName().substring(5));
        chocWeapons = new Item().setUnlocalizedName("chocWeapons");
        GameRegistry.registerItem(chocWeapons,chocWeapons.getUnlocalizedName().substring(5));

        pickaxeBedrockBreaker = new ItemBedrockBreaker();
        GameRegistry.registerItem(pickaxeBedrockBreaker,pickaxeBedrockBreaker.getUnlocalizedName().substring(5));

        biomeLushCave = new BiomeGenLushCave(40);
        biomeDesertCave = new DesertCave(41);
        biomeCavern = new BiomeCavern(42);
        biomeCavernDepths = new BiomeCavern(212);
        biomeCavernDepths.setBiomeName("Cavernous Depths");
        biomeCavernInferno = new BiomeCavern(213).setBiomeName("Infernal Cavern");
        biomeCavernPit = new biomePit(214).setBiomeName("Forgotten Chasm");
        biomeCavernNearVoid = new BiomeCavern(215).setBiomeName("Abyssal Cavern");
        biomeMushroomCave = new MushroomCave(43);
        biomePermafrost = new Permafrost(44);
        biomeCrystal = new BiomeCrystal(45);
        biomeLava = new BiomeGenLavaCaves(58);
        biomeRift = new BiomeGenRift(147);
        biomeRedstoneCave = new BiomeRedstoneCave(168);
        biomeAcidCave = new BiomeAcid(199);
        biomeFlooded = new BiomeGenFloodedCave(210);
        biomeSpirit = new BiomeGenSpirit(211);


        DamageSource gorgon = new DamageSource("gorgon");

        // ── Dragon item recipes ──────────────────────────────────────────

        // Fire dragon scale player armor (4 variants)
        for (Object[] set : new Object[][]{
                {firedragonScales,       fireScaleHelmetRed,    fireScaleChestRed,    fireScaleLegsRed,     fireScaleBootsRed},
                {firedragonScalesGreen,  fireScaleHelmetGreen,  fireScaleChestGreen,  fireScaleLegsGreen,   fireScaleBootsGreen},
                {firedragonScalesBronze, fireScaleHelmetBronze, fireScaleChestBronze, fireScaleLogsBronze,  fireScaleBootsBronze},
                {firedragonScalesGray,   fireScaleHelmetGray,   fireScaleChestGray,   fireScaleLegsGray,    fireScaleBootsGray},
        }) {
            Object S = new net.minecraft.item.ItemStack((net.minecraft.item.Item) set[0]);
            GameRegistry.addRecipe(new ItemStack((net.minecraft.item.Item) set[1]), "SSS","S S", 'S', S);
            GameRegistry.addRecipe(new ItemStack((net.minecraft.item.Item) set[2]), "S S","SSS","SSS", 'S', S);
            GameRegistry.addRecipe(new ItemStack((net.minecraft.item.Item) set[3]), "SSS","S S","S S", 'S', S);
            GameRegistry.addRecipe(new ItemStack((net.minecraft.item.Item) set[4]), "S S","S S", 'S', S);
        }

        // Lightning dragon scale player armor recipes
        for (Object[] set : new Object[][]{
                {lightningdragonScales,          lgScaleHelmetElectric,  lgScaleChestElectric,  lgScaleLegsElectric,  lgScaleBootsElectric},
                {lightningdragonScalesAmethyst,  lgScaleHelmetAmethyst,  lgScaleChestAmethyst,  lgScaleLegsAmethyst,  lgScaleBootsAmethyst},
                {lightningdragonScalesCopper,    lgScaleHelmetCopper,    lgScaleChestCopper,    lgScaleLegsCopper,    lgScaleBootsCopper},
                {lightningdragonScalesBlack,     lgScaleHelmetBlack,     lgScaleChestBlack,     lgScaleLegsBlack,     lgScaleBootsBlack},
        }) {
            Object S = new net.minecraft.item.ItemStack((net.minecraft.item.Item) set[0]);
            GameRegistry.addRecipe(new ItemStack((net.minecraft.item.Item) set[1]), "SSS","S S", 'S', S);
            GameRegistry.addRecipe(new ItemStack((net.minecraft.item.Item) set[2]), "S S","SSS","SSS", 'S', S);
            GameRegistry.addRecipe(new ItemStack((net.minecraft.item.Item) set[3]), "SSS","S S","S S", 'S', S);
            GameRegistry.addRecipe(new ItemStack((net.minecraft.item.Item) set[4]), "S S","S S", 'S', S);
        }

        // Ice dragon scale player armor recipes
        for (Object[] set : new Object[][]{
                {icedragonScales,          iceScaleHelmetBlue,     iceScaleChestBlue,     iceScaleLegsBlue,      iceScaleBootsBlue},
                {icedragonScalesWhite,     iceScaleHelmetWhite,    iceScaleChestWhite,    iceScaleLegsWhite,     iceScaleBootsWhite},
                {icedragonScalesSapphire,  iceScaleHelmetSapphire, iceScaleChestSapphire, iceScaleLegssSapphire, iceScaleBootsSapphire},
                {icedragonScalesSilver,    iceScaleHelmetSilver,   iceScaleChestSilver,   iceScaleLegs_Silver,   iceScaleBootsSilver},
        }) {
            Object S = new net.minecraft.item.ItemStack((net.minecraft.item.Item) set[0]);
            GameRegistry.addRecipe(new ItemStack((net.minecraft.item.Item) set[1]), "SSS","S S", 'S', S);
            GameRegistry.addRecipe(new ItemStack((net.minecraft.item.Item) set[2]), "S S","SSS","SSS", 'S', S);
            GameRegistry.addRecipe(new ItemStack((net.minecraft.item.Item) set[3]), "SSS","S S","S S", 'S', S);
            GameRegistry.addRecipe(new ItemStack((net.minecraft.item.Item) set[4]), "S S","S S", 'S', S);
        }

        // Dragon bone tools & weapons
        net.minecraft.item.Item handle = net.minecraft.init.Items.bone;
        GameRegistry.addRecipe(new ItemStack(itemDragonboneSword),
                "D", "D", "T", 'D', dragonBone, 'T', handle);
        GameRegistry.addRecipe(new ItemStack(itemDragonbonePickaxe),
                "DDD", " T ", " T ", 'D', dragonBone, 'T', handle);
        GameRegistry.addRecipe(new ItemStack(itemDragonboneAxe),
                "DD", "DT", " T", 'D', dragonBone, 'T', handle);
        GameRegistry.addRecipe(new ItemStack(itemDragonboneShovel),
                "D", "T", "T", 'D', dragonBone, 'T', handle);
        GameRegistry.addRecipe(new ItemStack(itemDragonboneHoe),
                "DD", " T", " T", 'D', dragonBone, 'T', handle);
        GameRegistry.addRecipe(new ItemStack(itemDragonboneBow),
                " DS", "WDS", " DS",
                'W', handle, 'D', dragonBone, 'S', net.minecraft.init.Items.string);
        GameRegistry.addShapelessRecipe(new ItemStack(itemDragonboneArrow, 5),
                dragonBone, firedragonScales);
        GameRegistry.addShapelessRecipe(new ItemStack(itemDragonboneFireSword),
                itemDragonboneSword, firedragonBlood);


    }

    @EventHandler
    public void PostInit(FMLPostInitializationEvent event){


        try {
            // Get the Kelp Forest biome - replace ID with actual value from BOP config
            BiomeGenBase kelpForest = BiomeGenBase.getBiomeGenArray()[112];

            // --- Remove from biomeList (the per-biome EnumSet) ---
            Field biomeListField = BiomeDictionary.class.getDeclaredField("biomeList");
            biomeListField.setAccessible(true);
            Object[] biomeList = (Object[]) biomeListField.get(null);

            // Access the BiomeInfo's typeList EnumSet and remove FOREST
            Object biomeInfo = biomeList[kelpForest.biomeID];
            Field typeListField = biomeInfo.getClass().getDeclaredField("typeList");
            typeListField.setAccessible(true);
            EnumSet<BiomeDictionary.Type> typeList =
                    (EnumSet<BiomeDictionary.Type>) typeListField.get(biomeInfo);
            typeList.remove(BiomeDictionary.Type.FOREST);

            // --- Remove from typeInfoList (the per-type ArrayList) ---
            Field typeInfoListField = BiomeDictionary.class.getDeclaredField("typeInfoList");
            typeInfoListField.setAccessible(true);
            ArrayList<BiomeGenBase>[] typeInfoList =
                    (ArrayList<BiomeGenBase>[]) typeInfoListField.get(null);

            int forestOrdinal = BiomeDictionary.Type.FOREST.ordinal();
            if (typeInfoList[forestOrdinal] != null) {
                typeInfoList[forestOrdinal].remove(kelpForest);
            }

        } catch (Exception e) {
            // Log the error
            FMLLog.warning("KelpForestFix: Failed to remove FOREST tag - " + e.getMessage());
        }


    }




    public static CreativeTabs tabExampleMod = new CreativeTabs("Junction") {
        @Override
        @SideOnly(Side.CLIENT)
        public Item getTabIconItem() {
            return ExampleMod.glowingFungalChunk;
        }
    };
    public static void registerAccessoryRecipes(Item gloves, Item ring, Item pendant, Item ingot) {
        // Gloves: 2 ingots
        GameRegistry.addRecipe(new ItemStack(gloves),
                "X X",
                'X', ingot);

        // Ring: cross shape
        GameRegistry.addRecipe(new ItemStack(ring),
                " X ",
                "X X",
                " X ",
                'X', ingot);

        // Pendant: string + ingot
        GameRegistry.addRecipe(new ItemStack(pendant),
                "SSS",
                "S S",
                " J ",
                'J', ingot,
                'S', Items.string);
    }

    public static void registerBowRecipe(Item bow, Item ingot) {
        GameRegistry.addRecipe(new ItemStack(bow),
                "IS ",
                "I S",
                "IS ",
                'I', Items.string,
                'S', ingot);

        GameRegistry.addRecipe(new ItemStack(bow),
                " IS",
                "I S",
                " IS",
                'I', ingot,
                'S', Items.string);
    }

    public static Item.ToolMaterial getMetalMaterial(String name) {
        for (Item.ToolMaterial mat : Item.ToolMaterial.values()) {
            if (mat.name().equalsIgnoreCase(name)) {
                return mat;
            }
        }
        // fallback to iron if the metal isn't found
        return Item.ToolMaterial.IRON;
    }

    public static void addShieldRecipe(Item shield, Item ingot) {
        GameRegistry.addRecipe(new ItemStack(shield),
                "I I",
                "IWI",
                " I ",
                'I', ingot,
                'W', Blocks.planks);
    }
}