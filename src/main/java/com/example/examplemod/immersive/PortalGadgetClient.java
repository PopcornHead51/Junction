package com.example.examplemod.immersive;

import com.example.examplemod.immersive.PortalGadget.Action;
import com.example.examplemod.immersive.PortalGadget.Stage;
import com.example.examplemod.network.ModNetwork;
import com.example.examplemod.network.PortalGadgetMessage;
import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.InputEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.common.MinecraftForge;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

import java.lang.reflect.Method;

/** Client only: clicks, live preview and on-screen help of the portal gadget. */
public class PortalGadgetClient {

    static final KeyBinding MENU =
            new KeyBinding("key.junction.portalGadget", Keyboard.KEY_LMENU, "key.categories.junction");

    static final int FIRST_COLOR = 0x3FA9F5, SECOND_COLOR = 0xFF9A3C;

    /** How far away a block can be pointed at, and where a cell in mid-air is picked instead. */
    private static final double REACH = 32, AIR_REACH = 5;
    /** Degrees the portal turns per degree the player does, so that it can face away and still be in view. */
    private static final double TURN_SPEED = 3;

    /** The end being turned, and how. */
    private static String turning;
    private static float turnStart;
    private static int scrolled, tilted;
    private static boolean flipped;

    private static Method portalView;

    static void register() {
        ClientRegistry.registerKeyBinding(MENU);
        PortalGadgetClient handler = new PortalGadgetClient();
        MinecraftForge.EVENT_BUS.register(handler);
        FMLCommonHandler.instance().bus().register(handler);
        try {
            portalView = Class.forName("dev.immersiveportals.classic.client.render.PortalRenderer")
                    .getMethod("isRenderingPortalView");
        } catch (ReflectiveOperationException e) {
            portalView = null; // Only means that the preview is also drawn in the view through a portal.
        } catch (LinkageError e) {
            portalView = null;
        }
    }

    static ItemStack held() {
        EntityPlayer player = Minecraft.getMinecraft().thePlayer;
        ItemStack stack = player == null ? null : player.getHeldItem();
        return stack != null && stack.getItem() == PortalGadget.item ? stack : null;
    }

    static void send(Action action, NBTTagCompound input) {
        ItemStack stack = held();
        if (stack == null) return;
        Minecraft mc = Minecraft.getMinecraft();
        Stage stage = PortalGadget.stage(PortalGadget.data(stack), mc.thePlayer.dimension);
        ModNetwork.INSTANCE.sendToServer(new PortalGadgetMessage(action, stage, input));
    }

    // ── Input ─────────────────────────────────────────────────────────────

    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onMouse(MouseEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (event.isCanceled() || !mc.inGameHasFocus || held() == null) return;
        if (event.dwheel != 0 && scroll(mc, event.dwheel > 0 ? 1 : -1)) event.setCanceled(true);
        if (event.button < 0 || !event.buttonstate) return;
        int code = event.button - 100;
        if (code == mc.gameSettings.keyBindUseItem.getKeyCode()) {
            click(mc);
            event.setCanceled(true);
        } else if (code == mc.gameSettings.keyBindAttack.getKeyCode() && back(mc)) {
            event.setCanceled(true);
        }
    }

    /** The same for players who have moved use or attack to the keyboard. */
    @SubscribeEvent
    public void onKey(InputEvent.KeyInputEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (!mc.inGameHasFocus || !Keyboard.getEventKeyState() || held() == null) return;
        int code = Keyboard.getEventKey();
        KeyBinding use = mc.gameSettings.keyBindUseItem, attack = mc.gameSettings.keyBindAttack;
        if (code == use.getKeyCode()) {
            click(mc);
            consume(use);
        } else if (code == attack.getKeyCode() && back(mc)) {
            consume(attack);
        }
    }

