package com.example.examplemod.event;

import com.chocolate.chocolateQuest.ChocolateQuest;
import com.example.examplemod.packed.ExampleMod;
import com.wildmobsmod.items.WildMobsModItems;
import drzhark.mocreatures.MoCreatures;
import net.minecraft.init.Items;

public class ModLevels {

    public static Level LEVEL_0;
    public static Level LEVEL_1;
    public static Level LEVEL_2;
    public static Level LEVEL_3;
    public static Level LEVEL_4;


    public static void init() {

        // -------------------------------------------------
        // LEVEL 0 – baseline (no upgrades)
        // -------------------------------------------------
        LEVEL_0 = new Level(0)


                .map(Items.wooden_sword, Items.stick)
                .map(Items.golden_sword, Items.stone_sword)
                .map(Items.stone_sword, Items.wooden_sword)
                .map(Items.iron_sword, ExampleMod.itemCoppersword)
                .map(Items.diamond_sword, ExampleMod.itemBronzesword)

                .map(ChocolateQuest.ironSpear, ExampleMod.itemBronzesword)
                .map(ChocolateQuest.diamondSpear, ExampleMod.itemBronzesword)

                .map(ChocolateQuest.ironSwordAndShield,ChocolateQuest.rustedSwordAndShied)
                .map(ChocolateQuest.diamondSwordAndShield,ChocolateQuest.ironSwordAndShield)
                .map(ChocolateQuest.monkingSwordAndShield,ChocolateQuest.ironSwordAndShield)

                .map(ChocolateQuest.ironBigsword,ExampleMod.itemCopperbigsword)
                .map(ChocolateQuest.diamondBigsword,ExampleMod.itemBronzebigsword)

                .map(ChocolateQuest.ironDagger,ExampleMod.copperDaggar)
                .map(ChocolateQuest.diamondDagger,ExampleMod.bronzeDaggar)



//                .map(Items.leather_boots, null)
//                .map(Items.leather_leggings, null)
//                .map(Items.leather_chestplate, null)
//                .map(Items.leather_helmet, null)

                .map(Items.chainmail_boots, WildMobsModItems.bootsBison)
                .map(Items.chainmail_leggings, WildMobsModItems.legsBison)
                .map(Items.chainmail_chestplate, WildMobsModItems.chestplateBison)
                .map(Items.chainmail_helmet, WildMobsModItems.helmetBison)

                .map(Items.iron_boots, MoCreatures.scorpBootsDirt)
                .map(Items.iron_leggings, MoCreatures.scorpLegsDirt)
                .map(Items.iron_chestplate, MoCreatures.scorpPlateDirt)
                .map(Items.iron_helmet, MoCreatures.scorpHelmetDirt)

                .map(Items.golden_boots, ExampleMod.itemCopperBoots)
                .map(Items.golden_leggings, ExampleMod.itemCopperLeggings)
                .map(Items.golden_chestplate, ExampleMod.itemCopperChestplate)
                .map(Items.golden_helmet, ExampleMod.itemCopperHelmet)

                .map(Items.diamond_boots, ExampleMod.itemBronzeBoots)
                .map(Items.diamond_leggings, ExampleMod.itemBronzeLeggings)
                .map(Items.diamond_chestplate, ExampleMod.itemBronzeChestplate)
                .map(Items.diamond_helmet, ExampleMod.itemBronzeHelmet)

                .map(ChocolateQuest.diamondHeavyBoots, ExampleMod.itemPrometheumBoots)
                .map(ChocolateQuest.diamondHeavyPants, ExampleMod.itemPrometheumLeggings)
                .map(ChocolateQuest.diamondHeavyPlate, ExampleMod.itemPrometheumChestplate)
                .map(ChocolateQuest.diamondHeavyHelmet, ExampleMod.itemPrometheumHelmet)

                .map(ChocolateQuest.ironHeavyBoots, ExampleMod.deathworm_white_boots)
                .map(ChocolateQuest.ironHeavyPants, ExampleMod.deathworm_white_leggings)
                .map(ChocolateQuest.ironHeavyPlate, ExampleMod.deathworm_white_chestplate)
                .map(ChocolateQuest.ironHeavyHelmet, ExampleMod.deathworm_white_helmet)

                .map(ChocolateQuest.ironBoots, MoCreatures.bootsFur)
                .map(ChocolateQuest.ironPants, MoCreatures.legsFur)
                .map(ChocolateQuest.ironPlate, MoCreatures.chestFur)
                .map(ChocolateQuest.ironHelmet, MoCreatures.helmetFur)

                .map(ChocolateQuest.diamondBoots, MoCreatures.bootsReptile)
                .map(ChocolateQuest.diamondPants, MoCreatures.legsReptile)
                .map(ChocolateQuest.diamondPlate, MoCreatures.plateReptile)
                .map(ChocolateQuest.diamondHelmet, MoCreatures.helmetReptile);




        // -------------------------------------------------
        // LEVEL 1 – modest upgrades
        // -------------------------------------------------
        LEVEL_1 = new Level(1)

                //.map(Items.wooden_sword, Items.stick)
               // .map(Items.golden_sword, Items.stone_sword)
                //.map(Items.stone_sword, Items.stone_sword)
                .map(Items.iron_sword, ExampleMod.itemSilversword)
                .map(Items.diamond_sword, ExampleMod.itemDamascusSteelsword)

                .map(ChocolateQuest.ironSpear, Items.iron_sword)
                .map(ChocolateQuest.diamondSpear, ChocolateQuest.ironSpear)

                .map(ChocolateQuest.ironSwordAndShield,ChocolateQuest.rustedSwordAndShied)
                .map(ChocolateQuest.diamondSwordAndShield,ChocolateQuest.ironSwordAndShield)
                .map(ChocolateQuest.monkingSwordAndShield,ChocolateQuest.diamondSwordAndShield)

                .map(ChocolateQuest.ironBigsword,ExampleMod.itemSilverbigsword)
                .map(ChocolateQuest.diamondBigsword,ExampleMod.itemBronzebigsword)

                .map(ChocolateQuest.ironDagger,ExampleMod.silverDaggar)
                .map(ChocolateQuest.diamondDagger,ExampleMod.damascusSteelDaggar)

                .map(Items.leather_boots,MoCreatures.bootsReptile)
                .map(Items.leather_leggings, MoCreatures.legsReptile)
                .map(Items.leather_chestplate, MoCreatures.plateReptile)
                .map(Items.leather_helmet, MoCreatures.helmetReptile)

                .map(Items.chainmail_boots, ExampleMod.itemBronzeBoots)
                .map(Items.chainmail_leggings, ExampleMod.itemBronzeLeggings)
                .map(Items.chainmail_chestplate, ExampleMod.itemBronzeChestplate)
                .map(Items.chainmail_helmet, ExampleMod.itemBronzeHelmet)

                .map(Items.iron_boots, Items.chainmail_helmet)
                .map(Items.iron_leggings, Items.chainmail_leggings)
                .map(Items.iron_chestplate, Items.chainmail_chestplate)
                .map(Items.iron_helmet, Items.chainmail_helmet)

                .map(Items.golden_boots, ExampleMod.itemSilverBoots)
                .map(Items.golden_leggings, ExampleMod.itemSilverLeggings)
                .map(Items.golden_chestplate, ExampleMod.itemSilverChestplate)
                .map(Items.golden_helmet, ExampleMod.itemSilverHelmet)

                .map(Items.diamond_boots, ExampleMod.itemDamascusSteelBoots)
                .map(Items.diamond_leggings, ExampleMod.itemDamascusSteelLeggings)
                .map(Items.diamond_chestplate, ExampleMod.itemDamascusSteelChestplate)
                .map(Items.diamond_helmet, ExampleMod.itemDamascusSteelHelmet)

                .map(ChocolateQuest.diamondHeavyBoots, ExampleMod.itemSteelBoots)
                .map(ChocolateQuest.diamondHeavyPants, ExampleMod.itemSteelLeggings)
                .map(ChocolateQuest.diamondHeavyPlate, ExampleMod.itemSteelChestplate)
                .map(ChocolateQuest.diamondHeavyHelmet, ExampleMod.itemSteelHelmet)

                .map(ChocolateQuest.ironHeavyBoots, ExampleMod.itemBrassBoots)
                .map(ChocolateQuest.ironHeavyPants, ExampleMod.itemBrassLeggings)
                .map(ChocolateQuest.ironHeavyPlate, ExampleMod.itemBrassChestplate)
                .map(ChocolateQuest.ironHeavyHelmet, ExampleMod.itemBrassHelmet)

                .map(ChocolateQuest.ironBoots, MoCreatures.scorpBootsDirt)
                .map(ChocolateQuest.ironPants, MoCreatures.scorpLegsDirt)
                .map(ChocolateQuest.ironPlate, MoCreatures.scorpPlateCave)
                .map(ChocolateQuest.ironHelmet, MoCreatures.scorpHelmetCave)


                .map(ChocolateQuest.diamondBoots, ExampleMod.itemPrometheumBoots)
                .map(ChocolateQuest.diamondPants, ExampleMod.itemPrometheumLeggings)
                .map(ChocolateQuest.diamondPlate, ExampleMod.itemPrometheumChestplate)
                .map(ChocolateQuest.diamondHelmet, ExampleMod.itemPrometheumHelmet);


        // -------------------------------------------------
        // LEVEL 2 – endgame upgrades
        // -------------------------------------------------
        LEVEL_2 = new Level(2)

                .map(Items.wooden_sword, Items.iron_sword)
                .map(Items.golden_sword, ExampleMod.itemAstralSilversword)
                .map(Items.stone_sword, ExampleMod.itemCarmotsword)
                .map(Items.iron_sword, ExampleMod.itemDeepIronsword)
                .map(Items.diamond_sword, ExampleMod.itemPlatinumsword)

                .map(ChocolateQuest.ironSpear, Items.iron_sword)
                .map(ChocolateQuest.diamondSpear, ChocolateQuest.ironSpear)

                .map(ChocolateQuest.ironSwordAndShield,ChocolateQuest.rustedSwordAndShied)
                .map(ChocolateQuest.diamondSwordAndShield,ChocolateQuest.ironSwordAndShield)
                .map(ChocolateQuest.monkingSwordAndShield,ChocolateQuest.diamondSwordAndShield)

                .map(ChocolateQuest.ironBigsword,ExampleMod.itemDeepIronbigsword)
                .map(ChocolateQuest.diamondBigsword,ExampleMod.itemPlatinumbigsword)

                .map(ChocolateQuest.ironDagger,ExampleMod.deepIronDaggar)
                .map(ChocolateQuest.diamondDagger,ExampleMod.platinumDaggar)

                .map(Items.chainmail_boots,ExampleMod.itemCarmotBoots)
                .map(Items.chainmail_leggings, ExampleMod.itemCarmotLeggings)
                .map(Items.chainmail_chestplate, ExampleMod.itemCarmotChestplate)
                .map(Items.chainmail_helmet, ExampleMod.itemCarmotHelmet)

                .map(Items.leather_boots, Items.iron_boots)
                .map(Items.leather_leggings, Items.iron_leggings)
                .map(Items.leather_chestplate, Items.iron_chestplate)
                .map(Items.leather_helmet, Items.iron_helmet)

                .map(Items.iron_boots, ExampleMod.itemDeepIronBoots)
                .map(Items.iron_leggings, ExampleMod.itemDeepIronLeggings)
                .map(Items.iron_chestplate, ExampleMod.itemDeepIronChestplate)
                .map(Items.iron_helmet, ExampleMod.itemDeepIronHelmet)

                .map(Items.golden_boots, ExampleMod.itemAstralSilverBoots)
                .map(Items.golden_leggings, ExampleMod.itemAstralSilverLeggings)
                .map(Items.golden_chestplate, ExampleMod.itemAstralSilverChestplate)
                .map(Items.golden_helmet, ExampleMod.itemAstralSilverHelmet)

                .map(Items.diamond_boots, ExampleMod.itemPlatinumBoots)
                .map(Items.diamond_leggings, ExampleMod.itemPlatinumLeggings)
                .map(Items.diamond_chestplate, ExampleMod.itemPlatinumChestplate)
                .map(Items.diamond_helmet, ExampleMod.itemPlatinumHelmet)

                .map(ChocolateQuest.diamondHeavyBoots, ExampleMod.itemCelenegilBoots)
                .map(ChocolateQuest.diamondHeavyPants, ExampleMod.itemCelenegilLeggings)
                .map(ChocolateQuest.diamondHeavyPlate, ExampleMod.itemCelenegilChestplate)
                .map(ChocolateQuest.diamondHeavyHelmet, ExampleMod.itemCelenegilHelmet)

                .map(ChocolateQuest.ironHeavyBoots, ExampleMod.itemHaderothBoots)
                .map(ChocolateQuest.ironHeavyPants, ExampleMod.itemHaderothLeggings)
                .map(ChocolateQuest.ironHeavyPlate, ExampleMod.itemHaderothChestplate)
                .map(ChocolateQuest.ironHeavyHelmet, ExampleMod.itemHaderothHelmet)

                .map(ChocolateQuest.ironBoots, ChocolateQuest.diamondBoots)
                .map(ChocolateQuest.ironPants, ChocolateQuest.diamondPants)
                .map(ChocolateQuest.ironPlate, ChocolateQuest.diamondPlate)
                .map(ChocolateQuest.ironHelmet, ChocolateQuest.diamondHelmet)


                .map(ChocolateQuest.diamondBoots, ExampleMod.itemQuicksilverBoots)
                .map(ChocolateQuest.diamondPants, ExampleMod.itemQuicksilverLeggings)
                .map(ChocolateQuest.diamondPlate, ExampleMod.itemQuicksilverChestplate)
                .map(ChocolateQuest.diamondHelmet, ExampleMod.itemQuicksilverHelmet);


        // -------------------------------------------------
        // LEVEL 2 – endgame upgrades
        // -------------------------------------------------
        LEVEL_3 = new Level(3)

                .map(Items.wooden_sword, Items.golden_sword)
                .map(Items.golden_sword, ExampleMod.itemOureclasesword)
                .map(Items.stone_sword, ExampleMod.itemPlatinumsword)
                .map(Items.iron_sword, Items.diamond_sword)
                .map(Items.diamond_sword, ExampleMod.itemOrichalcumsword)

//                .map(ChocolateQuest.ironSpear, Items.iron_sword)
//                .map(ChocolateQuest.diamondSpear, ChocolateQuest.ironSpear)

//                .map(ChocolateQuest.ironSwordAndShield,ChocolateQuest.rustedSwordAndShied)
//                .map(ChocolateQuest.diamondSwordAndShield,ChocolateQuest.ironSwordAndShield)
//                .map(ChocolateQuest.monkingSwordAndShield,ChocolateQuest.diamondSwordAndShield)

                .map(ChocolateQuest.ironBigsword,ChocolateQuest.diamondBigsword)
                .map(ChocolateQuest.diamondBigsword,ExampleMod.itemOrichalcumbigsword)

                .map(ChocolateQuest.ironDagger,ChocolateQuest.diamondDagger)
                .map(ChocolateQuest.diamondDagger,ExampleMod.orichalcumDaggar)

                .map(Items.chainmail_boots,ExampleMod.itemPlatinumBoots)
                .map(Items.chainmail_leggings, ExampleMod.itemPlatinumLeggings)
                .map(Items.chainmail_chestplate, ExampleMod.itemPlatinumChestplate)
                .map(Items.chainmail_helmet, ExampleMod.itemPlatinumHelmet)

                .map(Items.leather_boots, Items.golden_boots)
                .map(Items.leather_leggings, Items.golden_leggings)
                .map(Items.leather_chestplate, Items.golden_chestplate)
                .map(Items.leather_helmet, Items.golden_helmet)

                .map(Items.iron_boots, Items.diamond_boots)
                .map(Items.iron_leggings, Items.diamond_leggings)
                .map(Items.iron_chestplate, Items.diamond_chestplate)
                .map(Items.iron_helmet, Items.diamond_helmet)

                .map(Items.golden_boots, ExampleMod.itemOureclaseBoots)
                .map(Items.golden_leggings, ExampleMod.itemOureclaseLeggings)
                .map(Items.golden_chestplate, ExampleMod.itemOureclaseChestplate)
                .map(Items.golden_helmet, ExampleMod.itemOureclaseHelmet)

                .map(Items.diamond_boots, ExampleMod.itemOrichalcumBoots)
                .map(Items.diamond_leggings, ExampleMod.itemOrichalcumLeggings)
                .map(Items.diamond_chestplate, ExampleMod.itemOrichalcumChestplate)
                .map(Items.diamond_helmet, ExampleMod.itemOrichalcumHelmet)

                .map(ChocolateQuest.diamondHeavyBoots, ExampleMod.itemCelenegilBoots)
                .map(ChocolateQuest.diamondHeavyPants, ExampleMod.itemCelenegilLeggings)
                .map(ChocolateQuest.diamondHeavyPlate, ExampleMod.itemCelenegilChestplate)
                .map(ChocolateQuest.diamondHeavyHelmet, ExampleMod.itemCelenegilHelmet)

                .map(ChocolateQuest.ironHeavyBoots, ExampleMod.itemHaderothBoots)
                .map(ChocolateQuest.ironHeavyPants, ExampleMod.itemHaderothLeggings)
                .map(ChocolateQuest.ironHeavyPlate, ExampleMod.itemHaderothChestplate)
                .map(ChocolateQuest.ironHeavyHelmet, ExampleMod.itemHaderothHelmet)

                .map(ChocolateQuest.ironBoots, ChocolateQuest.diamondBoots)
                .map(ChocolateQuest.ironPants, ChocolateQuest.diamondPants)
                .map(ChocolateQuest.ironPlate, ChocolateQuest.diamondPlate)
                .map(ChocolateQuest.ironHelmet, ChocolateQuest.diamondHelmet)


                .map(ChocolateQuest.diamondBoots, ExampleMod.itemQuicksilverBoots)
                .map(ChocolateQuest.diamondPants, ExampleMod.itemQuicksilverLeggings)
                .map(ChocolateQuest.diamondPlate, ExampleMod.itemQuicksilverChestplate)
                .map(ChocolateQuest.diamondHelmet, ExampleMod.itemQuicksilverHelmet);

        LEVEL_4 = new Level(4)

                .map(Items.wooden_sword, Items.diamond_sword)
                .map(Items.golden_sword, ExampleMod.itemAtlarussword)
                .map(Items.stone_sword, ExampleMod.itemOrichalcumsword)
                .map(Items.iron_sword, ExampleMod.itemMithrilsword)
                .map(Items.diamond_sword, ExampleMod.itemAdamantinesword)

                .map(ChocolateQuest.ironSpear, ChocolateQuest.diamondSpear)
//                .map(ChocolateQuest.diamondSpear, ChocolateQuest.ironSpear)

//                .map(ChocolateQuest.ironSwordAndShield,ChocolateQuest.rustedSwordAndShied)
//                .map(ChocolateQuest.diamondSwordAndShield,ChocolateQuest.ironSwordAndShield)
//                .map(ChocolateQuest.monkingSwordAndShield,ChocolateQuest.diamondSwordAndShield)

                .map(ChocolateQuest.ironBigsword,ExampleMod.itemMithrilbigsword)
                .map(ChocolateQuest.diamondBigsword,ExampleMod.itemAdamantinebigsword)

                .map(ChocolateQuest.ironDagger,ExampleMod.mithrilDaggar)
                .map(ChocolateQuest.diamondDagger,ExampleMod.adamantineDaggar)

                .map(Items.chainmail_boots,ExampleMod.itemOrichalcumBoots)
                .map(Items.chainmail_leggings, ExampleMod.itemOrichalcumLeggings)
                .map(Items.chainmail_chestplate, ExampleMod.itemOrichalcumChestplate)
                .map(Items.chainmail_helmet, ExampleMod.itemOrichalcumHelmet)

                .map(Items.leather_boots, Items.diamond_boots)
                .map(Items.leather_leggings, Items.diamond_leggings)
                .map(Items.leather_chestplate, Items.diamond_chestplate)
                .map(Items.leather_helmet, Items.diamond_helmet)

                .map(Items.iron_boots, ExampleMod.itemMithrilBoots)
                .map(Items.iron_leggings, ExampleMod.itemMithrilLeggings)
                .map(Items.iron_chestplate, ExampleMod.itemMithrilChestplate)
                .map(Items.iron_helmet, ExampleMod.itemMithrilHelmet)

                .map(Items.golden_boots, ExampleMod.itemAtlarusBoots)
                .map(Items.golden_leggings, ExampleMod.itemAtlarusLeggings)
                .map(Items.golden_chestplate, ExampleMod.itemAtlarusChestplate)
                .map(Items.golden_helmet, ExampleMod.itemAtlarusHelmet)

                .map(Items.diamond_boots, ExampleMod.itemAdamantineBoots)
                .map(Items.diamond_leggings, ExampleMod.itemAdamantineLeggings)
                .map(Items.diamond_chestplate, ExampleMod.itemAdamantineChestplate)
                .map(Items.diamond_helmet, ExampleMod.itemAdamantineHelmet)

                .map(ChocolateQuest.diamondHeavyBoots, ExampleMod.itemTartariteBoots)
                .map(ChocolateQuest.diamondHeavyPants, ExampleMod.itemTartariteLeggings)
                .map(ChocolateQuest.diamondHeavyPlate, ExampleMod.itemTartariteChestplate)
                .map(ChocolateQuest.diamondHeavyHelmet, ExampleMod.itemTartariteHelmet)

                .map(ChocolateQuest.ironHeavyBoots, ExampleMod.itemCelenegilBoots)
                .map(ChocolateQuest.ironHeavyPants, ExampleMod.itemCelenegilLeggings)
                .map(ChocolateQuest.ironHeavyPlate, ExampleMod.itemCelenegilChestplate)
                .map(ChocolateQuest.ironHeavyHelmet, ExampleMod.itemCelenegilHelmet)

                .map(ChocolateQuest.ironBoots, ChocolateQuest.diamondBoots)
                .map(ChocolateQuest.ironPants, ChocolateQuest.diamondPants)
                .map(ChocolateQuest.ironPlate, ChocolateQuest.diamondPlate)
                .map(ChocolateQuest.ironHelmet, ChocolateQuest.diamondHelmet)


                .map(ChocolateQuest.diamondBoots, ExampleMod.itemHaderothBoots)
                .map(ChocolateQuest.diamondPants, ExampleMod.itemHaderothLeggings)
                .map(ChocolateQuest.diamondPlate, ExampleMod.itemHaderothChestplate)
                .map(ChocolateQuest.diamondHelmet, ExampleMod.itemHaderothHelmet);




        // -------------------------------------------------
        // REGISTER
        // -------------------------------------------------
        LevelRegistry.register(LEVEL_0);
        LevelRegistry.register(LEVEL_1);
        LevelRegistry.register(LEVEL_2);
        LevelRegistry.register(LEVEL_3);
        LevelRegistry.register(LEVEL_4);


    }
}
