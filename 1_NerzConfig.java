package org.telegram.messenger;

import android.content.Context;
import android.content.SharedPreferences;

public class NerzConfig {
    private static final SharedPreferences prefs = ApplicationLoader.applicationContext.getSharedPreferences("nerzconfig", Context.MODE_PRIVATE);

    // Режим призрака (Тотальная невидимка)
    public static boolean ghostMode = prefs.getBoolean("ghostMode", true);
    public static boolean hideOnline = prefs.getBoolean("hideOnline", true);
    public static boolean hideReadMessages = prefs.getBoolean("hideReadMessages", true);
    public static boolean hideStoryViews = prefs.getBoolean("hideStoryViews", true);
    public static boolean hideChannelViews = prefs.getBoolean("hideChannelViews", true);
    public static boolean hideTyping = prefs.getBoolean("hideTyping", true);

    // Бульдозер (Массовое удаление своих сообщений)
    public static boolean bulldozerEnabled = prefs.getBoolean("bulldozerEnabled", true);

    // Кастомный профиль (Вариант Б)
    public static boolean profileBlurAvatar = prefs.getBoolean("profileBlurAvatar", true);
    public static boolean profileCustomBadge = prefs.getBoolean("profileCustomBadge", true);

    public static void toggle(String key, boolean value) {
        prefs.edit().putBoolean(key, value).apply();
        reload();
    }

    public static void reload() {
        ghostMode = prefs.getBoolean("ghostMode", true);
        hideOnline = prefs.getBoolean("hideOnline", true);
        hideReadMessages = prefs.getBoolean("hideReadMessages", true);
        hideStoryViews = prefs.getBoolean("hideStoryViews", true);
        hideChannelViews = prefs.getBoolean("hideChannelViews", true);
        hideTyping = prefs.getBoolean("hideTyping", true);
        bulldozerEnabled = prefs.getBoolean("bulldozerEnabled", true);
        profileBlurAvatar = prefs.getBoolean("profileBlurAvatar", true);
        profileCustomBadge = prefs.getBoolean("profileCustomBadge", true);
    }
}
