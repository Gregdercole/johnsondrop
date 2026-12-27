package com.example.johnsondrop;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import java.util.*;

public class ChooseScreen extends Screen {
    private static final int COLS = 15, ROWS = 7, CELL = 20;
    private final Screen parent;
    private final Set<String> chosen;
    private final List<Item> shown = new ArrayList<>();
    private int scroll, left, top;

    public ChooseScreen(Screen parent, Set<String> chosen) {
        super(Component.literal("Items auswählen"));
        this.parent = parent;
        this.chosen = chosen;
    }

    @Override
    protected void init() {
        left = (width - 316) / 2;
        top = (height - 220) / 2;
        EditBox search = new EditBox(font, left + 8, top + 22, 300, 16, Component.literal("Suche"));
        search.setHint(Component.literal("Suchen..."));
        search.setResponder(this::filter);
        addRenderableWidget(search);
        addRenderableWidget(Button.builder(Component.literal("Leeren"), b -> { chosen.clear(); Config.save(); })
                .bounds(left + 8, top + 192, 70, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Fertig"), b -> onClose())
                .bounds(left + 238, top + 192, 70, 20).build());
        filter("");
    }

    private void filter(String text) {
        String t = text.toLowerCase(Locale.ROOT);
        shown.clear();
        for (Item item : BuiltInRegistries.ITEM) {
            if (item == Items.AIR) continue;
            String name = new ItemStack(item).getHoverName().getString().toLowerCase(Locale.ROOT);
            if (name.contains(t) || BuiltInRegistries.ITEM.getKey(item).toString().contains(t)) shown.add(item);
        }
        scroll = 0;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float delta) {
        super.renderBackground(g, mx, my, delta);
        g.fill(left, top, left + 316, top + 220, 0xF0000000 | Config.c.bgTop);
        MenuScreen.outline(g, left - 1, top - 1, 318, 222, MenuScreen.accent());
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        super.render(g, mx, my, delta);
        g.drawString(font, "Items auswählen (" + chosen.size() + ")", left + 8, top + 8, 0xFFFFFFFF);
        Item hovered = null;
        for (int i = 0; i < COLS * ROWS && scroll * COLS + i < shown.size(); i++) {
            Item item = shown.get(scroll * COLS + i);
            int x = left + 8 + i % COLS * CELL, y = top + 46 + i / COLS * CELL;
            boolean over = mx >= x && mx < x + CELL && my >= y && my < y + CELL;
            boolean on = chosen.contains(BuiltInRegistries.ITEM.getKey(item).toString());
            g.fill(x + 1, y + 1, x + 19, y + 19, on ? 0xFF6D4BD0 : over ? 0xFF44445A : 0xFF222235);
            g.renderItem(new ItemStack(item), x + 2, y + 2);
            if (over) hovered = item;
        }
        if (hovered != null) g.setTooltipForNextFrame(font, new ItemStack(hovered).getHoverName(), mx, my);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x(), my = event.y();
        int col = (int) Math.floor((mx - left - 8) / CELL), row = (int) Math.floor((my - top - 46) / CELL);
        int index = (scroll + row) * COLS + col;
        if (col >= 0 && col < COLS && row >= 0 && row < ROWS && index < shown.size()) {
            String id = BuiltInRegistries.ITEM.getKey(shown.get(index)).toString();
            if (!chosen.remove(id)) chosen.add(id);
            Config.save();
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        int max = Math.max(0, (shown.size() + COLS - 1) / COLS - ROWS);
        scroll = Math.max(0, Math.min(max, scroll - (int) Math.signum(sy)));
        return true;
    }

    @Override
    public void onClose() { minecraft.setScreen(parent); }

    @Override
    public boolean isPauseScreen() { return false; }
}
