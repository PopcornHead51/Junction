package com.example.examplemod.immersive;

import com.example.examplemod.immersive.PortalGadget.Action;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.resources.I18n;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.List;

/**
 * Client only: the menu that is open for as long as its key is held. A ring with the two presets, rotation and
 * side settings on the right, and undo on the left.
 */
public class GuiPortalGadget extends GuiScreen {

    private static final double INNER = 30, OUTER = 68, GAP = 0.03;
    private static final int BUTTON_HEIGHT = 18;

    private static class Button {

        final String label;
        final int x, y, width;
        final boolean selected;
        final Action action;
        final NBTTagCompound input = new NBTTagCompound();

        Button(String label, int x, int y, int width, boolean selected, Action action) {
            this.label = label;
            this.x = x;
            this.y = y;
            this.width = width;
            this.selected = selected;
            this.action = action;
        }

        boolean contains(int mouseX, int mouseY) {
            return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + BUTTON_HEIGHT;
        }
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    @Override
    public void updateScreen() {
        if (PortalGadgetClient.held() == null) mc.displayGuiScreen(null);
    }

    @Override
    public void handleInput() {
        super.handleInput();
        if (mc.currentScreen != this || PortalGadgetClient.menuKeyDown()) return;
        // Letting go over a preset picks it, so one movement is enough.
        int mouseX = org.lwjgl.input.Mouse.getX() * width / mc.displayWidth;
        int mouseY = height - org.lwjgl.input.Mouse.getY() * height / mc.displayHeight - 1;
        choosePreset(ringAt(mouseX, mouseY));
        mc.displayGuiScreen(null);
        mc.setIngameFocus();
    }

    /** 0 for vertical, on the left, 1 for horizontal, on the right, or -1. */
    private int ringAt(int mouseX, int mouseY) {
        double dx = mouseX - width / 2, dy = mouseY - height / 2, distance = Math.sqrt(dx * dx + dy * dy);
        return distance < INNER || distance > OUTER ? -1 : dx < 0 ? 0 : 1;
    }

    private void choosePreset(int preset) {
        ItemStack stack = PortalGadgetClient.held();
        if (preset < 0 || stack == null || PortalGadget.flat(PortalGadget.data(stack)) == (preset == 1)) return;
        NBTTagCompound input = new NBTTagCompound();
        input.setBoolean("flat", preset == 1);
        PortalGadgetClient.send(Action.OPTIONS, input);
    }

