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
    // Drop-Schutz
    public boolean protect = true, protEnchanted = false, inInventories = true, pressTwice = true, message = true;
    public Set<String> protItems = new HashSet<>();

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

    public static String id(ItemStack s) { return BuiltInRegistries.ITEM.getKey(s.getItem()).toString(); }

    public static boolean highlighted(ItemStack s) {
        return c.highlight && !s.isEmpty()
                && (c.hlEvery || c.hlItems.contains(id(s)) || c.hlEnchanted && s.isEnchanted());
    }

    public static boolean locked(ItemStack s) {
        return c.protect && !s.isEmpty() && (c.protItems.contains(id(s)) || c.protEnchanted && s.isEnchanted());
    }
}
