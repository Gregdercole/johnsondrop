package com.example.johnsondrop;

import java.lang.reflect.*;
import java.util.*;

/** Zugriff auf die Einstellungen der Mod Trank-Alarm. */
public class Trank {
    private static Object staticField(String cls, String name) throws Exception {
        Field f = Class.forName(cls).getDeclaredField(name);
        f.setAccessible(true);
        return f.get(null);
    }

    public static Object config() {
        try { return staticField("trankalarm.TrankAlarm", "config"); }
        catch (Exception e) { return null; }
    }

    private static Field field(String name) throws Exception { return config().getClass().getField(name); }

    public static double num(String name) {
        try { return ((Number) field(name).get(config())).doubleValue(); }
        catch (Exception e) { return 0; }
    }

    public static void set(String name, double v) {
        try {
            Field f = field(name);
            if (f.getType() == int.class) f.setInt(config(), (int) Math.round(v));
            else if (f.getType() == float.class) f.setFloat(config(), (float) v);
            else f.setDouble(config(), v);
        } catch (Exception e) { e.printStackTrace(); }
    }

    public static boolean banner() {
        try { return field("banner").getBoolean(config()); }
        catch (Exception e) { return false; }
    }

    public static void banner(boolean v) {
        try { field("banner").setBoolean(config(), v); }
        catch (Exception e) { e.printStackTrace(); }
    }

    @SuppressWarnings("unchecked")
    public static Map<String, Integer> map(String name) {
        try { return (Map<String, Integer>) field(name).get(config()); }
        catch (Exception e) { return new HashMap<>(); }
    }

    public static void save() {
        try {
            Object c = config();
            Method m = c.getClass().getDeclaredMethod("save");
            m.setAccessible(true);
            m.invoke(c);
        } catch (Exception e) { e.printStackTrace(); }
    }

    public static String[] sounds() {
        try { return (String[]) staticField("trankalarm.TrankAlarm", "SOUND_NAMES"); }
        catch (Exception e) { return new String[]{"Ton"}; }
    }

    public static void play(int i) {
        try {
            Method m = Class.forName("trankalarm.TrankAlarm").getDeclaredMethod("play", int.class);
            m.setAccessible(true);
            m.invoke(null, i);
        } catch (Exception e) { e.printStackTrace(); }
    }

    public static String[] themes() {
        try {
            Object[] all = (Object[]) staticField("trankalarm.Theme", "ALL");
            String[] names = new String[all.length];
            for (int i = 0; i < all.length; i++) {
                Method m = all[i].getClass().getDeclaredMethod("name");
                m.setAccessible(true);
                names[i] = (String) m.invoke(all[i]);
            }
            return names;
        } catch (Exception e) { return new String[]{"Standard"}; }
    }
}
