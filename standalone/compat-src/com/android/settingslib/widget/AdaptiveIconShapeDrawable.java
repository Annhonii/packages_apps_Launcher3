package com.android.settingslib.widget;

import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.drawable.ShapeDrawable;
import android.graphics.drawable.shapes.OvalShape;
import android.graphics.drawable.shapes.PathShape;
import android.util.AttributeSet;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;

import java.io.IOException;

/**
 * Standalone AdaptiveIconShapeDrawable replacement for settings icons.
 */
public class AdaptiveIconShapeDrawable extends ShapeDrawable {
    public AdaptiveIconShapeDrawable() {
        super(new OvalShape());
    }

    public AdaptiveIconShapeDrawable(Resources resources) {
        super(new OvalShape());
    }

    @Override
    public void inflate(@NonNull Resources r, @NonNull XmlPullParser parser,
            @NonNull AttributeSet attrs, @Nullable Resources.Theme theme)
            throws XmlPullParserException, IOException {
        super.inflate(r, parser, attrs, theme);
        int color = Color.TRANSPARENT;
        for (int i = 0; i < attrs.getAttributeCount(); i++) {
            if ("color".equals(attrs.getAttributeName(i))) {
                int resId = attrs.getAttributeResourceValue(i, 0);
                if (resId != 0) {
                    color = r.getColor(resId, theme);
                } else {
                    color = attrs.getAttributeIntValue(i, color);
                }
            }
        }
        getPaint().setStyle(Paint.Style.FILL);
        getPaint().setColor(color);
        setShape(new OvalShape());
    }
}
