package com.android.launcher3.compat;

/**
 * Non-colliding replacements for framework/aconfig Flag classes so BootClassLoader
 * cannot resolve missing or blocked flag methods from framework.jar on any Android ROM.
 */
public final class FrameworkFlags {
    private FrameworkFlags() {}

    public static boolean appLockApis() { return false; }
    public static boolean generatedPreviews() { return false; }
    public static boolean enableMovingContentIntoPrivateSpace() { return false; }
    public static boolean enableTrashAndRestoreByFilePathApi() { return false; }
    public static boolean enableNonDefaultDisplaySplitBugfix() { return false; }
    public static boolean showHomeBehindDesktop() { return false; }
}
