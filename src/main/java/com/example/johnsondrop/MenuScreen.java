package com.example.johnsondrop;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import java.util.*;
import java.util.function.*;

public class MenuScreen extends Screen {
    private static final int W = 380, H = 236, SIDE = 100, VIEW = 192;
    private static final String[] TABS = {"Tränke", "Alarm", "Anzeige", "Am Boden", "Inventar", "Drop-Schutz", "Design", "Tasten"};
    private static final int SIDE_VIEW = 200, SIDE_TOP = 30;
    // -1 und -2 sind Überschriften, sonst die Nummer des Reiters
    private static final int[] SIDEBAR = {-1, 0, 1, 2, 4, -2, 3, 5, 6, 7};
    private static final int[] ITEM_COLORS = {0xFF2020, 0xFF8800, 0xFFEA00, 0x39FF14, 0x00E5FF, 0x2979FF, 0xD500F9, 0xFFFFFF};
    private final Set<String> marked = new HashSet<>();
    private boolean choosing;
    private int sideScroll;
    private static final int[] ACCENTS = {0x8B5CF6, 0x3B82F6, 0x06B6D4, 0x22C55E, 0xF59E0B, 0xEF4444, 0xEC4899};

    private interface Draw { void draw(GuiGraphics g, int right, int y); }
    private record Row(String label, Draw draw, DoubleConsumer click, boolean drag) {}

    private final Screen parent;
    private final List<Row> rows = new ArrayList<>();
    private int tab, left, top, scroll;
    private Row dragged;

    public MenuScreen() { this(null); }

    public MenuScreen(Screen parent) {
        super(Component.literal("Configs"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        left = (width - W) / 2;
        top = (height - H) / 2;
        Map<String, Integer> map = Trank.map("highlights");
        if (choosing) {
            choosing = false;
            map.keySet().retainAll(marked);
            for (String id : marked) map.putIfAbsent(id, ITEM_COLORS[0]);
            Trank.save();
        }
        marked.clear();
        marked.addAll(map.keySet());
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
            for (var effect : net.minecraft.core.registries.BuiltInRegistries.MOB_EFFECT) {
                String id = String.valueOf(net.minecraft.core.registries.BuiltInRegistries.MOB_EFFECT.getKey(effect));
                potion(effect.getDisplayName().getString(), id);
            }
        } else if (tab == 1) {
            slider("Warnzeit (Sek.)", 3f, 60f, () -> (float) Trank.num("warnSeconds"), v -> Trank.set("warnSeconds", v));
        } else if (tab == 2) {
            toggle("Banner anzeigen", Trank::banner, Trank::banner);
            slider("Position links/rechts", 0f, 1f, () -> (float) Trank.num("bannerX"), v -> Trank.set("bannerX", v));
            slider("Position oben/unten", 0f, 1f, () -> (float) Trank.num("bannerY"), v -> Trank.set("bannerY", v));
            slider("Größe", 0.5f, 4f, () -> (float) Trank.num("bannerScale"), v -> Trank.set("bannerScale", v));
            slider("Deckkraft (%)", 10f, 100f, () -> (float) Trank.num("opacity"), v -> Trank.set("opacity", v));
            String[] themes = Trank.themes();
            rows.add(new Row("Banner-Stil", (g, r, y) -> {
                String t = themes[Math.floorMod((int) Trank.num("theme"), themes.length)] + "  >";
                g.drawString(font, t, r - 8 - font.width(t), y + 7, accent());
            }, mx -> Trank.set("theme", Math.floorMod((int) Trank.num("theme") + 1, themes.length)), false));
        } else if (tab == 3) {
            toggle("Highlight am Boden", () -> c.highlight, v -> c.highlight = v);
            chooser("Items auswählen", c.hlItems);
            slider("Größe", 1f, 3.5f, () -> c.size, v -> c.size = v);
            toggle("Leuchtender Rand", () -> c.outline, v -> c.outline = v);
            colors("Randfarbe", () -> c.color, v -> c.color = v, ITEM_COLORS);
        } else if (tab == 4) {
            rows.add(new Row("Items hinzufügen", (g, r, y) -> g.drawString(font, "Auswählen >", r - 74, y + 7, accent()),
                    mx -> { choosing = true; minecraft.setScreen(new ChooseScreen(this, marked)); }, false));
            Map<String, Integer> map = Trank.map("highlights");
            for (var item : net.minecraft.core.registries.BuiltInRegistries.ITEM) {
                String id = String.valueOf(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item));
                if (map.containsKey(id))
                    colors(new net.minecraft.world.item.ItemStack(item).getHoverName().getString(),
                            () -> map.getOrDefault(id, 0), v -> map.put(id, v), ITEM_COLORS);
            }
        } else if (tab == 5) {
            toggle("Drop-Schutz", () -> c.protect, v -> c.protect = v);
            chooser("Items auswählen", c.protItems);
            slots();
        } else if (tab == 6) {
            button("Lila Nacht", () -> theme(0x181826, 0x0E0E16, 0x12121E, 0x1E1E30, 0xFFFFFF, 0x8B5CF6));
            button("Ozean", () -> theme(0x0F2538, 0x07131F, 0x0A1B2A, 0x143048, 0xE0F7FF, 0x06B6D4));
            button("Lava", () -> theme(0x2A1210, 0x140807, 0x200D0B, 0x3A1A16, 0xFFF0E8, 0xF97316));
            button("Matrix", () -> theme(0x061206, 0x000000, 0x031003, 0x0C200C, 0x66FF66, 0x22C55E));
            button("Hell", () -> theme(0xF4F4F8, 0xDCDCE6, 0xE8E8F0, 0xFFFFFF, 0x202030, 0x3B82F6));
            colors("Akzentfarbe", () -> c.accent, v -> c.accent = v, ACCENTS);
        } else {
            toggle("Johnson Drop an (J)", () -> c.enabled, v -> c.enabled = v);
            header("K öffnet dieses Menü");
            header("Ändern: Steuerung");
        }
    }

