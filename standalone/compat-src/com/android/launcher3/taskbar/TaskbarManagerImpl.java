package com.android.launcher3.taskbar;

import android.net.Uri;
import android.provider.Settings;

/**
 * Standalone placeholder providing ENABLE_TASKBAR_URI without Quickstep taskbar.
 */
public final class TaskbarManagerImpl {
    public static final Uri ENABLE_TASKBAR_URI = Settings.Secure.getUriFor("enable_taskbar");
    public static final Uri NAVIGATION_BAR_HINT_URI = Settings.Secure.getUriFor("navigation_bar_hint");

    private TaskbarManagerImpl() {}
}
