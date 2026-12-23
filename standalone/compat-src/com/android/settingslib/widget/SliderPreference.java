package com.android.settingslib.widget;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.preference.Preference;
import androidx.preference.PreferenceViewHolder;

import com.google.android.material.slider.LabelFormatter;
import com.google.android.material.slider.Slider;

/**
 * Standalone replacement for SettingsLib's SliderPreference backed by Material Slider.
 */
public class SliderPreference extends Preference {
    public static final int HAPTIC_FEEDBACK_MODE_DISABLED = 0;
    public static final int HAPTIC_FEEDBACK_MODE_ON_TICKS = 1;
    public static final int HAPTIC_FEEDBACK_MODE_ON_ENDS = 2;

    protected int mMin = 0;
    protected int mMax = 100;
    protected int mSliderIncrement = 1;
    protected int mSliderValue = 0;
    protected boolean mShowSliderValue = false;
    protected boolean mUpdatesContinuously = false;
    protected boolean mAdjustable = true;
    protected int mHapticFeedbackMode = HAPTIC_FEEDBACK_MODE_ON_TICKS;
    protected LabelFormatter mLabelFormatter;

    @Nullable private Drawable mIconStart;
    @Nullable private Drawable mIconEnd;
    @Nullable private CharSequence mIconStartContentDescription;
    @Nullable private CharSequence mIconEndContentDescription;
    @Nullable private CharSequence mTextStart;
    @Nullable private CharSequence mTextEnd;

    @Nullable private Slider mSlider;
    @Nullable private TextView mTextValue;
    private boolean mTrackingTouch = false;

    public SliderPreference(Context context, AttributeSet attrs, int defStyleAttr, int defStyleRes) {
        super(context, attrs, defStyleAttr, defStyleRes);
        setLayoutResource(com.android.launcher3.R.layout.standalone_slider_preference);
    }

    public SliderPreference(Context context, AttributeSet attrs, int defStyleAttr) {
        this(context, attrs, defStyleAttr, 0);
    }

