package com.example.johnsondrop;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import java.util.*;
import java.util.function.*;

public class MenuScreen extends Screen {
    private static final int W = 380, H = 236, SIDE = 100, VIEW = 192;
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

    static int accent() {
        Config c = Config.c;
        if (!c.menuRainbow) return 0xFF000000 | c.accent;
        return java.awt.Color.HSBtoRGB((System.currentTimeMillis() % 6000) / 6000f, 0.7f, 1f);
    }

    private static int rowH() { return Math.round(Config.c.rowHeight); }
    private static int argb(float a, int rgb) { return (int) (a * 255) << 24 | rgb & 0xFFFFFF; }
    private int side() { return Config.c.sideRight ? left + W - SIDE : left; }
    private int content() { return Config.c.sideRight ? left : left + SIDE; }
    private final long opened = System.currentTimeMillis();

    private float slide() {
        if (!Config.c.anim) return 0;
        float p = Math.min(1f, (System.currentTimeMillis() - opened) / 250f);
        return (1 - p) * (1 - p) * 40;
    }

    static void round(GuiGraphics g, int x, int y, int x2, int y2, int color) {
        int r = Math.min(Math.round(Config.c.radius), (y2 - y) / 2);
        for (int i = 0; i < r; i++) {
            double d = r - i - 0.5;
            int in = r - (int) Math.round(Math.sqrt(r * r - d * d));
            g.fill(x + in, y + i, x2 - in, y + i + 1, color);
            g.fill(x + in, y2 - i - 1, x2 - in, y2 - i, color);
        }
        g.fill(x, y + r, x2, y2 - r, color);
    }

    private void theme(int top, int bottom, int sideCol, int row, int text, int acc) {
        Config c = Config.c;
        c.bgTop = top; c.bgBottom = bottom; c.sideColor = sideCol; c.rowColor = row; c.textColor = text; c.accent = acc;
        c.menuRainbow = false;
    }

    private void header(String label) {
        rows.add(new Row(label, (g, r, y) -> g.fill(r - 150, y + 11, r - 8, y + 12, accent()), mx -> {}, false));
    }

    private void button(String label, Runnable action) {
        rows.add(new Row(label, (g, r, y) -> g.drawString(font, "Wählen >", r - 56, y + 7, accent()),
                mx -> action.run(), false));
    }

