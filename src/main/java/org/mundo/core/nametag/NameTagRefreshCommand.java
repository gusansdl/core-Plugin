package org.mundo.core.nametag;

import org.bukkit.Bukkit;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.mundo.core.Main;

public class NameTagRefreshCommand implements CommandExecutor {

    private final Main plugin;

    public NameTagRefreshCommand(Main plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        if (args.length < 2) {
            sender.sendMessage("사용법: /네임태그갱신 <플레이어> <남은다이아>");
            return true;
        }

        Player target = Bukkit.getPlayerExact(args[0]);

        if (target == null) {
            sender.sendMessage("플레이어를 찾을 수 없습니다.");
            return true;
        }

        int remainingDiamond;

        try {
            remainingDiamond = Integer.parseInt(args[1]);
        } catch (Exception e) {
            sender.sendMessage("남은다이아는 숫자여야 합니다.");
            return true;
        }

        plugin.getPacketNameTagManager().requestDiamondRefresh(target, remainingDiamond);

        return true;
    }
}