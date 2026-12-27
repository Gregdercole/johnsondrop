package com.example.johnsondrop;

import com.google.gson.Gson;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import java.nio.file.*;
import java.util.*;

public class Config {
    // Item-Highlight
    public boolean highlight = true, outline = true, hlEnchanted = false, hlEvery = false, inventory = true;
    public float size = 2.0f, inventorySize = 1.2f;
    public int color = 0xFF2020;
    public Set<String> hlItems = new HashSet<>();
    public boolean enabled = true;
    public boolean extra = true, extraBorder = true;
    public int extraColor = 0x22C55E;
    public float extraOpacity = 0.6f;
    public Set<String> extraItems = new HashSet<>();
    public boolean throughWalls = false, rainbow = false, pulse = false, invBorder = true, hotbar = true;
    public float distance = 32f, invOpacity = 0.6f, rainbowSpeed = 1f;
    // Drop-Schutz
    public boolean protect = true, protEnchanted = false, inInventories = true, pressTwice = true, message = true;
    public Set<String> protItems = new HashSet<>();
    public boolean protNamed = false, sound = true;
    public float window = 1.5f;
    public Set<Integer> lockedSlots = new HashSet<>();
    // Design
    public int accent = 0x8B5CF6;
    public float panelOpacity = 0.95f, rowOpacity = 1f, radius = 4f, rowHeight = 24f, shadowSize = 5f,
            borderSize = 1f, dim = 0.2f, snowAmount = 40f;
    public int bgTop = 0x181826, bgBottom = 0x0E0E16, sideColor = 0x12121E, rowColor = 0x1E1E30, textColor = 0xFFFFFF;
    public boolean border = true, shadow = true, menuRainbow = false, anim = true, snow = false,
            textShadow = true, sideRight = false, topLine = true;

    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("johnsondrop.json");
    public static Config c = new Config();

    public static void load() {
        try {
            if (!Files.exists(FILE)) return;
            Config read = new Gson().fromJson(Files.readString(FILE), Config.class);
            if (read != null) c = read;
        } catch (Exception e) { e.printStackTrace(); }
    }

    public static void save() {
        try { Files.writeString(FILE, new Gson().toJson(c)); }
        catch (Exception e) { e.printStackTrace(); }
    }

    public static int color() {
        if (!c.rainbow) return c.color & 0xFFFFFF;
        float hue = (System.currentTimeMillis() % 100000) / 4000f * c.rainbowSpeed;
        return java.awt.Color.HSBtoRGB(hue, 0.85f, 1f) & 0xFFFFFF;
    }

    public static boolean extraOn(ItemStack s) {
        return c.enabled && c.extra && !s.isEmpty() && c.extraItems.contains(id(s));
    }

    public static void extraSlot(net.minecraft.client.gui.GuiGraphics g, int x, int y) {
        g.fill(x, y, x + 16, y + 16, (int) (c.extraOpacity * 255) << 24 | c.extraColor);
        if (c.extraBorder) MenuScreen.outline(g, x, y, 16, 16, 0xFF000000 | c.extraColor);
    }

    public static void slot(net.minecraft.client.gui.GuiGraphics g, int x, int y) {
        float a = c.invOpacity;
        if (c.pulse) a *= 0.6f + 0.4f * (float) Math.sin(System.currentTimeMillis() / 200.0);
        g.fill(x, y, x + 16, y + 16, (int) (a * 255) << 24 | color());
        if (c.invBorder) MenuScreen.outline(g, x, y, 16, 16, 0xFF000000 | color());
    }

    public static String id(ItemStack s) { return BuiltInRegistries.ITEM.getKey(s.getItem()).toString(); }

    public static boolean highlighted(ItemStack s) {
        return c.enabled && c.highlight && !s.isEmpty()
                && (c.hlEvery || c.hlItems.contains(id(s)) || c.hlEnchanted && s.isEnchanted());
    }

    public static boolean locked(ItemStack s) {
        return c.enabled && c.protect && !s.isEmpty() && (c.protItems.contains(id(s)) || c.protEnchanted && s.isEnchanted()
                || c.protNamed && s.has(net.minecraft.core.component.DataComponents.CUSTOM_NAME));
    }
}
