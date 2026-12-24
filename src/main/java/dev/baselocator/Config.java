package dev.baselocator;

import java.io.*;
import java.nio.file.*;
import java.util.Locale;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

/** config/baselocator.properties, created on first launch. */
final class Config {
    static int range = 48;

    static void load() {
        Path file = FabricLoader.getInstance().getConfigDir().resolve("baselocator.properties");
        Properties p = new Properties();
        try {
            if (Files.exists(file)) {
                try (Reader in = Files.newBufferedReader(file)) { p.load(in); }
            }
            p.putIfAbsent("range", "48");
            for (Category c : Category.values()) {
                String key = c.name().toLowerCase(Locale.ROOT);
                p.putIfAbsent(key + ".enabled", "true");
                p.putIfAbsent(key + ".color", String.format("%06X", c.color));
            }
            try (Writer out = Files.newBufferedWriter(file)) { p.store(out, "Base Locator"); }
            range = Math.max(8, Math.min(128, Integer.parseInt(p.getProperty("range").trim())));
            for (Category c : Category.values()) {
                String key = c.name().toLowerCase(Locale.ROOT);
                c.enabled = Boolean.parseBoolean(p.getProperty(key + ".enabled").trim());
                c.color = Integer.parseInt(p.getProperty(key + ".color").trim(), 16);
            }
        } catch (IOException | NumberFormatException e) {
            System.err.println("[BaseLocator] Bad config, using defaults where needed: " + e);
        }
    }
}
