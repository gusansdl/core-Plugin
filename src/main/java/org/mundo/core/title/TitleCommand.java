package org.mundo.core.title;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.mundo.core.Main;

import java.util.ArrayList;
import java.util.List;

public class TitleCommand implements CommandExecutor {

    private final Main plugin;

    public TitleCommand(Main plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        if (!(sender instanceof Player)) {
            sender.sendMessage("플레이어만 사용할 수 있습니다.");
            return true;
        }

        Player player = (Player) sender;
        openTitleGui(player);

        return true;
    }

    private void openTitleGui(Player player) {
        List<String> titles = plugin.getTitleManager().getOwnedTitles(player.getUniqueId());

        Inventory inv = Bukkit.createInventory(null, 54, color("&8칭호 목록"));

        ItemStack clear = new ItemStack(Material.BARRIER);
        ItemMeta clearMeta = clear.getItemMeta();
        clearMeta.setDisplayName(color("&c칭호 해제"));
        List<String> clearLore = new ArrayList<>();
        clearLore.add(color("&7현재 칭호를 해제합니다."));
        clearMeta.setLore(clearLore);
        clear.setItemMeta(clearMeta);
        inv.setItem(49, clear);

        if (titles.isEmpty()) {
            ItemStack none = new ItemStack(Material.PAPER);
            ItemMeta meta = none.getItemMeta();
            meta.setDisplayName(color("&c보유한 칭호가 없습니다."));
            List<String> lore = new ArrayList<>();
            lore.add(color("&7이벤트나 보상으로 칭호를 획득해보세요."));
            meta.setLore(lore);
            none.setItemMeta(meta);

            inv.setItem(22, none);
            player.openInventory(inv);
            return;
        }

        String selected = plugin.getTitleManager().getSelectedTitle(player.getUniqueId());

        int slot = 0;

        for (String title : titles) {
            if (slot >= 45) break;

            ItemStack item = new ItemStack(Material.NAME_TAG);
            ItemMeta meta = item.getItemMeta();

            meta.setDisplayName(color(title));

            List<String> lore = new ArrayList<>();

            if (title.equals(selected)) {
                lore.add(color("&a현재 적용 중인 칭호입니다."));
            } else {
                lore.add(color("&7클릭하면 이 칭호를 적용합니다."));
            }

            lore.add("");
            lore.add(color("&f미리보기: " + title + " " + plugin.getNicknameManager().getNickname(player)));

            meta.setLore(lore);
            item.setItemMeta(meta);

            inv.setItem(slot, item);
            slot++;
        }

        player.openInventory(inv);
    }

    private String color(String text) {
        return org.mundo.core.util.ColorUtil.color(text);
    }
}