    public SliderPreference(Context context, AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public SliderPreference(Context context) {
        this(context, null);
    }

    public void setMin(int min) {
        if (min > mMax) min = mMax;
        if (min != mMin) {
            mMin = min;
            if (mSliderValue < mMin) mSliderValue = mMin;
            notifyChanged();
        }
    }

    public int getMin() { return mMin; }

    public void setMax(int max) {
        if (max < mMin) max = mMin;
        if (max != mMax) {
            mMax = max;
            if (mSliderValue > mMax) mSliderValue = mMax;
            notifyChanged();
        }
    }

    public int getMax() { return mMax; }

    public void setSliderIncrement(int increment) {
        if (increment > 0 && increment != mSliderIncrement) {
            mSliderIncrement = increment;
            notifyChanged();
        }
    }

    public int getSliderIncrement() { return mSliderIncrement; }

    public void setValue(int value) {
        setValueInternal(value, true);
    }

    public int getValue() { return mSliderValue; }

    protected void setValueInternal(int value, boolean notifyChanged) {
        if (value < mMin) value = mMin;
        if (value > mMax) value = mMax;
        if (value != mSliderValue) {
            mSliderValue = value;
            persistInt(value);
            if (notifyChanged) notifyChanged();
        }
    }

    public void setShowSliderValue(boolean show) {
        mShowSliderValue = show;
        notifyChanged();
    }

    public boolean getShowSliderValue() { return mShowSliderValue; }

    public void setUpdatesContinuously(boolean updates) { mUpdatesContinuously = updates; }

    public void setAdjustable(boolean adjustable) {
        mAdjustable = adjustable;
        notifyChanged();
    }

    public void setHapticFeedbackMode(int mode) { mHapticFeedbackMode = mode; }

    public void setLabelFormater(@Nullable LabelFormatter formatter) {
        mLabelFormatter = formatter;
        if (mSlider != null && formatter != null) {
            mSlider.setLabelFormatter(formatter);
        }
    }

    public void setIconStart(@DrawableRes int resId) {
        mIconStart = resId != 0 ? ContextCompat.getDrawable(getContext(), resId) : null;
        notifyChanged();
    }

    public void setIconStart(@Nullable Drawable d) {
        mIconStart = d;
        notifyChanged();
    }

    public void setIconEnd(@DrawableRes int resId) {
        mIconEnd = resId != 0 ? ContextCompat.getDrawable(getContext(), resId) : null;
        notifyChanged();
    }

    public void setIconEnd(@Nullable Drawable d) {
        mIconEnd = d;
        notifyChanged();
    }

    public void setIconStartContentDescription(@Nullable CharSequence desc) {
        mIconStartContentDescription = desc;
    }

    public void setIconEndContentDescription(@Nullable CharSequence desc) {
        mIconEndContentDescription = desc;
    }

    public void setTextStart(@Nullable CharSequence text) {
        mTextStart = text;
        notifyChanged();
    }

    public void setTextEnd(@Nullable CharSequence text) {
        mTextEnd = text;
        notifyChanged();
    }

    @Override
    protected Object onGetDefaultValue(TypedArray a, int index) {
        return a.getInt(index, 0);
    }

    @Override
    protected void onSetInitialValue(Object defaultValue) {
        if (defaultValue == null) defaultValue = 0;
        setValue(getPersistedInt((Integer) defaultValue));
    }

    @Override
    public void onBindViewHolder(@NonNull PreferenceViewHolder holder) {
        super.onBindViewHolder(holder);
        mSlider = (Slider) holder.findViewById(com.android.launcher3.R.id.slider);
        mTextValue = (TextView) holder.findViewById(com.android.launcher3.R.id.slider_value_text);

        View iconStartFrame = holder.findViewById(com.android.launcher3.R.id.icon_start_frame);
        ImageView iconStart = (ImageView) holder.findViewById(com.android.launcher3.R.id.icon_start);
        View iconEndFrame = holder.findViewById(com.android.launcher3.R.id.icon_end_frame);
        ImageView iconEnd = (ImageView) holder.findViewById(com.android.launcher3.R.id.icon_end);

        if (iconStartFrame != null && iconStart != null) {
            if (mIconStart != null) {
                iconStart.setImageDrawable(mIconStart);
                iconStart.setContentDescription(mIconStartContentDescription);
                iconStartFrame.setVisibility(View.VISIBLE);
                iconStartFrame.setOnClickListener(v -> {
                    int next = Math.max(mMin, mSliderValue - mSliderIncrement);
                    if (callChangeListener(next)) setValue(next);
                });
            } else {
                iconStartFrame.setVisibility(View.GONE);
            }
        }
        if (iconEndFrame != null && iconEnd != null) {
            if (mIconEnd != null) {
                iconEnd.setImageDrawable(mIconEnd);
                iconEnd.setContentDescription(mIconEndContentDescription);
                iconEndFrame.setVisibility(View.VISIBLE);
                iconEndFrame.setOnClickListener(v -> {
                    int next = Math.min(mMax, mSliderValue + mSliderIncrement);
                    if (callChangeListener(next)) setValue(next);
                });
            } else {
                iconEndFrame.setVisibility(View.GONE);
            }
        }

        if (mSlider != null) {
            mSlider.clearOnChangeListeners();
            mSlider.clearOnSliderTouchListeners();
            float step = Math.max(1f, (float) mSliderIncrement);
            float min = (float) mMin;
            float max = Math.max(min + step, (float) mMax);
            // Snap max to valid step multiple
            float remainder = (max - min) % step;
            if (remainder != 0f) {
                max = max - remainder;
                if (max <= min) {
                    max = min + step;
                }
            }
            mSlider.setValueFrom(min);
            mSlider.setValueTo(max);
            mSlider.setStepSize(step);
            float clamped = Math.max(min, Math.min(max, (float) mSliderValue));
            clamped = min + Math.round((clamped - min) / step) * step;
            clamped = Math.max(min, Math.min(max, clamped));
            mSlider.setValue(clamped);
            mSlider.setEnabled(isEnabled() && mAdjustable);
            if (mLabelFormatter != null) {
                mSlider.setLabelFormatter(mLabelFormatter);
            }
            mSlider.addOnChangeListener((slider, value, fromUser) -> {
                if (fromUser && (mUpdatesContinuously || !mTrackingTouch)) {
                    syncValueInternal(slider);
                }
                if (fromUser && mHapticFeedbackMode == HAPTIC_FEEDBACK_MODE_ON_TICKS) {
                    slider.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                }
            });
            mSlider.addOnSliderTouchListener(new Slider.OnSliderTouchListener() {
                @Override
                public void onStartTrackingTouch(@NonNull Slider slider) {
                    mTrackingTouch = true;
                }

                @Override
                public void onStopTrackingTouch(@NonNull Slider slider) {
                    mTrackingTouch = false;
                    syncValueInternal(slider);
                }
            });
        }

        if (mTextValue != null) {
            mTextValue.setVisibility(mShowSliderValue ? View.VISIBLE : View.GONE);
            mTextValue.setText(mLabelFormatter != null
                    ? mLabelFormatter.getFormattedValue(mSliderValue)
                    : String.valueOf(mSliderValue));
        }
    }

    protected void syncValueInternal(@NonNull Slider slider) {
        int val = Math.round(slider.getValue());
        if (val != mSliderValue) {
            if (callChangeListener(val)) {
                setValueInternal(val, !mUpdatesContinuously);
                if (mTextValue != null && mShowSliderValue) {
                    mTextValue.setText(mLabelFormatter != null
                            ? mLabelFormatter.getFormattedValue(mSliderValue)
                            : String.valueOf(mSliderValue));
                }
            } else {
                slider.setValue(mSliderValue);
            }
        }
    }
}
