package io.github.sunglogbag81.koreanprofile;

public record PlayerProfile(String nickname, String title) {
    public static PlayerProfile empty() {
        return new PlayerProfile(null, null);
    }

    public PlayerProfile withNickname(String value) {
        return new PlayerProfile(value, title);
    }

    public PlayerProfile withTitle(String value) {
        return new PlayerProfile(nickname, value);
    }
}
