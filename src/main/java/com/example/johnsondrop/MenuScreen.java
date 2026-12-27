package com.example.johnsondrop;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import java.util.*;
import java.util.function.*;

public class MenuScreen extends Screen {
    private static final int W = 380, H = 236, SIDE = 100, ROW = 24, VIEW = 192;
    private static final String[] TABS = {"Highlight", "Inventar", "Drop-Schutz", "Design"};
    private static final int[] ACCENTS = {0x8B5CF6, 0x3B82F6, 0x06B6D4, 0x22C55E, 0xF59E0B, 0xEF4444, 0xEC4899};

    private interface Draw { void draw(GuiGraphics g, int right, int y); }
    private record Row(String label, Draw draw, DoubleConsumer click, boolean drag) {}

    private final Screen parent;
    private final List<Row> rows = new ArrayList<>();
    private int tab, left, top, scroll;
    private Row dragged;

    public MenuScreen() { this(null); }

    public MenuScreen(Screen parent) {
        super(Component.literal("Johnson Drop"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        left = (width - W) / 2;
        top = (height - H) / 2;
        build();
    }

    private static int accent() { return 0xFF000000 | Config.c.accent; }

    private void build() {
        rows.clear();
        Config c = Config.c;
        if (tab == 0) {
            toggle("Mod an (Taste J)", () -> c.enabled, v -> c.enabled = v);
            toggle("Aktiviert", () -> c.highlight, v -> c.highlight = v);
            chooser("Ausgewählte Items", c.hlItems);
            toggle("Alle verzauberten", () -> c.hlEnchanted, v -> c.hlEnchanted = v);
            toggle("Jedes Item", () -> c.hlEvery, v -> c.hlEvery = v);
            slider("Größe am Boden", 1f, 3.5f, () -> c.size, v -> c.size = v);
            toggle("Leuchtender Rand", () -> c.outline, v -> c.outline = v);
            toggle("Rand durch Wände", () -> c.throughWalls, v -> c.throughWalls = v);
            slider("Reichweite (Blöcke)", 8f, 64f, () -> c.distance, v -> c.distance = v);
            colors("Farbe", () -> c.color, v -> c.color = v, new int[]{0xFF2020, 0xFF8800, 0xFFEA00, 0x39FF14, 0x00E5FF, 0x2979FF, 0xD500F9, 0xFFFFFF});
            channel("Rot", 16);
            channel("Grün", 8);
            channel("Blau", 0);
            toggle("Regenbogen", () -> c.rainbow, v -> c.rainbow = v);
            slider("Regenbogen-Tempo", 0.2f, 4f, () -> c.rainbowSpeed, v -> c.rainbowSpeed = v);
        } else if (tab == 1) {
            toggle("Im Inventar", () -> c.inventory, v -> c.inventory = v);
            toggle("In der Hotbar", () -> c.hotbar, v -> c.hotbar = v);
            slider("Größe im Inventar", 1f, 1.5f, () -> c.inventorySize, v -> c.inventorySize = v);
            slider("Deckkraft", 0.1f, 1f, () -> c.invOpacity, v -> c.invOpacity = v);
            toggle("Rahmen", () -> c.invBorder, v -> c.invBorder = v);
            toggle("Pulsieren", () -> c.pulse, v -> c.pulse = v);
        } else if (tab == 2) {
            toggle("Aktiviert", () -> c.protect, v -> c.protect = v);
            chooser("Geschützte Items", c.protItems);
            toggle("Alle verzauberten", () -> c.protEnchanted, v -> c.protEnchanted = v);
            toggle("Alle umbenannten", () -> c.protNamed, v -> c.protNamed = v);
            slots();
            toggle("Auch im Inventar", () -> c.inInventories, v -> c.inInventories = v);
            toggle("Zweimal Q droppt doch", () -> c.pressTwice, v -> c.pressTwice = v);
            slider("Zeit für 2. Q (Sek.)", 0.5f, 3f, () -> c.window, v -> c.window = v);
            toggle("Meldung", () -> c.message, v -> c.message = v);
            toggle("Warnton", () -> c.sound, v -> c.sound = v);
        } else {
            colors("Menüfarbe", () -> c.accent, v -> c.accent = v, ACCENTS);
            slider("Menü-Deckkraft", 0.5f, 1f, () -> c.panelOpacity, v -> c.panelOpacity = v);
            rows.add(new Row("Alles zurücksetzen", (g, r, y) -> g.drawString(font, "Klick", r - 36, y + 7, 0xFFFF6666),
                    mx -> { Config.c = new Config(); build(); }, false));
        }
    }

    private void toggle(String label, BooleanSupplier get, Consumer<Boolean> set) {
        rows.add(new Row(label, (g, r, y) -> {
            boolean on = get.getAsBoolean();
            int x = r - 34, col = on ? accent() : 0xFF3A3A4E;
            g.fill(x + 1, y + 6, x + 27, y + 16, col);
            g.fill(x, y + 7, x + 28, y + 15, col);
            int k = on ? x + 18 : x + 2;
            g.fill(k, y + 7, k + 8, y + 15, 0xFFFFFFFF);
        }, mx -> set.accept(!get.getAsBoolean()), false));
    }

    private void slider(String label, float min, float max, Supplier<Float> get, Consumer<Float> set) {
        rows.add(new Row(label, (g, r, y) -> {
            int knob = r - 98 + (int) ((get.get() - min) / (max - min) * 90);
            g.fill(r - 98, y + 10, r - 8, y + 12, 0xFF3A3A4E);
            g.fill(r - 98, y + 10, knob, y + 12, accent());
            g.fill(knob - 2, y + 6, knob + 3, y + 16, 0xFFFFFFFF);
            String text = String.format("%.1f", get.get());
            g.drawString(font, text, r - 104 - font.width(text), y + 7, 0xFFAAAACC);
        }, mx -> {
            double part = Math.max(0, Math.min(1, (mx - (left + W - 10 - 98)) / 90));
            set.accept((float) (min + part * (max - min)));
        }, true));
    }

    private void channel(String label, int shift) {
        slider(label, 0f, 255f, () -> (float) (Config.c.color >> shift & 255),
                v -> Config.c.color = Config.c.color & ~(255 << shift) | Math.round(v) << shift);
    }

    private void colors(String label, IntSupplier get, IntConsumer set, int[] list) {
        rows.add(new Row(label, (g, r, y) -> {
            for (int i = 0; i < list.length; i++) {
                int x = r - 8 - list.length * 14 + i * 14;
                if ((get.getAsInt() & 0xFFFFFF) == list[i]) g.fill(x - 1, y + 4, x + 12, y + 17, 0xFFFFFFFF);
                g.fill(x, y + 5, x + 11, y + 16, 0xFF000000 | list[i]);
            }
        }, mx -> {
            int i = (int) Math.floor((mx - (left + W - 18 - list.length * 14)) / 14);
            if (i >= 0 && i < list.length) set.accept(list[i]);
        }, false));
    }

    private void slots() {
        rows.add(new Row("Slots sperren", (g, r, y) -> {
            for (int i = 0; i < 9; i++) {
                int x = r - 134 + i * 14;
                g.fill(x, y + 5, x + 12, y + 17, Config.c.lockedSlots.contains(i) ? accent() : 0xFF3A3A4E);
                g.drawString(font, String.valueOf(i + 1), x + 3, y + 7, 0xFFFFFFFF);
            }
        }, mx -> {
            int i = (int) Math.floor((mx - (left + W - 10 - 134)) / 14);
            if (i >= 0 && i < 9 && !Config.c.lockedSlots.remove(i)) Config.c.lockedSlots.add(i);
        }, false));
    }

    private void chooser(String label, Set<String> items) {
        rows.add(new Row(label, (g, r, y) -> {
            String text = items.size() + "  Auswählen >";
            g.drawString(font, text, r - 8 - font.width(text), y + 7, accent());
        }, mx -> minecraft.setScreen(new ChooseScreen(this, items)), false));
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float delta) {
        super.renderBackground(g, mx, my, delta);
        int a = (int) (Config.c.panelOpacity * 255) << 24;
        g.fill(left + 4, top + 4, left + W + 4, top + H + 4, 0x55000000);
        g.fillGradient(left, top, left + W, top + H, a | 0x181826, a | 0x0E0E16);
        g.fill(left, top, left + SIDE, top + H, a | 0x12121E);
        g.fill(left, top, left + W, top + 2, accent());
        outline(g, left - 1, top - 1, W + 2, H + 2, 0x80000000 | Config.c.accent);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        super.render(g, mx, my, delta);
        g.drawString(font, "JOHNSON", left + 10, top + 12, 0xFFFFFFFF);
        g.drawString(font, "DROP", left + 10, top + 23, accent());
        for (int i = 0; i < TABS.length; i++) {
            int y = top + 46 + i * 24;
            boolean over = mx >= left && mx < left + SIDE && my >= y && my < y + 20;
            if (i == tab || over) g.fill(left + 6, y, left + SIDE - 6, y + 20, i == tab ? 0x60000000 | Config.c.accent : 0x22FFFFFF);
            if (i == tab) g.fill(left + 6, y, left + 9, y + 20, accent());
            g.drawString(font, TABS[i], left + 14, y + 6, i == tab ? 0xFFFFFFFF : 0xFF9999B0);
        }
        g.drawString(font, TABS[tab], left + SIDE + 10, top + 14, 0xFFFFFFFF);
        g.fill(left + SIDE + 10, top + 27, left + W - 10, top + 28, accent());
        g.enableScissor(left + SIDE, top + 34, left + W, top + 34 + VIEW);
        for (int i = 0; i < rows.size(); i++) {
            int y = top + 34 + i * ROW - scroll, x = left + SIDE + 10, r = left + W - 10;
            boolean over = mx >= x && mx < r && my >= y && my < y + 22;
            g.fill(x, y, r, y + 22, over ? 0xFF2A2A42 : 0xFF1E1E30);
            if (over) g.fill(x, y, x + 2, y + 22, accent());
            g.drawString(font, rows.get(i).label(), x + 8, y + 7, 0xFFFFFFFF);
            rows.get(i).draw().draw(g, r, y);
        }
        g.disableScissor();
        int max = max();
        if (max > 0) {
            int bar = VIEW * VIEW / (VIEW + max), y = top + 34 + (VIEW - bar) * scroll / max;
            g.fill(left + W - 5, y, left + W - 3, y + bar, accent());
        }
    }

    private int max() { return Math.max(0, rows.size() * ROW - VIEW); }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x(), my = event.y();
        for (int i = 0; i < TABS.length; i++) {
            int y = top + 46 + i * 24;
            if (mx >= left && mx < left + SIDE && my >= y && my < y + 20) {
                tab = i;
                scroll = 0;
                build();
                return true;
            }
        }
        if (mx >= left + SIDE + 10 && mx < left + W - 10 && my >= top + 34 && my < top + 34 + VIEW) {
            int i = (int) (my - top - 34 + scroll) / ROW;
            if (i < rows.size()) {
                Row row = rows.get(i);
                if (row.drag()) dragged = row;
                row.click().accept(mx);
                Config.save();
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (dragged == null) return super.mouseDragged(event, dx, dy);
        dragged.click().accept(event.x());
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (dragged != null) Config.save();
        dragged = null;
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        scroll = Math.max(0, Math.min(max(), scroll - (int) (sy * ROW)));
        return true;
    }

    static void outline(GuiGraphics g, int x, int y, int w, int h, int color) {
        g.fill(x, y, x + w, y + 1, color);
        g.fill(x, y + h - 1, x + w, y + h, color);
        g.fill(x, y + 1, x + 1, y + h - 1, color);
        g.fill(x + w - 1, y + 1, x + w, y + h - 1, color);
    }

    @Override
    public void onClose() { minecraft.setScreen(parent); }

    @Override
    public boolean isPauseScreen() { return false; }
}