    private static void consume(KeyBinding key) {
        while (key.isPressed()) { }
        KeyBinding.setKeyBindState(key.getKeyCode(), false);
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.currentScreen != null || !mc.inGameHasFocus) return;
        ItemStack stack = held();
        if (stack != null && menuKeyDown()) mc.displayGuiScreen(new GuiPortalGadget());
    }

    static boolean menuKeyDown() {
        int code = MENU.getKeyCode();
        return code > 0 ? Keyboard.isKeyDown(code) : code < 0 && Mouse.isButtonDown(code + 100);
    }

    private static void click(Minecraft mc) {
        EntityPlayer player = mc.thePlayer;
        NBTTagCompound data = PortalGadget.data(held());
        Stage stage = PortalGadget.stage(data, player.dimension);
        NBTTagCompound input;
        if (stage == Stage.CORNER) {
            input = PortalGadget.writeCell(aim(player, 1), player.dimension);
        } else if (stage == Stage.SIZE) {
            PortalAim.Drawn drawn = drawn(player, data, 1);
            input = drawn.end.write();
            input.setInteger("width", drawn.width);
            input.setInteger("height", drawn.height);
        } else if (stage == Stage.PLACE) {
            input = placed(player, data, 1).write();
        } else {
            input = turned(player, data, stage).write();
        }
        send(Action.CLICK, input);
        player.swingItem();
    }

    private static boolean back(Minecraft mc) {
        if (PortalGadget.stage(PortalGadget.data(held()), mc.thePlayer.dimension) == Stage.CORNER) return false;
        send(Action.BACK, new NBTTagCompound());
        return true;
    }

    private static boolean scroll(Minecraft mc, int direction) {
        NBTTagCompound data = PortalGadget.data(held());
        Stage stage = PortalGadget.stage(data, mc.thePlayer.dimension);
        if (stage != Stage.TURN_FIRST && stage != Stage.TURN_SECOND) return false;
        startTurning(mc.thePlayer, data, stage);
        if (Keyboard.isKeyDown(Keyboard.KEY_LCONTROL) || Keyboard.isKeyDown(Keyboard.KEY_RCONTROL)) {
            PortalEnd end = PortalGadget.end(data, stage == Stage.TURN_SECOND);
            int step = PortalGadget.step(data);
            // Scrolling up always tips the side that is now the front upwards. Do not count past the limit.
            int next = tilted + (flipped ? -direction : direction);
            if (Math.abs(end.tilt + next * step) < 90 + step) tilted = next;
        } else if (mc.thePlayer.isSneaking()) flipped = !flipped;
        else scrolled += direction;
        return true;
    }

    // ── What the player is pointing at ────────────────────────────────────

    private static double[] eye(EntityPlayer player, float partialTicks) {
        // On a client, a player's position already is at eye height, but for changes to that height.
        double raised = player.getEyeHeight() - player.getDefaultEyeHeight();
        return new double[] {
                player.prevPosX + (player.posX - player.prevPosX) * partialTicks,
                player.prevPosY + (player.posY - player.prevPosY) * partialTicks + raised,
                player.prevPosZ + (player.posZ - player.prevPosZ) * partialTicks };
    }

    private static double[] look(EntityPlayer player, float partialTicks) {
        Vec3 look = player.getLook(partialTicks);
        return new double[] { look.xCoord, look.yCoord, look.zCoord };
    }

    private static PortalAim.Cell aim(EntityPlayer player, float partialTicks) {
        double[] eye = eye(player, partialTicks), look = look(player, partialTicks);
        MovingObjectPosition hit = player.worldObj.rayTraceBlocks(
                Vec3.createVectorHelper(eye[0], eye[1], eye[2]),
                Vec3.createVectorHelper(eye[0] + look[0] * REACH, eye[1] + look[1] * REACH, eye[2] + look[2] * REACH));
        if (hit == null || hit.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK) {
            return new PortalAim.Cell((int) Math.floor(eye[0] + look[0] * AIR_REACH),
                    (int) Math.floor(eye[1] + look[1] * AIR_REACH), (int) Math.floor(eye[2] + look[2] * AIR_REACH), -1);
        }
        int x = hit.blockX, y = hit.blockY, z = hit.blockZ, side = hit.sideHit;
        // Tall grass and the like: use its own space, as when placing a block.
        if (player.worldObj.getBlock(x, y, z).isReplaceable(player.worldObj, x, y, z))
            return new PortalAim.Cell(x, y, z, 1);
        if (side == 0) y--;
        else if (side == 1) y++;
        else if (side == 2) z--;
        else if (side == 3) z++;
        else if (side == 4) x--;
        else x++;
        return new PortalAim.Cell(x, y, z, side);
    }

    private static PortalAim.Drawn drawn(EntityPlayer player, NBTTagCompound data, float partialTicks) {
        return PortalAim.draw(player.dimension, PortalGadget.corner(data), eye(player, partialTicks),
                look(player, partialTicks), player.rotationYaw, PortalGadget.flat(data));
    }

    private static PortalEnd placed(EntityPlayer player, NBTTagCompound data, float partialTicks) {
        return PortalAim.place(player.dimension, aim(player, partialTicks), eye(player, partialTicks),
                player.rotationYaw, PortalGadget.flat(data), data.getInteger("width"), data.getInteger("height"));
    }

    /** Begin from the direction it was placed in, wherever the player happens to look. */
    private static void startTurning(EntityPlayer player, NBTTagCompound data, Stage stage) {
        String key = stage + " " + data.getTag(stage == Stage.TURN_SECOND ? "second" : "first");
        if (key.equals(turning)) return;
        turning = key;
        turnStart = player.rotationYaw;
        scrolled = 0;
        tilted = 0;
        flipped = false;
    }

    private static PortalEnd turned(EntityPlayer player, NBTTagCompound data, Stage stage) {
        startTurning(player, data, stage);
        PortalEnd end = PortalGadget.end(data, stage == Stage.TURN_SECOND);
        int step = PortalGadget.step(data);
        double yaw = PortalAim.snap(end.yaw + (player.rotationYaw - turnStart) * TURN_SPEED, step) + scrolled * step;
        // A flip turns the front to the back and leaves the opening itself where it is.
        double tilt = Math.max(-90, Math.min(90, PortalAim.snap(end.tilt, step) + tilted * step)) * (flipped ? -1 : 1);
        if (end.flat) return end.rotated(yaw, end.down != flipped, tilt);
        return end.rotated(flipped ? yaw + 180 : yaw, false, tilt);
    }

    // ── Preview ───────────────────────────────────────────────────────────

    private static boolean insidePortalView() {
        try {
            return portalView != null && (Boolean) portalView.invoke(null);
        } catch (ReflectiveOperationException e) {
            portalView = null;
            return false;
        }
    }

    @SubscribeEvent
    public void onRenderWorld(RenderWorldLastEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayer player = mc.thePlayer;
        ItemStack stack = held();
        EntityLivingBase view = mc.renderViewEntity;
        if (stack == null || view == null || mc.gameSettings.hideGUI || insidePortalView()) return;

        NBTTagCompound data = PortalGadget.data(stack);
        Stage stage = PortalGadget.stage(data, player.dimension);
        if (stage != Stage.TURN_FIRST && stage != Stage.TURN_SECOND) turning = null;
        float partial = event.partialTicks;

        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_CURRENT_BIT | GL11.GL_DEPTH_BUFFER_BIT
                | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_LINE_BIT);
        GL11.glPushMatrix();
        GL11.glTranslated(-(view.lastTickPosX + (view.posX - view.lastTickPosX) * partial),
                -(view.lastTickPosY + (view.posY - view.lastTickPosY) * partial),
                -(view.lastTickPosZ + (view.posZ - view.lastTickPosZ) * partial));
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glDisable(GL11.GL_ALPHA_TEST);
        GL11.glDisable(GL11.GL_FOG);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glDepthMask(false);

        int width = data.getInteger("width"), height = data.getInteger("height");
        PortalMotion motion = PortalGadget.motion(data, stage == Stage.PLACE || stage == Stage.TURN_SECOND);
        switch (stage) {
            case CORNER:
                cell(aim(player, partial));
                break;
            case SIZE:
                PortalAim.Drawn drawn = drawn(player, data, partial);
                end(drawn.end, drawn.width, drawn.height, FIRST_COLOR, false, motion);
                break;
            case TURN_FIRST:
                end(turned(player, data, stage), width, height, FIRST_COLOR, true, motion);
                break;
            case PLACE:
                end(placed(player, data, partial), width, height, SECOND_COLOR, false, motion);
                break;
            default:
                end(turned(player, data, stage), width, height, SECOND_COLOR, true, motion);
        }
        if (stage == Stage.PLACE || stage == Stage.TURN_SECOND) {
            PortalEnd first = PortalGadget.end(data, false);
            if (first.dimension == player.dimension) end(first, width, height, FIRST_COLOR, false,
                    PortalGadget.motion(data, false));
        }

        GL11.glPopMatrix();
        GL11.glPopAttrib();
        GL11.glColor4f(1, 1, 1, 1);
    }

    private static void cell(PortalAim.Cell cell) {
        double[][] low = new double[4][], high = new double[4][];
        for (int i = 0; i < 4; i++) {
            double x = cell.x + (i == 1 || i == 2 ? 1 : 0), z = cell.z + (i >= 2 ? 1 : 0);
            low[i] = new double[] { x, cell.y, z };
            high[i] = new double[] { x, cell.y + 1, z };
        }
        double[][] lines = new double[24][];
        for (int i = 0; i < 4; i++) {
            int next = (i + 1) % 4;
            lines[i * 6] = low[i];
            lines[i * 6 + 1] = low[next];
            lines[i * 6 + 2] = high[i];
            lines[i * 6 + 3] = high[next];
            lines[i * 6 + 4] = low[i];
            lines[i * 6 + 5] = high[i];
        }
        draw(GL11.GL_LINES, FIRST_COLOR, 230, lines);
    }

    /** For previews, which have no start of their own. */
    static double previewSeconds() {
        return System.nanoTime() / 1.0E9 % 86400;
    }

    /** Also shows how the end is going to move, as an outline without a filling. */
    private static void end(PortalEnd end, int width, int height, int color, boolean turningNow, PortalMotion motion) {
        PortalFrame frame = end.frame();
        opening(frame, width, height, turningNow ? 110 : 70, color, turningNow ? 0xFFFFFF : color, end.flat || end.tilt != 0);
        if (!motion.still()) opening(motion.at(frame, previewSeconds()), width, height, 0, color, color, false);
    }

    /** The opening, with an arrow out of its front and a mark at its top edge. */
    private static void opening(PortalFrame end, int width, int height, int alpha, int color, int arrow, boolean mark) {
        double w = width / 2.0, h = height / 2.0;
        double[] a = end.point(-w, -h, 0), b = end.point(w, -h, 0), c = end.point(w, h, 0), d = end.point(-w, h, 0);
        if (alpha > 0) draw(GL11.GL_QUADS, color, alpha, a, b, c, d);
        draw(GL11.GL_LINES, color, 255, a, b, b, c, c, d, d, a);

        double length = Math.min(3, 0.75 + Math.min(width, height) * 0.25), tip = length * 0.3;
        double[] point = end.point(0, 0, length);
        draw(GL11.GL_LINES, arrow, 255, end.point(0, 0, 0), point,
                point, end.point(tip, 0, length - tip), point, end.point(-tip, 0, length - tip),
                point, end.point(0, tip, length - tip), point, end.point(0, -tip, length - tip));
        // Which way is up through an upright portal is obvious. For others it is not.
        if (mark) draw(GL11.GL_TRIANGLES, 0xFFFFFF, 160,
                end.point(-0.25, h - 0.45, 0.01), end.point(0.25, h - 0.45, 0.01), end.point(0, h - 0.05, 0.01));
    }

    /** Faint through walls, and clear where it can be seen. */
    private static void draw(int mode, int color, int alpha, double[]... points) {
        for (int pass = 0; pass < 2; pass++) {
            if (pass == 0) GL11.glDisable(GL11.GL_DEPTH_TEST);
            else GL11.glEnable(GL11.GL_DEPTH_TEST);
            GL11.glLineWidth(pass == 0 ? 1.5F : 3F);
            Tessellator tessellator = Tessellator.instance;
            tessellator.startDrawing(mode);
            tessellator.setColorRGBA(color >> 16 & 255, color >> 8 & 255, color & 255, pass == 0 ? alpha / 3 : alpha);
            for (double[] p : points) tessellator.addVertex(p[0], p[1], p[2]);
            tessellator.draw();
        }
    }

    // ── On-screen help ────────────────────────────────────────────────────

    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Post event) {
        if (event.type != RenderGameOverlayEvent.ElementType.HOTBAR) return;
        Minecraft mc = Minecraft.getMinecraft();
        ItemStack stack = held();
        if (stack == null || mc.currentScreen != null) return;
        NBTTagCompound data = PortalGadget.data(stack);
        Stage stage = PortalGadget.stage(data, mc.thePlayer.dimension);
        boolean second = stage == Stage.PLACE || stage == Stage.TURN_SECOND;

        String title = I18n.format(second ? "portalgadget.second" : "portalgadget.first") + " - ";
        if (stage == Stage.TURN_FIRST || stage == Stage.TURN_SECOND) {
            PortalEnd end = turned(mc.thePlayer, data, stage);
            title += I18n.format(end.flat ? end.down ? "portalgadget.turn.down" : "portalgadget.turn.up"
                    : "portalgadget.turn.upright", (int) Math.round(end.yaw) % 360);
            if (end.tilt != 0) title += I18n.format("portalgadget.turn.tilt", (int) Math.round(end.tilt));
        } else {
            title += I18n.format(PortalGadget.flat(data) ? "portalgadget.horizontal" : "portalgadget.vertical");
            if (stage == Stage.SIZE) {
                PortalAim.Drawn drawn = drawn(mc.thePlayer, data, event.partialTicks);
                title += " " + drawn.width + " x " + drawn.height;
            } else if (stage == Stage.PLACE) {
                title += " " + data.getInteger("width") + " x " + data.getInteger("height");
            }
        }
        String help = I18n.format("portalgadget.help." + stage.name().toLowerCase(java.util.Locale.ROOT));

        ScaledResolution screen = new ScaledResolution(mc, mc.displayWidth, mc.displayHeight);
        int middle = screen.getScaledWidth() / 2, y = screen.getScaledHeight() - 84;
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        mc.fontRenderer.drawStringWithShadow(title, middle - mc.fontRenderer.getStringWidth(title) / 2, y,
                second ? SECOND_COLOR : FIRST_COLOR);
        mc.fontRenderer.drawStringWithShadow(help, middle - mc.fontRenderer.getStringWidth(help) / 2, y + 11, 0xFFFFFF);
        GL11.glColor4f(1, 1, 1, 1);
    }
}
