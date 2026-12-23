package com.android.settingslib.collapsingtoolbar;

import android.app.ActionBar;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.Toolbar;

import androidx.annotation.Nullable;
import androidx.fragment.app.FragmentActivity;

/**
 * Clean standalone replacement for SettingsLib's CollapsingToolbarBaseActivity.
 * Supports both AndroidX support fragments and legacy android.app fragments.
 */
public class CollapsingToolbarBaseActivity extends FragmentActivity {
    private FrameLayout mContentFrame;
    private Toolbar mToolbar;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        super.setContentView(com.android.launcher3.R.layout.standalone_collapsing_toolbar_base);
        mContentFrame = super.findViewById(com.android.launcher3.R.id.content_frame);
        mToolbar = super.findViewById(com.android.launcher3.R.id.standalone_action_bar);
        if (mToolbar != null) {
            setActionBar(mToolbar);
            ActionBar actionBar = getActionBar();
            if (actionBar != null) {
                actionBar.setDisplayHomeAsUpEnabled(true);
                actionBar.setHomeButtonEnabled(true);
            }
            mToolbar.setTitle(getTitle());
        }
    }

    @Override
    public void setTitle(CharSequence title) {
        super.setTitle(title);
        if (mToolbar != null) {
            mToolbar.setTitle(title);
        }
    }

    @Override
    public void setTitle(int titleId) {
        super.setTitle(titleId);
        if (mToolbar != null) {
            mToolbar.setTitle(titleId);
        }
    }

    @Override
    public void setContentView(int layoutResID) {
        if (mContentFrame == null) {
            super.setContentView(layoutResID);
            return;
        }
        mContentFrame.removeAllViews();
        LayoutInflater.from(this).inflate(layoutResID, mContentFrame, true);
    }

    @Override
    public void setContentView(View view) {
        if (mContentFrame == null) {
            super.setContentView(view);
            return;
        }
        mContentFrame.removeAllViews();
        mContentFrame.addView(view);
    }

    @Override
    public void setContentView(View view, ViewGroup.LayoutParams params) {
        if (mContentFrame == null) {
            super.setContentView(view, params);
            return;
        }
        mContentFrame.removeAllViews();
        mContentFrame.addView(view, params);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            getOnBackPressedDispatcher().onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
