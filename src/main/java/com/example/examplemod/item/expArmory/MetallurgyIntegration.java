package com.example.examplemod.item.expArmory;

import ckathode.weaponmod.entity.projectile.EntityMaterialProjectile;
import ckathode.weaponmod.entity.projectile.MaterialRegistry;
import com.example.examplemod.packed.ExampleMod;
import com.mr208.ExpandedArmory.CustomMaterials;
import com.mr208.ExpandedArmory.RegisterItems;
import com.mr208.ExpandedArmory.WeaponCollection;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.CraftingManager;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.oredict.ShapedOreRecipe;
import thebetweenlands.blocks.BLBlockRegistry;
import thebetweenlands.entities.mobs.IEntityBL;
import thebetweenlands.event.entity.AttackDamageHandler;
import thebetweenlands.items.misc.ItemGeneric;
import twilightforest.item.TFItems;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class MetallurgyIntegration {

    private static final List<Item> BL_WEAPONS = new ArrayList<>();
    private static final List<Item> OCTINE_WEAPONS = new ArrayList<>();
    private static final List<Item> VULCANITE_WEAPONS = new ArrayList<>();
    private static final List<Item> IGNATIUS_WEAPONS = new ArrayList<>();
    private static final List<Item> SHADOW_IRON_WEAPONS = new ArrayList<>();
    private static final List<Item> AMORDRINE_WEAPONS = new ArrayList<>();
    private static final List<Item> INOLASHITE_WEAPONS = new ArrayList<>();
    private static final List<Item> SHADOW_STEEL_WEAPONS = new ArrayList<>();
    private static final List<Item> SANGUINITE_WEAPONS = new ArrayList<>();
    private static final List<Item> KALENDRITE_WEAPONS = new ArrayList<>();
    private static final List<Item> CERUCLASE_WEAPONS = new ArrayList<>();
    private static final List<Item> VYROXERES_WEAPONS = new ArrayList<>();
    private static List<Item> STEELEAF_WEAPONS = new ArrayList<>();
    private static final List<Item> FIERY_WEAPONS = new ArrayList<>();
    private static final List<Item> KNIGHTMETAL_WEAPONS = new ArrayList<>();

    public static void initMetallurgy() {
        initGeneric("COPPER","copper",ExampleMod.itemCopper,1106236612);
        initGeneric("DEEP_IRON","deepiron",ExampleMod.itemDeepIron,1672656828);
        initGeneric("DESICHALKOS","desichalkos",ExampleMod.itemdesichalkos,1673177541);
        initGeneric("BRASS","brass",ExampleMod.itemBrass,1541000374);
        initGeneric("BRONZE","bronze",ExampleMod.itemBronze,1540998321);
        initGeneric("ELECTRUM","electrum",ExampleMod.itemElectrum,1658244542);
        initGeneric("PROMETHEUM","prometheum",ExampleMod.itemPrometheum,1488964285);
        initGeneric("HADEROTH","haderoth",ExampleMod.itemHaderoth,1690216866);
        initGeneric("QUICKSILVER","quicksilver",ExampleMod.itemQuicksilver,1689833420);
        initGeneric("SILVER","silver",ExampleMod.itemSilver,1541464289);
        initGeneric("STEEL","steel",ExampleMod.itemSteel,1707394244);
        initGeneric("DAMASCUS_STEEL","damascussteel",ExampleMod.itemDamascusSteel,1623242672);
        initGeneric("ANGMALLEN","angmallen",ExampleMod.itemAngmallen,1608769211);
        initGeneric("HEPATIZON","hepatizon",ExampleMod.itemHepatizon,1606137275);
        initGeneric("MITHRIL","mithril",ExampleMod.itemMithril,1672664279);
        initGeneric("ADAMANTINE","adamantine",ExampleMod.itemAdamantine,1640342178);
        initGeneric("ATLARUS","atlarus",ExampleMod.itemAtlarus,1624230301);
        initGeneric("BLACK_STEEL","blacksteel",ExampleMod.itemBlacksteel,1672459967);
        initGeneric("TARTARITE","tartarite",ExampleMod.itemTartarite,1691005608);
        initGeneric("CELENEGIL","celenegil",ExampleMod.itemCelenegil,1690423215);
        initGeneric("OURECLASE","oureclase",ExampleMod.itemOureclase,1674363043);
        initGeneric("ORICHALCUM","orichalcum",ExampleMod.itemOrichalcum,1689369259);
        initGeneric("MIDASIUM","midasium",ExampleMod.itemMidasium,1658635429);
        initGeneric("CARMOT","carmot",ExampleMod.itemCarmot,1641337016);
        initGeneric("ASTRAL_SILVER","astralsilver",ExampleMod.itemAstralSilver,1673907662);
        initGeneric("PLATINUM","platinum",ExampleMod.itemPlatinum,1673777363);
        initGeneric("EXIMITE","eximite",ExampleMod.itemEximite,1673245633);

        // Special effect metals
        WeaponCollection wc;

        wc = initGenericAndReturn("IGNATIUS","ignatius",ExampleMod.itemIgnatius,1642908586);
        addToList(IGNATIUS_WEAPONS, wc);

        wc = initGenericAndReturn("SHADOW_IRON","shadowiron",ExampleMod.itemShadowIron,1639494061);
        addToList(SHADOW_IRON_WEAPONS, wc);

        wc = initGenericAndReturn("AMORDRINE","amordrine",ExampleMod.itemAmordrine,1624031950);
        addToList(AMORDRINE_WEAPONS, wc);

        wc = initGenericAndReturn("INOLASHITE","inolashite",ExampleMod.itemInolashite,1672596416);
        addToList(INOLASHITE_WEAPONS, wc);

        wc = initGenericAndReturn("SHADOW_STEEL","shadowsteel",ExampleMod.itemShadowSteel,1623375289);
        addToList(SHADOW_STEEL_WEAPONS, wc);

        wc = initGenericAndReturn("SANGUINITE","sanguinite",ExampleMod.itemSanguinite,1624681375);
        addToList(SANGUINITE_WEAPONS, wc);

        wc = initGenericAndReturn("KALENDRITE","kalendrite",ExampleMod.itemKalendrite,1657451982);
        addToList(KALENDRITE_WEAPONS, wc);

        wc = initGenericAndReturn("CERUCLASE","ceruclase",ExampleMod.itemCeruclase,1655751112);
        addToList(CERUCLASE_WEAPONS, wc);

        wc = initGenericAndReturn("VYROXERES","vyroxeres",ExampleMod.itemVyroxeres,1655886495);
        addToList(VYROXERES_WEAPONS, wc);

        wc = initGenericAndReturn("VULCANITE","vulcanite",ExampleMod.itemVulcanite,1625865898);
        addToList(VULCANITE_WEAPONS, wc);

       // initJade();
        initBetweenlands();
      //  initTwilightForest();

        MinecraftForge.EVENT_BUS.register(new MetallurgyEffectHandler());
    }

    // Original initGeneric unchanged
    public static void initGeneric(String material, String itemName, Item item, int color) {
        WeaponCollection weaponCollection;
        Item.ToolMaterial toolMaterial = ExampleMod.getMetalMaterial(material);
        MaterialRegistry.registerCustomProjectileMaterial(new CustomMaterials(toolMaterial, color));
        if (toolMaterial.getRepairItemStack() == null) {
            toolMaterial.setRepairItem(new ItemStack(item));
        }
        weaponCollection = RegisterItems.registerRegularWeapon(itemName, toolMaterial, OreDictionary.getOreName(OreDictionary.getOreID(new ItemStack(item))));
        RegisterItems.createWeaponRecipes(weaponCollection, Items.stick, OreDictionary.getOreName(OreDictionary.getOreID(new ItemStack(item))));
    }

    // Variant that returns the WeaponCollection for special effect metals
    public static WeaponCollection initGenericAndReturn(String material, String itemName, Item item, int color) {
        WeaponCollection weaponCollection;
        Item.ToolMaterial toolMaterial = ExampleMod.getMetalMaterial(material);
        MaterialRegistry.registerCustomProjectileMaterial(new CustomMaterials(toolMaterial, color));
        if (toolMaterial.getRepairItemStack() == null) {
            toolMaterial.setRepairItem(new ItemStack(item));
        }
        weaponCollection = RegisterItems.registerRegularWeapon(itemName, toolMaterial, OreDictionary.getOreName(OreDictionary.getOreID(new ItemStack(item))));
        RegisterItems.createWeaponRecipes(weaponCollection, Items.stick, OreDictionary.getOreName(OreDictionary.getOreID(new ItemStack(item))));
        return weaponCollection;
    }

    private static void addToList(List<Item> list, WeaponCollection wc) {
        if (wc.battleaxe != null)         list.add(wc.battleaxe);
        if (wc.boomerang != null)         list.add(wc.boomerang);
        if (wc.flail != null)             list.add(wc.flail);
        if (wc.halberd != null)           list.add(wc.halberd);
        if (wc.katana != null)            list.add(wc.katana);
        if (wc.knife != null)             list.add(wc.knife);
        if (wc.spear != null)             list.add(wc.spear);
        if (wc.warhammer != null)         list.add(wc.warhammer);
        if (wc.musketWithBayonet != null) list.add(wc.musketWithBayonet);
    }

    public static void initJade() {
        WeaponCollection weaponCollection;
        Item.ToolMaterial toolMaterial = Item.ToolMaterial.valueOf("JADE");
        MaterialRegistry.registerCustomProjectileMaterial(new CustomMaterials(toolMaterial, 1434230664));
        if (toolMaterial.getRepairItemStack() == null) {
            toolMaterial.setRepairItem(new ItemStack(ExampleMod.itemJade, 1));
        }
        weaponCollection = RegisterItems.registerRegularWeapon("jade", toolMaterial, OreDictionary.getOreName(OreDictionary.getOreID(new ItemStack(ExampleMod.itemJade, 1, 1))));
        RegisterItems.createWeaponRecipes(weaponCollection, Items.stick, OreDictionary.getOreName(OreDictionary.getOreID(new ItemStack(ExampleMod.itemJade, 1, 1))));
    }



    public static void initBetweenlands() {
        WeaponCollection weaponCollection;

        // --- Weedwood ---
        Item weedwoodItem = Item.getItemFromBlock(BLBlockRegistry.weedwoodPlanks);
        ItemStack weedwoodStack = new ItemStack(weedwoodItem);
        Item.ToolMaterial weedwoodMat = Item.ToolMaterial.valueOf("WEEDWOOD");
        MaterialRegistry.registerCustomProjectileMaterial(new CustomMaterials(weedwoodMat, 0x6B5A3E));
        if (weedwoodMat.getRepairItemStack() == null) {
            weedwoodMat.setRepairItem(weedwoodStack);
        }
        weaponCollection = RegisterItems.registerRegularWeapon("weedwood", weedwoodMat, "plankWood");
        RegisterItems.createWeaponRecipes(weaponCollection, Items.stick, weedwoodStack);
        addToList(BL_WEAPONS, weaponCollection);

        // --- Octine ---
        ItemStack octineStack = ItemGeneric.createStack(ItemGeneric.EnumItemGeneric.OCTINE_INGOT);
        Item.ToolMaterial octineMat = Item.ToolMaterial.valueOf("OCTINE");
        MaterialRegistry.registerCustomProjectileMaterial(new CustomMaterials(octineMat, 0xFF6A00));
        if (octineMat.getRepairItemStack() == null) {
            octineMat.setRepairItem(octineStack);
        }
        weaponCollection = RegisterItems.registerRegularWeapon("octine", octineMat, "ingotOctine");
        RegisterItems.createWeaponRecipes(weaponCollection, Items.stick, octineStack);
        addToList(BL_WEAPONS, weaponCollection);
        addToList(OCTINE_WEAPONS, weaponCollection);

        // --- Slimy Bone ---
        ItemStack slimyBoneStack = ItemGeneric.createStack(ItemGeneric.EnumItemGeneric.SLIMY_BONE);
        Item.ToolMaterial slimyBoneMat = Item.ToolMaterial.valueOf("BETWEENSTONE");
        MaterialRegistry.registerCustomProjectileMaterial(new CustomMaterials(slimyBoneMat, 0xC8E8FF));
        if (slimyBoneMat.getRepairItemStack() == null) {
            slimyBoneMat.setRepairItem(slimyBoneStack);
        }
        weaponCollection = RegisterItems.registerRegularWeapon("slimybone", slimyBoneMat, "slimyBone");
        RegisterItems.createWeaponRecipes(weaponCollection, Items.stick, slimyBoneStack);
        addToList(BL_WEAPONS, weaponCollection);

        // --- Valonite ---
        ItemStack valoniteStack = ItemGeneric.createStack(ItemGeneric.EnumItemGeneric.VALONITE_SHARD);
        Item.ToolMaterial valoniteMat = Item.ToolMaterial.valueOf("VALONITE");
        MaterialRegistry.registerCustomProjectileMaterial(new CustomMaterials(valoniteMat, 0x5C3A7A));
        if (valoniteMat.getRepairItemStack() == null) {
            valoniteMat.setRepairItem(valoniteStack);
        }
        weaponCollection = RegisterItems.registerRegularWeapon("valonite", valoniteMat, "shardValonite");
        RegisterItems.createWeaponRecipes(weaponCollection, Items.stick, valoniteStack);
        addToList(BL_WEAPONS, weaponCollection);

        MinecraftForge.EVENT_BUS.register(new BLDamageFixHandler());
        MinecraftForge.EVENT_BUS.register(new OctineFireHandler());
    }

    public static void initTwilightForest() {
        WeaponCollection wc;

        // --- Steeleaf ---
        wc = initGenericAndReturn("STEELEAF", "steeleaf", TFItems.steeleafIngot, 0x4A7A3A);
        addToList(STEELEAF_WEAPONS, wc);

        // --- Ironwood --- (no special effect)
        initGeneric("IRONWOOD", "ironwood", TFItems.ironwoodIngot, 0x7A8A7A);

        // --- Fiery ---
        wc = initGenericAndReturn("FIERY", "fiery", TFItems.fieryIngot, 0xFF4500);
        addToList(FIERY_WEAPONS, wc);

        // --- Knightmetal ---
        wc = initGenericAndReturn("KNIGHTMETAL", "knightmetal", TFItems.ironwoodIngot, 0x5A5A7A);
        addToList(KNIGHTMETAL_WEAPONS, wc);

        MinecraftForge.EVENT_BUS.register(new TFEffectHandler());
        FMLCommonHandler.instance().bus().register(new SteeleafCraftHandler());

    }

    public static class SteeleafCraftHandler {
        @SubscribeEvent
        public void onItemCrafted(PlayerEvent.ItemCraftedEvent event) {
            if (!STEELEAF_WEAPONS.contains(event.crafting.getItem())) return;
            if (!event.crafting.isItemEnchanted()) {
                event.crafting.addEnchantment(Enchantment.looting, 2);
            }
        }
    }


    public static class TFEffectHandler {
        private static final Random rand = new Random();

        @SubscribeEvent
        public void onEntityAttacked(LivingHurtEvent event) {
            DamageSource source = event.source;
            Entity sourceEntity = source.getSourceOfDamage();
            Item weaponItem = null;
            EntityPlayer attacker = null;

            if (sourceEntity instanceof EntityPlayer) {
                attacker = (EntityPlayer) sourceEntity;
                ItemStack heldItem = attacker.getCurrentEquippedItem();
                if (heldItem != null) weaponItem = heldItem.getItem();
            } else if (sourceEntity instanceof EntityMaterialProjectile) {
                ItemStack thrownItem = ((EntityMaterialProjectile) sourceEntity).getWeapon();
                if (thrownItem != null) weaponItem = thrownItem.getItem();
                Entity thrower = ((EntityMaterialProjectile) sourceEntity).getThrower();
                if (thrower instanceof EntityPlayer) attacker = (EntityPlayer) thrower;
            }

            if (weaponItem == null) return;
            EntityLivingBase target = event.entityLiving;

            // --- Steeleaf: always apply Looting II effect by boosting drop chance ---
            // Looting is handled via enchantment on the item itself, applied at craft time
            // See applySteeleafEnchantment below

            // --- Fiery: always ignite on hit ---
            if (FIERY_WEAPONS.contains(weaponItem)) {
                target.setFire(5);
            }

            // --- Knightmetal: bonus damage to unarmored targets ---
            if (KNIGHTMETAL_WEAPONS.contains(weaponItem)) {
                if (target.getTotalArmorValue() == 0) {
                    event.ammount += 4.0F;
                }
            }
        }
    }




    public static class BLDamageFixHandler {
        @SubscribeEvent(priority = EventPriority.LOW)
        public void onEntityAttacked(LivingHurtEvent event) {
            if (!(event.entityLiving instanceof IEntityBL)) return;
            if (!(event.source.getSourceOfDamage() instanceof EntityPlayer)) return;

            EntityPlayer player = (EntityPlayer) event.source.getSourceOfDamage();
            ItemStack heldItem = player.getCurrentEquippedItem();
            if (heldItem == null) return;

            if (BL_WEAPONS.contains(heldItem.getItem())) {
                event.ammount = event.ammount / AttackDamageHandler.DAMAGE_REDUCTION;
            }
        }
    }

    public static class MetallurgyEffectHandler {
        private static final Random rand = new Random();
        private static final float CHANCE = 0.30F;
        // Potion effect durations in ticks (20 ticks = 1 second)
        private static final int DURATION = 100; // 5 seconds

        @SubscribeEvent
        public void onEntityAttacked(LivingHurtEvent event) {
            DamageSource source = event.source;
            Entity sourceEntity = source.getSourceOfDamage();
            Item weaponItem = null;
            EntityPlayer attacker = null;

            if (sourceEntity instanceof EntityPlayer) {
                attacker = (EntityPlayer) sourceEntity;
                ItemStack heldItem = attacker.getCurrentEquippedItem();
                if (heldItem != null) weaponItem = heldItem.getItem();
            } else if (sourceEntity instanceof EntityMaterialProjectile) {
                ItemStack thrownItem = ((EntityMaterialProjectile) sourceEntity).getWeapon();
                if (thrownItem != null) weaponItem = thrownItem.getItem();
                // Try to get the player who threw it for self-buff effects
                Entity thrower = ((EntityMaterialProjectile) sourceEntity).getThrower();
                if (thrower instanceof EntityPlayer) attacker = (EntityPlayer) thrower;
            }

            if (weaponItem == null) return;
            EntityLivingBase target = event.entityLiving;

            if (rand.nextFloat() < CHANCE) {
                // --- Fire effects ---
                if (IGNATIUS_WEAPONS.contains(weaponItem) || VULCANITE_WEAPONS.contains(weaponItem)) {
                    target.setFire(5);
                }
                // --- Weakness I ---
                if (SHADOW_IRON_WEAPONS.contains(weaponItem)) {
                    target.addPotionEffect(new PotionEffect(Potion.weakness.id, DURATION, 0));
                }
                // --- Weakness II ---
                if (SHADOW_STEEL_WEAPONS.contains(weaponItem)) {
                    target.addPotionEffect(new PotionEffect(Potion.weakness.id, DURATION, 1));
                }
                // --- Slowness ---
                if (INOLASHITE_WEAPONS.contains(weaponItem) || CERUCLASE_WEAPONS.contains(weaponItem)) {
                    target.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, DURATION, 0));
                }
                // --- Wither ---
                if (SANGUINITE_WEAPONS.contains(weaponItem)) {
                    target.addPotionEffect(new PotionEffect(Potion.wither.id, DURATION, 0));
                }
                // --- Poison ---
                if (VYROXERES_WEAPONS.contains(weaponItem)) {
                    target.addPotionEffect(new PotionEffect(Potion.poison.id, DURATION, 0));
                }
                // --- Heal attacker ---
                if (AMORDRINE_WEAPONS.contains(weaponItem) && attacker != null) {
                    attacker.addPotionEffect(new PotionEffect(Potion.regeneration.id, 60, 1)); // fast regen burst
                }
                // --- Regeneration for wielder ---
                if (KALENDRITE_WEAPONS.contains(weaponItem) && attacker != null) {
                    attacker.addPotionEffect(new PotionEffect(Potion.regeneration.id, DURATION, 0));
                }
            }
        }
    }

    public static class OctineFireHandler {
        private static final Random rand = new Random();

        @SubscribeEvent
        public void onEntityAttacked(LivingHurtEvent event) {
            DamageSource source = event.source;
            Entity sourceEntity = source.getSourceOfDamage();
            Item weaponItem = null;

            if (sourceEntity instanceof EntityPlayer) {
                // Direct melee hit
                EntityPlayer player = (EntityPlayer) sourceEntity;
                ItemStack heldItem = player.getCurrentEquippedItem();
                if (heldItem != null) {
                    weaponItem = heldItem.getItem();
                }
            } else if (sourceEntity instanceof EntityMaterialProjectile) {
                // Thrown knife, boomerang, flail, spear
                ItemStack thrownItem = ((EntityMaterialProjectile) sourceEntity).getWeapon();
                if (thrownItem != null) {
                    weaponItem = thrownItem.getItem();
                }
            }

            if (weaponItem != null && OCTINE_WEAPONS.contains(weaponItem)) {
                if (rand.nextFloat() < 0.25F) {
                    event.entityLiving.setFire(10);
                }
            }
        }
    }
}