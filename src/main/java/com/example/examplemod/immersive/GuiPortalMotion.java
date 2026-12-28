package com.example.examplemod.immersive;

import com.example.examplemod.immersive.PortalGadget.Action;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

import java.util.ArrayList;
import java.util.List;

/**
 * Client only: how the two ends of a pair move. Movement on the left, rotation on the right, for the first end, the
 * second end or both. The choice stays on the gadget for the next pairs, and can be given to existing ones.
 */
public class GuiPortalMotion extends GuiScreen {

    private static final int COLUMN = 200, ROW = 17, HEIGHT = 232;

    private enum Setting { KIND, AXIS, CURVE, AMOUNT, TIME, OFFSET, REVERSED }

    /** A line of one of the two columns. Sliders have a value from 0 to 1. */
    private static class Row {

        final Setting setting;
        final boolean turn;
        final int x, y;
        final String text;
        final double value;

        Row(Setting setting, boolean turn, int x, int y, String text, double value) {
            this.setting = setting;
            this.turn = turn;
            this.x = x;
            this.y = y;
            this.text = text;
            this.value = value;
        }

        boolean contains(int mouseX, int mouseY) {
            return mouseX >= x && mouseX < x + COLUMN && mouseY >= y && mouseY < y + ROW - 1;
        }
    }

    private static class Tab {

        final String text;
        final int x, y, width, action;
        final boolean selected;

        Tab(String text, int x, int y, int width, int action, boolean selected) {
            this.text = text;
            this.x = x;
            this.y = y;
            this.width = width;
            this.action = action;
            this.selected = selected;
        }
    }

    private static final int BOTH = 0, FIRST = 1, SECOND = 2, APPLY = 3, STOP = 4, DONE = 5;

    private PortalMotion first = new PortalMotion(), second = new PortalMotion();
    private boolean same = true, editingSecond, loaded, changed;
    private Row dragged;

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    @Override
    public void initGui() {
        ItemStack stack = PortalGadgetClient.held();
        if (loaded || stack == null) return;
        NBTTagCompound data = PortalGadget.data(stack);
        first = PortalMotion.read(data.getCompoundTag("motionFirst"));
        second = PortalMotion.read(data.getCompoundTag("motionSecond"));
        same = !data.getBoolean("motionDifferent");
        loaded = true;
    }

    @Override
    public void updateScreen() {
        if (PortalGadgetClient.held() == null) mc.displayGuiScreen(null);
    }

    @Override
    public void onGuiClosed() {
        save();
    }

    private PortalMotion edited() {
        return editingSecond && !same ? second : first;
    }

    private void save() {
        if (!changed) return;
        changed = false;
        NBTTagCompound input = new NBTTagCompound();
        input.setTag("motionFirst", first.write());
        input.setTag("motionSecond", second.write());
        input.setBoolean("motionDifferent", !same);
        PortalGadgetClient.send(Action.OPTIONS, input);
    }

    // ── Layout ────────────────────────────────────────────────────────────

    private int top() {
        return Math.max(2, (height - HEIGHT) / 2);
    }

    private int left(boolean turn) {
        return width / 2 + (turn ? 6 : -COLUMN - 6);
    }

    private static String name(String group, Enum<?> value) {
        return I18n.format("portalgadget.motion." + group + "." + value.name().toLowerCase(java.util.Locale.ROOT));
    }

    private static String number(double value) {
        return value == Math.rint(value) ? String.valueOf((int) value) : String.valueOf(value);
    }

    private List<Row> rows(PortalMotion m, boolean turn) {
        List<Row> rows = new ArrayList<Row>();
        int x = left(turn), y = top() + 36;
        boolean none = turn ? m.turn == PortalMotion.Turn.NONE : m.path == PortalMotion.Path.NONE;
        rows.add(new Row(Setting.KIND, turn, x, y, turn ? name("turn", m.turn) : name("path", m.path), -1));
        if (none) return rows;

        // What an axis means depends on whether the portal goes along it or around it.
        boolean along = !turn && m.path == PortalMotion.Path.LINE;
        rows.add(new Row(Setting.AXIS, turn, x, y += ROW, I18n.format("portalgadget.motion.direction",
                name(turn ? "about" : along ? "along" : "around", turn ? m.turnAxis : m.pathAxis)), -1));
        rows.add(new Row(Setting.CURVE, turn, x, y += ROW, I18n.format("portalgadget.motion.formula",
                name("curve", turn ? m.turnCurve : m.pathCurve)), -1));
        if (!turn) {
            rows.add(new Row(Setting.AMOUNT, false, x, y += ROW, I18n.format(along ? "portalgadget.motion.distance"
                    : "portalgadget.motion.radius", number(m.distance)), part(m.distance, PortalMotion.MIN_DISTANCE,
                    PortalMotion.MAX_DISTANCE)));
        } else if (m.turn == PortalMotion.Turn.SWING) {
            rows.add(new Row(Setting.AMOUNT, true, x, y += ROW, I18n.format("portalgadget.motion.angle",
                    number(m.angle)), part(m.angle, PortalMotion.MIN_ANGLE, PortalMotion.MAX_ANGLE)));
        }
        double time = turn ? m.turnTime : m.pathTime, offset = turn ? m.turnOffset : m.pathOffset;
        rows.add(new Row(Setting.TIME, turn, x, y += ROW, I18n.format("portalgadget.motion.time", number(time)),
                part(time, PortalMotion.MIN_TIME, PortalMotion.MAX_TIME)));
        rows.add(new Row(Setting.OFFSET, turn, x, y += ROW, I18n.format("portalgadget.motion.offset",
                (int) Math.round(offset * 100)), offset));
        rows.add(new Row(Setting.REVERSED, turn, x, y + ROW, I18n.format("portalgadget.motion.reversed",
                I18n.format((turn ? m.turnReversed : m.pathReversed) ? "gui.yes" : "gui.no")), -1));
        return rows;
    }

