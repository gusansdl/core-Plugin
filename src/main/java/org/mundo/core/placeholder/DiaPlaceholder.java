package org.mundo.core.placeholder;

import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;
import org.mundo.dia.roulette.DiamondManager;

public class DiaPlaceholder extends PlaceholderExpansion {

    private final JavaPlugin plugin;

    public DiaPlaceholder(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public @NotNull String getIdentifier() {
        return "diacore";
    }

    @Override
    public @NotNull String getAuthor() {
        return "Mundo";
    }

    @Override
    public @NotNull String getVersion() {
        return plugin.getDescription().getVersion();
    }

    @Override
    public boolean persist() {
        return true;
    }

    @Override
    public String onPlaceholderRequest(Player player, @NotNull String params) {

        if (player == null) {
            return "";
        }

        DiamondManager.createDefaultData(player.getUniqueId());

        switch (params.toLowerCase()) {

            case "nickname":
                return ((org.mundo.core.Main) plugin)
                        .getNicknameManager()
                        .getNickname(player);

            case "title":
                return ((org.mundo.core.Main) plugin)
                        .getTitleManager()
                        .getDisplayTitle(player);

            case "world":
                return getWorldName(player.getWorld().getName());

            case "submitted":
                return String.valueOf(DiamondManager.getSubmitted(player.getUniqueId()));

            case "target":
                return String.valueOf(DiamondManager.getTarget(player.getUniqueId()));

            case "remaining":
                return String.valueOf(DiamondManager.getRemaining(player.getUniqueId()));

            case "progress":
                int submitted = DiamondManager.getSubmitted(player.getUniqueId());
                int target = DiamondManager.getTarget(player.getUniqueId());

                if (target <= 0) return "100";

                int percent = (int) Math.min(100, Math.floor((submitted * 100.0) / target));
                return String.valueOf(percent);

            default:
                return "";
        }
    }

    private String getWorldName(String worldName) {

        String path = "worlds." + worldName;

        if (plugin.getConfig().contains(path)) {
            return plugin.getConfig().getString(path, worldName);
        }

        return worldName;
    }
}