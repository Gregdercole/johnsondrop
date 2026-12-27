package com.example.johnsondrop;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;

public class JohnsonDrop implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Config.load();
        // Das alte Trank-Alarm-Menü wird durch das gemeinsame Menü ersetzt
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (mc.screen != null && mc.screen.getClass().getName().equals("trankalarm.MenuScreen"))
                mc.setScreen(new MenuScreen());
        });
        KeyMapping key = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "Item-Menü öffnen", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_K, KeyMapping.Category.MISC));
        KeyMapping toggle = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "Johnson Drop an/aus", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_J, KeyMapping.Category.MISC));
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (toggle.consumeClick()) {
                Config.c.enabled = !Config.c.enabled;
                Config.save();
                if (mc.player != null) mc.player.displayClientMessage(net.minecraft.network.chat.Component.literal(
                        "Johnson Drop: " + (Config.c.enabled ? "§aAN" : "§cAUS")), true);
            }
        });
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (key.consumeClick()) mc.setScreen(new MenuScreen());
        });
    }
}