    private List<Row> rows() {
        List<Row> rows = rows(edited(), false);
        rows.addAll(rows(edited(), true));
        return rows;
    }

    private List<Tab> tabs() {
        List<Tab> tabs = new ArrayList<Tab>();
        int x = left(false), top = top(), bottom = top + HEIGHT - 30;
        tabs.add(new Tab(I18n.format("portalgadget.motion.same"), x, top, 132, BOTH, same));
        tabs.add(new Tab(I18n.format("portalgadget.first"), x + 140, top, 132, FIRST, !same && !editingSecond));
        tabs.add(new Tab(I18n.format("portalgadget.second"), x + 280, top, 132, SECOND, !same && editingSecond));
        tabs.add(new Tab(I18n.format("portalgadget.motion.apply"), x, bottom, 132, APPLY, false));
        tabs.add(new Tab(I18n.format("portalgadget.motion.stop"), x + 140, bottom, 132, STOP, false));
        tabs.add(new Tab(I18n.format("gui.done"), x + 280, bottom, 132, DONE, false));
        return tabs;
    }

    private static double part(double value, double min, double max) {
        return (value - min) / (max - min);
    }

    // ── Input ─────────────────────────────────────────────────────────────

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) {
        super.mouseClicked(mouseX, mouseY, button);
        if (button != 0 && button != 1) return;
        for (Row row : rows()) {
            if (!row.contains(mouseX, mouseY)) continue;
            if (row.value >= 0) {
                dragged = row;
                slide(mouseX);
            } else {
                cycle(row, button == 0 ? 1 : -1);
                changed = true;
                save();
            }
            return;
        }
        if (button != 0) return;
        for (Tab tab : tabs()) {
            if (mouseX >= tab.x && mouseX < tab.x + tab.width && mouseY >= tab.y && mouseY < tab.y + ROW) press(tab.action);
        }
    }

    private void press(int action) {
        if (action == BOTH || action == FIRST || action == SECOND) {
            // Begin from the same movement, so that only the difference has to be set.
            if (same && action != BOTH) second = PortalMotion.read(first.write());
            changed |= same != (action == BOTH);
            same = action == BOTH;
            editingSecond = action == SECOND;
            save();
        } else if (action == APPLY || action == STOP) {
            save();
            NBTTagCompound input = new NBTTagCompound();
            input.setBoolean("stop", action == STOP);
            PortalGadgetClient.send(Action.MOVE, input);
        } else {
            mc.displayGuiScreen(null);
            mc.setIngameFocus();
        }
    }

    private static <T> T next(T[] values, Enum<?> now, int step) {
        return values[(now.ordinal() + step + values.length) % values.length];
    }

    private void cycle(Row row, int step) {
        PortalMotion m = edited();
        switch (row.setting) {
            case KIND:
                if (row.turn) m.turn = next(PortalMotion.Turn.values(), m.turn, step);
                else m.path = next(PortalMotion.Path.values(), m.path, step);
                break;
            case AXIS:
                if (row.turn) m.turnAxis = next(PortalMotion.Axis.values(), m.turnAxis, step);
                else m.pathAxis = next(PortalMotion.Axis.values(), m.pathAxis, step);
                break;
            case CURVE:
                if (row.turn) m.turnCurve = next(PortalMotion.Curve.values(), m.turnCurve, step);
                else m.pathCurve = next(PortalMotion.Curve.values(), m.pathCurve, step);
                break;
            case REVERSED:
                if (row.turn) m.turnReversed = !m.turnReversed;
                else m.pathReversed = !m.pathReversed;
                break;
            default:
        }
    }

    private void slide(int mouseX) {
        PortalMotion m = edited();
        double part = Math.max(0, Math.min(1, (mouseX - dragged.x - 2) / (double) (COLUMN - 4)));
        switch (dragged.setting) {
            case AMOUNT:
                if (dragged.turn) m.angle = value(part, PortalMotion.MIN_ANGLE, PortalMotion.MAX_ANGLE, 5);
                else m.distance = value(part, PortalMotion.MIN_DISTANCE, PortalMotion.MAX_DISTANCE, 0.5);
                break;
            case TIME:
                double time = value(part, PortalMotion.MIN_TIME, PortalMotion.MAX_TIME, 0.5);
                if (dragged.turn) m.turnTime = time;
                else m.pathTime = time;
                break;
            case OFFSET:
                double offset = value(part, 0, 1, 0.05);
                if (dragged.turn) m.turnOffset = offset;
                else m.pathOffset = offset;
                break;
            default:
        }
        changed = true;
    }

    private static double value(double part, double min, double max, double step) {
        return Math.round((min + part * (max - min)) / step) * step;
    }

    @Override
    protected void mouseClickMove(int mouseX, int mouseY, int button, long time) {
        super.mouseClickMove(mouseX, mouseY, button, time);
        if (dragged != null) slide(mouseX);
    }

    @Override
    protected void mouseMovedOrUp(int mouseX, int mouseY, int button) {
        super.mouseMovedOrUp(mouseX, mouseY, button);
        if (button < 0 || dragged == null) return;
        dragged = null;
        save();
    }

    // ── Drawing ───────────────────────────────────────────────────────────

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        int color = PortalGadgetClient.FIRST_COLOR, top = top();
        for (Tab tab : tabs()) {
            boolean hovered = mouseX >= tab.x && mouseX < tab.x + tab.width && mouseY >= tab.y && mouseY < tab.y + ROW;
            drawRect(tab.x, tab.y, tab.x + tab.width, tab.y + ROW,
                    hovered ? 0xE0000000 : tab.selected ? 0xC0000000 : 0x80000000);
            if (tab.selected) drawRect(tab.x, tab.y + ROW - 2, tab.x + tab.width, tab.y + ROW, 0xFF000000 | color);
            drawCenteredString(fontRendererObj, tab.text, tab.x + tab.width / 2, tab.y + 4, 0xFFFFFF);
        }
        drawString(fontRendererObj, I18n.format("portalgadget.motion.movement"), left(false), top + 24, 0xFFFFFF);
        drawString(fontRendererObj, I18n.format("portalgadget.motion.rotation"), left(true), top + 24, 0xFFFFFF);
        for (Row row : rows()) {
            drawRect(row.x, row.y, row.x + COLUMN, row.y + ROW - 1, row.contains(mouseX, mouseY) ? 0xD0000000 : 0x90000000);
            if (row.value >= 0) {
                int at = row.x + 2 + (int) Math.round(row.value * (COLUMN - 4));
                drawRect(row.x, row.y, at, row.y + ROW - 1, 0x50000000 | color);
                drawRect(at - 1, row.y, at + 1, row.y + ROW - 1, 0xFFFFFFFF);
            }
            drawCenteredString(fontRendererObj, row.text, row.x + COLUMN / 2, row.y + 4, 0xFFFFFF);
        }
        PortalMotion m = edited();
        if (m.path != PortalMotion.Path.NONE) graph(m, false);
        if (m.turn != PortalMotion.Turn.NONE) graph(m, true);
        drawCenteredString(fontRendererObj, I18n.format("portalgadget.motion.help"), width / 2, top + HEIGHT - 10, 0xAAAAAA);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    /** One cycle of the chosen formula, with a mark where the movement is now. */
    private void graph(PortalMotion m, boolean turn) {
        int x = left(turn), y = top() + 36 + 7 * ROW + 2, high = 38;
        drawRect(x, y, x + COLUMN, y + high, 0x90000000);
        for (int i = 0; i < COLUMN - 8; i++) {
            int at = level(m, turn, i / (double) (COLUMN - 8), high), next = level(m, turn, (i + 1) / (double) (COLUMN - 8), high);
            drawRect(x + 4 + i, y + Math.min(at, next), x + 5 + i, y + Math.max(at, next) + 1,
                    0xFF000000 | PortalGadgetClient.FIRST_COLOR);
        }
        double phase = PortalMotion.phase(PortalGadgetClient.previewSeconds(), turn ? m.turnTime : m.pathTime,
                turn ? m.turnOffset : m.pathOffset);
        int markX = x + 4 + (int) (phase * (COLUMN - 8)), markY = y + level(m, turn, phase, high);
        drawRect(markX - 2, markY - 2, markX + 3, markY + 3, 0xFFFFFFFF);
    }

    private static int level(PortalMotion m, boolean turn, double phase, int high) {
        double progress = turn ? m.turnProgress(phase) : m.pathProgress(phase);
        // Springs go a little past the end.
        return (int) Math.round(high - 6 - progress * (high - 14));
    }
}
