package org.mundo.core.title;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.mundo.core.Main;
import org.mundo.core.util.ColorUtil;

public class TitleGiveCommand implements CommandExecutor {

    private final Main plugin;

    public TitleGiveCommand(Main plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        if (!sender.isOp() && !sender.hasPermission("diacore.admin")) {
            sender.sendMessage(color("&c권한이 없습니다."));
            return true;
        }

        if (args.length < 2) {
            sender.sendMessage(color("&b[DiaCore] &f사용법: &e/칭호발급 <플레이어> <칭호>"));
            sender.sendMessage(color("&7예시: &e/칭호발급 Mundo &c&l[<#df5e17>운영자</#b288e8>]&f"));
            return true;
        }

        Player target = findPlayer(args[0]);

        if (target == null) {
            sender.sendMessage(color("&c해당 플레이어가 온라인이 아닙니다."));
            return true;
        }

        String rawTitle = joinArgs(args, 1).trim();

        if (rawTitle.isEmpty()) {
            sender.sendMessage(color("&c칭호가 비어있습니다."));
            return true;
        }

        plugin.getTitleManager().giveTitle(target.getUniqueId(), rawTitle);
        plugin.getTitleManager().refreshPlayer(target);

        String targetName = getSafeNickname(target);

        target.sendMessage(color("&b[DiaCore] &a새 칭호를 획득했습니다: &f" + rawTitle));
        sender.sendMessage(color("&b[DiaCore] &f" + targetName + "&a님에게 칭호를 지급했습니다: &f" + rawTitle));

        return true;
    }

    private Player findPlayer(String input) {

        Player target = Bukkit.getPlayerExact(input);

        if (target != null) {
            return target;
        }

        target = Bukkit.getPlayer(input);

        if (target != null) {
            return target;
        }

        String search = strip(input);

        for (Player online : Bukkit.getOnlinePlayers()) {

            if (online.getName().equalsIgnoreCase(input)) {
                return online;
            }

            if (online.getName().equalsIgnoreCase(search)) {
                return online;
            }

            String displayName = strip(online.getDisplayName());
            String playerListName = strip(online.getPlayerListName());

            if (displayName.equalsIgnoreCase(search)) {
                return online;
            }

            if (playerListName.equalsIgnoreCase(search)) {
                return online;
            }

            if (plugin.getNicknameManager() != null) {
                String nickname = plugin.getNicknameManager().getNickname(online);

                if (nickname != null && strip(nickname).equalsIgnoreCase(search)) {
                    return online;
                }
            }
        }

        return null;
    }

    private String joinArgs(String[] args, int start) {
        StringBuilder builder = new StringBuilder();

        for (int i = start; i < args.length; i++) {
            builder.append(args[i]);

            if (i < args.length - 1) {
                builder.append(" ");
            }
        }

        return builder.toString();
    }

    private String getSafeNickname(Player player) {

        if (plugin.getNicknameManager() == null) {
            return player.getName();
        }

        String nickname = plugin.getNicknameManager().getNickname(player);

        if (nickname == null) {
            return player.getName();
        }

        String stripped = strip(nickname);

        if (stripped == null || stripped.trim().isEmpty()) {
            return player.getName();
        }

        return nickname;
    }

    private String strip(String text) {
        if (text == null) return "";

        String colored = color(text);
        String stripped = ChatColor.stripColor(colored);

        if (stripped == null) return "";

        return stripped.trim();
    }

    private String color(String text) {
        return ColorUtil.color(text);
    }
}