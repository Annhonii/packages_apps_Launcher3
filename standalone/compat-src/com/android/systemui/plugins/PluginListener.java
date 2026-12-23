package com.android.systemui.plugins;

import android.content.Context;

public interface PluginListener<T extends Plugin> {
    default boolean onPluginAttached(PluginLifecycleManager<T> manager) { return true; }
    default void onPluginDetached(PluginLifecycleManager<T> manager) {}
    default void onPluginLoaded(T plugin, Context pluginContext, PluginLifecycleManager<T> manager) {}
    default void onPluginUnloaded(T plugin, PluginLifecycleManager<T> manager) {}
    default void onPluginConnected(T plugin, Context pluginContext) {}
    default void onPluginDisconnected(T plugin) {}
}
