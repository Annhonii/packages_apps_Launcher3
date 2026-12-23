package com.android.launcher3.util.override;

import android.content.Context;
import android.text.TextUtils;
import android.util.Log;

import java.lang.reflect.Constructor;

/**
 * Standalone compat version of legacy ResourceBasedOverride used by DrawableFactory.
 */
public interface ResourceBasedOverride {
    class Overrides {
        private static final String TAG = "Overrides";

        public static <T extends ResourceBasedOverride> T getObject(
                Class<T> clazz, Context context, int resId) {
            String className = context.getString(resId);
            if (!TextUtils.isEmpty(className)) {
                try {
                    Class<?> cls = Class.forName(className);
                    Constructor<?> ctor = cls.getDeclaredConstructor(Context.class);
                    return clazz.cast(ctor.newInstance(context));
                } catch (Throwable t) {
                    Log.e(TAG, "Bad overridden class " + className, t);
                }
            }
            try {
                return clazz.getDeclaredConstructor().newInstance();
            } catch (Throwable t) {
                throw new RuntimeException(t);
            }
        }
    }
}
