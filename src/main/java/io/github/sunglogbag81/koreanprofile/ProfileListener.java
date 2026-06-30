package io.github.sunglogbag81.koreanprofile;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public final class ProfileListener implements Listener {
    private final KoreanProfilePlugin plugin;

    public ProfileListener(KoreanProfilePlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        plugin.getFormatter().applyProfile(player);
        if (plugin.getConfig().getBoolean("join-message.enabled", true)) {
            String format = plugin.getConfig().getString("join-message.format", "%display_name%님이 접속했습니다.");
            event.setJoinMessage(plugin.getFormatter().colorize(format.replace("%display_name%", plugin.getFormatter().buildDisplayLabel(player))));
        }
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        if (plugin.getConfig().getBoolean("quit-message.enabled", true)) {
            String format = plugin.getConfig().getString("quit-message.format", "%display_name%님이 퇴장했습니다.");
            event.setQuitMessage(plugin.getFormatter().colorize(format.replace("%display_name%", plugin.getFormatter().buildDisplayLabel(player))));
        }
    }

    @SuppressWarnings("deprecation")
    @EventHandler(ignoreCancelled = true)
    public void onChat(AsyncPlayerChatEvent event) {
        event.getPlayer().setDisplayName(plugin.getFormatter().buildDisplayLabel(event.getPlayer()));
        String format = plugin.getConfig().getString("chat.format", "%1$s: %2$s");
        event.setFormat(plugin.getFormatter().colorize(format));
    }
}
