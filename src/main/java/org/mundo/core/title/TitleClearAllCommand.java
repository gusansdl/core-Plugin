package org.mundo.core.title;

import org.bukkit.Bukkit;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.mundo.core.Main;

import java.util.Collections;
import java.util.List;

public class TitleClearAllCommand implements CommandExecutor, TabCompleter {

    private final Main plugin;

    public TitleClearAllCommand(Main plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        if (!sender.isOp() && !sender.hasPermission("diacore.admin")) {
            sender.sendMessage(color("&c권한이 없습니다."));
            return true;
        }

        int count = plugin.getTitleManager().clearAllTitles();

        for (Player player : Bukkit.getOnlinePlayers()) {
            plugin.getTitleManager().refreshPlayer(player);
        }

        sender.sendMessage(color("&b[DiaCore] &c전체 칭호 데이터가 초기화되었습니다. &7(" + count + "명)"));
        return true;
    }

    private String color(String text) {
        return org.mundo.core.util.ColorUtil.color(text);
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        return Collections.emptyList();
    }
}
