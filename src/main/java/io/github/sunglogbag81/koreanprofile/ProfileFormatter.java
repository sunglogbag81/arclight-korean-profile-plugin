package io.github.sunglogbag81.koreanprofile;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

public final class ProfileFormatter {
    private final KoreanProfilePlugin plugin;

    public ProfileFormatter(KoreanProfilePlugin plugin) {
        this.plugin = plugin;
    }

    public void applyProfile(Player player) {
        PlayerProfile profile = plugin.getStorage().getProfile(player.getUniqueId());
        String displayName = buildDisplayName(player, profile);
        player.setDisplayName(displayName);
        player.setPlayerListName(trimToLength(colorize(buildTabName(player, profile)), 64));
        applyNameTag(player, profile);
    }

    public void applyAllOnline() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            applyProfile(player);
        }
    }

    public String buildDisplayName(Player player, PlayerProfile profile) {
        String titlePart = buildTitlePart(profile.title());
        String nicknamePart = colorize(getNicknameColor() + resolveNickname(player, profile));
        return titlePart + nicknamePart;
    }

    public String buildDisplayLabel(Player player) {
        return buildDisplayName(player, plugin.getStorage().getProfile(player.getUniqueId()));
    }

    public String colorize(String text) {
        return ChatColor.translateAlternateColorCodes('&', text == null ? "" : text);
    }

    public String stripColor(String text) {
        return ChatColor.stripColor(text == null ? "" : text);
    }

    private void applyNameTag(Player player, PlayerProfile profile) {
        Scoreboard scoreboard = Bukkit.getScoreboardManager() == null
                ? null
                : Bukkit.getScoreboardManager().getMainScoreboard();
        if (scoreboard == null) {
            return;
        }

        String teamName = buildTeamName(player);
        Team team = scoreboard.getTeam(teamName);
        if (team == null) {
            team = scoreboard.registerNewTeam(teamName);
        }
        if (!team.hasEntry(player.getName())) {
            team.addEntry(player.getName());
        }

        String titlePart = buildTitlePart(profile.title());
        String prefix = colorize(plugin.getConfig().getString("name-format.nametag-prefix-format", "%title%").replace("%title%", titlePart));
        String suffix = colorize(plugin.getConfig().getString("name-format.nametag-suffix-format", ""));
        team.setPrefix(trimToLength(prefix, 64));
        team.setSuffix(trimToLength(suffix, 64));
    }

    private String buildTabName(Player player, PlayerProfile profile) {
        String titlePart = buildTitlePart(profile.title());
        String nickname = resolveNickname(player, profile);
        String format = plugin.getConfig().getString("name-format.tab-format", "%title%%nickname%");
        return format.replace("%title%", titlePart).replace("%nickname%", nickname).replace("%player%", player.getName());
    }

    private String buildTitlePart(String title) {
        if (title == null || title.isBlank()) {
            return "";
        }

        String wrapper = plugin.getConfig().getString("name-format.title-wrapper", "[%title%] ");
        int marker = wrapper.indexOf("%title%");
        if (marker < 0) {
            return colorize(wrapper);
        }

        String prefixRaw = wrapper.substring(0, marker);
        String suffixRaw = wrapper.substring(marker + "%title%".length());

        String prefixColored = colorize(prefixRaw);
        String titleColored = colorize(title);
        String suffixColored = colorize(ChatColor.getLastColors(prefixColored) + suffixRaw);
        return prefixColored + titleColored + suffixColored;
    }

    private String resolveNickname(Player player, PlayerProfile profile) {
        if (profile.nickname() != null && !profile.nickname().isBlank()) {
            return profile.nickname();
        }
        return colorize(getFallbackNameColor() + player.getName());
    }

    private String getNicknameColor() {
        return plugin.getConfig().getString("name-format.nickname-color", "&f");
    }

    private String getFallbackNameColor() {
        return plugin.getConfig().getString("name-format.fallback-name-color", "&f");
    }

    public boolean isTooLongNickname(String nickname) {
        return stripColor(nickname).length() > plugin.getConfig().getInt("limits.nickname-max-length", 16);
    }

    public boolean isTooLongTitle(String title) {
        return stripColor(title).length() > plugin.getConfig().getInt("limits.title-max-length", 16);
    }

    public OfflinePlayer findPlayer(String input) {
        Player online = Bukkit.getPlayerExact(input);
        if (online != null) {
            return online;
        }
        return Bukkit.getOfflinePlayer(input);
    }

    private String buildTeamName(Player player) {
        return "kp_" + player.getUniqueId().toString().replace("-", "").substring(0, 12);
    }

    private String trimToLength(String value, int maxLength) {
        if (value == null) {
            return "";
        }
        if (value.length() <= maxLength) {
            return value;
        }
        return value.substring(0, maxLength);
    }
}
