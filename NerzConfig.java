package org.telegram.messenger;

import android.content.Context;
import android.content.SharedPreferences;

public final class NerzConfig {
    private static final String PREFERENCES_NAME = "nerzconfig";
    private static volatile SharedPreferences preferences;

    public static volatile boolean ghostMode = true;
    public static volatile boolean hideOnline = true;
    public static volatile boolean hideReadMessages = true;
    public static volatile boolean hideStoryViews = true;
    public static volatile boolean hideChannelViews = true;
    public static volatile boolean hideTyping = true;
    public static volatile boolean bulldozerEnabled = true;
    public static volatile boolean profileBlurAvatar = true;
    public static volatile boolean profileCustomBadge = true;

    private NerzConfig() {
    }

    public static synchronized void initialize(Context context) {
        if (context == null) {
            throw new IllegalStateException("NerzConfig requires an application context");
        }
        preferences = context.getApplicationContext()
                .getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);
        load(preferences);
    }

    private static SharedPreferences getPreferences() {
        SharedPreferences current = preferences;
        if (current == null) {
            Context context = ApplicationLoader.applicationContext;
            if (context == null) {
                throw new IllegalStateException("NerzConfig accessed before ApplicationLoader initialization");
            }
            initialize(context);
            current = preferences;
        }
        return current;
    }

    public static void toggle(String key, boolean value) {
        if (!isKnownKey(key)) {
            throw new IllegalArgumentException("Unknown NerzConfig key: " + key);
        }
        getPreferences().edit().putBoolean(key, value).apply();
        reload();
    }

    public static void reload() {
        load(getPreferences());
    }

    private static void load(SharedPreferences prefs) {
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

    private static boolean isKnownKey(String key) {
        return "ghostMode".equals(key)
                || "hideOnline".equals(key)
                || "hideReadMessages".equals(key)
                || "hideStoryViews".equals(key)
                || "hideChannelViews".equals(key)
                || "hideTyping".equals(key)
                || "bulldozerEnabled".equals(key)
                || "profileBlurAvatar".equals(key)
                || "profileCustomBadge".equals(key);
    }
}
