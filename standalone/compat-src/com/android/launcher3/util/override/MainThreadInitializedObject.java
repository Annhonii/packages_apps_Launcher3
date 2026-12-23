package com.android.launcher3.util.override;

import android.content.Context;

import java.util.WeakHashMap;

/**
 * Standalone compat version of legacy MainThreadInitializedObject used by DrawableFactory.
 */
public final class MainThreadInitializedObject<T extends com.android.launcher3.util.SafeCloseable> {
    private final Class<T> mClazz;
    private final int mResId;
    private final WeakHashMap<Context, T> mCache = new WeakHashMap<>();

    private MainThreadInitializedObject(Class<T> clazz, int resId) {
        mClazz = clazz;
        mResId = resId;
    }

    public static <T extends ResourceBasedOverride & com.android.launcher3.util.SafeCloseable>
            MainThreadInitializedObject<T> forOverride(Class<T> clazz, int resId) {
        return new MainThreadInitializedObject<>(clazz, resId);
    }

    public synchronized T get(Context context) {
        Context app = context.getApplicationContext();
        if (app == null) app = context;
        T obj = mCache.get(app);
        if (obj == null) {
            obj = create(app);
            mCache.put(app, obj);
        }
        return obj;
    }

    @SuppressWarnings("unchecked")
    private T create(Context context) {
        try {
            return (T) ResourceBasedOverride.Overrides.getObject(
                    (Class<ResourceBasedOverride>) (Class<?>) mClazz, context, mResId);
        } catch (Throwable t) {
            try {
                return mClazz.getDeclaredConstructor().newInstance();
            } catch (Throwable ignored) {
                throw new RuntimeException(t);
            }
        }
    }
}
