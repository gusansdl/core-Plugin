package org.mundo.core.scoreboard;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.scoreboard.*;
import org.mundo.core.Main;
import org.mundo.dia.roulette.DiamondManager;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public class CoreScoreboardManager {

    private final Main plugin;
    private BukkitTask task;

    public CoreScoreboardManager(Main plugin) {
        this.plugin = plugin;
    }

    public void start() {
        if (!plugin.getConfig().getBoolean("scoreboard.enabled", true)) return;

        long ticks = plugin.getConfig().getLong("scoreboard.update-ticks", 20L);

        task = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            updateAll();
        }, 20L, ticks);
    }

    public void stop() {
        if (task != null) {
            task.cancel();
            task = null;
        }
    }

    public void update(Player player) {

        if (!plugin.getPlayerDataManager().isHudEnabled(player.getUniqueId())) {
            return;
        }

        Scoreboard board = Bukkit.getScoreboardManager().getNewScoreboard();

        String title = color(plugin.getConfig().getString("scoreboard.title", "&b&lDIAMOND"));

        Objective obj = board.registerNewObjective("diacore", "dummy", title);
        obj.setDisplaySlot(DisplaySlot.SIDEBAR);

        List<String> lines = plugin.getConfig().getStringList("scoreboard.lines");

        int score = lines.size();

        for (int i = 0; i < lines.size(); i++) {

            String line = replace(player, lines.get(i));

            if (line.isEmpty()) {
                line = ChatColor.values()[i].toString();
            } else {
                line = color(line);
            }

            obj.getScore(line).setScore(score);
            score--;
        }

        plugin.getNicknameManager().applyNametags(board);

        player.setScoreboard(board);
    }

    public void updateAll() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            plugin.getNicknameManager().apply(player);
            update(player);
        }
    }

    private String replace(Player player, String text) {
        UUID uuid = player.getUniqueId();

        DiamondManager.createDefaultData(uuid);

        return text
                .replace("%nickname%", plugin.getNicknameManager().getNickname(player))
                .replace("%world%", getWorldName(player.getWorld().getName()))
                .replace("%submitted%", String.valueOf(DiamondManager.getSubmitted(uuid)))
                .replace("%remaining%", String.valueOf(DiamondManager.getRemaining(uuid)))
                .replace("%rank%", String.valueOf(getRank(uuid)))
                .replace("%online%", String.valueOf(Bukkit.getOnlinePlayers().size()));
    }

    private int getRank(UUID uuid) {
        List<Map.Entry<UUID, Integer>> ranking = DiamondManager.getRankingByRemaining();

        for (int i = 0; i < ranking.size(); i++) {
            if (ranking.get(i).getKey().equals(uuid)) {
                return i + 1;
            }
        }

        return 0;
    }

    private String getWorldName(String worldName) {
        return plugin.getConfig().getString("worlds." + worldName, worldName);
    }

    private String color(String text) {

        if (text == null) return "";

        java.util.regex.Pattern gradientPattern =
                java.util.regex.Pattern.compile("<#([A-Fa-f0-9]{6})>(.*?)</#([A-Fa-f0-9]{6})>");

        java.util.regex.Matcher gradientMatcher = gradientPattern.matcher(text);

        StringBuffer buffer = new StringBuffer();

        while (gradientMatcher.find()) {
            String startHex = gradientMatcher.group(1);
            String content = gradientMatcher.group(2);
            String endHex = gradientMatcher.group(3);

            String gradientText = gradient(content, startHex, endHex);

            gradientMatcher.appendReplacement(
                    buffer,
                    java.util.regex.Matcher.quoteReplacement(gradientText)
            );
        }

        gradientMatcher.appendTail(buffer);
        text = buffer.toString();

        java.util.regex.Matcher hexMatcher =
                java.util.regex.Pattern.compile("&#([A-Fa-f0-9]{6})").matcher(text);

        while (hexMatcher.find()) {
            String hex = hexMatcher.group(1);

            text = text.replace(
                    "&#" + hex,
                    net.md_5.bungee.api.ChatColor.of("#" + hex).toString()
            );
        }

        return ChatColor.translateAlternateColorCodes('&', text);
    }

    private String gradient(String text, String startHex, String endHex) {

        if (text == null || text.isEmpty()) return "";

        int startR = Integer.parseInt(startHex.substring(0, 2), 16);
        int startG = Integer.parseInt(startHex.substring(2, 4), 16);
        int startB = Integer.parseInt(startHex.substring(4, 6), 16);

        int endR = Integer.parseInt(endHex.substring(0, 2), 16);
        int endG = Integer.parseInt(endHex.substring(2, 4), 16);
        int endB = Integer.parseInt(endHex.substring(4, 6), 16);

        StringBuilder result = new StringBuilder();

        int length = text.length();

        for (int i = 0; i < length; i++) {

            double ratio = length == 1 ? 0 : (double) i / (length - 1);

            int r = (int) Math.round(startR + (endR - startR) * ratio);
            int g = (int) Math.round(startG + (endG - startG) * ratio);
            int b = (int) Math.round(startB + (endB - startB) * ratio);

            String hex = String.format("#%02X%02X%02X", r, g, b);

            result.append(net.md_5.bungee.api.ChatColor.of(hex));
            result.append(net.md_5.bungee.api.ChatColor.BOLD);
            result.append(text.charAt(i));
        }

        return result.toString();
    }
}