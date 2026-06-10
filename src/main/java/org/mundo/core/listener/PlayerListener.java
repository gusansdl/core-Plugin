package org.mundo.core.listener;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.mundo.core.Main;

public class PlayerListener implements Listener {

    private final Main plugin;

    public PlayerListener(Main plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {

        Player joined = event.getPlayer();

        plugin.getPlayerDataManager().createDefaultData(
                joined.getUniqueId(),
                joined.getName()
        );

        plugin.getNicknameManager().apply(joined);
        plugin.getScoreboardManager().update(joined);

        Bukkit.getScheduler().runTaskLater(plugin, () -> {

            for (Player target : Bukkit.getOnlinePlayers()) {
                plugin.getPacketNameTagManager().sendUpdate(
                        target,
                        plugin.getNicknameManager().getNickname(target),
                        plugin.getTitleManager().getDisplayTitle(target)
                );
            }

            plugin.getLogger().info("네임태그 동기화 완료 -> " + joined.getName());

        }, 40L);
    }
}