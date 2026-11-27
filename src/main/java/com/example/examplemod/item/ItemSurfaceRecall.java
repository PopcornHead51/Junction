package com.example.examplemod.item;

import com.example.examplemod.dimension.TeleporterNoPortal;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import java.util.List;

/**
 * Right-click while in any dimension from DIM_MIN to DIM_MAX to return to the
 * overworld, landing on safe ground (no portal structure is created — see
 * TeleporterNoPortal). Used anywhere else, it does nothing but explain itself.
 *
 * Registration (e.g. in ExampleMod preInit):
 *   itemSurfaceRecall = new ItemSurfaceRecall().setUnlocalizedName("surfaceRecall");
 *   GameRegistry.registerItem(itemSurfaceRecall, "surfaceRecall");
 */
public class ItemSurfaceRecall extends Item {

    /** Inclusive range of dimensions this item works in. */
    private static final int DIM_MIN = 40;
    private static final int DIM_MAX = 44;
    /** Destination. */
    private static final int OVERWORLD = 0;

    /** Ticks of portal immunity granted on arrival. */
    private static final int ARRIVAL_PORTAL_COOLDOWN = 100;

    public ItemSurfaceRecall() {
        this.maxStackSize = 1;
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        // Server-authoritative: all teleport work happens here, never on the
        // client copy of the player.
        if (world.isRemote) return stack;
        if (!(player instanceof EntityPlayerMP)) return stack;

        if (player.dimension < DIM_MIN || player.dimension > DIM_MAX) {
            player.addChatMessage(new ChatComponentText(
                    EnumChatFormatting.GRAY + "" + EnumChatFormatting.ITALIC
                            + "Nothing stirs. There is no depth here to climb out of."));
            return stack;
        }

        MinecraftServer server = MinecraftServer.getServer();
        if (server == null) return stack;

        WorldServer overworld = server.worldServerForDimension(OVERWORLD);
        if (overworld == null) return stack;

        EntityPlayerMP mp = (EntityPlayerMP) player;

        // Riding anything across a dimension change is a reliable way to
        // desync or duplicate the mount; dismount first.
        if (mp.ridingEntity != null) mp.mountEntity(null);
        if (mp.riddenByEntity != null) mp.riddenByEntity.mountEntity(null);

        world.playSoundAtEntity(player, "mob.endermen.portal", 1.0F, 1.0F);

        // Forge's teleporter-aware overload: transferEntityToWorld scales and
        // clamps coordinates, then hands final placement to our teleporter.
        server.getConfigurationManager().transferPlayerToDimension(
                mp, OVERWORLD, new TeleporterNoPortal(overworld));

        // Belt-and-braces after arrival: force the client's position to agree
        // with the server's, clear fall damage accrued before the jump, and
        // grant portal immunity so arriving on top of a portal (or a return
        // trip) can't immediately yank the player back.
        mp.playerNetServerHandler.setPlayerLocation(
                mp.posX, mp.posY, mp.posZ, mp.rotationYaw, mp.rotationPitch);
        mp.fallDistance = 0.0F;
        mp.timeUntilPortal = ARRIVAL_PORTAL_COOLDOWN;

        overworld.playSoundAtEntity(mp, "mob.endermen.portal", 1.0F, 1.0F);

        return stack;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced) {
        list.add("Teleports the player to the surface");
        super.addInformation(stack, player, list, advanced);
    }
}