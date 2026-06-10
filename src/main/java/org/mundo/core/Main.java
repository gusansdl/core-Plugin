package org.mundo.core;

import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import org.mundo.core.command.CoreCommand;
import org.mundo.core.data.PlayerDataManager;
import org.mundo.core.listener.PlayerListener;
import org.mundo.core.menu.DiaMenuChannel;
import org.mundo.core.menu.MenuKeyListener;
import org.mundo.core.message.MessageManager;
import org.mundo.core.nametag.PacketNameTagManager;
import org.mundo.core.nickname.ChatListener;
import org.mundo.core.nickname.NicknameCommand;
import org.mundo.core.nickname.NicknameManager;
import org.mundo.core.placeholder.DiaPlaceholder;
import org.mundo.core.scoreboard.CoreScoreboardManager;
import org.mundo.core.title.*;
import org.mundo.core.nametag.NameTagRefreshCommand;
import org.mundo.core.menu.TrashCommand;

public class Main extends JavaPlugin {

    private static Main instance;

    private PlayerDataManager playerDataManager;
    private MessageManager messageManager;
    private NicknameManager nicknameManager;
    private CoreScoreboardManager scoreboardManager;
    private TitleManager titleManager;
    private PacketNameTagManager packetNameTagManager;
    private DiaMenuChannel menuChannel;

    @Override
    public void onEnable() {
        instance = this;

        saveDefaultConfig();

        playerDataManager = new PlayerDataManager(this);
        playerDataManager.load();

        messageManager = new MessageManager(this);
        nicknameManager = new NicknameManager(this);
        scoreboardManager = new CoreScoreboardManager(this);
        titleManager = new TitleManager(this);

        packetNameTagManager = new PacketNameTagManager(this);
        packetNameTagManager.register();

        getLogger().info("DiaClient packet channel registered.");

        if (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null) {
            new DiaPlaceholder(this).register();
            getLogger().info("PlaceholderAPI 연동 완료!");
        } else {
            getLogger().warning("PlaceholderAPI가 없어 diacore placeholder를 등록하지 못했습니다.");
        }

        getCommand("리로드코어").setExecutor(new CoreCommand(this));
        getCommand("닉네임").setExecutor(new NicknameCommand(this));
        getCommand("칭호").setExecutor(new TitleCommand(this));
        getCommand("칭호발급").setExecutor(new TitleGiveCommand(this));
        getCommand("네임태그갱신").setExecutor(new NameTagRefreshCommand(this));
        getCommand("칭호관리").setExecutor(new TitleAdminCommand(this));
        getCommand("칭호관리").setTabCompleter(new TitleAdminCommand(this));

        getCommand("칭호전체초기화").setExecutor(new TitleClearAllCommand(this));
        getCommand("칭호전체초기화").setTabCompleter(new TitleClearAllCommand(this));
        getCommand("쓰레기통").setExecutor(new TrashCommand());

        Bukkit.getPluginManager().registerEvents(new TitleGuiListener(this), this);
        Bukkit.getPluginManager().registerEvents(new PlayerListener(this), this);
        Bukkit.getPluginManager().registerEvents(new ChatListener(this), this);

        Bukkit.getPluginManager().registerEvents(
                new MenuKeyListener(),
                this
        );

        menuChannel = new DiaMenuChannel(this);
        menuChannel.register();

        scoreboardManager.start();

        getLogger().info("DiaCore 활성화!");
    }

    @Override
    public void onDisable() {
        if (playerDataManager != null) {
            playerDataManager.save();
        }

        if (menuChannel != null) {
            menuChannel.unregister();
        }

        getLogger().info("DiaCore 비활성화!");
    }

    public void reloadCore() {
        reloadConfig();

        playerDataManager.load();

        scoreboardManager.stop();
        scoreboardManager.start();
    }

    public static Main getInstance() {
        return instance;
    }

    public PlayerDataManager getPlayerDataManager() {
        return playerDataManager;
    }

    public MessageManager getMessageManager() {
        return messageManager;
    }

    public NicknameManager getNicknameManager() {
        return nicknameManager;
    }

    public CoreScoreboardManager getScoreboardManager() {
        return scoreboardManager;
    }

    public TitleManager getTitleManager() {
        return titleManager;
    }

    public PacketNameTagManager getPacketNameTagManager() {
        return packetNameTagManager;
    }
}