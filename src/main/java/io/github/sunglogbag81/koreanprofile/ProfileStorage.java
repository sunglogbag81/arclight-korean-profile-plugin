package io.github.sunglogbag81.koreanprofile;

import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

public final class ProfileStorage {
    private final KoreanProfilePlugin plugin;
    private final File file;
    private YamlConfiguration config;

    public ProfileStorage(KoreanProfilePlugin plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "profiles.yml");
    }

    public void load() {
        if (!plugin.getDataFolder().exists() && !plugin.getDataFolder().mkdirs()) {
            plugin.getLogger().warning("플러그인 데이터 폴더를 만들지 못했습니다.");
        }
        if (!file.exists()) {
            try {
                if (!file.createNewFile()) {
                    plugin.getLogger().warning("profiles.yml 생성에 실패했습니다.");
                }
            } catch (IOException e) {
                plugin.getLogger().severe("profiles.yml 생성 중 오류: " + e.getMessage());
            }
        }
        this.config = YamlConfiguration.loadConfiguration(file);
    }

    public void save() {
        if (config == null) {
            return;
        }
        try {
            config.save(file);
        } catch (IOException e) {
            plugin.getLogger().severe("profiles.yml 저장 중 오류: " + e.getMessage());
        }
    }

    public PlayerProfile getProfile(UUID uuid) {
        ensureLoaded();
        String path = "players." + uuid;
        String nickname = normalize(config.getString(path + ".nickname"));
        String title = normalize(config.getString(path + ".title"));
        return new PlayerProfile(nickname, title);
    }

    public void setNickname(UUID uuid, String nickname) {
        ensureLoaded();
        config.set("players." + uuid + ".nickname", normalize(nickname));
        save();
    }

    public void setTitle(UUID uuid, String title) {
        ensureLoaded();
        config.set("players." + uuid + ".title", normalize(title));
        save();
    }

    private void ensureLoaded() {
        if (config == null) {
            load();
        }
    }

    private String normalize(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
