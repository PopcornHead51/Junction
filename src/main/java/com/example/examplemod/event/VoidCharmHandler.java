// VoidCharmHandler.java
package com.example.examplemod.event;

import baubles.api.BaublesApi;
import baubles.api.expanded.BaubleExpandedSlots;
import com.example.examplemod.World.WorldGenPitTower;
import com.example.examplemod.dimension.TeleporterPit;
import com.example.examplemod.item.voidCharm;
import com.example.examplemod.packed.ExampleMod;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.server.S12PacketEntityVelocity;
import net.minecraft.world.WorldServer;
import net.minecraftforge.event.entity.living.LivingEvent;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class VoidCharmHandler {

    /** Drop-in altitude above the Pit's build limit. */
    public static final double ENTRY_Y = 800.0D;

    /** Y in the Abyss below which the charm fires. */
    private static final double TRIGGER_Y = -5.0D;

    /** Y at which the destination tower is quietly built, well before the drop. */
    private static final double PRELOAD_Y = 24.0D;

    /** Players whose tower has been built during their current fall. */
    private static final Set<UUID> preloaded = new HashSet<UUID>();

    /**
     * Indices of every amulet-type bauble slot.
     *
     * Slot layout is assembled at runtime from whatever mods in the pack
     * register slots, so this cannot be a constant -- but it is fixed once init
     * finishes, so it is resolved on first use and cached rather than rebuilt
     * on every tick.
     */
    private static int[] amuletSlots;

    @SubscribeEvent
    public void onPlayerTick(LivingEvent.LivingUpdateEvent event) {
        if (!(event.entityLiving instanceof EntityPlayerMP)) return;

        EntityPlayerMP player = (EntityPlayerMP) event.entityLiving;
        if (player.worldObj == null || player.worldObj.isRemote) return;
        if (player.dimension != ExampleMod.dimensionIDAbyss) return;
        if (player.posY > PRELOAD_Y) {
            preloaded.remove(player.getUniqueID());
            return;
        }

        if (!hasCharm(player)) return;

        // Build the tower once on the way down and then leave the Pit alone until
        // the drop. While nobody is in the Pit, vanilla unloads all of its chunks,
        // and then the whole dimension, every tick. Asking for the tower on every
        // tick would load and save all of that again each time. Once built, the
        // tower is on disk, so the drop only has to read it.
        boolean dropping = player.posY <= TRIGGER_Y;
        if (!dropping && !preloaded.add(player.getUniqueID())) return;

        int[] towerChunk = WorldGenPitTower.nearestTowerChunkXZ(player.posX, player.posZ);
        WorldServer pit = player.mcServer.worldServerForDimension(ExampleMod.dimensionIDPit);
        if (pit == null) return;

        WorldGenPitTower.ensureTowerGenerated(pit, towerChunk[0], towerChunk[1]);

        if (!dropping) return;
        preloaded.remove(player.getUniqueID());

        // Capture downward velocity BEFORE the transfer resets it
        double motionY = Math.min(player.motionY, 0.0D); // only preserve downward, never upward

        double destX = towerChunk[0] * 16 + 8 + 0.5D;
        double destZ = towerChunk[1] * 16 + 8 + 0.5D;

        // The teleporter places the player directly at the tower, so there is no
        // intermediate position and no second chunk region. Do NOT follow this
        // with setPositionAndUpdate -- that is what forced PlayerManager to
        // generate and resend an entire second view-distance region.
        player.mcServer.getConfigurationManager().transferPlayerToDimension(
                player,
                ExampleMod.dimensionIDPit,
                new TeleporterPit(pit, destX, ENTRY_Y, destZ)
        );

        // Reapply the captured downward velocity -- the transfer zeroed it out
        player.motionY = motionY;

        // Principled version of the old `fallDistance = -500` hack: offset by the
        // exact drop so the player arrives at the pool with a net fall of zero.
        // The water pool would reset it anyway; this covers a missed landing.
        player.fallDistance = -(float) (ENTRY_Y - WorldGenPitTower.POOL_TOP_Y);

        // Send velocity straight to the owning client. velocityChanged relies on
        // an EntityTrackerEntry that does not exist yet on the transfer tick.
        player.playerNetServerHandler.sendPacket(new S12PacketEntityVelocity(player));
    }

    // -------------------------------------------------------------------------
    // Charm lookup
    // -------------------------------------------------------------------------

    /**
     * Flip to true, fall past PRELOAD_Y, then open the Baubles GUI and fall
     * again. Compare the two dumps -- see the notes in hasCharm.
     */
    private static final boolean DEBUG_SLOTS = false;

    private static boolean debugged;

    private static void dumpSlots(IInventory baubles) {
        if (!DEBUG_SLOTS || debugged) return;
        debugged = true;

        System.out.println("[VoidCharm] reported size=" + baubles.getSizeInventory()
                + " slotsCurrentlyUsed=" + BaubleExpandedSlots.slotsCurrentlyUsed()
                + " assignments=" + java.util.Arrays.toString(
                BaubleExpandedSlots.getCurrentSlotAssignments()));

        int[] slots = amuletSlots();
        System.out.println("[VoidCharm] amulet slots=" + java.util.Arrays.toString(slots));

        for (int i = 0; i < slots.length; i++) {
            ItemStack stack = getStackSafely(baubles, slots[i]);
            System.out.println("[VoidCharm]   slot " + slots[i] + " = "
                    + (stack == null ? "empty" : stack.getUnlocalizedName()));
        }
    }

    private static boolean hasCharm(EntityPlayerMP player) {
        IInventory baubles = BaublesApi.getBaubles(player);
        if (baubles == null) return false;

        dumpSlots(baubles);

        int[] slots = amuletSlots();

        // NOTE: do not gate this on getSizeInventory(). The indices come from
        // BaubleExpandedSlots' fixed 20-entry assignment table, whereas the
        // inventory reports slotsCurrentlyUsed() -- a *count* of assigned
        // slots, not a bound on their indices. overrideSlots can leave gaps
        // ("unknown" entries still bump newSlotsRemaining), so a valid amulet
        // slot can sit at an index above the reported size. Comparing the two
        // skips real slots.
        for (int i = 0; i < slots.length; i++) {
            if (isCharm(getStackSafely(baubles, slots[i]))) return true;
        }
        return false;
    }

    /** Tolerates an inventory whose backing array is shorter than the slot table. */
    private static ItemStack getStackSafely(IInventory inventory, int slot) {
        if (slot < 0 || slot >= BaubleExpandedSlots.slotLimit) return null;
        try {
            return inventory.getStackInSlot(slot);
        } catch (IndexOutOfBoundsException e) {
            return null;
        }
    }

    private static boolean isCharm(ItemStack stack) {
        return stack != null && stack.getItem() instanceof voidCharm;
    }

    /**
     * Resolve and cache the amulet-type slot indices.
     *
     * getIndexesOfAssignedSlotsOfType walks all 20 slots and reallocates via
     * Arrays.copyOf on every match, so it is not something to call per tick.
     *
     * Resolution is deliberately lazy rather than done in preinit/init:
     * BaubleExpandedSlots.overrideSlots rewrites the entire assignment table
     * during LoaderState.INITIALIZATION, so resolving early can capture the
     * pre-override layout depending on mod load order. By the first player
     * tick the table is final.
     */
    private static int[] amuletSlots() {
        if (amuletSlots == null) {
            amuletSlots = BaubleExpandedSlots.getIndexesOfAssignedSlotsOfType(
                    BaubleExpandedSlots.amuletType);
        }
        return amuletSlots;
    }
}