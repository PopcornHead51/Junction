package com.example.examplemod.immersive;

import com.example.examplemod.item.ItemPortalGadget;
import com.example.examplemod.network.PortalGadgetMessage;
import com.example.examplemod.packed.ExampleMod;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.DimensionManager;
import net.minecraftforge.common.config.Configuration;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * What the portal gadget does with a click. The client works out where the player points and the server decides.
 * Everything chosen so far is kept on the item, so the two ends can be placed in different dimensions or sessions.
 *
 * <pre>
 * CORNER -> SIZE -> TURN_FIRST -> PLACE -> TURN_SECOND -> (connected) CORNER
 * </pre>
 *
 * Both ends of an Immersive Portals portal share one shape, so the second end is not drawn again.
 */
public class PortalGadget {

    public enum Stage { CORNER, SIZE, TURN_FIRST, PLACE, TURN_SECOND }

    public enum Action { CLICK, BACK, RESET, UNDO, OPTIONS, MOVE }

    public static final int[] STEPS = { 90, 45, 15, 1 };

    private static final Logger LOG = LogManager.getLogger("Junction Portal Gadget");
    private static final int MAX_UNDO = 16;
    /** Furthest that a player can place an end from themselves. The size of the portal comes on top. */
    private static final int MAX_DISTANCE = 128;

    public static ItemPortalGadget item;
    private static PortalGadgetBridge bridge;
    private static boolean allowInSurvival;

    public static void loadConfig(Configuration config) {
        allowInSurvival = config.getBoolean("allowInSurvival", "portal_gadget", false,
                "For the server or host: let every player place portals with the portal gadget. If false, only those who "
                        + "may use Immersive Portals' own tools can: operators and players in creative mode.");
        if (config.hasChanged()) config.save();
    }

    public static void init() {
        boolean present = Loader.isModLoaded(ImmersivePortalsBridge.MOD_ID);
        // Registered either way, so that worlds keep their items. Only offered in the menu if it can do something.
        item = new ItemPortalGadget();
        GameRegistry.registerItem(item, "portalGadget");
        if (!present) return;
        try {
            bridge = new PortalGadgetBridge();
        } catch (ReflectiveOperationException e) {
            LOG.error("This version of Immersive Portals Classic is not supported. The portal gadget is off.", e);
            return;
        } catch (LinkageError e) {
            LOG.error("This version of Immersive Portals Classic is not supported. The portal gadget is off.", e);
            return;
        }
        item.setCreativeTab(ExampleMod.tabExampleMod);
        boolean client = FMLCommonHandler.instance().getSide() == Side.CLIENT;
        if (client) PortalGadgetClient.register();
        if (PortalMotions.init() && client) PortalMotionClient.register();
    }

    // ── What is stored on the item ────────────────────────────────────────

    public static NBTTagCompound data(ItemStack stack) {
        return stack.stackTagCompound == null ? new NBTTagCompound() : stack.stackTagCompound;
    }

    /** The step this gadget is at. An end that was only half finished in another dimension does not count. */
    public static Stage stage(NBTTagCompound data, int dimension) {
        if (data.hasKey("second") && data.getCompoundTag("second").getInteger("dim") == dimension)
            return Stage.TURN_SECOND;
        if (data.getBoolean("firstDone")) return Stage.PLACE;
        if (data.hasKey("first") && data.getCompoundTag("first").getInteger("dim") == dimension)
            return Stage.TURN_FIRST;
        if (data.hasKey("corner") && data.getCompoundTag("corner").getInteger("dim") == dimension) return Stage.SIZE;
        return Stage.CORNER;
    }

    public static PortalAim.Cell corner(NBTTagCompound data) {
        return readCell(data.getCompoundTag("corner"));
    }

    public static PortalEnd end(NBTTagCompound data, boolean second) {
        return PortalEnd.read(data.getCompoundTag(second ? "second" : "first"));
    }

    public static boolean flat(NBTTagCompound data) {
        return data.getBoolean("flat");
    }

    public static boolean bothSides(NBTTagCompound data) {
        return !data.getBoolean("oneSided");
    }

    public static int step(NBTTagCompound data) {
        int step = data.getInteger("step");
        for (int known : STEPS) if (known == step) return step;
        return 45;
    }

    public static NBTTagCompound writeCell(PortalAim.Cell cell, int dimension) {
        NBTTagCompound tag = new NBTTagCompound();
        tag.setInteger("dim", dimension);
        tag.setInteger("x", cell.x);
        tag.setInteger("y", cell.y);
        tag.setInteger("z", cell.z);
        tag.setInteger("side", cell.side);
        return tag;
    }

