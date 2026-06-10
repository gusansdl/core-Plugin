package org.mundo.core.title;

import org.bukkit.ChatColor;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.mundo.core.Main;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.UUID;

public class TitleManager {

    private final Main plugin;
    private final File file;
    private YamlConfiguration data;

    public TitleManager(Main plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "titles.yml");
        load();
    }

    public void load() {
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
        try {
            data.save(file);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public List<String> getOwnedTitles(UUID uuid) {
        return data.getStringList("players." + uuid + ".owned");
    }

    public String getSelectedTitle(UUID uuid) {
        return data.getString("players." + uuid + ".selected", "");
    }

    public void giveTitle(UUID uuid, String title) {
        String coloredTitle = color(title);

        List<String> owned = getOwnedTitles(uuid);

        if (findOwnedTitle(uuid, coloredTitle) == null) {
            owned.add(coloredTitle);
        }

        data.set("players." + uuid + ".owned", owned);

        if (getSelectedTitle(uuid).isEmpty()) {
            data.set("players." + uuid + ".selected", coloredTitle);
        }

        save();
    }

    public boolean removeTitle(UUID uuid, String title) {
        String realTitle = findOwnedTitle(uuid, title);

        if (realTitle == null) {
            return false;
        }

        List<String> owned = getOwnedTitles(uuid);
        owned.remove(realTitle);

        data.set("players." + uuid + ".owned", owned);

        String selected = getSelectedTitle(uuid);

        if (normalize(selected).equalsIgnoreCase(normalize(realTitle))) {
            data.set("players." + uuid + ".selected", "");
        }

        save();
        return true;
    }

    public void clearPlayerTitles(UUID uuid) {
        data.set("players." + uuid, null);
        save();
    }

    public int clearAllTitles() {
        ConfigurationSection players = data.getConfigurationSection("players");

        int count = 0;

        if (players != null) {
            count = players.getKeys(false).size();
        }

        data.set("players", null);
        save();

        return count;
    }

    public boolean hasTitle(UUID uuid, String title) {
        return findOwnedTitle(uuid, title) != null;
    }

    public boolean selectTitle(Player player, String title) {
        String realTitle = findOwnedTitle(player.getUniqueId(), title);

        if (realTitle == null) {
            return false;
        }

        data.set("players." + player.getUniqueId() + ".selected", realTitle);
        save();

        refreshPlayer(player);
        return true;
    }

    public void clearTitle(Player player) {
        data.set("players." + player.getUniqueId() + ".selected", "");
        save();

        refreshPlayer(player);
    }

    public String getDisplayTitle(Player player) {
        String title = getSelectedTitle(player.getUniqueId());

        if (title == null || title.isEmpty()) {
            return "";
        }

        return color(title);
    }

    public void refreshPlayer(Player player) {
        plugin.getNicknameManager().apply(player);

        if (plugin.getScoreboardManager() != null) {
            plugin.getScoreboardManager().updateAll();
        }

        if (plugin.getNicknameManager() != null) {
            plugin.getNicknameManager().refreshTab();
            plugin.getNicknameManager().refreshPacketNametag(player);
        }
    }

    private String findOwnedTitle(UUID uuid, String title) {
        String target = normalize(title);

        for (String owned : getOwnedTitles(uuid)) {
            if (normalize(owned).equalsIgnoreCase(target)) {
                return owned;
            }
        }

        return null;
    }

    private String normalize(String text) {
        if (text == null) return "";

        String colored = color(text);
        String stripped = ChatColor.stripColor(colored);

        if (stripped == null) return "";

        return stripped
                .replace("[", "")
                .replace("]", "")
                .replace("§", "")
                .replace("&", "")
                .replaceAll("<#[A-Fa-f0-9]{6}>", "")
                .replaceAll("</#[A-Fa-f0-9]{6}>", "")
                .replaceAll("<[^>]+>", "")
                .trim();
    }

    private String color(String text) {
        return org.mundo.core.util.ColorUtil.color(text);
    }
}
