package org.mundo.core.command;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.mundo.core.Main;

public class CoreCommand implements CommandExecutor {

    private final Main plugin;

    public CoreCommand(Main plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        if (!sender.hasPermission("diacore.admin")) {
            plugin.getMessageManager().send(sender, "no-permission");
            return true;
        }

        if (args.length >= 1 && args[0].equalsIgnoreCase("리로드")) {
            plugin.reloadCore();
            plugin.getMessageManager().send(sender, "reload");
            return true;
        }

        sender.sendMessage("§e/디아코어 리로드");
        return true;
    }
}