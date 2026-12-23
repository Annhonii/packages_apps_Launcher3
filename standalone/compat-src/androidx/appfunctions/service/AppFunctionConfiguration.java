package androidx.appfunctions.service;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

public final class AppFunctionConfiguration {
    public interface Provider {
        AppFunctionConfiguration getAppFunctionConfiguration();
    }

    private final Map<Class<?>, Supplier<?>> mFactories;

    private AppFunctionConfiguration(Map<Class<?>, Supplier<?>> factories) {
        mFactories = factories;
    }

    public Map<Class<?>, Supplier<?>> getEnclosingClassFactories() {
        return mFactories;
    }

    public static final class Builder {
        private final Map<Class<?>, Supplier<?>> mFactories = new HashMap<>();

        public <T> Builder addEnclosingClassFactory(Class<T> clazz, Supplier<T> factory) {
            mFactories.put(clazz, factory);
            return this;
        }

        public AppFunctionConfiguration build() {
            return new AppFunctionConfiguration(mFactories);
        }
    }
}