    private static PortalAim.Cell readCell(NBTTagCompound tag) {
        return new PortalAim.Cell(tag.getInteger("x"), tag.getInteger("y"), tag.getInteger("z"), tag.getInteger("side"));
    }

    // ── Server ────────────────────────────────────────────────────────────

    public static void receive(EntityPlayerMP player, PortalGadgetMessage message) {
        ItemStack stack = player.getHeldItem();
        if (bridge == null || stack == null || stack.getItem() != item || message.data == null) return;
        if (message.action < 0 || message.action >= Action.values().length) return;
        Action action = Action.values()[message.action];
        if (stack.stackTagCompound == null) stack.stackTagCompound = new NBTTagCompound();
        NBTTagCompound data = stack.stackTagCompound;
        try {
            if (action == Action.OPTIONS) {
                options(data, message.data);
                return;
            }
            if (!allowInSurvival && !bridge.mayCreate(player)) {
                say(player, EnumChatFormatting.RED, "permission");
                return;
            }
            Stage stage = stage(data, player.dimension);
            if (action == Action.RESET) reset(data);
            else if (action == Action.UNDO) undo(player, data);
            else if (action == Action.MOVE) move(player, data, message.data.getBoolean("stop"));
            // A second click can be on its way before the client has heard about the first.
            else if (message.stage != stage.ordinal()) return;
            else if (action == Action.BACK) back(data, stage);
            else click(player, data, stage, message.data);
        } catch (ReflectiveOperationException e) {
            LOG.error("Could not change portals for " + player.getCommandSenderName(), PortalGadgetBridge.cause(e));
            say(player, EnumChatFormatting.RED, "failed");
        }
    }

    private static void options(NBTTagCompound data, NBTTagCompound chosen) {
        if (chosen.hasKey("flat")) data.setBoolean("flat", chosen.getBoolean("flat"));
        if (chosen.hasKey("oneSided")) data.setBoolean("oneSided", chosen.getBoolean("oneSided"));
        if (chosen.hasKey("step")) data.setInteger("step", chosen.getInteger("step"));
        for (String end : new String[] { "motionFirst", "motionSecond" })
            if (chosen.hasKey(end)) data.setTag(end, PortalMotion.read(chosen.getCompoundTag(end)).write());
        if (chosen.hasKey("motionDifferent"))
            data.setBoolean("motionDifferent", chosen.getBoolean("motionDifferent"));
    }

    /** How the first or second end of the next pair moves. */
    public static PortalMotion motion(NBTTagCompound data, boolean second) {
        return PortalMotion.read(data.getCompoundTag(
                second && data.getBoolean("motionDifferent") ? "motionSecond" : "motionFirst"));
    }

    /** Give the chosen movement to the nearest pair, or stop it. */
    private static void move(EntityPlayerMP player, NBTTagCompound data, boolean stop)
            throws ReflectiveOperationException {
        List<UUID> made = new ArrayList<UUID>();
        NBTTagList list = data.getTagList("made", 10);
        for (int i = 0; i < list.tagCount(); i++) {
            try {
                made.add(UUID.fromString(list.getCompoundTagAt(i).getString("id")));
            } catch (IllegalArgumentException e) {
                // Not made by this gadget.
            }
        }
        PortalMotion first = stop ? new PortalMotion() : motion(data, false);
        PortalMotion second = stop ? new PortalMotion() : motion(data, true);
        int distance = PortalMotions.change(player, made, first, second, allowInSurvival);
        if (distance < 0) say(player, EnumChatFormatting.YELLOW, "none_near");
        else say(player, EnumChatFormatting.AQUA, first.still() && second.still() ? "stopped" : "moving", distance);
    }

