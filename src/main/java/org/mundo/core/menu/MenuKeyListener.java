package org.mundo.core.menu;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;

public class MenuKeyListener implements Listener {

    @EventHandler
    public void onSwapHand(PlayerSwapHandItemsEvent event) {
        if (!event.getPlayer().isSneaking()) return;

        // Shift + F일 때 실제 손 아이템 교체 방지
        event.setCancelled(true);
    }
}