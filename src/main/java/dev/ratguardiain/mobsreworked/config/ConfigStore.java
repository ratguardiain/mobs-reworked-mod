package dev.ratguardiain.mobsreworked.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import dev.ratguardiain.mobsreworked.MobsReworkedMod;
import net.fabricmc.loader.api.FabricLoader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public final class ConfigStore {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("mob_improvements.json");
    private static MobImprovementsConfig current = new MobImprovementsConfig();

    private ConfigStore() {}
    public static synchronized MobImprovementsConfig get() { return current; }

    public static synchronized void load() {
        try {
            Files.createDirectories(PATH.getParent());
            if (!Files.exists(PATH)) { current = new MobImprovementsConfig(); save(); return; }
            MobImprovementsConfig parsed = GSON.fromJson(Files.readString(PATH, StandardCharsets.UTF_8), MobImprovementsConfig.class);
            if (parsed == null) throw new JsonParseException("Config root must be a JSON object");
            parsed.normalize();
            current = parsed;
            save();
        } catch (JsonParseException exception) {
            MobsReworkedMod.LOGGER.error("Invalid mob config; preserving it and loading safe defaults", exception);
            try { Files.move(PATH, PATH.resolveSibling("mob_improvements.json.invalid"), StandardCopyOption.REPLACE_EXISTING); }
            catch (IOException backupError) { MobsReworkedMod.LOGGER.warn("Could not preserve invalid config", backupError); }
            current = new MobImprovementsConfig();
            save();
        } catch (IOException exception) {
            MobsReworkedMod.LOGGER.error("Could not read mob config; using safe defaults", exception);
            current = new MobImprovementsConfig();
        }
    }

    public static synchronized void save() {
        current.normalize();
        try {
            Files.createDirectories(PATH.getParent());
            Path temp = PATH.resolveSibling(PATH.getFileName() + ".tmp");
            Files.writeString(temp, GSON.toJson(current) + System.lineSeparator(), StandardCharsets.UTF_8);
            try { Files.move(temp, PATH, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE); }
            catch (IOException noAtomicMove) { Files.move(temp, PATH, StandardCopyOption.REPLACE_EXISTING); }
        } catch (IOException exception) { MobsReworkedMod.LOGGER.error("Could not save mob config to {}", PATH, exception); }
    }

    public static final class MobImprovementsConfig {
        public int schemaVersion = 1;
        public CreeperSettings creepers = new CreeperSettings();
        public void normalize() {
            schemaVersion = 1;
            if (creepers == null) creepers = new CreeperSettings();
            creepers.normalize();
        }
    }

    public static final class CreeperSettings {
        public String mode = "vanilla";
        public double detectionRange = 16.0;
        public double hearingRange = 16.0;
        public boolean griefing = true;
        public double explosionDamageMultiplier = 1.0;
        public double fuseSeconds = 1.5;
        public void normalize() {
            mode = "custom".equalsIgnoreCase(mode) ? "custom" : "vanilla";
            detectionRange = clamp(detectionRange, 0, 128, 16);
            hearingRange = clamp(hearingRange, 0, 128, 16);
            explosionDamageMultiplier = clamp(explosionDamageMultiplier, 0, 10, 1);
            fuseSeconds = clamp(fuseSeconds, 0.2, 10, 1.5);
        }
        private static double clamp(double value, double min, double max, double fallback) {
            if (!Double.isFinite(value)) return fallback;
            return Math.max(min, Math.min(max, value));
        }
    }
}
