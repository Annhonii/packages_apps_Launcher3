package com.android.systemui.plugins;

import android.content.ComponentName;

public interface PluginLifecycleManager<T extends Plugin> {
    ComponentName getComponentName();
    String getPackage();
    T getPlugin();
    void loadPlugin();
    void unloadPlugin();
    boolean isLoaded();
}
