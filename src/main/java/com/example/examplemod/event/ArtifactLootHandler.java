package com.example.examplemod.event;

import com.example.examplemod.item.artifacts.ArtifactTiers;
import com.example.examplemod.item.artifacts.ArtifactTiers.Quality;
import com.example.examplemod.item.artifacts.ItemArtifactLoot;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

/**
 * Turns the bronze, silver and gold artifact loot items into a random artifact for the player's level, either
 * when one appears in the world as a dropped item or when a player opens a block inventory containing it.
 *
 * Registered by MetalArtifacts, so only when the Artifacts mod is installed.
 */
public class ArtifactLootHandler {

    private static final int[][] NEIGHBORS = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

    // ------------------------------------------------------------- dropped

    @SubscribeEvent
    public void onEntityJoinWorld(EntityJoinWorldEvent event) {
        if (event.world.isRemote || !(event.entity instanceof EntityItem)) return;

        EntityItem entityItem = (EntityItem) event.entity;
        ItemStack stack = entityItem.getEntityItem();
        if (!isLoot(stack)) return;

        int level = CQWorldLootHandler.computeLevel(event.world, entityItem);
        // Reuse the entity for the first one so it keeps its motion and pickup delay
        entityItem.setEntityItemStack(ArtifactTiers.createArtifact(level, qualityOf(stack), event.world.rand));
        for (int i = 1; i < stack.stackSize; i++) {
            event.world.spawnEntityInWorld(new EntityItem(event.world, entityItem.posX, entityItem.posY, entityItem.posZ,
                    ArtifactTiers.createArtifact(level, qualityOf(stack), event.world.rand)));
        }
    }

    // ------------------------------------------------------ block inventory

    /** Runs after DungeonChestLootReplacer, which may refill the same chest. */
    @SubscribeEvent(priority = EventPriority.LOW)
    public void onBlockRightClick(PlayerInteractEvent event) {
        if (event.action != PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK) return;
        World world = event.world;
        if (world.isRemote) return;

        TileEntity te = world.getTileEntity(event.x, event.y, event.z);
        if (!(te instanceof IInventory)) return;

        int level = getLevel(world, event.entityPlayer);

        replaceLoot(world, te, level);

        // The other half of a double chest is a separate inventory
        if (te instanceof TileEntityChest) {
            Block chest = world.getBlock(event.x, event.y, event.z);
            for (int[] offset : NEIGHBORS) {
                int x = event.x + offset[0];
                int z = event.z + offset[1];
                if (world.getBlock(x, event.y, z) != chest) continue;
                TileEntity other = world.getTileEntity(x, event.y, z);
                if (other instanceof TileEntityChest) replaceLoot(world, other, level);
            }
        }
    }

    /** The player's level, or the world's if this isn't a player or their level isn't loaded. */
    public static int getLevel(World world, Entity entity) {
        PlayerLevelProperties props = entity instanceof EntityPlayer ? PlayerLevelProperties.get((EntityPlayer) entity) : null;
        return props != null ? props.getLevel() : WorldProgressionData.get(world).getLevel();
    }

    /** Swaps each placeholder for an artifact in the same slot and leaves everything else alone. */
    private static void replaceLoot(World world, TileEntity te, int level) {
        IInventory inventory = (IInventory) te;
        boolean changed = false;
        for (int slot = 0; slot < inventory.getSizeInventory(); slot++) {
            ItemStack stack = inventory.getStackInSlot(slot);
            if (isLoot(stack)) {
                inventory.setInventorySlotContents(slot, ArtifactTiers.createArtifact(level, qualityOf(stack), world.rand));
                changed = true;
            }
        }
        if (changed) {
            te.markDirty();
            world.markBlockForUpdate(te.xCoord, te.yCoord, te.zCoord); // display pedestals show their item
        }
    }

    private static boolean isLoot(ItemStack stack) {
        return stack != null && stack.getItem() instanceof ItemArtifactLoot;
    }

    private static Quality qualityOf(ItemStack loot) {
        return ((ItemArtifactLoot) loot.getItem()).quality;
    }
}
