package org.mundo.core.menu;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.plugin.messaging.PluginMessageListener;
import org.jetbrains.annotations.NotNull;

public class DiaMenuChannel implements PluginMessageListener {

    public static final String CHANNEL = "diaclient:menu_click";

    private final JavaPlugin plugin;

    public DiaMenuChannel(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void register() {
        plugin.getServer().getMessenger().registerIncomingPluginChannel(
                plugin,
                CHANNEL,
                this
        );
    }

    public void unregister() {
        plugin.getServer().getMessenger().unregisterIncomingPluginChannel(
                plugin,
                CHANNEL
        );
    }

    @Override
    public void onPluginMessageReceived(
            @NotNull String channel,
            @NotNull Player player,
            byte @NotNull [] message
    ) {
        if (!channel.equals(CHANNEL)) return;
        if (message.length <= 0) return;

        int buttonId = message[0];

        switch (buttonId) {
            case 1 -> Bukkit.dispatchCommand(player, "쓰레기통");
            case 2 -> player.sendMessage("§c[Dia] 감옥 이동은 아직 준비 중입니다.");
            case 3 -> player.sendMessage("§e[Dia] 우편함은 아직 준비 중입니다.");
            default -> player.sendMessage("§c알 수 없는 메뉴 버튼입니다.");
        }
    }
}