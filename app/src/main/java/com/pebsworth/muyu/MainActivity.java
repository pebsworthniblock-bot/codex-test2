package com.pebsworth.muyu;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * 敲木鱼：点木鱼，木棒落下、发出「笃」声，
 * 右边面板记录总次数和今日次数，关掉 App 也不会丢。
 */
public class MainActivity extends Activity {

    private static final String PREFS = "muyu";
    private static final String KEY_TOTAL = "total";
    private static final String KEY_TODAY = "today";
    private static final String KEY_DATE = "date";
    private static final String KEY_VIBRATE = "vibrate";

    private SharedPreferences prefs;
    private KnockSound sound;
    private TextView totalView;
    private TextView todayView;
    private Button vibrateButton;

    private long total;
    private long today;
    private boolean vibrateEnabled;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        sound = new KnockSound();
        loadCounts();
        setContentView(buildUi());
        refreshCounts();
    }

    private String todayKey() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
    }

    private void loadCounts() {
        total = prefs.getLong(KEY_TOTAL, 0);
        today = prefs.getLong(KEY_TODAY, 0);
        vibrateEnabled = prefs.getBoolean(KEY_VIBRATE, true);
        if (!todayKey().equals(prefs.getString(KEY_DATE, ""))) {
            today = 0; // 新的一天，今日计数清零，总数保留
        }
    }

    private void saveCounts() {
        prefs.edit()
                .putLong(KEY_TOTAL, total)
                .putLong(KEY_TODAY, today)
                .putString(KEY_DATE, todayKey())
                .putBoolean(KEY_VIBRATE, vibrateEnabled)
                .apply();
    }

    private void onKnock() {
        if (!todayKey().equals(prefs.getString(KEY_DATE, ""))) {
            today = 0;
        }
        total++;
        today++;
        saveCounts();
        refreshCounts();
        sound.play();
        if (vibrateEnabled) vibrate();
    }

    private void vibrate() {
        Vibrator vibrator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
        if (vibrator == null || !vibrator.hasVibrator()) return;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(28, VibrationEffect.DEFAULT_AMPLITUDE));
        } else {
            vibrator.vibrate(28);
        }
    }

    private void refreshCounts() {
        if (totalView != null) totalView.setText(String.valueOf(total));
        if (todayView != null) todayView.setText("今日 " + today);
    }

    private int dp(float value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private GradientDrawable rounded(int color, float radiusDp) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radiusDp));
        return drawable;
    }

    private TextView text(String value, float sizeSp, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(sizeSp);
        view.setTextColor(color);
        if (bold) view.setTypeface(Typeface.DEFAULT_BOLD);
        return view;
    }

    private ViewGroup buildUi() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(28), dp(20), dp(20));
        GradientDrawable bg = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{0xFFFFF7E6, 0xFFFFE9C9});
        root.setBackground(bg);

        // 标题
        TextView title = text("敲木鱼", 34, 0xFF4A2A16, true);
        root.addView(title);
        TextView subtitle = text("静心 · 积功德", 15, 0xFF9A6A3F, false);
        subtitle.setPadding(0, dp(2), 0, dp(8));
        root.addView(subtitle);

        // 主区域：左边木鱼，右边记录面板
        LinearLayout main = new LinearLayout(this);
        main.setOrientation(LinearLayout.HORIZONTAL);
        main.setGravity(Gravity.CENTER_VERTICAL);
        root.addView(main, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        WoodenFishView fish = new WoodenFishView(this);
        fish.setOnKnockListener(this::onKnock);
        main.addView(fish, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));

        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setGravity(Gravity.CENTER_HORIZONTAL);
        panel.setPadding(dp(10), dp(18), dp(10), dp(18));
        panel.setBackground(rounded(Color.WHITE, 18));
        panel.setElevation(dp(3));
        LinearLayout.LayoutParams panelParams = new LinearLayout.LayoutParams(
                dp(104), ViewGroup.LayoutParams.WRAP_CONTENT);
        panelParams.leftMargin = dp(8);
        main.addView(panel, panelParams);

        TextView panelLabel = text("功德", 15, 0xFF9A6A3F, false);
        panelLabel.setGravity(Gravity.CENTER);
        panel.addView(panelLabel);

        totalView = text("0", 38, 0xFF7E4520, true);
        totalView.setGravity(Gravity.CENTER);
        panel.addView(totalView);

        todayView = text("今日 0", 15, 0xFF9A6A3F, false);
        todayView.setGravity(Gravity.CENTER);
        panel.addView(todayView);

        // 底部：提示 + 震动开关 + 重置
        TextView hint = text("点一下木鱼，木棒就会敲下去", 15, 0xFF9A6A3F, false);
        hint.setGravity(Gravity.CENTER);
        hint.setPadding(0, dp(6), 0, dp(12));
        root.addView(hint);

        LinearLayout buttons = new LinearLayout(this);
        buttons.setOrientation(LinearLayout.HORIZONTAL);
        buttons.setGravity(Gravity.CENTER);
        root.addView(buttons);

        vibrateButton = new Button(this);
        vibrateButton.setAllCaps(false);
        updateVibrateButton();
        vibrateButton.setOnClickListener(v -> {
            vibrateEnabled = !vibrateEnabled;
            saveCounts();
            updateVibrateButton();
        });
        buttons.addView(vibrateButton);

        Button resetButton = new Button(this);
        resetButton.setText("重置计数");
        resetButton.setAllCaps(false);
        LinearLayout.LayoutParams resetParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        resetParams.leftMargin = dp(16);
        resetButton.setOnClickListener(v -> confirmReset());
        buttons.addView(resetButton, resetParams);

        return root;
    }

    private void updateVibrateButton() {
        vibrateButton.setText(vibrateEnabled ? "震动：开" : "震动：关");
    }

    private void confirmReset() {
        new AlertDialog.Builder(this)
                .setTitle("重置计数？")
                .setMessage("总功德和今日次数都会清零。")
                .setNegativeButton("取消", null)
                .setPositiveButton("重置", (dialog, which) -> {
                    total = 0;
                    today = 0;
                    saveCounts();
                    refreshCounts();
                })
                .show();
    }
}
