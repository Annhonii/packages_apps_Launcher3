package com.android.launcher3.compat;

import android.content.Context;
import android.graphics.drawable.Drawable;

/**
 * Standalone no-op stub for OmniJawsClient (optional weather provider on custom ROMs).
 * Lives under com.android.launcher3.compat so Android's parent-first BootClassLoader
 * cannot shadow it with framework.jar's hidden com.android.internal.util.crdroid.OmniJawsClient.
 */
public class OmniJawsClient {
    public static final int EXTRA_ERROR_NETWORK = 0;
    public static final int EXTRA_ERROR_LOCATION = 1;
    public static final int EXTRA_ERROR_DISABLED = 2;

    private static final OmniJawsClient INSTANCE = new OmniJawsClient();

    public static class WeatherInfo {
        public String city;
        public String temp;
        public String tempUnits;
        public String condition;
        public int conditionCode;
        public String windSpeed;
        public String windDirection;
        public String windUnits;
        public String humidity;
        public String pinWheel;
        public long timeStamp;
    }

    public interface OmniJawsObserver {
        void weatherUpdated();
        void weatherError(int errorReason);
        default void updateSettings() {}
    }

    public static OmniJawsClient get() {
        return INSTANCE;
    }

    public void addObserver(Context context, OmniJawsObserver observer) {}
    public void removeObserver(Context context, OmniJawsObserver observer) {}
    public boolean isOmniJawsEnabled(Context context) { return false; }
    public void queryWeather(Context context) {}
    public WeatherInfo getWeatherInfo() { return null; }
    public Drawable getWeatherConditionImage(Context context, int conditionCode) { return null; }
}
