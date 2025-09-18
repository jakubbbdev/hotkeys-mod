package dev.jakub.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.jakub.client.HotKeysConfig;
import net.fabricmc.loader.api.FabricLoader;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class ConfigManager {

    private static final File CONFIG_FILE = new File(FabricLoader.getInstance().getConfigDir().toFile(), "hotkeys.json");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public static HotKeysConfig config = new HotKeysConfig();

    public static void loadConfig() {
        if (CONFIG_FILE.exists()) {
            try (FileReader reader = new FileReader(CONFIG_FILE)) {
                config = GSON.fromJson(reader, HotKeysConfig.class);
                System.out.println("Loaded config from file");
            } catch (IOException e) {
                e.printStackTrace();
            }
        } else {
            System.out.println("No config file found, creating new one");

        }
    }

    public static void saveConfig() {
        try (FileWriter writer = new FileWriter(CONFIG_FILE)) {
            GSON.toJson(config, writer);
            System.out.println("Saved config to file");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
