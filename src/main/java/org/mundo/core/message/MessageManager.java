package org.mundo.core.message;

import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

public class MessageManager {

    private final JavaPlugin plugin;

    public MessageManager(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public String get(String path) {
        String prefix = plugin.getConfig().getString("messages.prefix", "&b[DiaCore] &f");
        String message = plugin.getConfig().getString("messages." + path, path);

        message = message.replace("{prefix}", prefix);

        return color(message);
    }

    public String color(String text) {
        if (text == null) return "";
        return ChatColor.translateAlternateColorCodes('&', text);
    }

    public void send(CommandSender sender, String path) {
        sender.sendMessage(get(path));
    }

    public void send(CommandSender sender, String path, String placeholder, String value) {
        sender.sendMessage(get(path).replace(placeholder, value));
    }
}