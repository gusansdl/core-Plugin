package org.mundo.core.title;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.mundo.core.Main;

import java.util.*;

public class TitleAdminCommand implements CommandExecutor, TabCompleter {

    private static final Map<UUID, UUID> editingTarget = new HashMap<>();
    private static final Map<UUID, String> editingTargetName = new HashMap<>();

    private final Main plugin;

    public TitleAdminCommand(Main plugin) {
        this.plugin = plugin;
    }

    public static UUID getEditingTarget(Player admin) {
        return editingTarget.get(admin.getUniqueId());
    }

    public static String getEditingTargetName(Player admin) {
        return editingTargetName.getOrDefault(admin.getUniqueId(), "알 수 없음");
    }

    public static void clearEditingTarget(Player admin) {
        editingTarget.remove(admin.getUniqueId());
        editingTargetName.remove(admin.getUniqueId());
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        if (!(sender instanceof Player)) {
            sender.sendMessage("플레이어만 사용할 수 있습니다.");
            return true;
        }

        Player admin = (Player) sender;

        if (!admin.isOp() && !admin.hasPermission("diacore.admin")) {
            admin.sendMessage(color("&c권한이 없습니다."));
            return true;
        }

        if (args.length < 1) {
            admin.sendMessage(color("&b[DiaCore] &f사용법: &e/칭호관리 <플레이어>"));
            return true;
        }

        OfflinePlayer target = findOfflinePlayer(args[0]);

        if (target == null || target.getUniqueId() == null) {
            admin.sendMessage(color("&c해당 플레이어를 찾을 수 없습니다."));
            return true;
        }

        openAdminGui(admin, target);
        return true;
    }

    private void openAdminGui(Player admin, OfflinePlayer target) {
        UUID targetUuid = target.getUniqueId();
        String targetName = target.getName() == null ? targetUuid.toString() : target.getName();

        editingTarget.put(admin.getUniqueId(), targetUuid);
        editingTargetName.put(admin.getUniqueId(), targetName);

        List<String> titles = plugin.getTitleManager().getOwnedTitles(targetUuid);
        Inventory inv = Bukkit.createInventory(null, 54, color("&8칭호 관리"));

        ItemStack info = new ItemStack(Material.BOOK);
        ItemMeta infoMeta = info.getItemMeta();
        infoMeta.setDisplayName(color("&e대상: &f" + targetName));
        List<String> infoLore = new ArrayList<>();
        infoLore.add(color("&7칭호를 클릭하면 해당 칭호가 삭제됩니다."));
        infoLore.add(color("&c주의: 삭제는 바로 적용됩니다."));
        infoMeta.setLore(infoLore);
        info.setItemMeta(infoMeta);
        inv.setItem(4, info);

        ItemStack close = new ItemStack(Material.BARRIER);
        ItemMeta closeMeta = close.getItemMeta();
        closeMeta.setDisplayName(color("&c닫기"));
        close.setItemMeta(closeMeta);
        inv.setItem(49, close);

        if (titles.isEmpty()) {
            ItemStack none = new ItemStack(Material.PAPER);
            ItemMeta meta = none.getItemMeta();
            meta.setDisplayName(color("&c보유한 칭호가 없습니다."));
            List<String> lore = new ArrayList<>();
            lore.add(color("&7삭제할 칭호가 없습니다."));
            meta.setLore(lore);
            none.setItemMeta(meta);
            inv.setItem(22, none);

            admin.openInventory(inv);
            return;
        }

        String selected = plugin.getTitleManager().getSelectedTitle(targetUuid);

        int slot = 9;

        for (String title : titles) {
            if (slot >= 45) break;

            ItemStack item = new ItemStack(Material.NAME_TAG);
            ItemMeta meta = item.getItemMeta();

            meta.setDisplayName(color(title));

            List<String> lore = new ArrayList<>();

            if (normalize(title).equalsIgnoreCase(normalize(selected))) {
                lore.add(color("&a현재 적용 중인 칭호입니다."));
                lore.add(color("&7삭제하면 적용 칭호도 해제됩니다."));
            }

            lore.add(color("&c클릭하면 이 칭호를 삭제합니다."));
            lore.add("");
            lore.add(color("&f원본: " + title));

            meta.setLore(lore);
            item.setItemMeta(meta);

            inv.setItem(slot, item);
            slot++;
        }

        admin.openInventory(inv);
    }

    private OfflinePlayer findOfflinePlayer(String input) {
        Player online = Bukkit.getPlayerExact(input);

        if (online != null) {
            return online;
        }

        online = Bukkit.getPlayer(input);

        if (online != null) {
            return online;
        }

        for (OfflinePlayer offline : Bukkit.getOfflinePlayers()) {
            if (offline.getName() != null && offline.getName().equalsIgnoreCase(input)) {
                return offline;
            }
        }

        return null;
    }

    private String normalize(String text) {
        if (text == null) return "";

        String colored = color(text);
        String stripped = ChatColor.stripColor(colored);

        if (stripped == null) return "";

        return stripped
                .replace("[", "")
                .replace("]", "")
                .replace("§", "")
                .replace("&", "")
                .replaceAll("<#[A-Fa-f0-9]{6}>", "")
                .replaceAll("</#[A-Fa-f0-9]{6}>", "")
                .replaceAll("<[^>]+>", "")
                .trim();
    }

    private String color(String text) {
        return org.mundo.core.util.ColorUtil.color(text);
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {

        if (!sender.isOp() && !sender.hasPermission("diacore.admin")) {
            return Collections.emptyList();
        }

        if (args.length == 1) {
            List<String> names = new ArrayList<>();

            for (Player player : Bukkit.getOnlinePlayers()) {
                names.add(player.getName());
            }

            names.removeIf(name -> !name.toLowerCase().startsWith(args[0].toLowerCase()));
            Collections.sort(names);
            return names;
        }

        return Collections.emptyList();
    }
}
