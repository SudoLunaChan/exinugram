package org.telegram.ui;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.core.graphics.ColorUtils;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.CubicBezierInterpolator;

public final class PerformanceModeSheet {
    private static final int TOP_CORNER_RADIUS_DP = 16;
    private static final float BLUR_RADIUS = 25f;

    private PerformanceModeSheet() {
    }

    public static void show(Context context, PerformanceProfile profile) {
        Activity activity = context instanceof Activity ? (Activity) context : AndroidUtilities.getActivity(context);
        if (activity == null || activity.isFinishing()) {
            return;
        }
        PerformanceProfile selected = profile != null ? profile : PerformanceModeController.getCurrentProfile();
        new SheetDialog(activity, selected).show();
    }

    private static float getDurationScale() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return ValueAnimator.getDurationScale();
        }
        return AndroidUtilities.getAnimatorDurationScale();
    }

    private static boolean hasAnimations() {
        return getDurationScale() > 0f;
    }

    private static void setWindowBlurRadius(Window window, float radius) {
        if (window == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            return;
        }
        WindowManager.LayoutParams lp = window.getAttributes();
        lp.flags |= WindowManager.LayoutParams.FLAG_BLUR_BEHIND;
        lp.setBlurBehindRadius(Math.max(0, Math.round(radius)));
        window.setAttributes(lp);
    }

    private static GradientDrawable createRoundTopBackground(int color) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.RECTANGLE);
        drawable.setColor(color);
        int r = AndroidUtilities.dp(TOP_CORNER_RADIUS_DP);
        drawable.setCornerRadii(new float[]{r, r, r, r, 0f, 0f, 0f, 0f});
        return drawable;
    }

    private static GradientDrawable createRowBackground() {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.RECTANGLE);
        drawable.setCornerRadius(AndroidUtilities.dp(12));
        drawable.setColor(Color.TRANSPARENT);
        return drawable;
    }

    private static String labelFor(PerformanceProfile profile) {
        switch (profile) {
            case BALANCED:
                return "Balanced";
            case PERFORMANCE:
                return "Performance";
            case BATTERY_SAVER:
                return "Battery Saver";
            default:
                return profile.name();
        }
    }

    private static final class SheetDialog extends Dialog {
        private final LinearLayout sheetView;
        private final View[] optionRows;
        private final ImageView[] checkmarks;
        private final GradientDrawable[] rowBackgrounds;
        private PerformanceProfile selected;
        private boolean closing;
        private boolean dismissed;
        private AnimatorSet openAnimator;
        private ValueAnimator blurAnimator;
        private float currentBlur;

        SheetDialog(Activity activity, PerformanceProfile profile) {
            super(activity);
            selected = profile != null ? profile : PerformanceModeController.getCurrentProfile();
            requestWindowFeature(Window.FEATURE_NO_TITLE);
            setCancelable(true);
            setCanceledOnTouchOutside(true);

            final PerformanceProfile[] profiles = PerformanceProfile.values();
            optionRows = new View[profiles.length];
            checkmarks = new ImageView[profiles.length];
            rowBackgrounds = new GradientDrawable[profiles.length];

            int textColor = Theme.getColor(Theme.key_dialogTextBlack);
            int accentColor = Theme.getColor(Theme.key_dialogTextBlue);
            int surfaceColor = ColorUtils.setAlphaComponent(Theme.getColor(Theme.key_dialogBackground), 0xEE);

            sheetView = new LinearLayout(activity);
            sheetView.setOrientation(LinearLayout.VERTICAL);
            sheetView.setBackground(createRoundTopBackground(surfaceColor));
            sheetView.setClickable(true);
            int padH = AndroidUtilities.dp(16);
            sheetView.setPadding(padH, AndroidUtilities.dp(18), padH, AndroidUtilities.dp(18));

            TextView title = new TextView(activity);
            title.setText("Performance Mode");
            title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f);
            title.setTypeface(AndroidUtilities.bold());
            title.setTextColor(textColor);
            title.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            titleParams.bottomMargin = AndroidUtilities.dp(12);
            sheetView.addView(title, titleParams);

            int iconSize = AndroidUtilities.dp(24);
            int checkSize = AndroidUtilities.dp(20);
            int rowPadH = AndroidUtilities.dp(12);
            int rowPadV = AndroidUtilities.dp(14);

            for (int i = 0; i < profiles.length; i++) {
                final PerformanceProfile option = profiles[i];

                LinearLayout row = new LinearLayout(activity);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setClickable(true);
                row.setFocusable(true);
                row.setPadding(rowPadH, rowPadV, rowPadH, rowPadV);
                GradientDrawable rowBackground = createRowBackground();
                row.setBackground(rowBackground);
                rowBackgrounds[i] = rowBackground;

                ImageView icon = new ImageView(activity);
                icon.setImageResource(R.drawable.settings_power);
                icon.setColorFilter(textColor, PorterDuff.Mode.SRC_IN);
                row.addView(icon, new LinearLayout.LayoutParams(iconSize, iconSize));

                TextView label = new TextView(activity);
                label.setText(labelFor(option));
                label.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
                label.setTextColor(textColor);
                LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(
                        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                labelParams.leftMargin = AndroidUtilities.dp(12);
                row.addView(label, labelParams);

                ImageView checkmark = new ImageView(activity);
                checkmark.setImageResource(R.drawable.msg_check_s);
                checkmark.setColorFilter(accentColor, PorterDuff.Mode.SRC_IN);
                row.addView(checkmark, new LinearLayout.LayoutParams(checkSize, checkSize));
                checkmarks[i] = checkmark;

                LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                if (i > 0) {
                    rowParams.topMargin = AndroidUtilities.dp(4);
                }
                sheetView.addView(row, rowParams);
                optionRows[i] = row;

                row.setOnClickListener(v -> {
                    PerformanceModeController.setProfile(option);
                    selected = option;
                    updateSelection();
                    dismiss();
                });
            }

            updateSelection();
            setContentView(sheetView);
        }

        private void updateSelection() {
            PerformanceProfile[] profiles = PerformanceProfile.values();
            int accentColor = Theme.getColor(Theme.key_dialogTextBlue);
            int accentBackground = ColorUtils.setAlphaComponent(accentColor, 0x24);
            for (int i = 0; i < profiles.length; i++) {
                boolean active = profiles[i] == selected;
                rowBackgrounds[i].setColor(active ? accentBackground : Color.TRANSPARENT);
                checkmarks[i].setAlpha(active ? 1f : 0f);
            }
        }

        @Override
        public void show() {
            boolean animate = hasAnimations();
            if (animate) {
                sheetView.setAlpha(0f);
            } else {
                sheetView.setAlpha(1f);
                sheetView.setTranslationY(0f);
                for (View row : optionRows) {
                    row.setAlpha(1f);
                    row.setScaleX(1f);
                    row.setScaleY(1f);
                }
            }

            Window window = getWindow();
            if (window != null) {
                window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                window.setGravity(Gravity.BOTTOM);
                WindowManager.LayoutParams lp = window.getAttributes();
                lp.gravity = Gravity.BOTTOM;
                lp.width = ViewGroup.LayoutParams.MATCH_PARENT;
                lp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
                lp.windowAnimations = 0;
                lp.flags |= WindowManager.LayoutParams.FLAG_DIM_BEHIND;
                lp.dimAmount = 0.45f;
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    lp.flags |= WindowManager.LayoutParams.FLAG_BLUR_BEHIND;
                    lp.setBlurBehindRadius(animate ? 0 : Math.round(BLUR_RADIUS));
                }
                currentBlur = animate ? 0f : BLUR_RADIUS;
                window.setAttributes(lp);
                window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            }

            super.show();

            Window shownWindow = getWindow();
            if (shownWindow != null) {
                shownWindow.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            }
            sheetView.post(this::startOpenAnimations);
        }

        private void startOpenAnimations() {
            if (closing || dismissed) {
                return;
            }
            Window window = getWindow();
            if (!hasAnimations()) {
                sheetView.setAlpha(1f);
                sheetView.setTranslationY(0f);
                for (View row : optionRows) {
                    row.setAlpha(1f);
                    row.setScaleX(1f);
                    row.setScaleY(1f);
                }
                if (window != null) {
                    currentBlur = BLUR_RADIUS;
                    setWindowBlurRadius(window, BLUR_RADIUS);
                }
                return;
            }

            float height = sheetView.getHeight();
            if (height <= 0) {
                height = sheetView.getMeasuredHeight();
            }
            if (height <= 0) {
                height = AndroidUtilities.dp(280);
            }

            sheetView.setAlpha(0f);
            sheetView.setTranslationY(height);
            ValueAnimator slide = ValueAnimator.ofFloat(height, 0f);
            slide.setDuration(220);
            slide.setInterpolator(CubicBezierInterpolator.EASE_OUT);
            slide.addUpdateListener(anim -> sheetView.setTranslationY((float) anim.getAnimatedValue()));

            ValueAnimator fade = ValueAnimator.ofFloat(0f, 1f);
            fade.setDuration(180);
            fade.setInterpolator(CubicBezierInterpolator.EASE_OUT);
            fade.addUpdateListener(anim -> sheetView.setAlpha((float) anim.getAnimatedValue()));

            openAnimator = new AnimatorSet();
            openAnimator.playTogether(slide, fade);
            openAnimator.start();

            for (int i = 0; i < optionRows.length; i++) {
                View row = optionRows[i];
                row.setAlpha(0f);
                row.setScaleX(0.95f);
                row.setScaleY(0.95f);
                row.animate()
                        .alpha(1f)
                        .scaleX(1f)
                        .scaleY(1f)
                        .setStartDelay(i * 30L)
                        .setDuration(150)
                        .setInterpolator(CubicBezierInterpolator.EASE_OUT)
                        .start();
            }

            if (window != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (blurAnimator != null) {
                    blurAnimator.cancel();
                }
                ValueAnimator blur = ValueAnimator.ofFloat(currentBlur, BLUR_RADIUS);
                blur.setDuration(200);
                blur.setInterpolator(CubicBezierInterpolator.EASE_OUT);
                blur.addUpdateListener(anim -> {
                    currentBlur = (float) anim.getAnimatedValue();
                    setWindowBlurRadius(window, currentBlur);
                });
                blurAnimator = blur;
                blur.start();
            }
        }

        @Override
        public void dismiss() {
            if (dismissed) {
                return;
            }
            if (!isShowing()) {
                finishDismiss();
                return;
            }
            if (closing) {
                return;
            }
            closing = true;

            if (openAnimator != null) {
                openAnimator.cancel();
                openAnimator = null;
            }
            for (View row : optionRows) {
                row.animate().cancel();
            }

            Window window = getWindow();
            if (!hasAnimations()) {
                currentBlur = 0f;
                setWindowBlurRadius(window, 0f);
                finishDismiss();
                return;
            }

            float height = sheetView.getHeight();
            if (height <= 0) {
                height = sheetView.getMeasuredHeight();
            }
            if (height <= 0) {
                height = AndroidUtilities.dp(280);
            }

            ValueAnimator slide = ValueAnimator.ofFloat(sheetView.getTranslationY(), height);
            slide.setDuration(200);
            slide.setInterpolator(CubicBezierInterpolator.EASE_IN);
            slide.addUpdateListener(anim -> sheetView.setTranslationY((float) anim.getAnimatedValue()));

            ValueAnimator fade = ValueAnimator.ofFloat(sheetView.getAlpha(), 0f);
            fade.setDuration(160);
            fade.setInterpolator(CubicBezierInterpolator.EASE_IN);
            fade.addUpdateListener(anim -> sheetView.setAlpha((float) anim.getAnimatedValue()));

            ValueAnimator blurOut = null;
            if (window != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (blurAnimator != null) {
                    blurAnimator.cancel();
                    blurAnimator = null;
                }
                blurOut = ValueAnimator.ofFloat(currentBlur, 0f);
                blurOut.setDuration(150);
                blurOut.setInterpolator(CubicBezierInterpolator.EASE_IN);
                final Window blurWindow = window;
                blurOut.addUpdateListener(anim -> {
                    currentBlur = (float) anim.getAnimatedValue();
                    setWindowBlurRadius(blurWindow, currentBlur);
                });
            }

            AnimatorSet exit = new AnimatorSet();
            if (blurOut != null) {
                exit.playTogether(slide, fade, blurOut);
            } else {
                exit.playTogether(slide, fade);
            }
            exit.addListener(new AnimatorListenerAdapter() {
                @Override
                public void onAnimationEnd(Animator animation) {
                    currentBlur = 0f;
                    setWindowBlurRadius(getWindow(), 0f);
                    finishDismiss();
                }
            });
            exit.start();
        }

        private void finishDismiss() {
            if (dismissed) {
                return;
            }
            dismissed = true;
            super.dismiss();
        }
    }
}
