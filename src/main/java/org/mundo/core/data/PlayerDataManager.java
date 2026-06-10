package org.mundo.core.data;

import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

public class PlayerDataManager {

    private final JavaPlugin plugin;
    private File file;
    private YamlConfiguration data;

    public PlayerDataManager(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void load() {
        file = new File(plugin.getDataFolder(), "players.yml");

        if (!file.exists()) {
            try {
                plugin.getDataFolder().mkdirs();
                file.createNewFile();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        data = YamlConfiguration.loadConfiguration(file);
    }

    public void save() {
        if (data == null || file == null) return;

        try {
            data.save(file);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void createDefaultData(UUID uuid, String name) {
        String path = "players." + uuid;

        if (data.contains(path)) return;

        data.set(path + ".name", name);
        data.set(path + ".nickname", name);
        data.set(path + ".hud-enabled", true);

        save();
    }

    public String getNickname(UUID uuid, String def) {
        return data.getString("players." + uuid + ".nickname", def);
    }

    public void setNickname(UUID uuid, String nickname) {
        data.set("players." + uuid + ".nickname", nickname);
        save();
    }

    public boolean isHudEnabled(UUID uuid) {
        return data.getBoolean("players." + uuid + ".hud-enabled", true);
    }

    public void setHudEnabled(UUID uuid, boolean enabled) {
        data.set("players." + uuid + ".hud-enabled", enabled);
        save();
    }
}