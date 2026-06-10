package org.mundo.core.nickname;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Scoreboard;
import org.mundo.core.Main;

public class NicknameManager {

    private final Main plugin;

    public NicknameManager(Main plugin) {
        this.plugin = plugin;
    }

    public String getNickname(Player player) {
        return plugin.getPlayerDataManager().getNickname(
                player.getUniqueId(),
                player.getName()
        );
    }

    public void setNickname(Player player, String nickname) {
        plugin.getPlayerDataManager().setNickname(player.getUniqueId(), nickname);

        apply(player);

        if (plugin.getScoreboardManager() != null) {
            plugin.getScoreboardManager().updateAll();
        }

        refreshPacketNametag(player);
    }

    public void apply(Player player) {
        String nickname = color(getNickname(player));

        player.setDisplayName(nickname);
        player.setPlayerListName(nickname);
    }

    public void applyNametags(Scoreboard board) {
        // 머리 위 이름표는 PacketNameTagManager가 처리합니다.
    }

    public void refreshAllNametags() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            apply(player);
            refreshPacketNametag(player);
        }

        if (plugin.getScoreboardManager() != null) {
            plugin.getScoreboardManager().updateAll();
        }
    }

    public void refreshPacketNametag(Player player) {
        if (plugin.getPacketNameTagManager() == null) return;
        if (plugin.getTitleManager() == null) return;

        plugin.getPacketNameTagManager().sendUpdate(
                player,
                getNickname(player),
                plugin.getTitleManager().getDisplayTitle(player)
        );
    }

    private String color(String text) {
        if (text == null) return "";

        java.util.regex.Matcher matcher =
                java.util.regex.Pattern.compile("&#([A-Fa-f0-9]{6})").matcher(text);

        while (matcher.find()) {
            String hex = matcher.group(1);

            text = text.replace(
                    "&#" + hex,
                    net.md_5.bungee.api.ChatColor.of("#" + hex).toString()
            );
        }

        return ChatColor.translateAlternateColorCodes('&', text);
    }

    public void refreshTab() {
        if (Bukkit.getPluginManager().getPlugin("TAB") == null) {
            return;
        }

        Bukkit.getScheduler().runTaskLater(plugin, () -> {
            Bukkit.dispatchCommand(
                    Bukkit.getConsoleSender(),
                    "tab reload"
            );
        }, 2L);
    }
}