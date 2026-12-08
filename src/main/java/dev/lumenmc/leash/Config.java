package dev.lumenmc.leash;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

/** config/lumenleash.json. Set a switch to false and the mod leaves that mob exactly as vanilla. */
public final class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static volatile Config instance;

    /** Villagers can be leashed. */
    public boolean villagers = true;
    /** Wandering traders can be leashed. */
    public boolean wanderingTrader = true;

    public static Config get() {
        Config c = instance;
        if (c == null) {
            synchronized (Config.class) {
                if (instance == null) instance = load(path());
                c = instance;
            }
        }
        return c;
    }

    /** Test hook. */
    public static void set(Config c) {
        instance = c;
    }

    static Path path() {
        return FabricLoader.getInstance().getConfigDir().resolve("lumenleash.json");
    }

    static Config load(Path file) {
        Config c = null;
        try {
            if (Files.exists(file)) c = GSON.fromJson(Files.readString(file), Config.class);
        } catch (Exception e) {
            System.err.println("[LumenLeash] bad config, using defaults and leaving the file as it is: " + e);
            return new Config();
        }
        if (c == null) c = new Config();
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, GSON.toJson(c));
        } catch (Exception e) {
            System.err.println("[LumenLeash] could not save config: " + e);
        }
        return c;
    }

    static Config fromJson(String json) {
        Config c = GSON.fromJson(json, Config.class);
        return c == null ? new Config() : c;
    }

    String toJson() {
        return GSON.toJson(this);
    }

    /** True when this config makes the given kind of mob leashable. */
    public boolean allows(boolean isVillager, boolean isWanderingTrader) {
        return (isVillager && villagers) || (isWanderingTrader && wanderingTrader);
    }
}
