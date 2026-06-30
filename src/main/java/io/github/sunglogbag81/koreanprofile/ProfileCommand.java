package io.github.sunglogbag81.koreanprofile;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public final class ProfileCommand implements CommandExecutor, TabCompleter {
    private final KoreanProfilePlugin plugin;

    public ProfileCommand(KoreanProfilePlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        String normalized = command.getName().toLowerCase(Locale.ROOT);
        return switch (normalized) {
            case "프로필", "profile" -> handleProfile(sender, args);
            case "닉네임", "nickname", "nick" -> handleNickname(sender, args);
            case "칭호", "title" -> handleTitle(sender, args);
            default -> false;
        };
    }

    private boolean handleProfile(CommandSender sender, String[] args) {
        if (args.length == 0 || args[0].equalsIgnoreCase("보기")) {
            if (!sender.hasPermission("koreanprofile.use") && !sender.hasPermission("koreanprofile.admin")) {
                sender.sendMessage(msg("&c권한이 없습니다."));
                return true;
            }
            Player target = resolveOnlineTarget(sender, args.length >= 2 ? args[1] : null);
            if (target == null) {
                sender.sendMessage(msg("&c플레이어를 찾을 수 없습니다."));
                return true;
            }
            PlayerProfile profile = plugin.getStorage().getProfile(target.getUniqueId());
            sender.sendMessage(msg("&e[프로필] &f" + target.getName()));
            sender.sendMessage(msg("&7- 닉네임: &f" + (profile.nickname() == null ? "미설정" : profile.nickname())));
            sender.sendMessage(msg("&7- 칭호: &f" + (profile.title() == null ? "미설정" : profile.title())));
            sender.sendMessage(msg("&7- 현재 표시: &f" + plugin.getFormatter().stripColor(plugin.getFormatter().buildDisplayLabel(target))));
            return true;
        }
        if (args[0].equalsIgnoreCase("리로드") || args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("koreanprofile.reload") && !sender.hasPermission("koreanprofile.admin")) {
                sender.sendMessage(msg("&c권한이 없습니다."));
                return true;
            }
            plugin.reloadPlugin();
            sender.sendMessage(msg("&a설정과 프로필 데이터를 다시 불러왔습니다."));
            return true;
        }
        return false;
    }

    private boolean handleNickname(CommandSender sender, String[] args) {
        if (!sender.hasPermission("koreanprofile.admin")) {
            sender.sendMessage(msg("&c권한이 없습니다."));
            return true;
        }
        if (args.length < 2) {
            sender.sendMessage(msg("&c사용법: /닉네임 <설정|초기화> <플레이어> [닉네임]"));
            return true;
        }
        OfflinePlayer target = plugin.getFormatter().findPlayer(args[1]);
        if ((target == null || (!target.hasPlayedBefore() && !target.isOnline())) && Bukkit.getPlayerExact(args[1]) == null) {
            sender.sendMessage(msg("&c플레이어를 찾을 수 없습니다."));
            return true;
        }

        String action = args[0].toLowerCase(Locale.ROOT);
        if (action.equals("설정") || action.equals("set")) {
            if (args.length < 3) {
                sender.sendMessage(msg("&c닉네임 값을 입력해주세요."));
                return true;
            }
            String nickname = String.join(" ", Arrays.copyOfRange(args, 2, args.length));
            if (plugin.getFormatter().isTooLongNickname(nickname)) {
                sender.sendMessage(msg("&c닉네임 길이가 너무 깁니다. config.yml의 nickname-max-length를 확인하세요."));
                return true;
            }
            plugin.getStorage().setNickname(target.getUniqueId(), nickname);
            applyIfOnline(target);
            sender.sendMessage(msg("&a닉네임을 설정했습니다: &f" + nickname));
            return true;
        }
        if (action.equals("초기화") || action.equals("reset")) {
            plugin.getStorage().setNickname(target.getUniqueId(), null);
            applyIfOnline(target);
            sender.sendMessage(msg("&a닉네임을 초기화했습니다."));
            return true;
        }
        return false;
    }

    private boolean handleTitle(CommandSender sender, String[] args) {
        if (!sender.hasPermission("koreanprofile.admin")) {
            sender.sendMessage(msg("&c권한이 없습니다."));
            return true;
        }
        if (args.length < 2) {
            sender.sendMessage(msg("&c사용법: /칭호 <설정|초기화> <플레이어> [칭호]"));
            return true;
        }
        OfflinePlayer target = plugin.getFormatter().findPlayer(args[1]);
        if ((target == null || (!target.hasPlayedBefore() && !target.isOnline())) && Bukkit.getPlayerExact(args[1]) == null) {
            sender.sendMessage(msg("&c플레이어를 찾을 수 없습니다."));
            return true;
        }

        String action = args[0].toLowerCase(Locale.ROOT);
        if (action.equals("설정") || action.equals("set")) {
            if (args.length < 3) {
                sender.sendMessage(msg("&c칭호 값을 입력해주세요."));
                return true;
            }
            String title = String.join(" ", Arrays.copyOfRange(args, 2, args.length));
            if (plugin.getFormatter().isTooLongTitle(title)) {
                sender.sendMessage(msg("&c칭호 길이가 너무 깁니다. config.yml의 title-max-length를 확인하세요."));
                return true;
            }
            plugin.getStorage().setTitle(target.getUniqueId(), title);
            applyIfOnline(target);
            sender.sendMessage(msg("&a칭호를 설정했습니다: &f" + title));
            return true;
        }
        if (action.equals("초기화") || action.equals("reset")) {
            plugin.getStorage().setTitle(target.getUniqueId(), null);
            applyIfOnline(target);
            sender.sendMessage(msg("&a칭호를 초기화했습니다."));
            return true;
        }
        return false;
    }

    private Player resolveOnlineTarget(CommandSender sender, String name) {
        if (name == null || name.isBlank()) {
            return sender instanceof Player player ? player : null;
        }
        return Bukkit.getPlayerExact(name);
    }

    private void applyIfOnline(OfflinePlayer target) {
        if (target.isOnline() && target.getPlayer() != null) {
            plugin.getFormatter().applyProfile(target.getPlayer());
        }
    }

    private String msg(String text) {
        return plugin.getFormatter().colorize(text);
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        String normalized = command.getName().toLowerCase(Locale.ROOT);
        if (normalized.equals("프로필") || normalized.equals("profile")) {
            if (args.length == 1) {
                return filter(args[0], List.of("보기", "리로드"));
            }
            if (args.length == 2 && args[0].equalsIgnoreCase("보기")) {
                return onlineNames(args[1]);
            }
        }
        if (normalized.equals("닉네임") || normalized.equals("nickname") || normalized.equals("nick")
                || normalized.equals("칭호") || normalized.equals("title")) {
            if (args.length == 1) {
                return filter(args[0], List.of("설정", "초기화"));
            }
            if (args.length == 2) {
                return onlineNames(args[1]);
            }
        }
        return List.of();
    }

    private List<String> onlineNames(String input) {
        return Bukkit.getOnlinePlayers().stream()
                .map(Player::getName)
                .filter(name -> name.toLowerCase(Locale.ROOT).startsWith(input.toLowerCase(Locale.ROOT)))
                .sorted()
                .collect(Collectors.toList());
    }

    private List<String> filter(String input, List<String> values) {
        List<String> result = new ArrayList<>();
        for (String value : values) {
            if (value.toLowerCase(Locale.ROOT).startsWith(input.toLowerCase(Locale.ROOT))) {
                result.add(value);
            }
        }
        return result;
    }
}