    private void potion(String label, String id) {
        rows.add(new Row(label, (g, r, y) -> {
            Integer sound = Trank.map("effects").get(id);
            String[] names = Trank.sounds();
            if (sound != null) {
                String t = names[Math.floorMod(sound, names.length)];
                g.drawString(font, t, r - 44 - font.width(t), y + 7, 0xFFAAAACC);
            }
            g.fill(r - 34, y + 6, r - 6, y + 16, sound != null ? accent() : 0xFF3A3A4E);
            int k = sound != null ? r - 16 : r - 32;
            g.fill(k, y + 7, k + 8, y + 15, 0xFFFFFFFF);
        }, mx -> {
            Map<String, Integer> map = Trank.map("effects");
            Integer sound = map.get(id);
            if (mx >= content() + W - SIDE - 10 - 38) {
                if (sound == null) map.put(id, 0); else map.remove(id);
            } else if (sound != null) {
                int next = Math.floorMod(sound + 1, Trank.sounds().length);
                map.put(id, next);
                Trank.play(next);
            }
        }, false));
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
        g.fill(side() + (c.sideRight ? 0 : SIDE - 1), top + inset, side() + (c.sideRight ? 1 : SIDE), top + H - inset, 0x30FFFFFF);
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
        text(g, "Configs", sx + 10, top + 12, accent());
        g.enableScissor(sx, top + SIDE_TOP, sx + SIDE, top + SIDE_TOP + SIDE_VIEW);
        for (int i = 0; i < SIDEBAR.length; i++) {
            int y = top + SIDE_TOP + i * 24 - sideScroll, t = SIDEBAR[i];
            if (t < 0) {
                text(g, t == -1 ? "TRANK-ALARM" : "JOHNSON DROP", sx + 8, y + 9, accent());
                continue;
            }
            boolean over = mx >= sx && mx < sx + SIDE && my >= y && my < y + 20;
            if (t == tab || over) round(g, sx + 6, y, sx + SIDE - 6, y + 20, argb(t == tab ? 0.4f : 0.15f, accent()));
            if (t == tab) g.fill(sx + 6, y + 4, sx + 8, y + 16, accent());
            text(g, TABS[t], sx + 14, y + 6, textColor);
        }
        g.disableScissor();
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
        if (mx >= side() && mx < side() + SIDE && my >= top + SIDE_TOP && my < top + SIDE_TOP + SIDE_VIEW) {
            int i = (int) (my - top - SIDE_TOP + sideScroll) / 24;
            if (i < SIDEBAR.length && SIDEBAR[i] >= 0) {
                tab = SIDEBAR[i];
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
                Trank.save();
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
        if (dragged != null) { Config.save(); Trank.save(); }
        dragged = null;
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        if (mx >= side() && mx < side() + SIDE)
            sideScroll = Math.max(0, Math.min(Math.max(0, SIDEBAR.length * 24 - SIDE_VIEW), sideScroll - (int) (sy * 24)));
        else scroll = Math.max(0, Math.min(max(), scroll - (int) (sy * rowH())));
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
