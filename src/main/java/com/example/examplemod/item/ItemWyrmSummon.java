package com.example.examplemod.item;

import com.example.examplemod.entities.worm.EntityWormSegment;
import com.example.examplemod.packed.ExampleMod;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

import java.util.List;

/**
 * When right-clicked, plays a roar sound and summons an Ancient Wyrm
 * approximately SUMMON_DEPTH blocks below the player, with an initial
 * upward velocity aimed at the surface and the summoning player set as
 * its first target.
 *
 * Registration (e.g. in ExampleMod preInit):
 *   itemWyrmSummon = new ItemWyrmSummon().setUnlocalizedName("wyrmSummon");
 *   GameRegistry.registerItem(itemWyrmSummon, "wyrmSummon");
 */
public class ItemWyrmSummon extends Item {

    public ItemWyrmSummon(){
        this.maxStackSize = 1;
    }

    // How far below the player (in blocks) the worm spawns.
    private static final int    SUMMON_DEPTH      = 50;

    // Initial upward speed given to the worm on spawn (blocks/tick).
    // The worm's normal LAUNCH_SPEED is 1.2; this gives a slightly gentler
    // rise so it doesn't breach instantly.
    private static final double INITIAL_UP_SPEED  = 0.8D;

    // Horizontal speed toward the player on spawn.
    private static final double INITIAL_HORIZ_SPEED = 0.3D;

    // Cooldown in ticks before the item can be used again.
    @Override
    public int getMaxItemUseDuration(ItemStack stack) { return 1; }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (world.isRemote) return stack;

        if (player.dimension != ExampleMod.dimensionIDPit) {
            player.addChatMessage(new ChatComponentText(
                    EnumChatFormatting.ITALIC + "" + EnumChatFormatting.ITALIC
                            + "Nothing. Perhaps I need to go where I found this..."));
            return stack;
        }


        world.playSoundAtEntity(player,
                "examplemod:worm_roar", 4.0F, 0.8F);

        // Spawn position: directly below the player at SUMMON_DEPTH blocks.
        double spawnX = player.posX;
        double spawnY = player.posY - SUMMON_DEPTH;
        double spawnZ = player.posZ;

        // Clamp so the worm doesn't spawn inside bedrock.
        if (spawnY < 5) spawnY = 5;

        EntityWormSegment wyrm = new EntityWormSegment(world);
        wyrm.setPosition(spawnX, spawnY, spawnZ);

        // Set the summoning player as the initial target so the worm
        // immediately hunts them rather than searching for the closest player.
        wyrm.targetPlayer = player;

        // Compute horizontal angle toward the player (they're directly above,
        // but set a valid horizAngle so the first tick of AI is stable).
        wyrm.horizAngle = Math.atan2(
                player.posZ - spawnZ,
                player.posX - spawnX);

        // Give an initial velocity: upward toward the player + gentle horizontal.
        // This puts the worm in AIRBORNE state immediately — it will breach the
        // surface within a couple of seconds and land near the player.
        double dx = player.posX - spawnX;
        double dz = player.posZ - spawnZ;
        double hLen = Math.sqrt(dx * dx + dz * dz);
        double normX = hLen > 1e-6 ? dx / hLen : 0;
        double normZ = hLen > 1e-6 ? dz / hLen : 0;

        wyrm.velocity = Vec3.createVectorHelper(
                normX * INITIAL_HORIZ_SPEED,
                INITIAL_UP_SPEED,
                normZ * INITIAL_HORIZ_SPEED);

        // Start in AIRBORNE state so the worm rises immediately rather than
        // trying to burrow sideways from deep underground.
        // We expose a public init method to set this cleanly.
        wyrm.initAirborne();

        world.spawnEntityInWorld(wyrm);


        if (player.capabilities.isCreativeMode == false) stack.stackSize--;

        return stack;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean hmmm) {


        list.add("Inscribed are the words: Oh world eater, Oh demiurge, Oh primordial god...");


        super.addInformation(stack, player, list, hmmm);

    }
}
