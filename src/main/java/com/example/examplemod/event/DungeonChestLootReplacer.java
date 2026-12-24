package com.example.examplemod.event;

import com.chocolate.chocolateQuest.ChocolateQuest;
import com.example.examplemod.item.artifacts.ItemArtifactLoot;
import com.example.examplemod.packed.ExampleMod;
import com.wildmobsmod.items.WildMobsModItems;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.registry.GameRegistry;
import drzhark.mocreatures.MoCreatures;
import iDiamondhunter.morebows.MoreBows;
import net.minecraft.block.Block;
import net.minecraft.block.BlockChest;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.world.World;
import net.minecraft.world.WorldSavedData;
import net.minecraft.world.storage.MapStorage;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

import java.util.*;

public class DungeonChestLootReplacer {

    private static final String NBT_PROCESSED = "ExampleMod_LootReplaced";

    /* =========================
       Registration
       ========================= */

    /* =========================
       Chest Open Hook
       ========================= */

    @SubscribeEvent
    public void onChestRightClick(PlayerInteractEvent event) {
        if (event.action != PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK) return;

        World world = event.world;
        if (world.isRemote) return;

        Block block = world.getBlock(event.x, event.y, event.z);
        if (!(block instanceof BlockChest)) return;

        TileEntity te = world.getTileEntity(event.x, event.y, event.z);
        if (!(te instanceof TileEntityChest)) return;

        EntityPlayer player = event.entityPlayer;

        // Find all connected chests
        Set<ChestPosition> connectedChests = findConnectedChests(world, event.x, event.y, event.z);

        // Check if any chest in the group has already been processed
        boolean anyProcessed = false;
        for (ChestPosition pos : connectedChests) {
            if (isProcessed(world, pos.x, pos.y, pos.z)) {
                anyProcessed = true;
                break;
            }
        }

        if (anyProcessed) {
            System.out.println("Chest group already processed");
            return;
        }

        // Check if any chest contains trigger item
        Item triggerType = null;
        for (ChestPosition pos : connectedChests) {
            TileEntity chestTE = world.getTileEntity(pos.x, pos.y, pos.z);
            if (chestTE instanceof TileEntityChest) {
                Item foundTrigger = getTriggerItemType((TileEntityChest) chestTE);
                if (foundTrigger != null) {
                    triggerType = foundTrigger;
                    break;
                }
            }
        }

        if (triggerType == null) {
            // Mark all chests as processed
            for (ChestPosition pos : connectedChests) {
                markProcessed(world, pos.x, pos.y, pos.z);
            }
            System.out.println("No trigger item, marked " + connectedChests.size() + " chests as processed");
            return;
        }

        // Get player's level
        PlayerLevelProperties props = PlayerLevelProperties.get(player);
        int playerLevel = props != null ? props.getLevel() : 1;
        Level level = LevelRegistry.get(playerLevel);

        if (level == null) {
            System.out.println("No level found for player level " + playerLevel);
            return;
        }

        // Replace loot in all connected chests based on trigger type and player level
        for (ChestPosition pos : connectedChests) {
            TileEntity chestTE = world.getTileEntity(pos.x, pos.y, pos.z);
            if (chestTE instanceof TileEntityChest) {
                replaceChestLoot(world, (TileEntityChest) chestTE, triggerType, level);
                markProcessed(world, pos.x, pos.y, pos.z);
            }
        }
        System.out.println("Loot replaced in " + connectedChests.size() + " connected chests with type: " + triggerType.getUnlocalizedName() + " for level " + playerLevel);
    }

    /**
     * Finds all horizontally adjacent chests using BFS
     */
    private Set<ChestPosition> findConnectedChests(World world, int startX, int startY, int startZ) {
        Set<ChestPosition> found = new HashSet<ChestPosition>();
        Set<ChestPosition> toCheck = new HashSet<ChestPosition>();

        toCheck.add(new ChestPosition(startX, startY, startZ));

        while (!toCheck.isEmpty()) {
            // Get next position to check
            ChestPosition current = toCheck.iterator().next();
            toCheck.remove(current);

            // Skip if already found
            if (found.contains(current)) continue;

            // Check if this position is a chest
            Block block = world.getBlock(current.x, current.y, current.z);
            if (!(block instanceof BlockChest)) continue;

            // Add to found set
            found.add(current);

            // Check all 4 horizontal neighbors
            ChestPosition[] neighbors = {
                    new ChestPosition(current.x + 1, current.y, current.z),
                    new ChestPosition(current.x - 1, current.y, current.z),
                    new ChestPosition(current.x, current.y, current.z + 1),
                    new ChestPosition(current.x, current.y, current.z - 1)
            };

            for (ChestPosition neighbor : neighbors) {
                if (!found.contains(neighbor)) {
                    toCheck.add(neighbor);
                }
            }
        }

        return found;
    }

    /* =========================
       Logic
       ========================= */

    /**
     * Checks if the chest contains a trigger item and returns which type
     * Returns null if no trigger item found
     */
    private Item getTriggerItemType(IInventory inv) {
        for (int i = 0; i < inv.getSizeInventory(); i++) {
            ItemStack stack = inv.getStackInSlot(i);
            if (stack != null) {
                Item item = stack.getItem();
                if (item == ExampleMod.chocChests ||
                        item == ExampleMod.chocFood ||
                        item == ExampleMod.chocOres ||
                        item == ExampleMod.chocTreasures ||
                        item == ExampleMod.chocWeapons) {
                    return item;
                }
            }
        }
        return null;
    }

    private void replaceChestLoot(World world, IInventory chest, Item triggerType, Level level) {
        // Artifact placeholders survive the refill; ArtifactLootHandler converts them right after this
        Map<Integer, ItemStack> artifactLoot = new HashMap<Integer, ItemStack>();
        for (int i = 0; i < chest.getSizeInventory(); i++) {
            ItemStack stack = chest.getStackInSlot(i);
            if (stack != null && stack.getItem() instanceof ItemArtifactLoot) {
                artifactLoot.put(i, stack);
            }
            chest.setInventorySlotContents(i, null);
        }

        generateCustomLoot(world.rand, chest, triggerType, level);

        for (Map.Entry<Integer, ItemStack> entry : artifactLoot.entrySet()) {
            chest.setInventorySlotContents(entry.getKey(), entry.getValue());
        }
    }

    /* =========================
       Loot Pool
       ========================= */

    // TESTING: Different loot based on level (0-4)

    // Level 0: Blaze powder
    private static final WeightedRandomChestContent[] CHESTS_LOOT_0 = {

            new WeightedRandomChestContent(vanPot(1,  3600, 0, false, false), 1, 1, 10), // Speed
            new WeightedRandomChestContent(vanPot(3,  3600, 0, false, false), 1, 1, 1), // Haste
            new WeightedRandomChestContent(vanPot(5,  3600, 0, false, false), 1, 1, 10), // Strength
            new WeightedRandomChestContent(vanPot(6,  1,    0, false, false), 1, 1, 10), // Instant Health
            new WeightedRandomChestContent(vanPot(8,  3600, 0, false, false), 1, 1, 1), // Jump Boost
            new WeightedRandomChestContent(vanPot(10, 3600, 0, false, false), 1, 1, 10), // Regeneration
            new WeightedRandomChestContent(vanPot(11, 3600, 0, false, false), 1, 1, 10), // Resistance
            new WeightedRandomChestContent(vanPot(12, 3600, 0, false, false), 1, 1, 10), // Fire Resistance
            new WeightedRandomChestContent(vanPot(13, 3600, 0, false, false), 1, 1, 1), // Water Breathing
            new WeightedRandomChestContent(vanPot(14, 3600, 0, false, false), 1, 1, 1), // Invisibility
            new WeightedRandomChestContent(vanPot(16, 3600, 0, false, false), 1, 1, 1), // Night Vision
            new WeightedRandomChestContent(vanPot(21, 3600, 0, false, false), 1, 1, 10), // Health Boost
            new WeightedRandomChestContent(vanPot(22, 3600, 0, false, false), 1, 1, 10), // Absorption

// Negative (Splash)
            new WeightedRandomChestContent(vanPot(2,  3600, 0, false, true), 1, 1, 1), // Slowness
            new WeightedRandomChestContent(vanPot(4,  3600, 0, false, true), 1, 1, 1), // Mining Fatigue
            new WeightedRandomChestContent(vanPot(7,  1,    0, false, true), 1, 1, 1), // Instant Damage
            new WeightedRandomChestContent(vanPot(9,  3600, 0, false, true), 1, 1, 1), // Nausea
            new WeightedRandomChestContent(vanPot(15, 3600, 0, false, true), 1, 1, 1), // Blindness
            new WeightedRandomChestContent(vanPot(17, 3600, 0, false, true), 1, 1, 1), // Hunger
            new WeightedRandomChestContent(vanPot(18, 3600, 0, false, true), 1, 1, 1), // Weakness
            new WeightedRandomChestContent(vanPot(19, 3600, 0, false, true), 1, 1, 1), // Poison
            new WeightedRandomChestContent(vanPot(20, 3600, 0, false, true), 1, 1, 1), // Wither


            new WeightedRandomChestContent(cusPot(115, 1200, 0, false, false), 1, 1, 1), // Antidote
            new WeightedRandomChestContent(cusPot(116, 1200, 0, false, false), 1, 1, 10), // Archery
            new WeightedRandomChestContent(cusPot(117, 1200, 0, false, false), 1, 1, 1), // Bless
            new WeightedRandomChestContent(cusPot(118, 1, 0, false, true), 1, 1, 1), // Burst
            new WeightedRandomChestContent(cusPot(120, 1200, 0, false, false), 1, 1, 1), // Climb
            new WeightedRandomChestContent(cusPot(121, 1, 0, false, false), 1, 1, 10), // Cure

            new WeightedRandomChestContent(cusPot(183, 600, 0, false, true), 1, 1, 1), // Perplexity
            new WeightedRandomChestContent(cusPot(188, 1200, 0, false, true), 1, 1, 1), // Rust
            new WeightedRandomChestContent(cusPot(196, 1200, 0, false, true), 1, 1, 1), // Vulnerability
            new WeightedRandomChestContent(cusPot(177, 1, 0, false, true), 1, 1, 1), // Inversion
            new WeightedRandomChestContent(cusPot(197, 1200, 0, false, true), 1, 1, 1), // Weight
            new WeightedRandomChestContent(cusPot(174, 1200, 0, false, true), 1, 1, 1), // Dispel
            new WeightedRandomChestContent(cusPot(178, 1200, 0, false, true), 1, 1, 1), // Fumbling
            new WeightedRandomChestContent(cusPot(191, 1200, 0, false, true), 1, 1, 1), // Gyration
            new WeightedRandomChestContent(cusPot(169, 1200, 0, false, true), 1, 1, 1), // Cursing
            new WeightedRandomChestContent(cusPot(172, 1200, 0, false, true), 1, 1, 1), // Drown

            new WeightedRandomChestContent(cusPot(175, 1200, 0, false, true),  1, 1, 1), // Fire (Splash)
            new WeightedRandomChestContent(cusPot(179, 1, 0, false, true),  1, 1, 1), // Launch (Splash)
            new WeightedRandomChestContent(cusPot(180, 1200, 0, false, true), 1, 1, 1), // Levitate
            new WeightedRandomChestContent(cusPot(181, 1, 0, false, true),  1, 1, 1), // Lightning (Splash)
            new WeightedRandomChestContent(cusPot(182, 1200, 0, false, true),  1, 1, 1), // Love (Splash)
            new WeightedRandomChestContent(cusPot(184, 1200, 0, false, false), 1, 1, 1), // Purity
            new WeightedRandomChestContent(cusPot(185, 1200, 0, false, false), 1, 1, 1), // Recoil
            new WeightedRandomChestContent(cusPot(186, 1200, 0, false, false), 1, 1, 1), // Repair
            new WeightedRandomChestContent(cusPot(187, 1200, 0, false, false), 1, 1, 1), // Revival
            new WeightedRandomChestContent(cusPot(189, 1200, 0, false, false), 1, 1, 1), // Slowfall
            new WeightedRandomChestContent(cusPot(190, 1200, 0, false, false), 1, 1, 1), // Solid Core
            new WeightedRandomChestContent(cusPot(192, 1200, 0, false, false), 1, 1, 1), // Step Up
            new WeightedRandomChestContent(cusPot(193, 1, 0, false, false), 1, 1, 1), // Teleport
            new WeightedRandomChestContent(cusPot(194, 2, 0, false, false), 1, 1, 10), // Teleport Spawn
            new WeightedRandomChestContent(cusPot(195, 1, 0, false, false), 1, 1, 10), // Teleport Surface

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("grapplemod","grapplinghook")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("BiomesOPlenty","scytheWood")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("BiomesOPlenty","scytheStone")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("BiomesOPlenty","scytheMud")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("BiomesOPlenty","wadingBoots")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("BiomesOPlenty","flippers")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("chisel","chisel")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","reedPipes")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","spottingScope")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","tuningFork")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("HardcoreEnderExpansion","knowledge_note")),1,3,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("HardcoreEnderExpansion","adventurers_diary")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("betterbuilderswands","wandStone")),1,1,1),