    private void rgb(String label, IntSupplier get, IntConsumer set) {
        String[] names = {"Rot", "Grün", "Blau"};
        for (int i = 0; i < 3; i++) {
            int shift = 16 - i * 8;
            slider(label + " " + names[i], 0f, 255f, () -> (float) (get.getAsInt() >> shift & 255),
                    v -> set.accept(get.getAsInt() & ~(255 << shift) | Math.round(v) << shift));
        }
    }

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
            header("Vorlagen");
            button("Lila Nacht", () -> theme(0x181826, 0x0E0E16, 0x12121E, 0x1E1E30, 0xFFFFFF, 0x8B5CF6));
            button("Ozean", () -> theme(0x0F2538, 0x07131F, 0x0A1B2A, 0x143048, 0xE0F7FF, 0x06B6D4));
            button("Lava", () -> theme(0x2A1210, 0x140807, 0x200D0B, 0x3A1A16, 0xFFF0E8, 0xF97316));
            button("Matrix", () -> theme(0x061206, 0x000000, 0x031003, 0x0C200C, 0x66FF66, 0x22C55E));
            button("Hell", () -> theme(0xF4F4F8, 0xDCDCE6, 0xE8E8F0, 0xFFFFFF, 0x202030, 0x3B82F6));
            header("Akzent");
            colors("Akzentfarbe", () -> c.accent, v -> c.accent = v, ACCENTS);
            rgb("Akzent", () -> c.accent, v -> c.accent = v);
            toggle("Regenbogen-Menü", () -> c.menuRainbow, v -> c.menuRainbow = v);
            header("Form");
            slider("Runde Ecken", 0f, 10f, () -> c.radius, v -> c.radius = v);
            slider("Zeilenhöhe", 24f, 32f, () -> c.rowHeight, v -> c.rowHeight = v);
            toggle("Leiste rechts", () -> c.sideRight, v -> c.sideRight = v);
            toggle("Linie oben", () -> c.topLine, v -> c.topLine = v);
            toggle("Rahmen", () -> c.border, v -> c.border = v);
            slider("Rahmendicke", 1f, 4f, () -> c.borderSize, v -> c.borderSize = v);
            toggle("Schatten", () -> c.shadow, v -> c.shadow = v);
            slider("Schattengröße", 2f, 12f, () -> c.shadowSize, v -> c.shadowSize = v);
            header("Effekte");
            toggle("Öffnen-Animation", () -> c.anim, v -> c.anim = v);
            toggle("Schnee", () -> c.snow, v -> c.snow = v);
            slider("Schneemenge", 10f, 150f, () -> c.snowAmount, v -> c.snowAmount = v);
            slider("Hintergrund abdunkeln", 0f, 0.8f, () -> c.dim, v -> c.dim = v);
            slider("Menü-Deckkraft", 0.3f, 1f, () -> c.panelOpacity, v -> c.panelOpacity = v);
            slider("Zeilen-Deckkraft", 0.2f, 1f, () -> c.rowOpacity, v -> c.rowOpacity = v);
            header("Eigene Farben");
            rgb("Oben", () -> c.bgTop, v -> c.bgTop = v);
            rgb("Unten", () -> c.bgBottom, v -> c.bgBottom = v);
            rgb("Leiste", () -> c.sideColor, v -> c.sideColor = v);
            rgb("Zeile", () -> c.rowColor, v -> c.rowColor = v);
            rgb("Text", () -> c.textColor, v -> c.textColor = v);
            toggle("Textschatten", () -> c.textShadow, v -> c.textShadow = v);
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
            double part = Math.max(0, Math.min(1, (mx - (content() + W - SIDE - 10 - 98)) / 90));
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
            int i = (int) Math.floor((mx - (content() + W - SIDE - 18 - list.length * 14)) / 14);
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
            int i = (int) Math.floor((mx - (content() + W - SIDE - 10 - 134)) / 14);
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
        Config c = Config.c;
        g.fill(0, 0, width, height, argb(c.dim, 0));
        if (c.snow) {
            long t = System.currentTimeMillis() / 30;
            for (int i = 0; i < (int) c.snowAmount; i++) {
                int x = (int) ((i * 7919L) % Math.max(1, width));
                int y = (int) ((i * 104729L + t * (1 + i % 3)) % Math.max(1, height));
                g.fill(x, y, x + 2, y + 2, 0xAAFFFFFF);
            }
        }
        g.pose().pushMatrix();
        g.pose().translate(0, slide());
        float a = c.panelOpacity;
        if (c.shadow) {
            int d = Math.round(c.shadowSize);
            round(g, left + d, top + d, left + W + d, top + H + d, 0x55000000);
        }
        if (c.border) {
            int d = Math.round(c.borderSize);
            round(g, left - d, top - d, left + W + d, top + H + d, accent());
        }
        round(g, left, top, left + W, top + H, argb(a, c.bgTop));
        int inset = Math.round(c.radius);
        g.fillGradient(left, top + inset, left + W, top + H - inset, argb(a, c.bgTop), argb(a, c.bgBottom));
        g.fill(side(), top + inset, side() + SIDE, top + H - inset, argb(a, c.sideColor));
        if (c.topLine) g.fill(left + inset, top, left + W - inset, top + 2, accent());
        g.pose().popMatrix();
    }

    private void text(GuiGraphics g, String s, int x, int y, int color) {
        g.drawString(font, s, x, y, color, Config.c.textShadow);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        super.render(g, mx, my, delta);
        Config c = Config.c;
        int textColor = 0xFF000000 | c.textColor, sx = side(), cx = content();
        g.pose().pushMatrix();
        g.pose().translate(0, slide());
        text(g, "JOHNSON", sx + 10, top + 12, textColor);
        text(g, "DROP", sx + 10, top + 23, accent());
        for (int i = 0; i < TABS.length; i++) {
            int y = top + 46 + i * 24;
            boolean over = mx >= sx && mx < sx + SIDE && my >= y && my < y + 20;
            if (i == tab || over) round(g, sx + 6, y, sx + SIDE - 6, y + 20, argb(i == tab ? 0.4f : 0.15f, accent()));
            if (i == tab) g.fill(sx + 6, y + 4, sx + 8, y + 16, accent());
            text(g, TABS[i], sx + 14, y + 6, textColor);
        }
        text(g, TABS[tab], cx + 10, top + 14, textColor);
        g.fill(cx + 10, top + 27, cx + W - SIDE - 10, top + 28, accent());
        g.enableScissor(cx, top + 34, cx + W - SIDE, top + 34 + VIEW);
        for (int i = 0; i < rows.size(); i++) {
            int y = top + 34 + i * rowH() - scroll, x = cx + 10, r = cx + W - SIDE - 10;
            boolean over = mx >= x && mx < r && my >= y && my < y + rowH() - 2;
            round(g, x, y, r, y + rowH() - 2, argb(c.rowOpacity, c.rowColor));
            if (over) round(g, x, y, r, y + rowH() - 2, argb(0.18f, accent()));
            text(g, rows.get(i).label(), x + 8, y + 7, textColor);
            rows.get(i).draw().draw(g, r, y);
        }
        g.disableScissor();
        int max = max();
        if (max > 0) {
            int bar = Math.max(12, VIEW * VIEW / (VIEW + max)), y = top + 34 + (VIEW - bar) * scroll / max;
            g.fill(cx + W - SIDE - 5, y, cx + W - SIDE - 3, y + bar, accent());
        }
        g.pose().popMatrix();
    }

    private int max() { return Math.max(0, rows.size() * rowH() - VIEW); }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x(), my = event.y();
        for (int i = 0; i < TABS.length; i++) {
            int y = top + 46 + i * 24;
            if (mx >= side() && mx < side() + SIDE && my >= y && my < y + 20) {
                tab = i;
                scroll = 0;
                build();
                return true;
            }
        }
        if (mx >= content() + 10 && mx < content() + W - SIDE - 10 && my >= top + 34 && my < top + 34 + VIEW) {
            int i = (int) (my - top - 34 + scroll) / rowH();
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
        scroll = Math.max(0, Math.min(max(), scroll - (int) (sy * rowH())));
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
