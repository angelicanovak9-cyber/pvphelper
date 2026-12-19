package pl.pvphelper;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class Config {
    public static boolean enabled = true;
    public static boolean arrows = true;
    public static boolean dot = true;
    public static Mode mode = Mode.ZONE;

    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("pvphelper.properties");

    private Config() {}

    public static void load() {
        if (!Files.exists(FILE)) return;
        try (InputStream in = Files.newInputStream(FILE)) {
            Properties p = new Properties();
            p.load(in);
            enabled = Boolean.parseBoolean(p.getProperty("enabled", "true"));
            arrows = Boolean.parseBoolean(p.getProperty("arrows", "true"));
            dot = Boolean.parseBoolean(p.getProperty("dot", "true"));
            try {
                mode = Mode.valueOf(p.getProperty("mode", "ZONE"));
            } catch (IllegalArgumentException e) {
                mode = Mode.ZONE;
            }
        } catch (IOException ignored) {
        }
    }

    public static void save() {
        Properties p = new Properties();
        p.setProperty("enabled", Boolean.toString(enabled));
        p.setProperty("arrows", Boolean.toString(arrows));
        p.setProperty("dot", Boolean.toString(dot));
        p.setProperty("mode", mode.name());
        try (OutputStream out = Files.newOutputStream(FILE)) {
            p.store(out, "PvP Helper");
        } catch (IOException ignored) {
        }
    }
}
