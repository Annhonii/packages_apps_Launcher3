package com.android.launcher3.compat;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.UserHandle;

/**
 * Lightweight standalone replacement for hidden com.android.internal.content.PackageMonitor.
 * Lives under com.android.launcher3.compat to avoid colliding with framework.jar.
 */
public abstract class PackageMonitor extends BroadcastReceiver {
    private Context mRegisteredContext;

    public void register(Context context, Looper thread, UserHandle user, boolean externalStorage) {
        if (mRegisteredContext != null) {
            return;
        }
        mRegisteredContext = context;
        IntentFilter filter = new IntentFilter();
        filter.addAction(Intent.ACTION_PACKAGE_ADDED);
        filter.addAction(Intent.ACTION_PACKAGE_REMOVED);
        filter.addAction(Intent.ACTION_PACKAGE_CHANGED);
        filter.addDataScheme("package");
        Handler handler = thread != null ? new Handler(thread) : null;
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.registerReceiver(this, filter, null, handler, Context.RECEIVER_EXPORTED);
            } else {
                context.registerReceiver(this, filter, null, handler);
            }
        } catch (Exception ignored) {
        }
    }

    public void unregister() {
        if (mRegisteredContext == null) {
            return;
        }
        try {
            mRegisteredContext.unregisterReceiver(this);
        } catch (Exception ignored) {
        }
        mRegisteredContext = null;
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        if (intent == null || intent.getData() == null) return;
        String pkg = intent.getData().getSchemeSpecificPart();
        if (pkg == null) return;
        String action = intent.getAction();
        if (Intent.ACTION_PACKAGE_ADDED.equals(action)) {
            onPackageAdded(pkg, intent.getIntExtra(Intent.EXTRA_UID, -1));
        } else if (Intent.ACTION_PACKAGE_REMOVED.equals(action)) {
            onPackageRemoved(pkg, intent.getIntExtra(Intent.EXTRA_UID, -1));
        } else if (Intent.ACTION_PACKAGE_CHANGED.equals(action)) {
            onPackageChanged(pkg, intent.getIntExtra(Intent.EXTRA_UID, -1),
                    intent.getStringArrayExtra(Intent.EXTRA_CHANGED_COMPONENT_NAME_LIST));
        }
    }

    public void onPackageAdded(String packageName, int uid) {}
    public void onPackageRemoved(String packageName, int uid) {}
    public boolean onPackageChanged(String packageName, int uid, String[] components) { return false; }
    public void onPackageAppLockEnabled(String packageName) {}
    public void onPackageAppLockDisabled(String packageName) {}
}
