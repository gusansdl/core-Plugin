package org.mundo.core.nickname;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.mundo.core.Main;

public class ChatListener implements Listener {

    private final Main plugin;

    public ChatListener(Main plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onChat(AsyncPlayerChatEvent event) {

        Player player = event.getPlayer();

        String title = plugin.getTitleManager().getDisplayTitle(player);
        String nickname = plugin.getNicknameManager().getNickname(player);

        String namePart;

        if (title == null || title.isEmpty()) {
            namePart = nickname;
        } else {
            namePart = title + " " + nickname;
        }

        event.setFormat(color("&f" + namePart + " &7: &f%2$s"));
    }

    private String color(String text) {
        return ChatColor.translateAlternateColorCodes('&', text);
    }
}