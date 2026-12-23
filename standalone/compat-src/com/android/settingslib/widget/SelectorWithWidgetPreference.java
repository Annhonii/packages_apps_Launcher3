package com.android.settingslib.widget;

import android.content.Context;
import android.util.AttributeSet;

import androidx.preference.CheckBoxPreference;

/**
 * Standalone radio/selector preference replacement for SettingsLib's SelectorWithWidgetPreference.
 */
public class SelectorWithWidgetPreference extends CheckBoxPreference {
    public interface OnClickListener {
        void onRadioButtonClicked(SelectorWithWidgetPreference emiter);
    }

    private OnClickListener mListener;

    public SelectorWithWidgetPreference(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        setWidgetLayoutResource(com.android.launcher3.R.layout.standalone_radio_widget);
    }

    public SelectorWithWidgetPreference(Context context, AttributeSet attrs) {
        super(context, attrs);
        setWidgetLayoutResource(com.android.launcher3.R.layout.standalone_radio_widget);
    }

    public SelectorWithWidgetPreference(Context context, boolean isCheckbox) {
        super(context);
        if (!isCheckbox) {
            setWidgetLayoutResource(com.android.launcher3.R.layout.standalone_radio_widget);
        }
    }

    public SelectorWithWidgetPreference(Context context) {
        this(context, false);
    }

    public void setOnClickListener(OnClickListener listener) {
        mListener = listener;
    }

    @Override
    protected void onClick() {
        if (mListener != null) {
            mListener.onRadioButtonClicked(this);
        } else {
            super.onClick();
        }
    }

    public void setAppendixVisibility(int visibility) {}

    public void setExtraWidgetOnClickListener(android.view.View.OnClickListener listener) {}
}
