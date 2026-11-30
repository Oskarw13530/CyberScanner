package pl.cyberminer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class MinerConfig {
    private static final Path FILE = Path.of("config", "cyber-miner.properties");

    public static boolean systemEnabled = true;
    public static int escapeHp = 10;
    public static boolean autoHeal = true;
    public static boolean goldenApples = true;
    public static boolean returnAfterHeal = true;
    public static boolean[] generators = {true, true, true, true};
    public static int activationKey = 82;

    private MinerConfig() {}

    public static void load() {
        Properties p = new Properties();
        if (Files.exists(FILE)) {
            try (InputStream in = Files.newInputStream(FILE)) {
                p.load(in);
                systemEnabled = Boolean.parseBoolean(p.getProperty("systemEnabled", "true"));
                escapeHp = clamp(parseInt(p.getProperty("escapeHp"), 10), 1, 20);
                autoHeal = Boolean.parseBoolean(p.getProperty("autoHeal", "true"));
                goldenApples = Boolean.parseBoolean(p.getProperty("goldenApples", "true"));
                returnAfterHeal = Boolean.parseBoolean(p.getProperty("returnAfterHeal", "true"));
                activationKey = parseInt(p.getProperty("activationKey"), 82);
                for (int i = 0; i < generators.length; i++) {
                    generators[i] = Boolean.parseBoolean(p.getProperty("generator" + i, "true"));
                }
            } catch (IOException ignored) {
            }
        }
    }

    public static void save() {
        Properties p = new Properties();
        p.setProperty("systemEnabled", Boolean.toString(systemEnabled));
        p.setProperty("escapeHp", Integer.toString(escapeHp));
        p.setProperty("autoHeal", Boolean.toString(autoHeal));
        p.setProperty("goldenApples", Boolean.toString(goldenApples));
        p.setProperty("returnAfterHeal", Boolean.toString(returnAfterHeal));
        p.setProperty("activationKey", Integer.toString(activationKey));
        for (int i = 0; i < generators.length; i++) {
            p.setProperty("generator" + i, Boolean.toString(generators[i]));
        }
        try {
            Files.createDirectories(FILE.getParent());
            try (OutputStream out = Files.newOutputStream(FILE)) {
                p.store(out, "CYBER MINER settings");
            }
        } catch (IOException ignored) {
        }
    }

    private static int parseInt(String value, int fallback) {
        try { return Integer.parseInt(value); } catch (Exception e) { return fallback; }
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