    private List<Button> buttons(NBTTagCompound data) {
        List<Button> buttons = new ArrayList<Button>();
        int right = width / 2 + (int) OUTER + 14, top = height / 2 - 28;
        for (int i = 0; i < PortalGadget.STEPS.length; i++) {
            int step = PortalGadget.STEPS[i];
            Button button = new Button(step + "\u00b0", right + i * 26, top, 24, PortalGadget.step(data) == step,
                    Action.OPTIONS);
            button.input.setInteger("step", step);
            buttons.add(button);
        }
        for (int i = 0; i < 2; i++) {
            Button button = new Button(I18n.format(i == 0 ? "portalgadget.sides.both" : "portalgadget.sides.one"),
                    right + i * 52, top + 38, 50, PortalGadget.bothSides(data) == (i == 0), Action.OPTIONS);
            button.input.setBoolean("oneSided", i == 1);
            buttons.add(button);
        }
        int left = width / 2 - (int) OUTER - 14 - 76;
        buttons.add(new Button(I18n.format("portalgadget.undo"), left, top, 76, false, Action.UNDO));
        buttons.add(new Button(I18n.format("portalgadget.reset"), left, top + 38, 76, false, Action.RESET));
        // Without an action: opens the screen for it instead.
        buttons.add(new Button(I18n.format("portalgadget.motion"), width / 2 - 50, height / 2 + (int) OUTER + 12, 100,
                !PortalGadget.motion(data, false).still() || !PortalGadget.motion(data, true).still(), null));
        return buttons;
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) {
        super.mouseClicked(mouseX, mouseY, mouseButton);
        ItemStack stack = PortalGadgetClient.held();
        if (mouseButton != 0 || stack == null) return;
        choosePreset(ringAt(mouseX, mouseY));
        for (Button button : buttons(PortalGadget.data(stack))) {
            if (!button.contains(mouseX, mouseY)) continue;
            if (button.action == null) {
                mc.displayGuiScreen(new GuiPortalMotion());
                return;
            }
            PortalGadgetClient.send(button.action, button.input);
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        ItemStack stack = PortalGadgetClient.held();
        if (stack == null) return;
        NBTTagCompound data = PortalGadget.data(stack);
        int middleX = width / 2, middleY = height / 2, hovered = ringAt(mouseX, mouseY);
        boolean flat = PortalGadget.flat(data);

        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glDisable(GL11.GL_ALPHA_TEST);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        for (int preset = 0; preset < 2; preset++) {
            boolean selected = flat == (preset == 1);
            half(middleX, middleY, preset, INNER, OUTER, 0x000000, hovered == preset ? 220 : selected ? 170 : 90);
            half(middleX, middleY, preset, INNER, INNER + 2, PortalGadgetClient.FIRST_COLOR, selected ? 255 : 90);
        }
        // Each preset as a small portal: one standing, one lying down.
        int left = middleX - 49, right = middleX + 49, color = PortalGadgetClient.FIRST_COLOR;
        quad(color, 230, left - 6, middleY - 11, left - 6, middleY + 11, left + 6, middleY + 11, left + 6, middleY - 11);
        quad(color, 230, right - 7, middleY - 4, right - 13, middleY + 5, right + 7, middleY + 5, right + 13, middleY - 4);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glEnable(GL11.GL_CULL_FACE);
        GL11.glEnable(GL11.GL_ALPHA_TEST);

        drawCenteredString(fontRendererObj, I18n.format("portalgadget.vertical"), left, middleY - (int) OUTER - 12,
                flat ? 0xAAAAAA : 0xFFFFFF);
        drawCenteredString(fontRendererObj, I18n.format("portalgadget.horizontal"), right, middleY - (int) OUTER - 12,
                flat ? 0xFFFFFF : 0xAAAAAA);

        for (Button button : buttons(data)) {
            int shade = button.contains(mouseX, mouseY) ? 0xE0000000 : button.selected ? 0xAA000000 : 0x60000000;
            drawRect(button.x, button.y, button.x + button.width, button.y + BUTTON_HEIGHT, shade);
            if (button.selected) drawRect(button.x, button.y + BUTTON_HEIGHT - 2, button.x + button.width,
                    button.y + BUTTON_HEIGHT, 0xFF000000 | color);
            drawCenteredString(fontRendererObj, button.label, button.x + button.width / 2, button.y + 5, 0xFFFFFF);
        }
        int optionsX = middleX + (int) OUTER + 14;
        drawString(fontRendererObj, I18n.format("portalgadget.steps"), optionsX, middleY - 39, 0xAAAAAA);
        drawString(fontRendererObj, I18n.format("portalgadget.sides"), optionsX, middleY - 1, 0xAAAAAA);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    /** One half of a ring: 0 is the left one, 1 the right one. */
    private static void half(double x, double y, int side, double inner, double outer, int color, int alpha) {
        double start = (side == 0 ? Math.PI / 2 : -Math.PI / 2) + GAP, sweep = Math.PI - 2 * GAP;
        int parts = 24;
        for (int i = 0; i < parts; i++) {
            double a = start + sweep * i / parts, b = start + sweep * (i + 1) / parts;
            quad(color, alpha, x + Math.cos(a) * inner, y + Math.sin(a) * inner,
                    x + Math.cos(b) * inner, y + Math.sin(b) * inner,
                    x + Math.cos(b) * outer, y + Math.sin(b) * outer,
                    x + Math.cos(a) * outer, y + Math.sin(a) * outer);
        }
    }

    private static void quad(int color, int alpha, double... points) {
        Tessellator tessellator = Tessellator.instance;
        tessellator.startDrawingQuads();
        tessellator.setColorRGBA(color >> 16 & 255, color >> 8 & 255, color & 255, alpha);
        for (int i = 0; i < 8; i += 2) tessellator.addVertex(points[i], points[i + 1], 0);
        tessellator.draw();
    }
}
