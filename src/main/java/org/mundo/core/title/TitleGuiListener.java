package org.mundo.core.title;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.mundo.core.Main;

import java.util.UUID;

public class TitleGuiListener implements Listener {

    private final Main plugin;

    public TitleGuiListener(Main plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {

        if (!(event.getWhoClicked() instanceof Player)) return;

        Player player = (Player) event.getWhoClicked();
        String guiTitle = event.getView().getTitle();

        if (guiTitle.equals(color("&8칭호 목록"))) {
            handlePlayerTitleGui(event, player);
            return;
        }

        if (guiTitle.equals(color("&8칭호 관리"))) {
            handleAdminTitleGui(event, player);
        }
    }

    @EventHandler
    public void onClose(InventoryCloseEvent event) {

        if (!(event.getPlayer() instanceof Player)) return;

        Player player = (Player) event.getPlayer();

        if (event.getView().getTitle().equals(color("&8칭호 관리"))) {
            TitleAdminCommand.clearEditingTarget(player);
        }
    }

    private void handlePlayerTitleGui(InventoryClickEvent event, Player player) {
        event.setCancelled(true);

        ItemStack item = event.getCurrentItem();

        if (item == null || item.getType() == Material.AIR) {
            return;
        }

        if (item.getType() == Material.BARRIER) {
            plugin.getTitleManager().clearTitle(player);
            player.closeInventory();
            player.sendMessage(color("&b[DiaCore] &c칭호를 해제했습니다."));
            return;
        }

        if (item.getType() != Material.NAME_TAG) {
            return;
        }

        ItemMeta meta = item.getItemMeta();

        if (meta == null || !meta.hasDisplayName()) {
            return;
        }

        String title = meta.getDisplayName();

        boolean success = plugin.getTitleManager().selectTitle(player, title);

        if (!success) {
            player.sendMessage(color("&c보유하지 않은 칭호입니다."));
            return;
        }

        player.closeInventory();
        player.sendMessage(color("&b[DiaCore] &a칭호가 적용되었습니다: &f" + title));
    }

    private void handleAdminTitleGui(InventoryClickEvent event, Player admin) {
        event.setCancelled(true);

        if (!admin.isOp() && !admin.hasPermission("diacore.admin")) {
            admin.closeInventory();
            admin.sendMessage(color("&c권한이 없습니다."));
            return;
        }

        ItemStack item = event.getCurrentItem();

        if (item == null || item.getType() == Material.AIR) {
            return;
        }

        if (item.getType() == Material.BARRIER) {
            admin.closeInventory();
            return;
        }

        if (item.getType() != Material.NAME_TAG) {
            return;
        }

        ItemMeta meta = item.getItemMeta();

        if (meta == null || !meta.hasDisplayName()) {
            return;
        }

        UUID targetUuid = TitleAdminCommand.getEditingTarget(admin);
        String targetName = TitleAdminCommand.getEditingTargetName(admin);

        if (targetUuid == null) {
            admin.closeInventory();
            admin.sendMessage(color("&c관리 대상 정보를 찾을 수 없습니다. 다시 /칭호관리 <플레이어> 를 입력해주세요."));
            return;
        }

        String title = meta.getDisplayName();
        boolean success = plugin.getTitleManager().removeTitle(targetUuid, title);

        if (!success) {
            admin.sendMessage(color("&c이미 삭제되었거나 보유하지 않은 칭호입니다."));
            return;
        }

        Player onlineTarget = Bukkit.getPlayer(targetUuid);

        if (onlineTarget != null) {
            plugin.getTitleManager().refreshPlayer(onlineTarget);
            onlineTarget.sendMessage(color("&b[DiaCore] &c보유 칭호가 삭제되었습니다: &f" + title));
        }

        admin.closeInventory();
        admin.sendMessage(color("&b[DiaCore] &f" + targetName + "&c님의 칭호를 삭제했습니다: &f" + title));
    }

    private String color(String text) {
        return org.mundo.core.util.ColorUtil.color(text);
    }
}
