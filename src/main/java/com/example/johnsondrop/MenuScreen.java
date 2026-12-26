package com.example.johnsondrop;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import java.util.*;
import java.util.function.*;

public class MenuScreen extends Screen {
    private static final int W = 340, H = 220, ACCENT = 0xFF8B5CF6;
    private static final int[] COLORS = {0xFF2020, 0xFF8800, 0xFFEA00, 0x39FF14, 0x00E5FF, 0x2979FF, 0xD500F9, 0xFFFFFF};

    private interface Draw { void draw(GuiGraphics g, int right, int y); }
    private record Row(String label, Draw draw, DoubleConsumer click) {}

    private final List<Row> rows = new ArrayList<>();
    private int tab, left, top;

    public MenuScreen() { super(Component.literal("Johnson Drop")); }

    @Override
    protected void init() {
        left = (width - W) / 2;
        top = (height - H) / 2;
        build();
    }

    private void build() {
        rows.clear();
        Config c = Config.c;
        if (tab == 0) {
            toggle("Aktiviert", () -> c.highlight, v -> c.highlight = v);
            slider("Größe am Boden", 1f, 3.5f, () -> c.size, v -> c.size = v);
            toggle("Leuchtender Rand", () -> c.outline, v -> c.outline = v);
            colors();
            chooser("Ausgewählte Items", c.hlItems);
            toggle("Auch alle verzauberten", () -> c.hlEnchanted, v -> c.hlEnchanted = v);
            toggle("Jedes Item", () -> c.hlEvery, v -> c.hlEvery = v);
            toggle("Inventar-Highlight", () -> c.inventory, v -> c.inventory = v);
            slider("Größe im Inventar", 1f, 1.5f, () -> c.inventorySize, v -> c.inventorySize = v);
        } else {
            toggle("Aktiviert", () -> c.protect, v -> c.protect = v);
            chooser("Geschützte Items", c.protItems);
            toggle("Auch alle verzauberten", () -> c.protEnchanted, v -> c.protEnchanted = v);
            toggle("Auch im Inventar", () -> c.inInventories, v -> c.inInventories = v);
            toggle("Zweimal Q = trotzdem droppen", () -> c.pressTwice, v -> c.pressTwice = v);
            toggle("Meldung anzeigen", () -> c.message, v -> c.message = v);
        }
    }

    private void toggle(String label, BooleanSupplier get, Consumer<Boolean> set) {
        rows.add(new Row(label, (g, r, y) -> {
            boolean on = get.getAsBoolean();
            g.fill(r - 26, y + 4, r - 4, y + 14, on ? ACCENT : 0xFF44445A);
            int x = on ? r - 14 : r - 25;
            g.fill(x, y + 5, x + 8, y + 13, 0xFFFFFFFF);
        }, mx -> set.accept(!get.getAsBoolean())));
    }

    private void slider(String label, float min, float max, Supplier<Float> get, Consumer<Float> set) {
        rows.add(new Row(label, (g, r, y) -> {
            int knob = r - 84 + (int) ((get.get() - min) / (max - min) * 80);
            g.fill(r - 84, y + 8, r - 4, y + 10, 0xFF44445A);
            g.fill(r - 84, y + 8, knob, y + 10, ACCENT);
            g.fill(knob - 2, y + 4, knob + 2, y + 14, 0xFFFFFFFF);
            g.drawString(font, String.format("%.1fx", get.get()), r - 112, y + 5, 0xFFAAAAAA);
        }, mx -> {
            double part = Math.max(0, Math.min(1, (mx - (left + W - 8 - 84)) / 80));
            set.accept((float) (min + part * (max - min)));
        }));
    }

    private void colors() {
        rows.add(new Row("Randfarbe", (g, r, y) -> {
            for (int i = 0; i < COLORS.length; i++) {
                int x = r - 100 + i * 12;
                if (Config.c.color == COLORS[i]) g.fill(x - 1, y + 3, x + 11, y + 15, 0xFFFFFFFF);
                g.fill(x, y + 4, x + 10, y + 14, 0xFF000000 | COLORS[i]);
                if (Config.c.color == COLORS[i]) outline(g, x, y + 4, 10, 10, 0xFF000000);
            }
        }, mx -> {
            int i = (int) Math.floor((mx - (left + W - 8 - 100)) / 12);
            if (i >= 0 && i < COLORS.length) Config.c.color = COLORS[i];
        }));
    }

    private void chooser(String label, Set<String> items) {
        rows.add(new Row(label, (g, r, y) -> {
            String text = items.size() + "  Auswählen >";
            g.drawString(font, text, r - 6 - font.width(text), y + 5, 0xFFC4B5FD);
        }, mx -> minecraft.setScreen(new ChooseScreen(this, items))));
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float delta) {
        super.renderBackground(g, mx, my, delta);
        g.fill(left, top, left + W, top + H, 0xF0141420);
        outline(g, left - 1, top - 1, W + 2, H + 2, ACCENT);
        g.fill(left, top, left + 90, top + H, 0xFF1D1D2E);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        super.render(g, mx, my, delta);
        g.drawString(font, "JOHNSON DROP", left + 8, top + 10, 0xFFC4B5FD);
        String[] tabs = {"Item-Highlight", "Drop-Schutz"};
        for (int i = 0; i < tabs.length; i++) {
            if (i == tab) g.fill(left + 4, top + 30 + i * 20, left + 86, top + 46 + i * 20, 0xFF3B2F66);
            g.drawString(font, tabs[i], left + 10, top + 34 + i * 20, 0xFFFFFFFF);
        }
        g.drawString(font, tabs[tab], left + 98, top + 10, 0xFFFFFFFF);
        for (int i = 0; i < rows.size(); i++) {
            int y = top + 28 + i * 21, x = left + 96, r = left + W - 8;
            boolean over = mx >= x && mx < r && my >= y && my < y + 19;
            g.fill(x, y, r, y + 19, over ? 0xFF2C2C44 : 0xFF222235);
            g.drawString(font, rows.get(i).label(), x + 6, y + 5, 0xFFFFFFFF);
            rows.get(i).draw().draw(g, r, y);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x(), my = event.y();
        for (int i = 0; i < 2; i++) {
            if (mx >= left && mx < left + 90 && my >= top + 30 + i * 20 && my < top + 46 + i * 20) {
                tab = i;
                build();
                return true;
            }
        }
        for (int i = 0; i < rows.size(); i++) {
            int y = top + 28 + i * 21;
            if (mx >= left + 96 && mx < left + W - 8 && my >= y && my < y + 19) {
                rows.get(i).click().accept(mx);
                Config.save();
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    static void outline(GuiGraphics g, int x, int y, int w, int h, int color) {
        g.fill(x, y, x + w, y + 1, color);
        g.fill(x, y + h - 1, x + w, y + h, color);
        g.fill(x, y + 1, x + 1, y + h - 1, color);
        g.fill(x + w - 1, y + 1, x + w, y + h - 1, color);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
