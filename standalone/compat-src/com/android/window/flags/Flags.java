package com.android.window.flags;

public final class Flags {
    private Flags() {}

    public static boolean enableNonDefaultDisplaySplitBugfix() { return false; }
    public static boolean screenRecordingCallbacks() { return false; }
    public static boolean enableCompatuiSysuiLauncher() { return false; }
    public static boolean predictiveBackSystemAnims() { return false; }
    public static boolean allowDisableActivityRecordInputSink() { return false; }
    public static boolean enableTaskStackObserverInShell() { return false; }
    public static boolean touchPassThroughOptIn() { return false; }
    public static boolean showHomeBehindDesktop() { return false; }
}
