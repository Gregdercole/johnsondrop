package com.example.johnsondrop;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class HubScreen extends Screen {
    private final Screen parent;

    public HubScreen(Screen parent) {
        super(Component.literal("xhuzzler x Johnson"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int x = width / 2 - 100, y = height / 2 - 30;
        addRenderableWidget(Button.builder(Component.literal("Trank-Alarm"), b -> openTrankAlarm()).bounds(x, y, 200, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Johnson Drop"), b -> minecraft.setScreen(new MenuScreen(this))).bounds(x, y + 26, 200, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Schließen"), b -> onClose()).bounds(x, y + 62, 200, 20).build());
    }

    private void openTrankAlarm() {
        try {
            minecraft.setScreen((Screen) Class.forName("trankalarm.MenuScreen").getConstructor().newInstance());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        super.render(g, mx, my, delta);
        g.drawCenteredString(font, title, width / 2, height / 2 - 52, MenuScreen.accent());
    }

    @Override
    public void onClose() { minecraft.setScreen(parent); }

    @Override
    public boolean isPauseScreen() { return false; }
}
