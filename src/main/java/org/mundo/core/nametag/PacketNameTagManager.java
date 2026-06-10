package org.mundo.core.nametag;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.mundo.core.Main;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class PacketNameTagManager {

    private final JavaPlugin plugin;
    private static final String CHANNEL = "diaclient:nametag";

    private final Set<UUID> pendingRefresh = ConcurrentHashMap.newKeySet();
    private final Map<UUID, Integer> diamondCache = new ConcurrentHashMap<>();

    private int refreshTaskId = -1;

    public PacketNameTagManager(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void register() {
        Bukkit.getMessenger().registerOutgoingPluginChannel(plugin, CHANNEL);
    }

    // 닉네임/칭호 변경, 접속 동기화용
    public void sendUpdate(Player target, String nickname, String title) {
        String mode = plugin.getConfig()
                .getString("nametag.mode", "CLASSIC")
                .trim()
                .toUpperCase();

        if (mode.equals("DIAMOND")) {
            Integer cachedDiamond = diamondCache.get(target.getUniqueId());

            if (cachedDiamond == null) {
                // 아직 DiamondContent에서 실제 남은 다이아 값을 받은 적이 없으면
                // 0개로 덮어쓰지 않는다.
                return;
            }

            sendUpdate(target, nickname, title, cachedDiamond);
            return;
        }

        sendUpdate(target, nickname, title, 0);
    }

    // 실제 전송
    public void sendUpdate(Player target, String nickname, String title, int diamond) {
        diamondCache.put(target.getUniqueId(), diamond);

        String mode = plugin.getConfig()
                .getString("nametag.mode", "CLASSIC")
                .trim()
                .toUpperCase();

        String json = "{"
                + "\"type\":\"update\","
                + "\"uuid\":\"" + target.getUniqueId() + "\","
                + "\"name\":\"" + escape(target.getName()) + "\","
                + "\"nickname\":\"" + escape(nickname) + "\","
                + "\"title\":\"" + escape(title) + "\","
                + "\"mode\":\"" + escape(mode) + "\","
                + "\"diamond\":\"" + diamond + "\""
                + "}";

        sendToAll(json);
    }

    // 다이아 변경용 5초 디바운스
    public void requestDiamondRefresh(Player player, int remainingDiamond) {
        if (player == null) return;

        UUID uuid = player.getUniqueId();

        diamondCache.put(uuid, remainingDiamond);
        pendingRefresh.add(uuid);

        if (refreshTaskId != -1) {
            return;
        }

        long delay = plugin.getConfig().getLong(
                "nametag.diamond-refresh-delay-ticks",
                100L
        );

        refreshTaskId = Bukkit.getScheduler().runTaskLater(plugin, () -> {
            Main core = Main.getInstance();

            for (UUID targetUuid : pendingRefresh) {
                Player target = Bukkit.getPlayer(targetUuid);

                if (target == null || !target.isOnline()) {
                    continue;
                }

                int latestDiamond = diamondCache.getOrDefault(targetUuid, 0);

                sendUpdate(
                        target,
                        core.getNicknameManager().getNickname(target),
                        core.getTitleManager().getDisplayTitle(target),
                        latestDiamond
                );
            }

            pendingRefresh.clear();
            refreshTaskId = -1;

        }, delay).getTaskId();
    }

    public void sendRemove(Player target) {
        String json = "{"
                + "\"type\":\"remove\","
                + "\"uuid\":\"" + target.getUniqueId() + "\""
                + "}";

        sendToAll(json);
    }

    public void sendClear(Player receiver) {
        String json = "{\"type\":\"clear\"}";
        send(receiver, json);
    }

    private void sendToAll(String json) {
        for (Player receiver : Bukkit.getOnlinePlayers()) {
            send(receiver, json);
        }
    }

    private void send(Player receiver, String json) {
        try {
            ByteArrayOutputStream byteOut = new ByteArrayOutputStream();
            DataOutputStream out = new DataOutputStream(byteOut);

            out.writeUTF(json);
            receiver.sendPluginMessage(plugin, CHANNEL, byteOut.toByteArray());

        } catch (Exception e) {
            plugin.getLogger().warning("DiaClient packet send failed: " + e.getMessage());
        }
    }

    private String escape(String text) {
        if (text == null) return "";
        return text
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n");
    }
}