            new WeightedRandomChestContent(new ItemStack(Items.fishing_rod), 1, 1, 15),
            new WeightedRandomChestContent(new ItemStack(Items.saddle), 1, 1, 15),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemCopper), 1, 3, 10),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemBronze), 1, 3, 5),
            new WeightedRandomChestContent(new ItemStack(Items.wheat), 1, 9, 30),
            new WeightedRandomChestContent(new ItemStack(Items.clock), 1, 1, 10),
            new WeightedRandomChestContent(new ItemStack(Items.gunpowder), 1, 3, 80),
            new WeightedRandomChestContent(new ItemStack(Items.leather), 1, 5, 80),
            new WeightedRandomChestContent(new ItemStack(Items.coal), 1, 8, 30),
            new WeightedRandomChestContent(new ItemStack(Items.arrow), 1, 16, 80),
            new WeightedRandomChestContent(new ItemStack(Items.dye, 1, 3), 2, 2, 20),
            new WeightedRandomChestContent(new ItemStack(Items.cookie), 1, 3, 30),
            new WeightedRandomChestContent(new ItemStack(Items.lead), 1, 1, 15),
            new WeightedRandomChestContent(new ItemStack(Items.name_tag), 1, 1, 5),
            new WeightedRandomChestContent(new ItemStack(Items.map), 1, 1, 10),
            new WeightedRandomChestContent(new ItemStack(Items.emerald), 1, 1, 20),
     };
    private static final WeightedRandomChestContent[] FOOD_LOOT_0 = {
            new WeightedRandomChestContent(new ItemStack(Items.apple), 1, 5, 10),
            new WeightedRandomChestContent(new ItemStack(Items.bread), 1, 5, 80),
            new WeightedRandomChestContent(new ItemStack(Items.porkchop), 1, 5, 70),
            new WeightedRandomChestContent(new ItemStack(Items.cookie), 1, 8, 20),
            new WeightedRandomChestContent(new ItemStack(Items.melon), 1, 6, 50),
            new WeightedRandomChestContent(new ItemStack(Items.beef), 1, 8, 70),
            new WeightedRandomChestContent(new ItemStack(Items.chicken), 1, 6, 40),
            new WeightedRandomChestContent(new ItemStack(Items.carrot), 1, 3, 30),
            new WeightedRandomChestContent(new ItemStack(Items.potato), 1, 3, 30),
            new WeightedRandomChestContent(new ItemStack(Items.poisonous_potato), 1, 1, 10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wildmobsmod","chevon")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wildmobsmod","cooked_chevon")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wildmobsmod","goose")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wildmobsmod","cooked_goose")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wildmobsmod","bison_meat")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wildmobsmod","cooked_bison_meat")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wildmobsmod","venison")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wildmobsmod","cooked_venison")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wildmobsmod","mouse")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wildmobsmod","cooked_mouse")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("MoCreatures","ratraw")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("MoCreatures","ratcooked")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("MoCreatures","turkeyraw")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("MoCreatures","turkeycooked")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("MoCreatures","ostrichraw")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("MoCreatures","ostrichcooked")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("MoCreatures","ostrichcooked")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("harvestcraft","raspberryItem")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("harvestcraft","strawberryItem")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("harvestcraft","grapeItem")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("harvestcraft","cactusfruitItem")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("harvestcraft","blackberryItem")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("harvestcraft","blueberryItem")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("harvestcraft","candleberryItem")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("harvestcraft","asparagusItem")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("harvestcraft","cornItem")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("etfuturm","mutton_raw")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("etfuturm","mutton_cooked")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("etfuturm","rabbit_raw")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("etfuturm","rabbit_cooked")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("etfuturm","beetroot")),1,5,10),


    };

    private static final WeightedRandomChestContent[] ORE_LOOT_0 = {
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemCopper), 1, 5, 100),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemPrometheum), 1, 5, 40),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemBronze), 1, 3, 10),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemBrass), 1, 3, 10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","magic_crystal")),1,5,70),
            new WeightedRandomChestContent(new ItemStack(Items.coal), 1, 8, 80),
            new WeightedRandomChestContent(new ItemStack(Items.flint), 1, 6, 60),
            new WeightedRandomChestContent(new ItemStack(Items.redstone), 1, 8, 50),
            new WeightedRandomChestContent(new ItemStack(Items.stick), 1, 6, 40),
            new WeightedRandomChestContent(new ItemStack(Items.emerald), 1, 3, 20),
    };

    private static final WeightedRandomChestContent[] TREASURE_LOOT_0 = {
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemCopper), 1, 1, 30),
            new WeightedRandomChestContent(new ItemStack(Items.ender_pearl), 1, 5, 30),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemBronze), 1, 4, 30),
            new WeightedRandomChestContent(new ItemStack(Items.emerald), 1, 4, 30),
            new WeightedRandomChestContent(new ItemStack(Items.golden_apple), 1, 3, 10),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","magicBoomerang")),1,1,20),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","magicRing"),1,0),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","magicRing"),1,1),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","magicRing"),1,2),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","magicRing"),1,3),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","magicRing"),1,4),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","magicRing"),1,7),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","magicRing"),1,8),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","magicRing"),1,9),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","magicRing"),1,10),1,1,7),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("weaponcaseloot", "item.weaponcase"), 1,0),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("weaponcaseloot","item.weaponcase"),1,1),1,1,7),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("MutantCreatures","item.chemicalX"),1,0),1,1,50),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("etfuturum","otherside_record"),1,0),1,1,2),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("BiomesOPlenty","record_corruption"),1,0),1,1,2),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("BiomesOPlenty","record_wanderer"),1,0),1,1,2),
            new WeightedRandomChestContent(new ItemStack(Items.record_11), 1, 3, 2),
            new WeightedRandomChestContent(new ItemStack(Items.record_13), 1, 3, 2),
            new WeightedRandomChestContent(new ItemStack(Items.record_blocks), 1, 3, 2),
            new WeightedRandomChestContent(new ItemStack(Items.record_cat), 1, 3, 2),
            new WeightedRandomChestContent(new ItemStack(Items.record_chirp), 1, 3, 2),
            new WeightedRandomChestContent(new ItemStack(Items.record_far), 1, 3, 2),
            new WeightedRandomChestContent(new ItemStack(Items.record_mall), 1, 3, 2),
            new WeightedRandomChestContent(new ItemStack(Items.record_mellohi), 1, 3, 2),
            new WeightedRandomChestContent(new ItemStack(Items.record_stal), 1, 3, 2),
            new WeightedRandomChestContent(new ItemStack(Items.record_strad), 1, 3, 2),
            new WeightedRandomChestContent(new ItemStack(Items.record_wait), 1, 3, 2),
            new WeightedRandomChestContent(new ItemStack(Items.record_ward), 1, 3, 2),


            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("OpenBlocks","hangglider")),1,1,30),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","storage_upgrade")),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","siphon_upgrade")),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","condenser_upgrade")),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","range_upgrade")),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","duration_upgrade")),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","cooldown_upgrade")),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","blast_upgrade")),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","attunement_upgrade")),1,1,7),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("xprings","item.xpr2")),1,1,15),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("xprings","item.xpr5")),1,1,15),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("xprings","item.xpr12")),1,1,15),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("baublelicious","ItemBeltStepAssist")),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("baublelicious","ItemBeltWaterWalking")),1,1,7),


            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","cloudInABottle")),1,1,20),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","gravityBelt")),1,1,15),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","sunglasses")),1,1,15),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","balloon")),1,1,20),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","flamePendant")),1,1,15),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","BattleCape")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","BowCape")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","BzombieCape")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","DiamondSwordCape")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","DiamondPickCape")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","EmeraldCape")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","DungeonsCape")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","GappleCape")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","GoldPickCape")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","OverworldCape")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","PotionCape")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","SkullCape")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","1UpCape")),1,1,6),



    };
    private static final WeightedRandomChestContent[] WEAPON_LOOT_0 = {
            // Armor - replaced with level 0 equivalents
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemBronzeHelmet), 1, 1, 20),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemBronzeChestplate), 1, 1, 10),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemBronzeLeggings), 1, 1, 10),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemBronzeBoots), 1, 1, 20),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemBrassHelmet), 1, 1, 20),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemBrassChestplate), 1, 1, 10),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemBrassLeggings), 1, 1, 10),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemBrassBoots), 1, 1, 20),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemPrometheumHelmet), 1, 1, 20),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemPrometheumChestplate), 1, 1, 10),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemPrometheumLeggings), 1, 1, 10),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemPrometheumBoots), 1, 1, 20),

            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemCopperHelmet), 1, 1, 50),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemCopperChestplate), 1, 1, 50),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemCopperLeggings), 1, 1, 50),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemCopperBoots), 1, 1, 50),
            new WeightedRandomChestContent(new ItemStack(MoCreatures.scorpHelmetDirt), 1, 1, 80),
            new WeightedRandomChestContent(new ItemStack(MoCreatures.scorpPlateDirt), 1, 1, 80),
            new WeightedRandomChestContent(new ItemStack(MoCreatures.scorpLegsDirt), 1, 1, 80),
            new WeightedRandomChestContent(new ItemStack(MoCreatures.scorpBootsDirt), 1, 1, 80),
            new WeightedRandomChestContent(new ItemStack(MoCreatures.bootsReptile), 1, 1, 80),
            new WeightedRandomChestContent(new ItemStack(MoCreatures.helmetReptile), 1, 1, 80),
            new WeightedRandomChestContent(new ItemStack(MoCreatures.legsReptile), 1, 1, 80),
            new WeightedRandomChestContent(new ItemStack(MoCreatures.plateReptile), 1, 1, 80),

            new WeightedRandomChestContent(new ItemStack(WildMobsModItems.helmetBison), 1, 1, 50),
            new WeightedRandomChestContent(new ItemStack(WildMobsModItems.chestplateBison), 1, 1, 50),
            new WeightedRandomChestContent(new ItemStack(WildMobsModItems.legsBison), 1, 1, 50),
            new WeightedRandomChestContent(new ItemStack(WildMobsModItems.bootsBison), 1, 1, 50),
            // Weapons - replaced with level 0 equivalents
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemBronzesword), 1, 1, 30),
            new WeightedRandomChestContent(new ItemStack(Items.stone_sword), 1, 1, 50),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemCoppersword), 1, 1, 70),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemBrasssword), 1, 1, 70),
            new WeightedRandomChestContent(new ItemStack(Items.wooden_sword), 1, 1, 50),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemPrometheumsword), 1, 1, 50),

            new WeightedRandomChestContent(new ItemStack(ExampleMod.prometheumBow), 1, 1, 50),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.copperBow), 1, 1, 50),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.brassBow), 1, 1, 50),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.copperBow), 1, 1, 50),


            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemBrassbigsword), 1, 1, 400),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemCopperbigsword), 1, 1, 400),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemBronzebigsword), 1, 1, 400),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemPrometheumbigsword), 1, 1, 400),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.brassDaggar), 1, 1, 400),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.copperDaggar), 1, 1, 400),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.bronzeDaggar), 1, 1, 400),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.prometheumDaggar), 1, 1, 400),

            new WeightedRandomChestContent(new ItemStack(ExampleMod.shieldBrass), 1, 1, 400),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.shieldCopper), 1, 1, 400),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.shieldBronze), 1, 1, 400),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.shieldPrometheum), 1, 1, 400),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("battlegear2","shield.hide")), 1, 1, 400),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("battlegear2","shield.wood")), 1, 1, 400),

            new WeightedRandomChestContent(new ItemStack(Items.bow), 1, 1, 40),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("BiomesOPlenty","helmetMud")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("BiomesOPlenty","chestplateMud")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("BiomesOPlenty","leggingsMud")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("BiomesOPlenty","bootsMud")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("BiomesOPlenty","swordMud")),1,1,70),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("swampmobs","venomaxeblade")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("swampmobs","goldenvenomaxeblade")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("swampmobs","verdantvenomaxeblade")),1,1,70),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","magic_wand")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","basic_fire_wand")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","basic_ice_wand")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","basic_lightning_wand")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","basic_necromancy_wand")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","basic_earth_wand")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","basic_sorcery_wand")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","basic_healing_wand")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","firebomb")),1,1,400),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","poison_bomb")),1,1,400),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","smoke_bomb")),1,1,200),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("weaponmod","dynamite")),1,1,400),


            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_hat")),1,1,40),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_robe")),1,1,40),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_leggings")),1,1,40),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_boots")),1,1,40),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_hat_fire")),1,1,40),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_robe_fire")),1,1,40),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_leggings_fire")),1,1,40),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_boots_fire")),1,1,40),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_hat_ice")),1,1,40),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_robe_ice")),1,1,40),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_leggings_ice")),1,1,40),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_boots_ice")),1,1,40),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_hat_lightning")),1,1,40),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_robe_lightning")),1,1,40),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_leggings_lightning")),1,1,40),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_boots_lightning")),1,1,40),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_hat_necromancy")),1,1,40),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_robe_necromancy")),1,1,40),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_leggings_necromancy")),1,1,40),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_boots_necromancy")),1,1,40),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_hat_earth")),1,1,40),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_robe_earth")),1,1,40),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_leggings_earth")),1,1,40),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_boots_earth")),1,1,40),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_hat_sorcery")),1,1,40),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_robe_sorcery")),1,1,40),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_leggings_sorcery")),1,1,40),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_boots_sorcery")),1,1,40),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_hat_healing")),1,1,40),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_robe_healing")),1,1,40),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_leggings_healing")),1,1,40),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_boots_healing")),1,1,40),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","copper_gloves")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","copper_pendant")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","copper_ring")),1,1,70),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","prometheum_gloves")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","prometheum_pendant")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","prometheum_ring")),1,1,70),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","brass_gloves")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","brass_pendant")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","brass_ring")),1,1,70),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","bronze_gloves")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","bronze_pendant")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","bronze_ring")),1,1,70),


            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","battleaxe.copper")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","boomerang.copper")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","flail.copper")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","halberd.copper")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","katana.copper")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","knife.copper")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","spear.copper")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","warhammer.copper")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","battleaxe.brass")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","boomerang.brass")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","flail.brass")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","halberd.brass")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","katana.brass")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","knife.brass")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","spear.brass")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","warhammer.brass")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","battleaxe.prometheum")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","boomerang.prometheum")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","flail.prometheum")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","halberd.prometheum")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","katana.prometheum")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","knife.prometheum")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","spear.prometheum")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","warhammer.prometheum")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","battleaxe.bronze")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","boomerang.bronze")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","flail.bronze")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","halberd.bronze")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","katana.bronze")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","knife.bronze")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","spear.bronze")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","warhammer.bronze")),1,1,70),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("weaponmod","battleaxe.wood")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("weaponmod","boomerang.wood")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("weaponmod","flail.wood")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("weaponmod","halberd.wood")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("weaponmod","katana.wood")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("weaponmod","knife.wood")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("weaponmod","spear.wood")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("weaponmod","warhammer.wood")),1,1,70),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("arcticmobs","icefirescepter")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("arcticmobs","frostwebscepter")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("arcticmobs","blizzardscepter")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("arcticmobs","frostboltscepter")),1,1,70),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("desertmobs","scythescepter")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("desertmobs","mudshotscepter")),1,1,70),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("forestmobs","lifedrainscepter")),1,1,70),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("freshwatermobs","aquapulsescepter")),1,1,70),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junglemobs","poopscepter")),1,1,70),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("mountainmobs","boulderblastscepter")),1,1,70),


            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("weaponmod","battleaxe.stone")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("weaponmod","boomerang.stone")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("weaponmod","flail.stone")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("weaponmod","halberd.stone")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("weaponmod","katana.stone")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("weaponmod","knife.stone")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("weaponmod","spear.stone")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("weaponmod","warhammer.stone")),1,1,70),


    };

    private static final WeightedRandomChestContent[] CHESTS_LOOT_1 = {


            new WeightedRandomChestContent(vanPot(1,  3600, 0, false, false), 1, 1, 10), // Speed
            new WeightedRandomChestContent(vanPot(3,  3600, 0, false, false), 1, 1, 1), // Haste
            new WeightedRandomChestContent(vanPot(5,  3600, 0, false, false), 1, 1, 10), // Strength
            new WeightedRandomChestContent(vanPot(6,  1,    0, false, false), 1, 1, 10), // Instant Health
            new WeightedRandomChestContent(vanPot(8,  3600, 0, false, false), 1, 1, 1), // Jump Boost
            new WeightedRandomChestContent(vanPot(10, 3600, 0, false, false), 1, 1, 10), // Regeneration
            new WeightedRandomChestContent(vanPot(11, 3600, 0, false, false), 1, 1, 10), // Resistance
            new WeightedRandomChestContent(vanPot(12, 3600, 0, false, false), 1, 1, 10), // Fire Resistance
            new WeightedRandomChestContent(vanPot(13, 3600, 0, false, false), 1, 1, 1), // Water Breathing
            new WeightedRandomChestContent(vanPot(14, 3600, 0, false, false), 1, 1, 1), // Invisibility
            new WeightedRandomChestContent(vanPot(16, 3600, 0, false, false), 1, 1, 1), // Night Vision
            new WeightedRandomChestContent(vanPot(21, 3600, 0, false, false), 1, 1, 10), // Health Boost
            new WeightedRandomChestContent(vanPot(22, 3600, 0, false, false), 1, 1, 10), // Absorption

// Negative (Splash)
            new WeightedRandomChestContent(vanPot(2,  3600, 0, false, true), 1, 1, 1), // Slowness
            new WeightedRandomChestContent(vanPot(4,  3600, 0, false, true), 1, 1, 1), // Mining Fatigue
            new WeightedRandomChestContent(vanPot(7,  1,    0, false, true), 1, 1, 1), // Instant Damage
            new WeightedRandomChestContent(vanPot(9,  3600, 0, false, true), 1, 1, 1), // Nausea
            new WeightedRandomChestContent(vanPot(15, 3600, 0, false, true), 1, 1, 1), // Blindness
            new WeightedRandomChestContent(vanPot(17, 3600, 0, false, true), 1, 1, 1), // Hunger
            new WeightedRandomChestContent(vanPot(18, 3600, 0, false, true), 1, 1, 1), // Weakness
            new WeightedRandomChestContent(vanPot(19, 3600, 0, false, true), 1, 1, 1), // Poison
            new WeightedRandomChestContent(vanPot(20, 3600, 0, false, true), 1, 1, 1), // Wither


            new WeightedRandomChestContent(cusPot(115, 1200, 0, false, false), 1, 1, 1), // Antidote
            new WeightedRandomChestContent(cusPot(116, 1200, 0, false, false), 1, 1, 10), // Archery
            new WeightedRandomChestContent(cusPot(117, 1200, 0, false, false), 1, 1, 1), // Bless
            new WeightedRandomChestContent(cusPot(118, 1, 0, false, true), 1, 1, 1), // Burst
            new WeightedRandomChestContent(cusPot(120, 1200, 0, false, false), 1, 1, 1), // Climb
            new WeightedRandomChestContent(cusPot(121, 1, 0, false, false), 1, 1, 10), // Cure

            new WeightedRandomChestContent(cusPot(183, 600, 0, false, true), 1, 1, 1), // Perplexity
            new WeightedRandomChestContent(cusPot(188, 1200, 0, false, true), 1, 1, 1), // Rust
            new WeightedRandomChestContent(cusPot(196, 1200, 0, false, true), 1, 1, 1), // Vulnerability
            new WeightedRandomChestContent(cusPot(177, 1, 0, false, true), 1, 1, 1), // Inversion
            new WeightedRandomChestContent(cusPot(197, 1200, 0, false, true), 1, 1, 1), // Weight
            new WeightedRandomChestContent(cusPot(174, 1200, 0, false, true), 1, 1, 1), // Dispel
            new WeightedRandomChestContent(cusPot(178, 1200, 0, false, true), 1, 1, 1), // Fumbling
            new WeightedRandomChestContent(cusPot(191, 1200, 0, false, true), 1, 1, 1), // Gyration
            new WeightedRandomChestContent(cusPot(169, 1200, 0, false, true), 1, 1, 1), // Cursing
            new WeightedRandomChestContent(cusPot(172, 1200, 0, false, true), 1, 1, 1), // Drown

            new WeightedRandomChestContent(cusPot(175, 1200, 0, false, true),  1, 1, 1), // Fire (Splash)
            new WeightedRandomChestContent(cusPot(179, 1, 0, false, true),  1, 1, 1), // Launch (Splash)
            new WeightedRandomChestContent(cusPot(180, 1200, 0, false, true), 1, 1, 1), // Levitate
            new WeightedRandomChestContent(cusPot(181, 1, 0, false, true),  1, 1, 1), // Lightning (Splash)
            new WeightedRandomChestContent(cusPot(182, 1200, 0, false, true),  1, 1, 1), // Love (Splash)
            new WeightedRandomChestContent(cusPot(184, 1200, 0, false, false), 1, 1, 1), // Purity
            new WeightedRandomChestContent(cusPot(185, 1200, 0, false, false), 1, 1, 1), // Recoil
            new WeightedRandomChestContent(cusPot(186, 1200, 0, false, false), 1, 1, 1), // Repair
            new WeightedRandomChestContent(cusPot(187, 1200, 0, false, false), 1, 1, 1), // Revival
            new WeightedRandomChestContent(cusPot(189, 1200, 0, false, false), 1, 1, 1), // Slowfall
            new WeightedRandomChestContent(cusPot(190, 1200, 0, false, false), 1, 1, 1), // Solid Core
            new WeightedRandomChestContent(cusPot(192, 1200, 0, false, false), 1, 1, 1), // Step Up
            new WeightedRandomChestContent(cusPot(193, 1, 0, false, false), 1, 1, 1), // Teleport
            new WeightedRandomChestContent(cusPot(194, 2, 0, false, false), 1, 1, 10), // Teleport Spawn
            new WeightedRandomChestContent(cusPot(195, 1, 0, false, false), 1, 1, 10), // Teleport Surface

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("grapplemod","grapplinghook")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("BiomesOPlenty","scytheWood")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("BiomesOPlenty","scytheStone")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("BiomesOPlenty","scytheMud")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("BiomesOPlenty","wadingBoots")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("BiomesOPlenty","flippers")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("chisel","chisel")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","reedPipes")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","spottingScope")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","tuningFork")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("HardcoreEnderExpansion","knowledge_note")),1,3,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("HardcoreEnderExpansion","adventurers_diary")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("betterbuilderswands","wandIron")),1,1,1),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("Aquaculture","item.IronFishingRod")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("aquaticabyss","item.goggles")),1,1,1),

            new WeightedRandomChestContent(pot(115), 1, 1, 1), // Antidote
            new WeightedRandomChestContent(pot(116), 1, 1, 1), // Archery
            new WeightedRandomChestContent(pot(117), 1, 1, 1), // Bless
            new WeightedRandomChestContent(pot(118), 1, 1, 1), // Burst
            new WeightedRandomChestContent(pot(119), 1, 1, 1), // Chance
            new WeightedRandomChestContent(pot(120), 1, 1, 1), // Climb
            new WeightedRandomChestContent(pot(121), 1, 1, 1), // Cure



            new WeightedRandomChestContent(new ItemStack(Items.saddle), 1, 1, 15),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemSilver), 1, 3, 10),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemBronze), 1, 3, 5),
            new WeightedRandomChestContent(new ItemStack(Items.wheat), 1, 9, 30),
            new WeightedRandomChestContent(new ItemStack(Items.iron_ingot), 1, 9, 7),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemDamascusSteel), 1, 9, 7),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemSteel), 1, 9, 7),
            new WeightedRandomChestContent(new ItemStack(Items.clock), 1, 1, 10),
            new WeightedRandomChestContent(new ItemStack(Items.gunpowder), 1, 3, 80),
            new WeightedRandomChestContent(new ItemStack(Items.leather), 1, 5, 80),
            new WeightedRandomChestContent(new ItemStack(Items.coal), 1, 8, 30),
            new WeightedRandomChestContent(new ItemStack(Items.arrow), 1, 16, 80),
            new WeightedRandomChestContent(new ItemStack(Items.dye, 1, 3), 2, 2, 20),
            new WeightedRandomChestContent(new ItemStack(Items.cookie), 1, 3, 30),
            new WeightedRandomChestContent(new ItemStack(Items.lead), 1, 1, 15),
            new WeightedRandomChestContent(new ItemStack(Items.name_tag), 1, 1, 5),
            new WeightedRandomChestContent(new ItemStack(Items.map), 1, 1, 10),
            new WeightedRandomChestContent(new ItemStack(Items.emerald), 1, 1, 20),
    };
    private static final WeightedRandomChestContent[] FOOD_LOOT_1 = {
            new WeightedRandomChestContent(new ItemStack(Items.apple), 1, 5, 10),
            new WeightedRandomChestContent(new ItemStack(Items.bread), 1, 5, 80),
            new WeightedRandomChestContent(new ItemStack(Items.porkchop), 1, 5, 70),
            new WeightedRandomChestContent(new ItemStack(Items.cookie), 1, 8, 20),
            new WeightedRandomChestContent(new ItemStack(Items.melon), 1, 6, 50),
            new WeightedRandomChestContent(new ItemStack(Items.beef), 1, 8, 70),
            new WeightedRandomChestContent(new ItemStack(Items.chicken), 1, 6, 40),
            new WeightedRandomChestContent(new ItemStack(Items.carrot), 1, 3, 30),
            new WeightedRandomChestContent(new ItemStack(Items.potato), 1, 3, 30),
            new WeightedRandomChestContent(new ItemStack(Items.poisonous_potato), 1, 1, 10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wildmobsmod","chevon")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wildmobsmod","cooked_chevon")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wildmobsmod","goose")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wildmobsmod","cooked_goose")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wildmobsmod","bison_meat")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wildmobsmod","cooked_bison_meat")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wildmobsmod","venison")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wildmobsmod","cooked_venison")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wildmobsmod","mouse")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wildmobsmod","cooked_mouse")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("MoCreatures","ratraw")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("MoCreatures","ratcooked")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("MoCreatures","turkeyraw")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("MoCreatures","turkeycooked")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("MoCreatures","ostrichraw")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("MoCreatures","ostrichcooked")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("MoCreatures","ostrichcooked")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("harvestcraft","hamburgerItem")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("harvestcraft","friedeggItem")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("harvestcraft","spaghettiItem")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("harvestcraft","chickenpotpieItem")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("harvestcraft","spidereyesoupItem")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("harvestcraft","toastItem")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("harvestcraft","tomatosoupItem")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("harvestcraft","zombiejerkyItem")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("etfuturm","mutton_raw")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("etfuturm","mutton_cooked")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("etfuturm","rabbit_raw")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("etfuturm","rabbit_cooked")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("etfuturm","beetroot")),1,5,10),

    };

    private static final WeightedRandomChestContent[] ORE_LOOT_1 = {
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemSilver), 1, 5, 100),
            new WeightedRandomChestContent(new ItemStack(Items.iron_ingot), 1, 5, 40),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemDamascusSteel), 1, 3, 10),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemSteel), 1, 3, 10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","magic_crystal")),1,5,70),
            new WeightedRandomChestContent(new ItemStack(Items.coal), 1, 8, 80),
            new WeightedRandomChestContent(new ItemStack(Items.flint), 1, 6, 60),
            new WeightedRandomChestContent(new ItemStack(Items.redstone), 1, 8, 50),
            new WeightedRandomChestContent(new ItemStack(Items.stick), 1, 6, 40),
            new WeightedRandomChestContent(new ItemStack(Items.emerald), 1, 3, 20),
    };
    private static final WeightedRandomChestContent[] TREASURE_LOOT_1 = {
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemSteel), 1, 1, 30),
            new WeightedRandomChestContent(new ItemStack(Items.ender_pearl), 1, 5, 30),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemSilver), 1, 4, 30),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemDamascusSteel), 1, 4, 30),
            new WeightedRandomChestContent(new ItemStack(Items.emerald), 1, 4, 30),
            new WeightedRandomChestContent(new ItemStack(Items.golden_apple), 1, 3, 10),
            new WeightedRandomChestContent(new ItemStack(Items.iron_ingot), 1, 3, 10),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","magicBoomerang")),1,1,20),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","magicRing"),1,0),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","magicRing"),1,1),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","magicRing"),1,2),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","magicRing"),1,3),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","magicRing"),1,4),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","magicRing"),1,7),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","magicRing"),1,8),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","magicRing"),1,9),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","magicRing"),1,10),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","magicRing"),1,6),1,1,30),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","magicRing"),1,11),1,1,30),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("weaponcaseloot","item.weaponcase"),1,0),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("weaponcaseloot","item.weaponcase"),1,1),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("weaponcaseloot","item.weaponcase"),1,2),1,1,7),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("MutantCreatures","item.chemicalX"),1,0),1,1,50),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("etfuturum","otherside_record"),1,0),1,1,2),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("BiomesOPlenty","record_corruption"),1,0),1,1,2),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("BiomesOPlenty","record_wanderer"),1,0),1,1,2),
            new WeightedRandomChestContent(new ItemStack(Items.record_11), 1, 3, 2),
            new WeightedRandomChestContent(new ItemStack(Items.record_13), 1, 3, 2),
            new WeightedRandomChestContent(new ItemStack(Items.record_blocks), 1, 3, 2),
            new WeightedRandomChestContent(new ItemStack(Items.record_cat), 1, 3, 2),
            new WeightedRandomChestContent(new ItemStack(Items.record_chirp), 1, 3, 2),
            new WeightedRandomChestContent(new ItemStack(Items.record_far), 1, 3, 2),
            new WeightedRandomChestContent(new ItemStack(Items.record_mall), 1, 3, 2),
            new WeightedRandomChestContent(new ItemStack(Items.record_mellohi), 1, 3, 2),
            new WeightedRandomChestContent(new ItemStack(Items.record_stal), 1, 3, 2),
            new WeightedRandomChestContent(new ItemStack(Items.record_strad), 1, 3, 2),
            new WeightedRandomChestContent(new ItemStack(Items.record_wait), 1, 3, 2),
            new WeightedRandomChestContent(new ItemStack(Items.record_ward), 1, 3, 2),


            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("OpenBlocks","hangglider")),1,1,30),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","storage_upgrade")),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","siphon_upgrade")),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","condenser_upgrade")),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","range_upgrade")),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","duration_upgrade")),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","cooldown_upgrade")),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","blast_upgrade")),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","attunement_upgrade")),1,1,7),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("xprings","item.xpr2")),1,1,15),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("xprings","item.xpr5")),1,1,15),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("xprings","item.xpr12")),1,1,15),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("baublelicious","ItemBeltStepAssist")),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("baublelicious","ItemBeltWaterWalking")),1,1,7),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","ringOverclocking")),1,1,60),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","itemBezoar")),1,1,60),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","cloudInABottle")),1,1,20),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","gravityBelt")),1,1,15),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","sunglasses")),1,1,15),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","balloon")),1,1,20),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","flamePendant")),1,1,15),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","BattleCape")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","BowCape")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","BzombieCape")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","DiamondSwordCape")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","DiamondPickCape")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","EmeraldCape")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","DungeonsCape")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","GappleCape")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","GoldPickCape")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","OverworldCape")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","PotionCape")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","SkullCape")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","1UpCape")),1,1,6),

    };
    private static final WeightedRandomChestContent[] WEAPON_LOOT_1 = {
            // Armor - replaced with level 1 equivalents
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemSilverHelmet), 1, 1, 20),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemSilverChestplate), 1, 1, 10),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemSilverLeggings), 1, 1, 10),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemSilverBoots), 1, 1, 20),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemSteelHelmet), 1, 1, 20),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemSteelChestplate), 1, 1, 10),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemSteelLeggings), 1, 1, 10),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemSteelBoots), 1, 1, 20),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemDamascusSteelHelmet), 1, 1, 20),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemDamascusSteelChestplate), 1, 1, 10),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemDamascusSteelLeggings), 1, 1, 10),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemDamascusSteelBoots), 1, 1, 20),

            new WeightedRandomChestContent(new ItemStack(Items.iron_helmet), 1, 1, 50),
            new WeightedRandomChestContent(new ItemStack(Items.iron_chestplate), 1, 1, 50),
            new WeightedRandomChestContent(new ItemStack(Items.iron_leggings), 1, 1, 50),
            new WeightedRandomChestContent(new ItemStack(Items.iron_boots), 1, 1, 50),

            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemSteelsword), 1, 1, 30),
            new WeightedRandomChestContent(new ItemStack(Items.iron_sword), 1, 1, 50),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemDamascusSteelsword), 1, 1, 70),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemSilversword), 1, 1, 70),

            new WeightedRandomChestContent(new ItemStack(ExampleMod.steelBow), 1, 1, 50),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("MoreBows","MultiBow")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.silverBow), 1, 1, 50),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.damascusSteelBow), 1, 1, 50),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("MoreBows","StoneBow")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("MoreBows","IronBow")),1,1,70),


            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemDamascusSteelbigsword), 1, 1, 400),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemSteelbigsword), 1, 1, 400),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemSilverbigsword), 1, 1, 400),
            new WeightedRandomChestContent(new ItemStack(ChocolateQuest.ironBigsword), 1, 1, 400),

            new WeightedRandomChestContent(new ItemStack(ExampleMod.damascusSteelDaggar), 1, 1, 400),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.steelDaggar), 1, 1, 400),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.silverDaggar), 1, 1, 400),
            new WeightedRandomChestContent(new ItemStack(ChocolateQuest.ironDagger), 1, 1, 400),

            new WeightedRandomChestContent(new ItemStack(ExampleMod.shieldDamascussteel), 1, 1, 400),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.shieldSteel), 1, 1, 400),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.shieldSilver), 1, 1, 400),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("battlegear2","shield.iron")), 1, 1, 400),


            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","apprentice_wand")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","apprentice_fire_wand")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","apprentice_ice_wand")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","apprentice_lightning_wand")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","apprentice_necromancy_wand")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","apprentice_earth_wand")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","apprentice_sorcery_wand")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","apprentice_healing_wand")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","firebomb")),1,1,400),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","poison_bomb")),1,1,400),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","smoke_bomb")),1,1,200),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("weaponmod","dynamite")),1,1,400),


            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_hat")),1,1,30),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_robe")),1,1,30),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_leggings")),1,1,30),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_boots")),1,1,30),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_hat_fire")),1,1,30),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_robe_fire")),1,1,30),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_leggings_fire")),1,1,30),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_boots_fire")),1,1,30),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_hat_ice")),1,1,30),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_robe_ice")),1,1,30),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_leggings_ice")),1,1,30),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_boots_ice")),1,1,30),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_hat_lightning")),1,1,30),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_robe_lightning")),1,1,30),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_leggings_lightning")),1,1,30),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_boots_lightning")),1,1,30),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_hat_necromancy")),1,1,30),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_robe_necromancy")),1,1,30),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_leggings_necromancy")),1,1,30),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_boots_necromancy")),1,1,30),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_hat_earth")),1,1,30),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_robe_earth")),1,1,30),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_leggings_earth")),1,1,30),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_boots_earth")),1,1,30),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_hat_sorcery")),1,1,30),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_robe_sorcery")),1,1,30),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_leggings_sorcery")),1,1,30),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_boots_sorcery")),1,1,30),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_hat_healing")),1,1,30),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_robe_healing")),1,1,30),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_leggings_healing")),1,1,30),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_boots_healing")),1,1,30),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","twinkleStaff")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","fireStaff")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","zapStaff")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","iceStaff")),1,1,70),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","steel_gloves")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","steel_pendant")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","steel_ring")),1,1,70),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","silver_gloves")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","silver_pendant")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","silver_ring")),1,1,70),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","damascusSteel_gloves")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","damascusSteel_pendant")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","damascusSteel_ring")),1,1,70),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("aether_legacy","iron_gloves")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("aether_legacy","iron_pendant")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("aether_legacy","iron_ring")),1,1,70),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("arcticmobs","icefirescepter")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("arcticmobs","frostwebscepter")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("arcticmobs","blizzardscepter")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("arcticmobs","frostboltscepter")),1,1,70),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("desertmobs","scythescepter")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("desertmobs","mudshotscepter")),1,1,70),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("forestmobs","lifedrainscepter")),1,1,70),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("freshwatermobs","aquapulsescepter")),1,1,70),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junglemobs","poopscepter")),1,1,70),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("mountainmobs","boulderblastscepter")),1,1,70),


            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","battleaxe.silver")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","boomerang.silver")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","flail.silver")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","halberd.silver")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","katana.silver")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","knife.silver")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","spear.silver")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","warhammer.silver")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","battleaxe.steel")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","boomerang.steel")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","flail.steel")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","halberd.steel")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","katana.steel")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","knife.steel")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","spear.steel")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","warhammer.steel")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","battleaxe.damascussteel")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","boomerang.damascussteel")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","flail.damascussteel")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","halberd.damascussteel")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","katana.damascussteel")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","knife.damascussteel")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","spear.damascussteel")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","warhammer.damascussteel")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","daggerDamascusSteel")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","daggerSteel")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","daggerSilver")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("ChocolateQuest","daggerIron")),1,1,70),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("weaponmod","battleaxe.iron")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("weaponmod","boomerang.iron")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("weaponmod","flail.iron")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("weaponmod","halberd.iron")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("weaponmod","katana.iron")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("weaponmod","knife.iron")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("weaponmod","spear.iron")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("weaponmod","warhammer.iron")),1,1,70),


  };

    private static final WeightedRandomChestContent[] CHESTS_LOOT_2 = {


            new WeightedRandomChestContent(vanPot(1,  3600, 0, false, false), 1, 1, 10), // Speed
            new WeightedRandomChestContent(vanPot(3,  3600, 0, false, false), 1, 1, 1), // Haste
            new WeightedRandomChestContent(vanPot(5,  3600, 0, false, false), 1, 1, 10), // Strength
            new WeightedRandomChestContent(vanPot(6,  1,    0, false, false), 1, 1, 10), // Instant Health
            new WeightedRandomChestContent(vanPot(8,  3600, 0, false, false), 1, 1, 1), // Jump Boost
            new WeightedRandomChestContent(vanPot(10, 3600, 0, false, false), 1, 1, 10), // Regeneration
            new WeightedRandomChestContent(vanPot(11, 3600, 0, false, false), 1, 1, 10), // Resistance
            new WeightedRandomChestContent(vanPot(12, 3600, 0, false, false), 1, 1, 10), // Fire Resistance
            new WeightedRandomChestContent(vanPot(13, 3600, 0, false, false), 1, 1, 1), // Water Breathing
            new WeightedRandomChestContent(vanPot(14, 3600, 0, false, false), 1, 1, 1), // Invisibility
            new WeightedRandomChestContent(vanPot(16, 3600, 0, false, false), 1, 1, 1), // Night Vision
            new WeightedRandomChestContent(vanPot(21, 3600, 0, false, false), 1, 1, 10), // Health Boost
            new WeightedRandomChestContent(vanPot(22, 3600, 0, false, false), 1, 1, 10), // Absorption

// Negative (Splash)
            new WeightedRandomChestContent(vanPot(2,  3600, 0, false, true), 1, 1, 1), // Slowness
            new WeightedRandomChestContent(vanPot(4,  3600, 0, false, true), 1, 1, 1), // Mining Fatigue
            new WeightedRandomChestContent(vanPot(7,  1,    0, false, true), 1, 1, 1), // Instant Damage
            new WeightedRandomChestContent(vanPot(9,  3600, 0, false, true), 1, 1, 1), // Nausea
            new WeightedRandomChestContent(vanPot(15, 3600, 0, false, true), 1, 1, 1), // Blindness
            new WeightedRandomChestContent(vanPot(17, 3600, 0, false, true), 1, 1, 1), // Hunger
            new WeightedRandomChestContent(vanPot(18, 3600, 0, false, true), 1, 1, 1), // Weakness
            new WeightedRandomChestContent(vanPot(19, 3600, 0, false, true), 1, 1, 1), // Poison
            new WeightedRandomChestContent(vanPot(20, 3600, 0, false, true), 1, 1, 1), // Wither


            new WeightedRandomChestContent(cusPot(115, 1200, 0, false, false), 1, 1, 1), // Antidote
            new WeightedRandomChestContent(cusPot(116, 1200, 0, false, false), 1, 1, 10), // Archery
            new WeightedRandomChestContent(cusPot(117, 1200, 0, false, false), 1, 1, 1), // Bless
            new WeightedRandomChestContent(cusPot(118, 1, 0, false, true), 1, 1, 1), // Burst
            new WeightedRandomChestContent(cusPot(120, 1200, 0, false, false), 1, 1, 1), // Climb
            new WeightedRandomChestContent(cusPot(121, 1, 0, false, false), 1, 1, 10), // Cure

            new WeightedRandomChestContent(cusPot(183, 600, 0, false, true), 1, 1, 1), // Perplexity
            new WeightedRandomChestContent(cusPot(188, 1200, 0, false, true), 1, 1, 1), // Rust
            new WeightedRandomChestContent(cusPot(196, 1200, 0, false, true), 1, 1, 1), // Vulnerability
            new WeightedRandomChestContent(cusPot(177, 1, 0, false, true), 1, 1, 1), // Inversion
            new WeightedRandomChestContent(cusPot(197, 1200, 0, false, true), 1, 1, 1), // Weight
            new WeightedRandomChestContent(cusPot(174, 1200, 0, false, true), 1, 1, 1), // Dispel
            new WeightedRandomChestContent(cusPot(178, 1200, 0, false, true), 1, 1, 1), // Fumbling
            new WeightedRandomChestContent(cusPot(191, 1200, 0, false, true), 1, 1, 1), // Gyration
            new WeightedRandomChestContent(cusPot(169, 1200, 0, false, true), 1, 1, 1), // Cursing
            new WeightedRandomChestContent(cusPot(172, 1200, 0, false, true), 1, 1, 1), // Drown

            new WeightedRandomChestContent(cusPot(175, 1200, 0, false, true),  1, 1, 1), // Fire (Splash)
            new WeightedRandomChestContent(cusPot(179, 1, 0, false, true),  1, 1, 1), // Launch (Splash)
            new WeightedRandomChestContent(cusPot(180, 1200, 0, false, true), 1, 1, 1), // Levitate
            new WeightedRandomChestContent(cusPot(181, 1, 0, false, true),  1, 1, 1), // Lightning (Splash)
            new WeightedRandomChestContent(cusPot(182, 1200, 0, false, true),  1, 1, 1), // Love (Splash)
            new WeightedRandomChestContent(cusPot(184, 1200, 0, false, false), 1, 1, 1), // Purity
            new WeightedRandomChestContent(cusPot(185, 1200, 0, false, false), 1, 1, 1), // Recoil
            new WeightedRandomChestContent(cusPot(186, 1200, 0, false, false), 1, 1, 1), // Repair
            new WeightedRandomChestContent(cusPot(187, 1200, 0, false, false), 1, 1, 1), // Revival
            new WeightedRandomChestContent(cusPot(189, 1200, 0, false, false), 1, 1, 1), // Slowfall
            new WeightedRandomChestContent(cusPot(190, 1200, 0, false, false), 1, 1, 1), // Solid Core
            new WeightedRandomChestContent(cusPot(192, 1200, 0, false, false), 1, 1, 1), // Step Up
            new WeightedRandomChestContent(cusPot(193, 1, 0, false, false), 1, 1, 1), // Teleport
            new WeightedRandomChestContent(cusPot(194, 2, 0, false, false), 1, 1, 10), // Teleport Spawn
            new WeightedRandomChestContent(cusPot(195, 1, 0, false, false), 1, 1, 10), // Teleport Surface


            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("grapplemod","grapplinghook")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("BiomesOPlenty","scytheWood")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("BiomesOPlenty","scytheStone")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("BiomesOPlenty","scytheIron")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("BiomesOPlenty","wadingBoots")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("BiomesOPlenty","flippers")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("chisel","chisel")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","reedPipes")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","spottingScope")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","tuningFork")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("HardcoreEnderExpansion","knowledge_note")),1,3,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("HardcoreEnderExpansion","adventurers_diary")),1,1,1),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("Aquaculture","item.IronFishingRod")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("aquaticabyss","item.goggles")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("betterbuilderswands","wandStone")),1,1,1),




            new WeightedRandomChestContent(new ItemStack(Items.saddle), 1, 1, 15),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemDeepIron), 1, 3, 10),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemCarmot), 1, 3, 5),
            new WeightedRandomChestContent(new ItemStack(Items.wheat), 1, 9, 30),
            new WeightedRandomChestContent(new ItemStack(Items.clock), 1, 1, 10),
            new WeightedRandomChestContent(new ItemStack(Items.gunpowder), 1, 3, 80),
            new WeightedRandomChestContent(new ItemStack(Items.leather), 1, 5, 80),
            new WeightedRandomChestContent(new ItemStack(Items.coal), 1, 8, 30),
            new WeightedRandomChestContent(new ItemStack(Items.arrow), 1, 16, 80),
            new WeightedRandomChestContent(new ItemStack(Items.dye, 1, 3), 2, 2, 20),
            new WeightedRandomChestContent(new ItemStack(Items.cookie), 1, 3, 30),
            new WeightedRandomChestContent(new ItemStack(Items.lead), 1, 1, 15),
            new WeightedRandomChestContent(new ItemStack(Items.name_tag), 1, 1, 5),
            new WeightedRandomChestContent(new ItemStack(Items.map), 1, 1, 10),
            new WeightedRandomChestContent(new ItemStack(Items.emerald), 1, 1, 20),
    };

    private static final WeightedRandomChestContent[] FOOD_LOOT_2 = {
            new WeightedRandomChestContent(new ItemStack(Items.apple), 1, 5, 10),
            new WeightedRandomChestContent(new ItemStack(Items.bread), 1, 5, 80),
            new WeightedRandomChestContent(new ItemStack(Items.porkchop), 1, 5, 70),
            new WeightedRandomChestContent(new ItemStack(Items.cookie), 1, 8, 20),
            new WeightedRandomChestContent(new ItemStack(Items.melon), 1, 6, 50),
            new WeightedRandomChestContent(new ItemStack(Items.beef), 1, 8, 70),
            new WeightedRandomChestContent(new ItemStack(Items.chicken), 1, 6, 40),
            new WeightedRandomChestContent(new ItemStack(Items.carrot), 1, 3, 30),
            new WeightedRandomChestContent(new ItemStack(Items.potato), 1, 3, 30),
            new WeightedRandomChestContent(new ItemStack(Items.poisonous_potato), 1, 1, 10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wildmobsmod","chevon")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wildmobsmod","cooked_chevon")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wildmobsmod","goose")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wildmobsmod","cooked_goose")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wildmobsmod","bison_meat")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wildmobsmod","cooked_bison_meat")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wildmobsmod","venison")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wildmobsmod","cooked_venison")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wildmobsmod","mouse")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wildmobsmod","cooked_mouse")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("MoCreatures","ratraw")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("MoCreatures","ratcooked")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("MoCreatures","turkeyraw")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("MoCreatures","turkeycooked")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("MoCreatures","ostrichraw")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("MoCreatures","ostrichcooked")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("MoCreatures","ostrichcooked")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("harvestcraft","bltItem")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("harvestcraft","supremepizzaItem")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("harvestcraft","spaghettiandmeatballsItem")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("harvestcraft","deluxecheeseburgeritem")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("harvestcraft","tacoItem")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("harvestcraft","toastItem")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("harvestcraft","lemonchickenItem")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("harvestcraft","friedchickenItem")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("etfuturm","mutton_raw")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("etfuturm","mutton_cooked")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("etfuturm","rabbit_raw")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("etfuturm","rabbit_cooked")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("etfuturm","beetroot")),1,5,10),
    };

    private static final WeightedRandomChestContent[] ORE_LOOT_2 = {
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemDeepIron), 1, 5, 10),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemCarmot), 1, 3, 10),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemAstralSilver), 1, 3, 10),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemBlacksteel), 1, 3, 10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","magic_crystal")),1,5,70),
            new WeightedRandomChestContent(new ItemStack(Items.coal), 1, 8, 80),
            new WeightedRandomChestContent(new ItemStack(Items.flint), 1, 6, 60),
            new WeightedRandomChestContent(new ItemStack(Items.redstone), 1, 8, 50),
            new WeightedRandomChestContent(new ItemStack(Items.emerald), 1, 3, 20),
    };
    private static final WeightedRandomChestContent[] TREASURE_LOOT_2 = {
            new WeightedRandomChestContent(new ItemStack(Items.ender_pearl), 1, 5, 30),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemPlatinum), 1, 4, 30),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemBlacksteel), 1, 4, 30),
            new WeightedRandomChestContent(new ItemStack(Items.emerald), 1, 4, 30),
            new WeightedRandomChestContent(new ItemStack(Items.golden_apple), 1, 3, 10),
            new WeightedRandomChestContent(new ItemStack(Items.iron_ingot), 1, 3, 10),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","magicBoomerang")),1,1,20),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","magicRing"),1,0),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","magicRing"),1,1),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","magicRing"),1,2),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","magicRing"),1,3),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","magicRing"),1,4),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","magicRing"),1,7),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","magicRing"),1,8),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","magicRing"),1,9),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","magicRing"),1,10),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","magicRing"),1,6),1,1,30),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","magicRing"),1,11),1,1,30),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","magicRing"),1,5),1,1,40),


            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("weaponcaseloot","item.weaponcase"),1,0),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("weaponcaseloot","item.weaponcase"),1,1),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("weaponcaseloot","item.weaponcase"),1,2),1,1,7),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("MutantCreatures","item.chemicalX"),1,0),1,1,50),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("etfuturum","otherside_record"),1,0),1,1,2),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("BiomesOPlenty","record_corruption"),1,0),1,1,2),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("BiomesOPlenty","record_wanderer"),1,0),1,1,2),
            new WeightedRandomChestContent(new ItemStack(Items.record_11), 1, 3, 2),
            new WeightedRandomChestContent(new ItemStack(Items.record_13), 1, 3, 2),
            new WeightedRandomChestContent(new ItemStack(Items.record_blocks), 1, 3, 2),
            new WeightedRandomChestContent(new ItemStack(Items.record_cat), 1, 3, 2),
            new WeightedRandomChestContent(new ItemStack(Items.record_chirp), 1, 3, 2),
            new WeightedRandomChestContent(new ItemStack(Items.record_far), 1, 3, 2),
            new WeightedRandomChestContent(new ItemStack(Items.record_mall), 1, 3, 2),
            new WeightedRandomChestContent(new ItemStack(Items.record_mellohi), 1, 3, 2),
            new WeightedRandomChestContent(new ItemStack(Items.record_stal), 1, 3, 2),
            new WeightedRandomChestContent(new ItemStack(Items.record_strad), 1, 3, 2),
            new WeightedRandomChestContent(new ItemStack(Items.record_wait), 1, 3, 2),
            new WeightedRandomChestContent(new ItemStack(Items.record_ward), 1, 3, 2),


            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("OpenBlocks","hangglider")),1,1,30),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","storage_upgrade")),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","siphon_upgrade")),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","condenser_upgrade")),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","range_upgrade")),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","duration_upgrade")),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","cooldown_upgrade")),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","blast_upgrade")),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","attunement_upgrade")),1,1,7),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("xprings","item.xpr2")),1,1,15),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("xprings","item.xpr5")),1,1,15),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("xprings","item.xpr12")),1,1,15),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("baublelicious","ItemBeltStepAssist")),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("baublelicious","ItemBeltWaterWalking")),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("baublelicious","ItemBeltNecklaceDiving")),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("baublelicious","ItemSpeedBelt")),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("baublelicious","ItemFallingBelt")),1,1,7),

            new WeightedRandomChestContent(new ItemStack(ExampleMod.crossNecklace),1,1,120),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.luckyHorshoe),1,1,120),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","ringOverclocking")),1,1,60),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","itemBezoar")),1,1,60),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","cloudInABottle")),1,1,20),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","gravityBelt")),1,1,15),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","sunglasses")),1,1,15),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","balloon")),1,1,20),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","flamePendant")),1,1,15),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","BattleCape")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","BowCape")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","BzombieCape")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","DiamondSwordCape")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","DiamondPickCape")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","EmeraldCape")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","DungeonsCape")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","GappleCape")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","GoldPickCape")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","OverworldCape")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","PotionCape")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","SkullCape")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","1UpCape")),1,1,6),
    };
    private static final WeightedRandomChestContent[] WEAPON_LOOT_2 = {
            // Armor - replaced with level 2 equivalents
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemPlatinumHelmet), 1, 1, 20),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemPlatinumChestplate), 1, 1, 10),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemPlatinumLeggings), 1, 1, 10),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemPlatinumBoots), 1, 1, 20),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemCarmotHelmet), 1, 1, 20),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemCarmotChestplate), 1, 1, 10),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemCarmotLeggings), 1, 1, 10),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemCarmotBoots), 1, 1, 20),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemAstralSilverHelmet), 1, 1, 20),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemAstralSilverChestplate), 1, 1, 10),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemAstralSilverLeggings), 1, 1, 10),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemAstralSilverBoots), 1, 1, 20),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemBlacksteelHelmet), 1, 1, 20),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemBlacksteelChestplate), 1, 1, 10),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemBlacksteelLeggings), 1, 1, 10),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemBlacksteelBoots), 1, 1, 20),


            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemPlatinumsword), 1, 1, 30),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemBlacksteelsword), 1, 1, 70),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemAstralSilversword), 1, 1, 70),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemCarmotsword), 1, 1, 70),

            new WeightedRandomChestContent(new ItemStack(ExampleMod.platinumBow), 1, 1, 50),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.blackSteelBow), 1, 1, 50),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.astralSilverBow), 1, 1, 50),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.carmotBow), 1, 1, 50),

            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemPlatinumbigsword), 1, 1, 400),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemSteelbigsword), 1, 1, 400),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemAstralSilverbigsword), 1, 1, 400),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemCarmotbigsword), 1, 1, 400),

            new WeightedRandomChestContent(new ItemStack(ExampleMod.platinumDaggar), 1, 1, 400),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.steelDaggar), 1, 1, 400),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.astralSilverDaggar), 1, 1, 400),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.carmotDaggar), 1, 1, 400),

            new WeightedRandomChestContent(new ItemStack(ExampleMod.shieldPlatinum), 1, 1, 400),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.shieldBlacksteel), 1, 1, 400),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.shieldAstralsilver), 1, 1, 400),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.shieldCarmot), 1, 1, 400),


            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","advanced_wand")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","advanced_fire_wand")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","advanced_ice_wand")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","advanced_lightning_wand")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","advanced_necromancy_wand")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","advanced_earth_wand")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","advanced_sorcery_wand")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","advanced_healing_wand")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","firebomb")),1,1,400),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","poison_bomb")),1,1,400),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","smoke_bomb")),1,1,200),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("weaponmod","dynamite")),1,1,400),


            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_hat")),1,1,20),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_robe")),1,1,20),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_leggings")),1,1,20),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_boots")),1,1,20),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_hat_fire")),1,1,20),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_robe_fire")),1,1,20),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_leggings_fire")),1,1,20),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_boots_fire")),1,1,20),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_hat_ice")),1,1,20),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_robe_ice")),1,1,20),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_leggings_ice")),1,1,20),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_boots_ice")),1,1,20),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_hat_lightning")),1,1,20),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_robe_lightning")),1,1,20),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_leggings_lightning")),1,1,20),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_boots_lightning")),1,1,20),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_hat_necromancy")),1,1,20),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_robe_necromancy")),1,1,20),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_leggings_necromancy")),1,1,20),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_boots_necromancy")),1,1,20),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_hat_earth")),1,1,20),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_robe_earth")),1,1,20),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_leggings_earth")),1,1,20),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_boots_earth")),1,1,20),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_hat_sorcery")),1,1,20),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_robe_sorcery")),1,1,20),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_leggings_sorcery")),1,1,20),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_boots_sorcery")),1,1,20),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_hat_healing")),1,1,20),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_robe_healing")),1,1,20),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_leggings_healing")),1,1,20),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_boots_healing")),1,1,20),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","twinkleStaff")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","fireStaff")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","zapStaff")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","iceStaff")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","tomeExit")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","tomeRayFire")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","tomeScythewind")),1,1,70),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","blacksteel_gloves")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","blacksteel_pendant")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","blacksteel_ring")),1,1,70),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","carmot_gloves")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","carmot_pendant")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","carmot_ring")),1,1,70),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","deepiron_gloves")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","deepiron_pendant")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","deepiron_ring")),1,1,70),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","astralsilver_gloves")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","astralsilver_pendant")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","astralsilver_ring")),1,1,70),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","platinum_gloves")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","platinum_pendant")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","platinum_ring")),1,1,70),


            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("arcticmobs","icefirescepter")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("arcticmobs","frostwebscepter")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("arcticmobs","blizzardscepter")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("arcticmobs","frostboltscepter")),1,1,70),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("desertmobs","scythescepter")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("desertmobs","mudshotscepter")),1,1,70),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("forestmobs","lifedrainscepter")),1,1,70),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("freshwatermobs","aquapulsescepter")),1,1,70),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junglemobs","poopscepter")),1,1,70),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("mountainmobs","boulderblastscepter")),1,1,70),


            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","battleaxe.platinum")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","boomerang.platinum")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","flail.platinum")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","halberd.platinum")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","katana.platinum")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","knife.platinum")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","spear.platinum")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","warhammer.platinum")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","battleaxe.carmot")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","boomerang.carmot")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","flail.carmot")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","halberd.carmot")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","katana.carmot")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","knife.carmot")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","spear.carmot")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","warhammer.carmot")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","battleaxe.astralsilver")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","boomerang.astralsilver")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","flail.astralsilver")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","halberd.astralsilver")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","katana.astralsilver")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","knife.astralsilver")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","spear.astralsilver")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","warhammer.astralsilver")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","battleaxe.deepiron")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","boomerang.deepiron")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","flail.deepiron")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","halberd.deepiron")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","katana.deepiron")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","knife.deepiron")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","spear.deepiron")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","warhammer.deepiron")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","battleaxe.blacksteel")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","boomerang.blacksteel")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","flail.blacksteel")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","halberd.blacksteel")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","katana.blacksteel")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","knife.blacksteel")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","spear.blacksteel")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","warhammer.blacksteel")),1,1,70),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","daggerAstralSilver")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","daggerCarmot")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","daggerPlatinum")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","daggerDeepIron")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","daggerBlacksteel")),1,1,70),


    };

    private static final WeightedRandomChestContent[] CHESTS_LOOT_3 = {


            new WeightedRandomChestContent(vanPot(1,  3600, 0, false, false), 1, 1, 10), // Speed
            new WeightedRandomChestContent(vanPot(3,  3600, 0, false, false), 1, 1, 1), // Haste
            new WeightedRandomChestContent(vanPot(5,  3600, 0, false, false), 1, 1, 10), // Strength
            new WeightedRandomChestContent(vanPot(6,  1,    0, false, false), 1, 1, 10), // Instant Health
            new WeightedRandomChestContent(vanPot(8,  3600, 0, false, false), 1, 1, 1), // Jump Boost
            new WeightedRandomChestContent(vanPot(10, 3600, 0, false, false), 1, 1, 10), // Regeneration
            new WeightedRandomChestContent(vanPot(11, 3600, 0, false, false), 1, 1, 10), // Resistance
            new WeightedRandomChestContent(vanPot(12, 3600, 0, false, false), 1, 1, 10), // Fire Resistance
            new WeightedRandomChestContent(vanPot(13, 3600, 0, false, false), 1, 1, 1), // Water Breathing
            new WeightedRandomChestContent(vanPot(14, 3600, 0, false, false), 1, 1, 1), // Invisibility
            new WeightedRandomChestContent(vanPot(16, 3600, 0, false, false), 1, 1, 1), // Night Vision
            new WeightedRandomChestContent(vanPot(21, 3600, 0, false, false), 1, 1, 10), // Health Boost
            new WeightedRandomChestContent(vanPot(22, 3600, 0, false, false), 1, 1, 10), // Absorption

// Negative (Splash)
            new WeightedRandomChestContent(vanPot(2,  3600, 0, false, true), 1, 1, 1), // Slowness
            new WeightedRandomChestContent(vanPot(4,  3600, 0, false, true), 1, 1, 1), // Mining Fatigue
            new WeightedRandomChestContent(vanPot(7,  1,    0, false, true), 1, 1, 1), // Instant Damage
            new WeightedRandomChestContent(vanPot(9,  3600, 0, false, true), 1, 1, 1), // Nausea
            new WeightedRandomChestContent(vanPot(15, 3600, 0, false, true), 1, 1, 1), // Blindness
            new WeightedRandomChestContent(vanPot(17, 3600, 0, false, true), 1, 1, 1), // Hunger
            new WeightedRandomChestContent(vanPot(18, 3600, 0, false, true), 1, 1, 1), // Weakness
            new WeightedRandomChestContent(vanPot(19, 3600, 0, false, true), 1, 1, 1), // Poison
            new WeightedRandomChestContent(vanPot(20, 3600, 0, false, true), 1, 1, 1), // Wither


            new WeightedRandomChestContent(cusPot(115, 1200, 0, false, false), 1, 1, 1), // Antidote
            new WeightedRandomChestContent(cusPot(116, 1200, 0, false, false), 1, 1, 10), // Archery
            new WeightedRandomChestContent(cusPot(117, 1200, 0, false, false), 1, 1, 1), // Bless
            new WeightedRandomChestContent(cusPot(118, 1, 0, false, true), 1, 1, 1), // Burst
            new WeightedRandomChestContent(cusPot(120, 1200, 0, false, false), 1, 1, 1), // Climb
            new WeightedRandomChestContent(cusPot(121, 1, 0, false, false), 1, 1, 10), // Cure

            new WeightedRandomChestContent(cusPot(183, 600, 0, false, true), 1, 1, 1), // Perplexity
            new WeightedRandomChestContent(cusPot(188, 1200, 0, false, true), 1, 1, 1), // Rust
            new WeightedRandomChestContent(cusPot(196, 1200, 0, false, true), 1, 1, 1), // Vulnerability
            new WeightedRandomChestContent(cusPot(177, 1, 0, false, true), 1, 1, 1), // Inversion
            new WeightedRandomChestContent(cusPot(197, 1200, 0, false, true), 1, 1, 1), // Weight
            new WeightedRandomChestContent(cusPot(174, 1200, 0, false, true), 1, 1, 1), // Dispel
            new WeightedRandomChestContent(cusPot(178, 1200, 0, false, true), 1, 1, 1), // Fumbling
            new WeightedRandomChestContent(cusPot(191, 1200, 0, false, true), 1, 1, 1), // Gyration
            new WeightedRandomChestContent(cusPot(169, 1200, 0, false, true), 1, 1, 1), // Cursing
            new WeightedRandomChestContent(cusPot(172, 1200, 0, false, true), 1, 1, 1), // Drown

            new WeightedRandomChestContent(cusPot(175, 1200, 0, false, true),  1, 1, 1), // Fire (Splash)
            new WeightedRandomChestContent(cusPot(179, 1, 0, false, true),  1, 1, 1), // Launch (Splash)
            new WeightedRandomChestContent(cusPot(180, 1200, 0, false, true), 1, 1, 1), // Levitate
            new WeightedRandomChestContent(cusPot(181, 1, 0, false, true),  1, 1, 1), // Lightning (Splash)
            new WeightedRandomChestContent(cusPot(182, 1200, 0, false, true),  1, 1, 1), // Love (Splash)
            new WeightedRandomChestContent(cusPot(184, 1200, 0, false, false), 1, 1, 1), // Purity
            new WeightedRandomChestContent(cusPot(185, 1200, 0, false, false), 1, 1, 1), // Recoil
            new WeightedRandomChestContent(cusPot(186, 1200, 0, false, false), 1, 1, 1), // Repair
            new WeightedRandomChestContent(cusPot(187, 1200, 0, false, false), 1, 1, 1), // Revival
            new WeightedRandomChestContent(cusPot(189, 1200, 0, false, false), 1, 1, 1), // Slowfall
            new WeightedRandomChestContent(cusPot(190, 1200, 0, false, false), 1, 1, 1), // Solid Core
            new WeightedRandomChestContent(cusPot(192, 1200, 0, false, false), 1, 1, 1), // Step Up
            new WeightedRandomChestContent(cusPot(193, 1, 0, false, false), 1, 1, 1), // Teleport
            new WeightedRandomChestContent(cusPot(194, 2, 0, false, false), 1, 1, 10), // Teleport Spawn
            new WeightedRandomChestContent(cusPot(195, 1, 0, false, false), 1, 1, 10), // Teleport Surface


            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("grapplemod","grapplinghook")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("grapplemod","hookshot")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("BiomesOPlenty","scytheDiamond")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("BiomesOPlenty","scytheIron")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("BiomesOPlenty","wadingBoots")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("BiomesOPlenty","flippers")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("chisel","diamondChisel")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("chisel","obsidianChisel")),1,1,1),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","reedPipes")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","spottingScope")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","tuningFork")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("HardcoreEnderExpansion","knowledge_note")),1,3,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("HardcoreEnderExpansion","adventurers_diary")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("betterbuilderswands","wandDiamond")),1,1,1),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("Aquaculture","item.DiamondFishingRod")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("aquaticabyss","item.goggles")),1,1,1),

            new WeightedRandomChestContent(pot(115), 1, 1, 1), // Antidote
            new WeightedRandomChestContent(pot(116), 1, 1, 1), // Archery
            new WeightedRandomChestContent(pot(117), 1, 1, 1), // Bless
            new WeightedRandomChestContent(pot(118), 1, 1, 1), // Burst
            new WeightedRandomChestContent(pot(119), 1, 1, 1), // Chance
            new WeightedRandomChestContent(pot(120), 1, 1, 1), // Climb
            new WeightedRandomChestContent(pot(121), 1, 1, 1), // Cure




            new WeightedRandomChestContent(new ItemStack(Items.saddle), 1, 1, 15),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemOrichalcum), 1, 3, 10),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemOureclase), 1, 3, 5),
            new WeightedRandomChestContent(new ItemStack(Items.gold_ingot), 1, 1, 10),
            new WeightedRandomChestContent(new ItemStack(Items.gunpowder), 1, 3, 80),
            new WeightedRandomChestContent(new ItemStack(Items.leather), 1, 5, 80),
            new WeightedRandomChestContent(new ItemStack(Items.coal), 1, 8, 30),
            new WeightedRandomChestContent(new ItemStack(Items.arrow), 1, 16, 80),
            new WeightedRandomChestContent(new ItemStack(Items.dye, 1, 3), 2, 2, 20),
            new WeightedRandomChestContent(new ItemStack(Items.cookie), 1, 3, 30),
            new WeightedRandomChestContent(new ItemStack(Items.lead), 1, 1, 15),
            new WeightedRandomChestContent(new ItemStack(Items.name_tag), 1, 1, 5),
            new WeightedRandomChestContent(new ItemStack(Items.map), 1, 1, 10),
            new WeightedRandomChestContent(new ItemStack(Items.emerald), 1, 1, 20),
    };
    private static final WeightedRandomChestContent[] FOOD_LOOT_3 = {
            new WeightedRandomChestContent(new ItemStack(Items.apple), 1, 5, 10),
            new WeightedRandomChestContent(new ItemStack(Items.bread), 1, 5, 80),
            new WeightedRandomChestContent(new ItemStack(Items.porkchop), 1, 5, 70),
            new WeightedRandomChestContent(new ItemStack(Items.cookie), 1, 8, 20),
            new WeightedRandomChestContent(new ItemStack(Items.melon), 1, 6, 50),
            new WeightedRandomChestContent(new ItemStack(Items.beef), 1, 8, 70),
            new WeightedRandomChestContent(new ItemStack(Items.chicken), 1, 6, 40),
            new WeightedRandomChestContent(new ItemStack(Items.carrot), 1, 3, 30),
            new WeightedRandomChestContent(new ItemStack(Items.potato), 1, 3, 30),
            new WeightedRandomChestContent(new ItemStack(Items.poisonous_potato), 1, 1, 10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wildmobsmod","chevon")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wildmobsmod","cooked_chevon")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wildmobsmod","goose")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wildmobsmod","cooked_goose")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wildmobsmod","bison_meat")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wildmobsmod","cooked_bison_meat")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wildmobsmod","venison")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wildmobsmod","cooked_venison")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wildmobsmod","mouse")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wildmobsmod","cooked_mouse")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("MoCreatures","ratraw")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("MoCreatures","ratcooked")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("MoCreatures","turkeyraw")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("MoCreatures","turkeycooked")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("MoCreatures","ostrichraw")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("MoCreatures","ostrichcooked")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("MoCreatures","ostrichcooked")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("harvestcraft","delightedmealItem")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("harvestcraft","footlongItem")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("harvestcraft","extremechiliItem ")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("harvestcraft","bbqpulledporkItem")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("harvestcraft","meatfeastpizzaItem")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("harvestcraft","porklomeinItem")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("harvestcraft","chickengumboItem")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("harvestcraft","sundayroastItem")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("etfuturm","mutton_raw")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("etfuturm","mutton_cooked")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("etfuturm","rabbit_raw")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("etfuturm","rabbit_cooked")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("etfuturm","beetroot")),1,5,10),
    };

    private static final WeightedRandomChestContent[] ORE_LOOT_3 = {
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","magic_crystal")),1,5,70),
            new WeightedRandomChestContent(new ItemStack(Items.diamond), 1, 5, 100),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemOureclase), 1, 5, 40),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemOrichalcum), 1, 3, 10),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemCelenegil), 1, 3, 10),
            new WeightedRandomChestContent(new ItemStack(Items.coal), 1, 8, 80),
            new WeightedRandomChestContent(new ItemStack(Items.flint), 1, 6, 60),
            new WeightedRandomChestContent(new ItemStack(Items.redstone), 1, 8, 50),
            new WeightedRandomChestContent(new ItemStack(Items.stick), 1, 6, 40),
            new WeightedRandomChestContent(new ItemStack(Items.emerald), 1, 3, 20),
    };
    private static final WeightedRandomChestContent[] TREASURE_LOOT_3 = {
            new WeightedRandomChestContent(new ItemStack(Items.ender_pearl), 1, 5, 30),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemCelenegil), 1, 4, 30),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemOrichalcum), 1, 4, 30),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemOureclase), 1, 4, 30),
            new WeightedRandomChestContent(new ItemStack(Items.emerald), 1, 4, 30),
            new WeightedRandomChestContent(new ItemStack(Items.golden_apple), 1, 3, 10),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","magicBoomerang")),1,1,20),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","magicRing"),1,0),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","magicRing"),1,1),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","magicRing"),1,2),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","magicRing"),1,3),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","magicRing"),1,4),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","magicRing"),1,7),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","magicRing"),1,8),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","magicRing"),1,9),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","magicRing"),1,10),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","magicRing"),1,6),1,1,30),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","magicRing"),1,11),1,1,30),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","magicRing"),1,5),1,1,40),


            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("weaponcaseloot","item.weaponcase"),1,0),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("weaponcaseloot","item.weaponcase"),1,1),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("weaponcaseloot","item.weaponcase"),1,2),1,1,7),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("MutantCreatures","item.chemicalX"),1,0),1,1,50),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("etfuturum","otherside_record"),1,0),1,1,2),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("BiomesOPlenty","record_corruption"),1,0),1,1,2),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("BiomesOPlenty","record_wanderer"),1,0),1,1,2),
            new WeightedRandomChestContent(new ItemStack(Items.record_11), 1, 3, 2),
            new WeightedRandomChestContent(new ItemStack(Items.record_13), 1, 3, 2),
            new WeightedRandomChestContent(new ItemStack(Items.record_blocks), 1, 3, 2),
            new WeightedRandomChestContent(new ItemStack(Items.record_cat), 1, 3, 2),
            new WeightedRandomChestContent(new ItemStack(Items.record_chirp), 1, 3, 2),
            new WeightedRandomChestContent(new ItemStack(Items.record_far), 1, 3, 2),
            new WeightedRandomChestContent(new ItemStack(Items.record_mall), 1, 3, 2),
            new WeightedRandomChestContent(new ItemStack(Items.record_mellohi), 1, 3, 2),
            new WeightedRandomChestContent(new ItemStack(Items.record_stal), 1, 3, 2),
            new WeightedRandomChestContent(new ItemStack(Items.record_strad), 1, 3, 2),
            new WeightedRandomChestContent(new ItemStack(Items.record_wait), 1, 3, 2),
            new WeightedRandomChestContent(new ItemStack(Items.record_ward), 1, 3, 2),


           // new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("OpenBlocks","hangglider")),1,1,30),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","storage_upgrade")),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","siphon_upgrade")),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","condenser_upgrade")),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","range_upgrade")),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","duration_upgrade")),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","cooldown_upgrade")),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","blast_upgrade")),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","attunement_upgrade")),1,1,7),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("xprings","item.xpr2")),1,1,5),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("xprings","item.xpr5")),1,1,5),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("xprings","item.xpr12")),1,1,5),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("baublelicious","ItemBeltStepAssist")),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("baublelicious","ItemBeltWaterWalking")),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("baublelicious","ItemBeltNecklaceDiving")),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("baublelicious","ItemSpeedBelt")),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("baublelicious","ItemFallingBelt")),1,1,7),

            new WeightedRandomChestContent(new ItemStack(ExampleMod.crossNecklace),1,1,120),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.luckyHorshoe),1,1,120),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.bezoar),1,1,120),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.vitamins),1,1,120),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.forbiddenFruit),1,1,120),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.obsidianSkull),1,1,120),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","ringOverclocking")),1,1,60),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","itemBezoar")),1,1,60),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","cloudInABottle")),1,1,20),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","gravityBelt")),1,1,15),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","sunglasses")),1,1,15),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","balloon")),1,1,20),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","flamePendant")),1,1,15),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","BattleCape")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","BowCape")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","BzombieCape")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","DiamondSwordCape")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","DiamondPickCape")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","EmeraldCape")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","DungeonsCape")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","GappleCape")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","GoldPickCape")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","OverworldCape")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","PotionCape")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","SkullCape")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","1UpCape")),1,1,6),
    };
    private static final WeightedRandomChestContent[] WEAPON_LOOT_3 = {
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemOureclaseHelmet), 1, 1, 20),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemOureclaseChestplate), 1, 1, 10),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemOureclaseLeggings), 1, 1, 10),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemOureclaseBoots), 1, 1, 20),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemOrichalcumHelmet), 1, 1, 20),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemOrichalcumChestplate), 1, 1, 10),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemOrichalcumLeggings), 1, 1, 10),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemOrichalcumBoots), 1, 1, 20),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemCelenegilHelmet), 1, 1, 20),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemCelenegilChestplate), 1, 1, 10),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemCelenegilLeggings), 1, 1, 10),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemCelenegilBoots), 1, 1, 20),
            new WeightedRandomChestContent(new ItemStack(Items.diamond_helmet), 1, 1, 20),
            new WeightedRandomChestContent(new ItemStack(Items.diamond_chestplate), 1, 1, 10),
            new WeightedRandomChestContent(new ItemStack(Items.diamond_leggings), 1, 1, 10),
            new WeightedRandomChestContent(new ItemStack(Items.diamond_boots), 1, 1, 20),


            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemOureclasesword), 1, 1, 30),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemOrichalcumsword), 1, 1, 70),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemCelenegilsword), 1, 1, 70),
            new WeightedRandomChestContent(new ItemStack(Items.diamond_sword), 1, 1, 70),


            new WeightedRandomChestContent(new ItemStack(ExampleMod.oureclaseBow), 1, 1, 50),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.orichalcumBow), 1, 1, 50),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.celenegilBow), 1, 1, 50),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("MoreBows","DiamondBow")), 1, 1, 50),

            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemOureclasebigsword), 1, 1, 400),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemOrichalcumbigsword), 1, 1, 400),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemCelenegilbigsword), 1, 1, 400),
            new WeightedRandomChestContent(new ItemStack(ChocolateQuest.diamondBigsword), 1, 1, 400),

            new WeightedRandomChestContent(new ItemStack(ExampleMod.oureclaseDaggar), 1, 1, 400),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.orichalcumDaggar), 1, 1, 400),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.celenegilDaggar), 1, 1, 400),
            new WeightedRandomChestContent(new ItemStack(ChocolateQuest.diamondDagger), 1, 1, 400),

            new WeightedRandomChestContent(new ItemStack(ExampleMod.shieldOureclase), 1, 1, 400),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.shieldOrichalcum), 1, 1, 400),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.shieldCelenegil), 1, 1, 400),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("battlegear2","shield.diamond")), 1, 1, 400),


            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","master_wand")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","master_fire_wand")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","master_ice_wand")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","master_lightning_wand")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","master_necromancy_wand")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","master_earth_wand")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","master_sorcery_wand")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","master_healing_wand")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","firebomb")),1,1,400),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","poison_bomb")),1,1,400),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","smoke_bomb")),1,1,200),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("weaponmod","dynamite")),1,1,400),


            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_hat")),1,1,20),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_robe")),1,1,20),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_leggings")),1,1,20),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_boots")),1,1,20),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_hat_fire")),1,1,20),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_robe_fire")),1,1,20),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_leggings_fire")),1,1,20),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_boots_fire")),1,1,20),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_hat_ice")),1,1,20),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_robe_ice")),1,1,20),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_leggings_ice")),1,1,20),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_boots_ice")),1,1,20),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_hat_lightning")),1,1,20),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_robe_lightning")),1,1,20),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_leggings_lightning")),1,1,20),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_boots_lightning")),1,1,20),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_hat_necromancy")),1,1,20),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_robe_necromancy")),1,1,20),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_leggings_necromancy")),1,1,20),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_boots_necromancy")),1,1,20),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_hat_earth")),1,1,20),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_robe_earth")),1,1,20),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_leggings_earth")),1,1,20),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_boots_earth")),1,1,20),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_hat_sorcery")),1,1,20),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_robe_sorcery")),1,1,20),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_leggings_sorcery")),1,1,20),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_boots_sorcery")),1,1,20),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_hat_healing")),1,1,20),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_robe_healing")),1,1,20),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_leggings_healing")),1,1,20),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_boots_healing")),1,1,20),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","twinkleStaff")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","fireStaff")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","zapStaff")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","iceStaff")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","tomeExit")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","tomeRayFire")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","tomeScythewind")),1,1,70),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","oureclase_gloves")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","oureclase_pendant")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","oureclase_ring")),1,1,70),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","orichalcum_gloves")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","orichalcum_pendant")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","orichalcum_ring")),1,1,70),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","celenegil_gloves")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","celenegil_pendant")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","celenegil_ring")),1,1,70),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("aether_legacy","diamond_gloves")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("aether_legacy","diamond_pendant")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("aether_legacy","diamond_ring")),1,1,70),
            

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("arcticmobs","icefirescepter")),1,1,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("arcticmobs","frostwebscepter")),1,1,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("arcticmobs","blizzardscepter")),1,1,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("arcticmobs","frostboltscepter")),1,1,10),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("desertmobs","scythescepter")),1,1,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("desertmobs","mudshotscepter")),1,1,10),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("forestmobs","lifedrainscepter")),1,1,10),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("freshwatermobs","aquapulsescepter")),1,1,10),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junglemobs","poopscepter")),1,1,10),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("mountainmobs","boulderblastscepter")),1,1,10),


            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","battleaxe.oureclase")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","boomerang.oureclase")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","flail.oureclase")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","halberd.oureclase")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","katana.oureclase")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","knife.oureclase")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","spear.oureclase")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","warhammer.oureclase")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","battleaxe.orichalcum")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","boomerang.orichalcum")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","flail.orichalcum")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","halberd.orichalcum")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","katana.orichalcum")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","knife.orichalcum")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","spear.orichalcum")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","warhammer.orichalcum")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","battleaxe.celenegil")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","boomerang.celenegil")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","flail.celenegil")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","halberd.celenegil")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","katana.celenegil")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","knife.celenegil")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","spear.celenegil")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","warhammer.celenegil")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("weaponmod","battleaxe.diamond")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("weaponmod","boomerang.diamond")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("weaponmod","flail.diamond")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("weaponmod","halberd.diamond")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("weaponmod","katana.diamond")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("weaponmod","knife.diamond")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("weaponmod","spear.diamond")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("weaponmod","warhammer.diamond")),1,1,70),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","daggerOureclase")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","daggerOrichalcum")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","daggerCelenegil")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(ChocolateQuest.diamondDagger),1,1,70),
    };
    private static final WeightedRandomChestContent[] CHESTS_LOOT_4 = {


            new WeightedRandomChestContent(vanPot(1,  3600, 0, false, false), 1, 1, 10), // Speed
            new WeightedRandomChestContent(vanPot(3,  3600, 0, false, false), 1, 1, 1), // Haste
            new WeightedRandomChestContent(vanPot(5,  3600, 0, false, false), 1, 1, 10), // Strength
            new WeightedRandomChestContent(vanPot(6,  1,    0, false, false), 1, 1, 10), // Instant Health
            new WeightedRandomChestContent(vanPot(8,  3600, 0, false, false), 1, 1, 1), // Jump Boost
            new WeightedRandomChestContent(vanPot(10, 3600, 0, false, false), 1, 1, 10), // Regeneration
            new WeightedRandomChestContent(vanPot(11, 3600, 0, false, false), 1, 1, 10), // Resistance
            new WeightedRandomChestContent(vanPot(12, 3600, 0, false, false), 1, 1, 10), // Fire Resistance
            new WeightedRandomChestContent(vanPot(13, 3600, 0, false, false), 1, 1, 1), // Water Breathing
            new WeightedRandomChestContent(vanPot(14, 3600, 0, false, false), 1, 1, 1), // Invisibility
            new WeightedRandomChestContent(vanPot(16, 3600, 0, false, false), 1, 1, 1), // Night Vision
            new WeightedRandomChestContent(vanPot(21, 3600, 0, false, false), 1, 1, 10), // Health Boost
            new WeightedRandomChestContent(vanPot(22, 3600, 0, false, false), 1, 1, 10), // Absorption

// Negative (Splash)
            new WeightedRandomChestContent(vanPot(2,  3600, 0, false, true), 1, 1, 1), // Slowness
            new WeightedRandomChestContent(vanPot(4,  3600, 0, false, true), 1, 1, 1), // Mining Fatigue
            new WeightedRandomChestContent(vanPot(7,  1,    0, false, true), 1, 1, 1), // Instant Damage
            new WeightedRandomChestContent(vanPot(9,  3600, 0, false, true), 1, 1, 1), // Nausea
            new WeightedRandomChestContent(vanPot(15, 3600, 0, false, true), 1, 1, 1), // Blindness
            new WeightedRandomChestContent(vanPot(17, 3600, 0, false, true), 1, 1, 1), // Hunger
            new WeightedRandomChestContent(vanPot(18, 3600, 0, false, true), 1, 1, 1), // Weakness
            new WeightedRandomChestContent(vanPot(19, 3600, 0, false, true), 1, 1, 1), // Poison
            new WeightedRandomChestContent(vanPot(20, 3600, 0, false, true), 1, 1, 1), // Wither


            new WeightedRandomChestContent(cusPot(115, 1200, 0, false, false), 1, 1, 1), // Antidote
            new WeightedRandomChestContent(cusPot(116, 1200, 0, false, false), 1, 1, 10), // Archery
            new WeightedRandomChestContent(cusPot(117, 1200, 0, false, false), 1, 1, 1), // Bless
            new WeightedRandomChestContent(cusPot(118, 1, 0, false, true), 1, 1, 1), // Burst
            new WeightedRandomChestContent(cusPot(120, 1200, 0, false, false), 1, 1, 1), // Climb
            new WeightedRandomChestContent(cusPot(121, 1, 0, false, false), 1, 1, 10), // Cure

            new WeightedRandomChestContent(cusPot(183, 600, 0, false, true), 1, 1, 1), // Perplexity
            new WeightedRandomChestContent(cusPot(188, 1200, 0, false, true), 1, 1, 1), // Rust
            new WeightedRandomChestContent(cusPot(196, 1200, 0, false, true), 1, 1, 1), // Vulnerability
            new WeightedRandomChestContent(cusPot(177, 1, 0, false, true), 1, 1, 1), // Inversion
            new WeightedRandomChestContent(cusPot(197, 1200, 0, false, true), 1, 1, 1), // Weight
            new WeightedRandomChestContent(cusPot(174, 1200, 0, false, true), 1, 1, 1), // Dispel
            new WeightedRandomChestContent(cusPot(178, 1200, 0, false, true), 1, 1, 1), // Fumbling
            new WeightedRandomChestContent(cusPot(191, 1200, 0, false, true), 1, 1, 1), // Gyration
            new WeightedRandomChestContent(cusPot(169, 1200, 0, false, true), 1, 1, 1), // Cursing
            new WeightedRandomChestContent(cusPot(172, 1200, 0, false, true), 1, 1, 1), // Drown

            new WeightedRandomChestContent(cusPot(175, 1200, 0, false, true),  1, 1, 1), // Fire (Splash)
            new WeightedRandomChestContent(cusPot(179, 1, 0, false, true),  1, 1, 1), // Launch (Splash)
            new WeightedRandomChestContent(cusPot(180, 1200, 0, false, true), 1, 1, 1), // Levitate
            new WeightedRandomChestContent(cusPot(181, 1, 0, false, true),  1, 1, 1), // Lightning (Splash)
            new WeightedRandomChestContent(cusPot(182, 1200, 0, false, true),  1, 1, 1), // Love (Splash)
            new WeightedRandomChestContent(cusPot(184, 1200, 0, false, false), 1, 1, 1), // Purity
            new WeightedRandomChestContent(cusPot(185, 1200, 0, false, false), 1, 1, 1), // Recoil
            new WeightedRandomChestContent(cusPot(186, 1200, 0, false, false), 1, 1, 1), // Repair
            new WeightedRandomChestContent(cusPot(187, 1200, 0, false, false), 1, 1, 1), // Revival
            new WeightedRandomChestContent(cusPot(189, 1200, 0, false, false), 1, 1, 1), // Slowfall
            new WeightedRandomChestContent(cusPot(190, 1200, 0, false, false), 1, 1, 1), // Solid Core
            new WeightedRandomChestContent(cusPot(192, 1200, 0, false, false), 1, 1, 1), // Step Up
            new WeightedRandomChestContent(cusPot(193, 1, 0, false, false), 1, 1, 1), // Teleport
           new WeightedRandomChestContent(cusPot(194, 2, 0, false, false), 1, 1, 10), // Teleport Spawn
            new WeightedRandomChestContent(cusPot(195, 1, 0, false, false), 1, 1, 10), // Teleport Surface


            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("grapplemod","grapplinghook")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("grapplemod","hookshot")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("grapplemod","magnetBow")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("BiomesOPlenty","scytheDiamond")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("BiomesOPlenty","wadingBoots")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("BiomesOPlenty","flippers")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("chisel","diamondChisel")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("chisel","obsidianChisel")),1,1,1),

            new WeightedRandomChestContent(pot(115), 1, 1, 1), // Antidote
            new WeightedRandomChestContent(pot(116), 1, 1, 1), // Archery
            new WeightedRandomChestContent(pot(117), 1, 1, 1), // Bless
            new WeightedRandomChestContent(pot(118), 1, 1, 1), // Burst
            new WeightedRandomChestContent(pot(119), 1, 1, 1), // Chance
            new WeightedRandomChestContent(pot(120), 1, 1, 1), // Climb
            new WeightedRandomChestContent(pot(121), 1, 1, 1), // Cure




            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","reedPipes")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","spottingScope")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","tuningFork")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("HardcoreEnderExpansion","knowledge_note")),1,3,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("HardcoreEnderExpansion","adventurers_diary")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("betterbuilderswands","wandDiamond")),1,1,1),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("Aquaculture","item.DiamondFishingRod")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("aquaticabyss","item.goggles")),1,1,1),


            new WeightedRandomChestContent(new ItemStack(Items.saddle), 1, 1, 15),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemMithril), 1, 3, 10),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemAdamantine), 1, 3, 5),
            new WeightedRandomChestContent(new ItemStack(Items.gunpowder), 1, 3, 80),
            new WeightedRandomChestContent(new ItemStack(Items.leather), 1, 5, 80),
            new WeightedRandomChestContent(new ItemStack(Items.coal), 1, 8, 30),
            new WeightedRandomChestContent(new ItemStack(Items.arrow), 1, 16, 80),
            new WeightedRandomChestContent(new ItemStack(Items.dye, 1, 3), 2, 2, 20),
            new WeightedRandomChestContent(new ItemStack(Items.cookie), 1, 3, 30),
            new WeightedRandomChestContent(new ItemStack(Items.lead), 1, 1, 15),
            new WeightedRandomChestContent(new ItemStack(Items.name_tag), 1, 1, 5),
            new WeightedRandomChestContent(new ItemStack(Items.map), 1, 1, 10),
            new WeightedRandomChestContent(new ItemStack(Items.emerald), 1, 1, 20),

    };
    private static final WeightedRandomChestContent[] FOOD_LOOT_4 = {
            new WeightedRandomChestContent(new ItemStack(Items.apple), 1, 5, 10),
            new WeightedRandomChestContent(new ItemStack(Items.bread), 1, 5, 80),
            new WeightedRandomChestContent(new ItemStack(Items.porkchop), 1, 5, 70),
            new WeightedRandomChestContent(new ItemStack(Items.cookie), 1, 8, 20),
            new WeightedRandomChestContent(new ItemStack(Items.melon), 1, 6, 50),
            new WeightedRandomChestContent(new ItemStack(Items.beef), 1, 8, 70),
            new WeightedRandomChestContent(new ItemStack(Items.chicken), 1, 6, 40),
            new WeightedRandomChestContent(new ItemStack(Items.carrot), 1, 3, 30),
            new WeightedRandomChestContent(new ItemStack(Items.potato), 1, 3, 30),
            new WeightedRandomChestContent(new ItemStack(Items.poisonous_potato), 1, 1, 10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("mountainmobs","peakskabob")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wildmobsmod","cooked_chevon")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("articmobs","palesoup")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wildmobsmod","cooked_goose")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("desertmobs","tropicalcurry")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wildmobsmod","cooked_bison_meat")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("swampmobs","mosspie")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wildmobsmod","cooked_venison")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("lycanitesmobs","explorersrisotto")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wildmobsmod","cooked_mouse")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("lycanitesmobs","battleburrito")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("MoCreatures","ratcooked")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("plainsmobs","bulwarkburger")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("MoCreatures","turkeycooked")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("forestmobs","paleosalad")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("MoCreatures","ostrichcooked")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("harvestcraft","delightedmealItem")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("harvestcraft","footlongItem")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("harvestcraft","extremechiliItem ")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("harvestcraft","bbqpulledporkItem")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("harvestcraft","meatfeastpizzaItem")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("harvestcraft","porklomeinItem")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("harvestcraft","chickengumboItem")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("harvestcraft","sundayroastItem")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("shadowmobs","bloodchili")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("etfuturm","mutton_cooked")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("freshwatermobs","lapisfishandchips")),1,5,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("etfuturm","rabbit_cooked")),1,5,10),
    };

    private static final WeightedRandomChestContent[] ORE_LOOT_4 = {
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","magic_crystal")),1,5,70),
            new WeightedRandomChestContent(new ItemStack(Items.diamond), 1, 5, 100),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemAdamantine), 1, 5, 40),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemAtlarus), 1, 3, 10),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemMithril), 1, 3, 10),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemHaderoth), 1, 3, 10),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemTartarite), 1, 3, 10),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemMithril), 1, 3, 10),
            new WeightedRandomChestContent(new ItemStack(Items.coal), 1, 8, 80),
            new WeightedRandomChestContent(new ItemStack(Items.flint), 1, 6, 60),
            new WeightedRandomChestContent(new ItemStack(Items.emerald), 1, 3, 20),
    };
    private static final WeightedRandomChestContent[] TREASURE_LOOT_4 = {
            new WeightedRandomChestContent(new ItemStack(Items.ender_pearl), 1, 5, 30),
            new WeightedRandomChestContent(new ItemStack(Items.diamond), 1, 5, 10),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemAdamantine), 1, 5, 40),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemAtlarus), 1, 3, 10),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemMithril), 1, 3, 10),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemHaderoth), 1, 3, 10),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemTartarite), 1, 3, 10),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemMithril), 1, 3, 10),
            new WeightedRandomChestContent(new ItemStack(Items.emerald), 1, 4, 30),
            new WeightedRandomChestContent(new ItemStack(Items.golden_apple), 1, 3, 10),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","magicBoomerang")),1,1,20),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","magicRing"),1,0),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","magicRing"),1,1),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","magicRing"),1,2),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","magicRing"),1,3),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","magicRing"),1,4),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","magicRing"),1,7),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","magicRing"),1,8),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","magicRing"),1,9),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","magicRing"),1,10),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","magicRing"),1,6),1,1,30),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","magicRing"),1,11),1,1,30),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","magicRing"),1,5),1,1,40),


            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("weaponcaseloot","item.weaponcase"),1,0),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("weaponcaseloot","item.weaponcase"),1,1),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("weaponcaseloot","item.weaponcase"),1,2),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("weaponcaseloot","item.weaponcase"),1,3),1,1,70),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("MutantCreatures","item.chemicalX"),1,0),1,1,50),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("etfuturum","otherside_record"),1,0),1,1,2),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("BiomesOPlenty","record_corruption"),1,0),1,1,2),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("BiomesOPlenty","record_wanderer"),1,0),1,1,2),
            new WeightedRandomChestContent(new ItemStack(Items.record_11), 1, 3, 2),
            new WeightedRandomChestContent(new ItemStack(Items.record_13), 1, 3, 2),
            new WeightedRandomChestContent(new ItemStack(Items.record_blocks), 1, 3, 2),
            new WeightedRandomChestContent(new ItemStack(Items.record_cat), 1, 3, 2),
            new WeightedRandomChestContent(new ItemStack(Items.record_chirp), 1, 3, 2),
            new WeightedRandomChestContent(new ItemStack(Items.record_far), 1, 3, 2),
            new WeightedRandomChestContent(new ItemStack(Items.record_mall), 1, 3, 2),
            new WeightedRandomChestContent(new ItemStack(Items.record_mellohi), 1, 3, 2),
            new WeightedRandomChestContent(new ItemStack(Items.record_stal), 1, 3, 2),
            new WeightedRandomChestContent(new ItemStack(Items.record_strad), 1, 3, 2),
            new WeightedRandomChestContent(new ItemStack(Items.record_wait), 1, 3, 2),
            new WeightedRandomChestContent(new ItemStack(Items.record_ward), 1, 3, 2),


            // new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("OpenBlocks","hangglider")),1,1,30),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","storage_upgrade")),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","siphon_upgrade")),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","condenser_upgrade")),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","range_upgrade")),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","duration_upgrade")),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","cooldown_upgrade")),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","blast_upgrade")),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","attunement_upgrade")),1,1,7),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("xprings","item.xpr2")),1,1,5),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("xprings","item.xpr5")),1,1,5),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("xprings","item.xpr12")),1,1,5),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("baublelicious","ItemBeltStepAssist")),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("baublelicious","ItemBeltWaterWalking")),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("baublelicious","ItemBeltNecklaceDiving")),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("baublelicious","ItemSpeedBelt")),1,1,7),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("baublelicious","ItemFallingBelt")),1,1,7),

            new WeightedRandomChestContent(new ItemStack(ExampleMod.crossNecklace),1,1,80),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.luckyHorshoe),1,1,120),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.bezoar),1,1,80),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.vitamins),1,1,80),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.forbiddenFruit),1,1,80),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.obsidianSkull),1,1,80),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","ringOverclocking")),1,1,60),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","itemBezoar")),1,1,60),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","cloudInABottle")),1,1,20),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","gravityBelt")),1,1,15),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","sunglasses")),1,1,15),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","balloon")),1,1,20),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","flamePendant")),1,1,15),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","BattleCape")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","BowCape")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","BzombieCape")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","DiamondSwordCape")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","DiamondPickCape")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","EmeraldCape")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","DungeonsCape")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","GappleCape")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","GoldPickCape")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","OverworldCape")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","PotionCape")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","SkullCape")),1,1,1),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","1UpCape")),1,1,6),
    };
    private static final WeightedRandomChestContent[] WEAPON_LOOT_4 = {
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemMithrilHelmet), 1, 1, 20),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemMithrilChestplate), 1, 1, 10),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemMithrilLeggings), 1, 1, 10),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemMithrilBoots), 1, 1, 20),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemAtlarusHelmet), 1, 1, 20),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemAtlarusChestplate), 1, 1, 10),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemAtlarusLeggings), 1, 1, 10),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemAtlarusBoots), 1, 1, 20),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemAdamantineHelmet), 1, 1, 20),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemAdamantineChestplate), 1, 1, 10),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemAdamantineLeggings), 1, 1, 10),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemAdamantineBoots), 1, 1, 20),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemHaderothHelmet), 1, 1, 20),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemHaderothChestplate), 1, 1, 10),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemHaderothLeggings), 1, 1, 10),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemHaderothBoots), 1, 1, 20),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemTartariteHelmet), 1, 1, 20),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemTartariteChestplate), 1, 1, 10),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemTartariteLeggings), 1, 1, 10),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemTartariteBoots), 1, 1, 20),


            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemMithrilsword), 1, 1, 30),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemAtlarussword), 1, 1, 70),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemTartaritesword), 1, 1, 70),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemHaderothsword), 1, 1, 70),

            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemMithrilBoots), 1, 1, 50),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemAtlarussword), 1, 1, 50),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemTartaritesword), 1, 1, 50),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemHaderothsword), 1, 1, 50),

            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemMithrilbigsword), 1, 1, 400),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemAtlarusbigsword), 1, 1, 400),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemTartaritebigsword), 1, 1, 400),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.itemHaderothbigsword), 1, 1, 400),

            new WeightedRandomChestContent(new ItemStack(ExampleMod.mithrilDaggar), 1, 1, 400),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.atlarusDaggar), 1, 1, 400),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.tartariteDaggar), 1, 1, 400),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.haderothDaggar), 1, 1, 400),

            new WeightedRandomChestContent(new ItemStack(ExampleMod.shieldMithril), 1, 1, 400),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.shieldAtlarus), 1, 1, 400),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.shieldTartarite), 1, 1, 400),
            new WeightedRandomChestContent(new ItemStack(ExampleMod.shieldHaderoth), 1, 1, 400),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","master_wand")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","master_fire_wand")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","master_ice_wand")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","master_lightning_wand")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","master_necromancy_wand")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","master_earth_wand")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","master_sorcery_wand")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","master_healing_wand")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","firebomb")),1,1,400),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","poison_bomb")),1,1,400),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","smoke_bomb")),1,1,200),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("weaponmod","dynamite")),1,1,400),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_hat")),1,1,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_robe")),1,1,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_leggings")),1,1,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_boots")),1,1,10),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_hat_fire")),1,1,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_robe_fire")),1,1,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_leggings_fire")),1,1,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_boots_fire")),1,1,10),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_hat_ice")),1,1,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_robe_ice")),1,1,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_leggings_ice")),1,1,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_boots_ice")),1,1,10),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_hat_lightning")),1,1,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_robe_lightning")),1,1,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_leggings_lightning")),1,1,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_boots_lightning")),1,1,10),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_hat_necromancy")),1,1,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_robe_necromancy")),1,1,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_leggings_necromancy")),1,1,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_boots_necromancy")),1,1,10),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_hat_earth")),1,1,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_robe_earth")),1,1,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_leggings_earth")),1,1,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_boots_earth")),1,1,10),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_hat_sorcery")),1,1,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_robe_sorcery")),1,1,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_leggings_sorcery")),1,1,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_boots_sorcery")),1,1,10),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_hat_healing")),1,1,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_robe_healing")),1,1,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_leggings_healing")),1,1,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("wizardry","wizard_boots_healing")),1,1,10),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","twinkleStaff")),1,1,20),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","fireStaff")),1,1,20),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","zapStaff")),1,1,20),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","iceStaff")),1,1,20),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","tomeExit")),1,1,20),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","tomeRayFire")),1,1,20),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("legendgear","tomeScythewind")),1,1,20),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","adamantine_gloves")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","adamantine_pendant")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","adamantine_ring")),1,1,70),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","atlarus_gloves")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","atlarus_pendant")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","atlarus_ring")),1,1,70),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","mithril_gloves")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","mithril_pendant")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","mithril_ring")),1,1,70),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","tartarite_gloves")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","tartarite_pendant")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","tartarite_ring")),1,1,70),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","haderoth_gloves")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","haderoth_pendant")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","haderoth_ring")),1,1,70),


            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("arcticmobs","icefirescepter")),1,1,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("arcticmobs","frostwebscepter")),1,1,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("arcticmobs","blizzardscepter")),1,1,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("arcticmobs","frostboltscepter")),1,1,10),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("desertmobs","scythescepter")),1,1,10),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("desertmobs","mudshotscepter")),1,1,10),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("forestmobs","lifedrainscepter")),1,1,10),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("freshwatermobs","aquapulsescepter")),1,1,10),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junglemobs","poopscepter")),1,1,10),

            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("mountainmobs","boulderblastscepter")),1,1,10),


            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","battleaxe.haderoth")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","boomerang.haderoth")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","flail.haderoth")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","halberd.haderoth")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","katana.haderoth")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","knife.haderoth")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","spear.haderoth")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","warhammer.haderoth")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","battleaxe.tartarite")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","boomerang.tartarite")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","flail.tartarite")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","halberd.tartarite")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","katana.tartarite")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","knife.tartarite")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","spear.tartarite")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","warhammer.tartarite")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","battleaxe.adamantine")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","boomerang.adamantine")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","flail.adamantine")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","halberd.adamantine")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","katana.adamantine")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","knife.adamantine")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","spear.adamantine")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","warhammer.adamantine")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","battleaxe.atlarus")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","boomerang.atlarus")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","flail.atlarus")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","halberd.atlarus")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","katana.atlarus")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","knife.atlarus")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","spear.atlarus")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","warhammer.atlarus")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","battleaxe.mithril")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","boomerang.mithril")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","flail.mithril")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","halberd.mithril")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","katana.mithril")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","knife.mithril")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","spear.mithril")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","warhammer.mithril")),1,1,70),


            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","daggerMithril")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","daggerAtlarus")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","daggerAdamantine")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","daggerHaderoth")),1,1,70),
            new WeightedRandomChestContent(new ItemStack(GameRegistry.findItem("junction","daggerTartarite")),1,1,70),

    };

    private void generateCustomLoot(Random rand, IInventory chest, Item triggerType, Level level) {
        WeightedRandomChestContent[] lootTable;

        // Get level ID (0-4)
        int levelId = level.getId();
        System.out.println("Loot Player's ID: " + levelId);

        // Select loot table based on trigger type and level ID
        if (triggerType == ExampleMod.chocChests) {
            switch (levelId) {
                case 0: lootTable = CHESTS_LOOT_0; break;
                case 1: lootTable = CHESTS_LOOT_1; break;
                case 2: lootTable = CHESTS_LOOT_2; break;
                case 3: lootTable = CHESTS_LOOT_3; break;
                case 4: lootTable = CHESTS_LOOT_4; break;
                default: lootTable = CHESTS_LOOT_0; break;
            }
        } else if (triggerType == ExampleMod.chocFood) {
            switch (levelId) {
                case 0: lootTable = FOOD_LOOT_0; break;
                case 1: lootTable = FOOD_LOOT_1; break;
                case 2: lootTable = FOOD_LOOT_2; break;
                case 3: lootTable = FOOD_LOOT_3; break;
                case 4: lootTable = FOOD_LOOT_4; break;
                default: lootTable = FOOD_LOOT_0; break;
            }
        } else if (triggerType == ExampleMod.chocOres) {
            switch (levelId) {
                case 0: lootTable = ORE_LOOT_0; break;
                case 1: lootTable = ORE_LOOT_1; break;
                case 2: lootTable = ORE_LOOT_2; break;
                case 3: lootTable = ORE_LOOT_3; break;
                case 4: lootTable = ORE_LOOT_4; break;
                default: lootTable = ORE_LOOT_0; break;
            }
        } else if (triggerType == ExampleMod.chocTreasures) {
            switch (levelId) {
                case 0: lootTable = TREASURE_LOOT_0; break;
                case 1: lootTable = TREASURE_LOOT_1; break;
                case 2: lootTable = TREASURE_LOOT_2; break;
                case 3: lootTable = TREASURE_LOOT_3; break;
                case 4: lootTable = TREASURE_LOOT_4; break;
                default: lootTable = TREASURE_LOOT_0; break;
            }
        } else if (triggerType == ExampleMod.chocWeapons) {
            switch (levelId) {
                case 0: lootTable = WEAPON_LOOT_0; break;
                case 1: lootTable = WEAPON_LOOT_1; break;
                case 2: lootTable = WEAPON_LOOT_2; break;
                case 3: lootTable = WEAPON_LOOT_3; break;
                case 4: lootTable = WEAPON_LOOT_4; break;
                default: lootTable = WEAPON_LOOT_0; break;
            }
        } else {
            // Fallback to chests loot
            switch (levelId) {
                case 0: lootTable = CHESTS_LOOT_0; break;
                case 1: lootTable = CHESTS_LOOT_1; break;
                case 2: lootTable = CHESTS_LOOT_2; break;
                case 3: lootTable = CHESTS_LOOT_3; break;
                case 4: lootTable = CHESTS_LOOT_4; break;
                default: lootTable = CHESTS_LOOT_0; break;
            }
        }

        int rolls = 4 + rand.nextInt(4);
        WeightedRandomChestContent.generateChestContents(rand, lootTable, chest, rolls);

        enchantChestItems(chest, rand);

    }

    private void enchantChestItems(IInventory chest, Random rand) {
        for (int i = 0; i < chest.getSizeInventory(); i++) {
            ItemStack stack = chest.getStackInSlot(i);
            if (stack != null && stack.getItem().isItemTool(stack)) {
                // 50% chance to enchant
                if (rand.nextFloat() < 0.5f) {
                    enchantItem(stack, rand);
                }
            }
        }
    }


    private static ItemStack vanPot(int id, int duration, int amplifier, boolean ambient, boolean splash) {
        ItemStack stack = new ItemStack(Items.potionitem, 1, splash ? 16384 : 0);

        NBTTagCompound nbt = new NBTTagCompound();
        NBTTagList effectList = new NBTTagList();

        NBTTagCompound effect = new NBTTagCompound();
        effect.setByte("Id", (byte) id);
        effect.setInteger("Duration", duration);
        effect.setByte("Amplifier", (byte) amplifier);
        effect.setByte("Ambient", (byte) (ambient ? 1 : 0));

        effectList.appendTag(effect);
        nbt.setTag("CustomPotionEffects", effectList);
        stack.setTagCompound(nbt);

        return pot(splash ? id : id + 16384);
    }

    private static ItemStack cusPot(int id, int duration, int amplifier, boolean ambient, boolean splash) {
        ItemStack stack = new ItemStack(GameRegistry.findItem("potioncore", "custom_potion"), 1, splash ? 16384 : 0);

        NBTTagCompound nbt = new NBTTagCompound();
        NBTTagList effectList = new NBTTagList();

        NBTTagCompound effect = new NBTTagCompound();
        effect.setByte("Id", (byte) -1);
        effect.setInteger("IdExtended", id);
        effect.setInteger("Duration", duration);
        effect.setByte("Amplifier", (byte) amplifier);
        effect.setByte("Ambient", (byte) (ambient ? 1 : 0));

        effectList.appendTag(effect);
        nbt.setTag("CustomPotionEffects", effectList);
        stack.setTagCompound(nbt);

        return stack;
    }

    /**
     * Enchants an item with a normally distributed number of random applicable enchantments
     * Average: 3 enchantments, Standard Deviation: 2
     */
    private void enchantItem(ItemStack stack, Random rand) {
        // Get all possible enchantments for this item (excluding creative-only enchantment 3170)
        List<Enchantment> applicableEnchantments = new ArrayList<Enchantment>();

        for (Enchantment ench : Enchantment.enchantmentsList) {
            if (ench != null && ench.effectId != 3170 && ench.effectId != 3164 && ench.canApplyAtEnchantingTable(stack)) {
                applicableEnchantments.add(ench);
            }
        }

        if (applicableEnchantments.isEmpty()) {
            return;
        }

        // Calculate number of enchantments using normal distribution (mean=3, stddev=2)
        // Ensure non-negative and cap at available enchantments
        double gaussian = rand.nextGaussian() * 2.0 + 3.0;
        int numEnchantments = Math.max(0, (int) Math.round(gaussian));
        numEnchantments = Math.min(numEnchantments, applicableEnchantments.size());

        if (numEnchantments == 0) {
            return;
        }

        // Shuffle to get random selection
        Collections.shuffle(applicableEnchantments, rand);

        for (int i = 0; i < numEnchantments && i < applicableEnchantments.size(); i++) {
            Enchantment ench = applicableEnchantments.get(i);

            // Random level between 1 and max level for this enchantment
            int level = 1 + rand.nextInt(ench.getMaxLevel());

            // Check if this enchantment conflicts with existing ones
            boolean conflicts = false;
            if (stack.isItemEnchanted()) {
                NBTTagList enchList = stack.getEnchantmentTagList();
                if (enchList != null) {
                    for (int j = 0; j < enchList.tagCount(); j++) {
                        NBTTagCompound enchTag = enchList.getCompoundTagAt(j);
                        int existingId = enchTag.getShort("id");
                        Enchantment existing = Enchantment.enchantmentsList[existingId];
                        if (existing != null && !ench.canApplyTogether(existing)) {
                            conflicts = true;
                            break;
                        }
                    }
                }
            }

            if (!conflicts) {
                stack.addEnchantment(ench, level);
            }
        }
    }


    /* =========================
       Persistent Storage
       ========================= */

    private boolean isProcessed(World world, int x, int y, int z) {
        ProcessedChestsData data = ProcessedChestsData.get(world);
        return data.isProcessed(x, y, z);
    }

    private void markProcessed(World world, int x, int y, int z) {
        ProcessedChestsData data = ProcessedChestsData.get(world);
        data.markProcessed(x, y, z);
    }

    private static ItemStack pot(int id) {
        return new ItemStack(Items.potionitem, 1, id);
    }

    /* =========================
       World Saved Data
       ========================= */

    public static class ProcessedChestsData extends WorldSavedData {
        private static final String DATA_NAME = "ExampleMod_ProcessedChests";
        private Set<ChestPosition> processedChests = new HashSet<ChestPosition>();

        public ProcessedChestsData() {
            super(DATA_NAME);
        }

        public ProcessedChestsData(String name) {
            super(name);
        }

        public static ProcessedChestsData get(World world) {
            MapStorage storage = world.perWorldStorage;
            ProcessedChestsData data = (ProcessedChestsData) storage.loadData(ProcessedChestsData.class, DATA_NAME);

            if (data == null) {
                data = new ProcessedChestsData();
                storage.setData(DATA_NAME, data);
            }

            return data;
        }

        public boolean isProcessed(int x, int y, int z) {
            return processedChests.contains(new ChestPosition(x, y, z));
        }

        public void markProcessed(int x, int y, int z) {
            processedChests.add(new ChestPosition(x, y, z));
            markDirty();
        }



        @Override
        public void readFromNBT(NBTTagCompound nbt) {
            processedChests.clear();
            NBTTagList list = nbt.getTagList("ProcessedChests", 10); // 10 = compound

            for (int i = 0; i < list.tagCount(); i++) {
                NBTTagCompound tag = list.getCompoundTagAt(i);
                int x = tag.getInteger("x");
                int y = tag.getInteger("y");
                int z = tag.getInteger("z");
                processedChests.add(new ChestPosition(x, y, z));
            }
        }

        @Override
        public void writeToNBT(NBTTagCompound nbt) {
            NBTTagList list = new NBTTagList();

            for (ChestPosition pos : processedChests) {
                NBTTagCompound tag = new NBTTagCompound();
                tag.setInteger("x", pos.x);
                tag.setInteger("y", pos.y);
                tag.setInteger("z", pos.z);
                list.appendTag(tag);
            }

            nbt.setTag("ProcessedChests", list);
        }

    }



    /* =========================
       Helper Class
       ========================= */

    private static class ChestPosition {
        final int x, y, z;

        ChestPosition(int x, int y, int z) {
            this.x = x;
            this.y = y;
            this.z = z;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            ChestPosition that = (ChestPosition) o;
            return x == that.x && y == that.y && z == that.z;
        }

        @Override
        public int hashCode() {
            int result = x;
            result = 31 * result + y;
            result = 31 * result + z;
            return result;
        }
    }
}