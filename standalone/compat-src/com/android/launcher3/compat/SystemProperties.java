package com.android.launcher3.compat;

import java.lang.reflect.Method;

/**
 * Safe reflection wrapper over hidden android.os.SystemProperties for standalone builds.
 * Lives under com.android.launcher3.compat to avoid colliding with framework.jar.
 */
public final class SystemProperties {
    private static Class<?> sClass;
    private static Method sGet;
    private static Method sGetDefault;
    private static Method sGetBoolean;
    private static Method sGetInt;

    static {
        try {
            sClass = Class.forName("android.os.SystemProperties");
            sGet = sClass.getMethod("get", String.class);
            sGetDefault = sClass.getMethod("get", String.class, String.class);
            sGetBoolean = sClass.getMethod("getBoolean", String.class, boolean.class);
            sGetInt = sClass.getMethod("getInt", String.class, int.class);
        } catch (Throwable ignored) {
        }
    }

    private SystemProperties() {}

    public static String get(String key) {
        try {
            if (sGet != null) {
                Object v = sGet.invoke(null, key);
                if (v instanceof String) return (String) v;
            }
        } catch (Throwable ignored) {}
        return "";
    }

    public static String get(String key, String def) {
        try {
            if (sGetDefault != null) {
                Object v = sGetDefault.invoke(null, key, def);
                if (v instanceof String) return (String) v;
            }
        } catch (Throwable ignored) {}
        return def;
    }

    public static boolean getBoolean(String key, boolean def) {
        try {
            if (sGetBoolean != null) {
                Object v = sGetBoolean.invoke(null, key, def);
                if (v instanceof Boolean) return (Boolean) v;
            }
        } catch (Throwable ignored) {}
        return def;
    }

    public static int getInt(String key, int def) {
        try {
            if (sGetInt != null) {
                Object v = sGetInt.invoke(null, key, def);
                if (v instanceof Integer) return (Integer) v;
            }
        } catch (Throwable ignored) {}
        return def;
    }
}