    private static void click(EntityPlayerMP player, NBTTagCompound data, Stage stage, NBTTagCompound input)
            throws ReflectiveOperationException {
        if (stage == Stage.CORNER) {
            PortalAim.Cell cell = readCell(input);
            if (cell.side < -1 || cell.side > 5 || !inReach(player, cell.x + 0.5, cell.y + 0.5, cell.z + 0.5, 0)) return;
            data.removeTag("first");
            data.setTag("corner", writeCell(cell, player.dimension));
            return;
        }

        PortalEnd end = PortalEnd.read(input);
        int width = stage == Stage.SIZE ? input.getInteger("width") : data.getInteger("width");
        int height = stage == Stage.SIZE ? input.getInteger("height") : data.getInteger("height");
        if (stage == Stage.TURN_FIRST || stage == Stage.TURN_SECOND) {
            // Turning cannot move it.
            PortalEnd placed = end(data, stage == Stage.TURN_SECOND);
            if (Double.isNaN(end.yaw)) return;
            end = placed.rotated(end.yaw, end.down, end.tilt);
        } else {
            if (width < 1 || height < 1 || width > PortalAim.MAX_SIZE || height > PortalAim.MAX_SIZE) return;
            if (end.dimension != player.dimension || Double.isNaN(end.yaw)
                    || !inReach(player, end.x, end.y, end.z, Math.max(width, height))) {
                say(player, EnumChatFormatting.RED, "position");
                return;
            }
        }

        switch (stage) {
            case SIZE:
                data.removeTag("corner");
                data.setInteger("width", width);
                data.setInteger("height", height);
                data.setTag("first", end.write());
                break;
            case TURN_FIRST:
                data.setTag("first", end.write());
                data.setBoolean("firstDone", true);
                break;
            case PLACE:
                data.setTag("second", end.write());
                break;
            case TURN_SECOND:
                connect(player, data, end, width, height);
                break;
            default:
        }
    }

    private static boolean inReach(EntityPlayerMP player, double x, double y, double z, int extra) {
        double dx = x - player.posX, dy = y - player.posY, dz = z - player.posZ;
        double reach = MAX_DISTANCE + extra;
        // Written so that NaN fails.
        return y >= 0 && y <= 256 && dx * dx + dy * dy + dz * dz <= reach * reach;
    }

    private static void connect(EntityPlayerMP player, NBTTagCompound data, PortalEnd second, int width, int height)
            throws ReflectiveOperationException {
        PortalEnd first = end(data, false);
        double dx = first.x - second.x, dy = first.y - second.y, dz = first.z - second.z;
        if (first.dimension == second.dimension && dx * dx + dy * dy + dz * dz < 0.01) {
            say(player, EnumChatFormatting.RED, "overlap");
            return;
        }
        if (!DimensionManager.isDimensionRegistered(first.dimension)) {
            say(player, EnumChatFormatting.RED, "dimension");
            return;
        }
        UUID id = bridge.connect(player, second, first, width, height, bothSides(data));
        PortalMotions.begin(player, id, motion(data, false), motion(data, true));
        reset(data);

        NBTTagList old = data.getTagList("made", 10), made = new NBTTagList();
        for (int i = Math.max(0, old.tagCount() - MAX_UNDO + 1); i < old.tagCount(); i++)
            made.appendTag(old.getCompoundTagAt(i));
        NBTTagCompound entry = new NBTTagCompound();
        entry.setInteger("dim", player.dimension);
        entry.setString("id", id.toString());
        made.appendTag(entry);
        data.setTag("made", made);
        say(player, EnumChatFormatting.AQUA, "connected");
    }

    /** One step back. A finished first end is only given up from the step right after it. */
    private static void back(NBTTagCompound data, Stage stage) {
        switch (stage) {
            case TURN_SECOND: data.removeTag("second"); break;
            case PLACE:
                data.removeTag("second");
                // It can only be turned again where it is. Elsewhere, start over.
                data.removeTag("firstDone");
                break;
            case TURN_FIRST: data.removeTag("first"); break;
            case SIZE: data.removeTag("corner"); break;
            default:
        }
    }

    private static void reset(NBTTagCompound data) {
        for (String key : new String[] { "corner", "first", "firstDone", "second", "width", "height" })
            data.removeTag(key);
    }

    /** Remove the last pair made with this gadget that still exists. */
    private static void undo(EntityPlayerMP player, NBTTagCompound data) throws ReflectiveOperationException {
        NBTTagList made = data.getTagList("made", 10);
        for (int i = made.tagCount() - 1; i >= 0; i--) {
            NBTTagCompound entry = made.getCompoundTagAt(i);
            made.removeTag(i);
            int dimension = entry.getInteger("dim");
            if (!DimensionManager.isDimensionRegistered(dimension)) continue;
            WorldServer world = MinecraftServer.getServer().worldServerForDimension(dimension);
            if (world == null) continue;
            UUID id;
            try {
                id = UUID.fromString(entry.getString("id"));
            } catch (IllegalArgumentException e) {
                continue;
            }
            if (bridge.disconnect(player, world, id)) {
                say(player, EnumChatFormatting.AQUA, "undone");
                return;
            }
        }
        say(player, EnumChatFormatting.YELLOW, "nothing");
    }

    private static void say(EntityPlayer player, EnumChatFormatting color, String key, Object... values) {
        ChatComponentTranslation text = new ChatComponentTranslation("portalgadget.message." + key, values);
        text.getChatStyle().setColor(color);
        player.addChatMessage(text);
    }
}
