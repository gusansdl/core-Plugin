package org.mundo.core.nickname;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.mundo.core.Main;

public class NicknameCommand implements CommandExecutor {

    private final Main plugin;

    public NicknameCommand(Main plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        if (!(sender instanceof Player)) {
            sender.sendMessage("플레이어만 사용할 수 있습니다.");
            return true;
        }

        Player player = (Player) sender;

        if (args.length < 1) {
            player.sendMessage(color("&b[DiaCore] &f사용법: &e/닉네임 <닉네임>"));
            return true;
        }

        String nickname = args[0];

        if (ChatColor.stripColor(color(nickname)).length() > 8) {
            player.sendMessage(color("&b[DiaCore] &c닉네임은 최대 8글자까지 가능합니다."));
            return true;
        }

        if (nickname.contains(" ")) {
            player.sendMessage(color("&b[DiaCore] &c닉네임에는 공백을 사용할 수 없습니다."));
            return true;
        }

        plugin.getNicknameManager().setNickname(player, nickname);

        player.sendMessage(color("&b[DiaCore] &a닉네임이 &f" + nickname + " &a(으)로 변경되었습니다."));
        return true;
    }

    private String color(String text) {
        return ChatColor.translateAlternateColorCodes('&', text);
    }
}