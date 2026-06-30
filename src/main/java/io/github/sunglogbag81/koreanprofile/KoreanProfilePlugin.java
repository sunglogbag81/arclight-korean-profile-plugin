package io.github.sunglogbag81.koreanprofile;

import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public final class KoreanProfilePlugin extends JavaPlugin {
    private ProfileStorage storage;
    private ProfileFormatter formatter;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        storage = new ProfileStorage(this);
        storage.load();
        formatter = new ProfileFormatter(this);

        ProfileCommand commandHandler = new ProfileCommand(this);
        registerCommand("프로필", commandHandler);
        registerCommand("닉네임", commandHandler);
        registerCommand("칭호", commandHandler);

        getServer().getPluginManager().registerEvents(new ProfileListener(this), this);
        formatter.applyAllOnline();
        getLogger().info("ArclightKoreanProfile enabled");
    }

    public void reloadPlugin() {
        reloadConfig();
        storage.load();
        formatter.applyAllOnline();
    }

    private void registerCommand(String name, ProfileCommand handler) {
        PluginCommand command = getCommand(name);
        if (command == null) {
            getLogger().warning("명령어를 찾지 못했습니다: " + name);
            return;
        }
        command.setExecutor(handler);
        command.setTabCompleter(handler);
    }

    public ProfileStorage getStorage() {
        return storage;
    }

    public ProfileFormatter getFormatter() {
        return formatter;
    }
}
