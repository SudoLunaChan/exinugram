package org.telegram.ui.Components;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.graphics.ColorUtils;
import androidx.core.view.ViewCompat;
import androidx.dynamicanimation.animation.SpringAnimation;
import androidx.dynamicanimation.animation.SpringForce;

import com.exteragram.messenger.utils.ui.material.Material3Tokens;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.blur3.BlurredBackgroundDrawableViewFactory;
import org.telegram.ui.Components.blur3.drawable.BlurredBackgroundDrawable;
import org.telegram.ui.Components.blur3.drawable.color.BlurredBackgroundProvider;
import org.telegram.ui.Components.blur3.drawable.color.BlurredBackgroundProviderBuilder;
import org.telegram.utils.glass.GlassEngine;

import java.util.Arrays;

public class GlassFabMenu extends FrameLayout {

    public interface OnMenuItemClickListener {
        void onMenuItemClick(int index);
    }

    public interface OnExpandedChangeListener {
        void onExpandedChanged(boolean expanded);
    }

    public interface OnDirectClickListener {
        void onDirectClick();
    }

    private static final int ITEM_COUNT = 6;
    private static final int FAB_SIZE_DP = 56;
    private static final int ITEM_HEIGHT_DP = 56;
    private static final int ICON_SIZE_DP = 24;
    private static final int ITEM_PADDING_DP = 24;
    private static final int ICON_LABEL_GAP_DP = 8;
    private static final int CORNER_RADIUS_DP = 28;
    private static final int STAGGER_DELAY_MS = 40;
    private static final int FAB_TOP_DP = 364;
    private static final int CONTAINER_HEIGHT_DP = 420;
    private static final int[] ITEM_TOP_DP = {300, 240, 180, 120, 60, 0};

    private boolean expanded;
    private float expansionProgress;
    private float pressProgress;

    private final Theme.ResourcesProvider resourcesProvider;
    private final @Nullable BlurredBackgroundDrawableViewFactory glassFactory;
    private final @Nullable GlassEngine glassEngine;
    private final boolean rtl;
    private final Handler handler = new Handler(Looper.getMainLooper());

    private final MenuItemView[] itemViews = new MenuItemView[ITEM_COUNT];
    private final float[] itemProgress = new float[ITEM_COUNT];
    private final SpringAnimation[] itemSprings = new SpringAnimation[ITEM_COUNT];
    private final Runnable[] pendingStarts = new Runnable[ITEM_COUNT];

    private final FabContainer fabView;
    private final SpringAnimation expansionSpring;

    private OnMenuItemClickListener menuItemClickListener;
    private OnExpandedChangeListener expandedChangeListener;
    private boolean directClickMode;
    private OnDirectClickListener directClickListener;

    private ValueAnimator pressAnimator;
    private ValueAnimator buttonVisibilityAnimator;
    private ValueAnimator progressVisibilityAnimator;

    private boolean buttonVisible = true;
    private float buttonVisibleFactor = 1f;
    private boolean progressVisible;
    private float progressVisibleFactor;
    private boolean iconVisible = true;
    private boolean destroyed;

    private int tintColor;
    private int pressedTintColor;
    private int iconColor;
    private CharSequence buttonDescription = LocaleController.getString(R.string.AccDescrOpenMenu2);

    private boolean fabTouch;
    private int activeItem = -1;

    public GlassFabMenu(@NonNull Context context) {
        this(context, null, null, null);
    }

    public GlassFabMenu(@NonNull Context context, @Nullable Theme.ResourcesProvider resourcesProvider) {
        this(context, resourcesProvider, null, null);
    }

    public GlassFabMenu(@NonNull Context context, @Nullable Theme.ResourcesProvider resourcesProvider,
                        @Nullable BlurredBackgroundDrawableViewFactory glassFactory,
                        @Nullable GlassEngine glassEngine) {
        super(context);
        this.resourcesProvider = resourcesProvider;
        this.glassFactory = glassFactory;
        this.glassEngine = glassEngine;
        this.rtl = LocaleController.isRTL;
        setClipChildren(false);
        setClipToPadding(false);
        setWillNotDraw(true);

        for (int i = 0; i < ITEM_COUNT; i++) {
            final int index = i;
            MenuItemView item = new MenuItemView(context);
            item.setOnClickListener(v -> selectItem(index));
            itemViews[i] = item;
            addView(item);
        }

        fabView = new FabContainer(context);
        fabView.setOnClickListener(v -> handleFabClick());
        addView(fabView);

        expansionSpring = Material3Tokens.createSpring(
                Material3Tokens.DEFAULT_SPATIAL_DAMPING,
                Material3Tokens.DEFAULT_SPATIAL_STIFFNESS,
                Material3Tokens.MIN_VISIBLE_CHANGE,
                value -> {
                    expansionProgress = clamp01(value);
                    applyTransforms();
                });
        for (int i = 0; i < ITEM_COUNT; i++) {
            final int index = i;
            itemSprings[i] = Material3Tokens.createSpring(
                    Material3Tokens.DEFAULT_SPATIAL_DAMPING,
                    Material3Tokens.DEFAULT_SPATIAL_STIFFNESS,
                    Material3Tokens.MIN_VISIBLE_CHANGE,
                    value -> {
                        itemProgress[index] = value;
                        applyTransforms();
                    });
        }

        updateColors();
        updateButtonAccessibility();
        updateIconState();
        applyTransforms();
    }

    public void setMenuItems(@Nullable int[] icons, @Nullable String[] titles) {
        for (int i = 0; i < ITEM_COUNT; i++) {
            int icon = icons != null && i < icons.length ? icons[i] : 0;
            String title = titles != null && i < titles.length ? titles[i] : null;
            itemViews[i].bind(icon, title);
        }
        requestLayout();
    }

    public void setOnMenuItemClickListener(@Nullable OnMenuItemClickListener listener) {
        menuItemClickListener = listener;
    }

    public void setOnExpandedChangeListener(@Nullable OnExpandedChangeListener listener) {
        expandedChangeListener = listener;
    }

    public void setDirectClickMode(boolean direct) {
        directClickMode = direct;
        if (direct && expanded) {
            collapse();
        }
        updateButtonAccessibility();
    }

    public void setOnDirectClickListener(@Nullable OnDirectClickListener listener) {
        directClickListener = listener;
    }

    public void setExpanded(boolean expanded, boolean animated) {
        if (destroyed) {
            return;
        }
        if (directClickMode && expanded) {
            return;
        }
        final boolean changed = this.expanded != expanded;
        this.expanded = expanded;
        if (changed && expandedChangeListener != null) {
            expandedChangeListener.onExpandedChanged(expanded);
        }
        updateButtonAccessibility();
        cancelPendingStarts();

        final float target = expanded ? 1f : 0f;
        if (!animated || !animationsEnabled()) {
            cancelAnimations();
            expansionProgress = target;
            Arrays.fill(itemProgress, target);
            applyTransforms();
            return;
        }
        if (!changed && isAtTarget(target)) {
            applyTransforms();
            return;
        }

        animateSpring(expansionSpring, expansionProgress, target, expanded);
        for (int i = 0; i < ITEM_COUNT; i++) {
            final int index = i;
            final float start = itemProgress[i];
            final boolean waiting = Math.abs(start - (1f - target)) < 0.05f;
            final int order = expanded ? i : (ITEM_COUNT - 1 - i);
            Runnable startRunnable = () -> {
                pendingStarts[index] = null;
                if (destroyed) {
                    return;
                }
                animateSpring(itemSprings[index], itemProgress[index], target, expanded);
            };
            if (waiting && order > 0) {
                pendingStarts[index] = startRunnable;
                handler.postDelayed(startRunnable, order * (long) STAGGER_DELAY_MS);
            } else {
                startRunnable.run();
            }
        }
    }

    public void collapse() {
        setExpanded(false, true);
    }

    public boolean isExpanded() {
        return expanded;
    }

    @Override
    public void setTranslationY(float y) {
        super.setTranslationY(y);
    }

    public void setButtonVisible(boolean visible, boolean animated) {
        buttonVisible = visible;
        if (buttonVisibilityAnimator != null) {
            buttonVisibilityAnimator.cancel();
            buttonVisibilityAnimator = null;
        }
        final float target = visible ? 1f : 0f;
        if (target == 0f) {
            resetTouchState();
        }
        if (!animated || !animationsEnabled()) {
            buttonVisibleFactor = target;
            applyTransforms();
            return;
        }
        buttonVisibilityAnimator = ValueAnimator.ofFloat(buttonVisibleFactor, target);
        buttonVisibilityAnimator.setDuration(380);
        buttonVisibilityAnimator.setInterpolator(CubicBezierInterpolator.EASE_OUT_QUINT);
        buttonVisibilityAnimator.addUpdateListener(animation -> {
            buttonVisibleFactor = (float) animation.getAnimatedValue();
            applyTransforms();
        });
        buttonVisibilityAnimator.start();
    }

    public void setProgressVisible(boolean visible, boolean animated) {
        progressVisible = visible;
        if (progressVisibilityAnimator != null) {
            progressVisibilityAnimator.cancel();
            progressVisibilityAnimator = null;
        }
        final float target = visible ? 1f : 0f;
        if (!animated || !animationsEnabled()) {
            progressVisibleFactor = target;
            updateIconState();
            return;
        }
        progressVisibilityAnimator = ValueAnimator.ofFloat(progressVisibleFactor, target);
        progressVisibilityAnimator.setDuration(380);
        progressVisibilityAnimator.setInterpolator(CubicBezierInterpolator.EASE_OUT_QUINT);
        progressVisibilityAnimator.addUpdateListener(animation -> {
            progressVisibleFactor = (float) animation.getAnimatedValue();
            updateIconState();
        });
        progressVisibilityAnimator.start();
    }

    public boolean getProgressVisible() {
        return progressVisible;
    }

    public void setIcon(int resId) {
        if (resId != 0) {
            fabView.iconView.setImageResource(resId);
        } else {
            fabView.iconView.setImageDrawable(null);
        }
    }

    @Override
    public void setContentDescription(CharSequence cd) {
        buttonDescription = cd;
        super.setContentDescription(cd);
        updateButtonAccessibility();
    }

    public void setIconVisible(boolean visible) {
        iconVisible = visible;
        updateIconState();
    }

    public void updateColors() {
        tintColor = Theme.getColor(Theme.key_featuredStickers_addButton, resourcesProvider);
        pressedTintColor = Theme.getColor(Theme.key_featuredStickers_addButtonPressed, resourcesProvider);
        iconColor = Theme.getColor(Theme.key_chats_actionIcon, resourcesProvider);
        fabView.iconView.setColorFilter(iconColor, PorterDuff.Mode.SRC_IN);
        fabView.progressView.setProgressColor(iconColor);
        for (int i = 0; i < ITEM_COUNT; i++) {
            itemViews[i].updateColors(iconColor);
        }
        applyTransforms();
    }

    public void destroy() {
        destroyed = true;
        cancelPendingStarts();
        cancelAnimations();
        if (pressAnimator != null) {
            pressAnimator.cancel();
            pressAnimator = null;
        }
        if (buttonVisibilityAnimator != null) {
            buttonVisibilityAnimator.cancel();
            buttonVisibilityAnimator = null;
        }
        if (progressVisibilityAnimator != null) {
            progressVisibilityAnimator.cancel();
            progressVisibilityAnimator = null;
        }
        if (glassEngine != null) {
            fabView.surface.unregisterGlassBackground();
            for (int i = 0; i < ITEM_COUNT; i++) {
                itemViews[i].surface.unregisterGlassBackground();
            }
        }
        handler.removeCallbacksAndMessages(null);
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        cancelPendingStarts();
    }

    private void toggle() {
        setExpanded(!expanded, true);
    }

    private void handleFabClick() {
        if (directClickMode) {
            if (directClickListener != null) {
                directClickListener.onDirectClick();
            }
        } else {
            toggle();
        }
    }

    private void selectItem(int index) {
        if (index < 0 || index >= ITEM_COUNT) {
            return;
        }
        if (menuItemClickListener != null) {
            menuItemClickListener.onMenuItemClick(index);
        }
        collapse();
    }

    private void animateSpring(SpringAnimation spring, float from, float to, boolean expanding) {
        SpringForce force = spring.getSpring();
        force.setDampingRatio(expanding
                ? Material3Tokens.FAST_SPATIAL_DAMPING
                : Material3Tokens.STANDARD_SPATIAL_DAMPING);
        force.setStiffness(expanding
                ? Material3Tokens.FAST_SPATIAL_STIFFNESS
                : Material3Tokens.STANDARD_SPATIAL_STIFFNESS);
        Material3Tokens.animate(spring, from, to);
    }

    private boolean animationsEnabled() {
        return AndroidUtilities.getAnimatorDurationScale() > 0f;
    }

    private boolean allItemsAt(float target) {
        for (int i = 0; i < ITEM_COUNT; i++) {
            if (itemProgress[i] != target) {
                return false;
            }
        }
        return true;
    }

    private boolean isAtTarget(float target) {
        return expansionProgress == target && allItemsAt(target);
    }

    private void cancelPendingStarts() {
        for (int i = 0; i < ITEM_COUNT; i++) {
            if (pendingStarts[i] != null) {
                handler.removeCallbacks(pendingStarts[i]);
                pendingStarts[i] = null;
            }
        }
    }

    private void cancelAnimations() {
        if (expansionSpring != null) {
            expansionSpring.cancel();
        }
        for (int i = 0; i < ITEM_COUNT; i++) {
            if (itemSprings[i] != null) {
                itemSprings[i].cancel();
            }
        }
    }

    private void applyTransforms() {
        final float expansion = clamp01(expansionProgress);
        fabView.iconView.setRotation(45f * expansion);
        final int fabColor = ColorUtils.blendARGB(tintColor, pressedTintColor, expansion);
        fabView.surface.setTintColor(fabColor, expansion);

        final float bv = clamp01(buttonVisibleFactor);
        final float visibilityScale = lerp(0.4f, 1f, bv);
        final float additionalTranslation = dp(40) * (1f - bv);
        final float fabScale = visibilityScale * (1f + 0.06f * clamp01(pressProgress));
        fabView.setAlpha(bv);
        fabView.setScaleX(fabScale);
        fabView.setScaleY(fabScale);
        fabView.setPivotX(fabView.getWidth() / 2f);
        fabView.setPivotY(fabView.getHeight() / 2f);
        fabView.setTranslationY(additionalTranslation);
        if (bv <= 0f) {
            fabView.setVisibility(GONE);
        } else {
            fabView.setVisibility(VISIBLE);
        }

        for (int i = 0; i < ITEM_COUNT; i++) {
            MenuItemView item = itemViews[i];
            final float raw = itemProgress[i];
            final float p = clamp01(raw);
            final float alpha = p * bv;
            if (alpha <= 0.001f) {
                item.setVisibility(GONE);
                item.setAlpha(0f);
                item.setScaleX(1f);
                item.setScaleY(1f);
                item.setTranslationY(0f);
            } else {
                item.setVisibility(VISIBLE);
                item.setAlpha(alpha);
                item.setScaleX(Math.max(0f, p));
                item.setScaleY(Math.max(0f, p));
                final float travel = dp(FAB_TOP_DP - ITEM_TOP_DP[i]);
                item.setTranslationY((1f - raw) * travel + additionalTranslation);
            }
            item.setTintColor(i == activeItem ? pressedTintColor : tintColor, i == activeItem ? 1f : 0f);
        }
        updateGlassReservedBounds();
    }

    private void updateGlassReservedBounds() {
        final int menuWidth = getWidth();
        if (menuWidth <= 0) {
            return;
        }
        final int menuHeight = dp(CONTAINER_HEIGHT_DP);
        final int verticalOver = dp(40);
        updateGlassReservedBounds(fabView.surface, fabView, menuWidth, menuHeight, verticalOver);
        for (int i = 0; i < ITEM_COUNT; i++) {
            MenuItemView item = itemViews[i];
            updateGlassReservedBounds(item.surface, item, menuWidth, menuHeight, verticalOver);
        }
    }

    private void updateGlassReservedBounds(GlassSurfaceView surface, View container,
                                           int menuWidth, int menuHeight, int verticalOver) {
        final float x = container.getX();
        final float y = container.getY();
        surface.setGlassReservedBounds(
                Math.round(-x),
                Math.round(-verticalOver - y),
                Math.round(menuWidth - x),
                Math.round(menuHeight + verticalOver - y));
    }

    private void updateIconState() {
        if (fabView == null) {
            return;
        }
        final float pf = clamp01(progressVisibleFactor);
        final float iconAlpha = (1f - pf) * (iconVisible ? 1f : 0f);
        final float iconScale = lerp(0.4f, 1f, iconAlpha);

        fabView.progressView.setAlpha(pf);
        fabView.progressView.setScaleX(lerp(0.4f, 1f, pf));
        fabView.progressView.setScaleY(lerp(0.4f, 1f, pf));
        fabView.progressView.setVisibility(pf > 0f ? VISIBLE : GONE);

        fabView.iconView.setAlpha(iconAlpha);
        fabView.iconView.setScaleX(iconScale);
        fabView.iconView.setScaleY(iconScale);
        fabView.iconView.setVisibility(iconAlpha > 0f ? VISIBLE : GONE);
    }

    private void updateButtonAccessibility() {
        if (fabView == null) {
            return;
        }
        fabView.setContentDescription(buttonDescription);
        if (directClickMode) {
            ViewCompat.setStateDescription(fabView, null);
        } else {
            ViewCompat.setStateDescription(fabView, LocaleController.getString(
                    expanded ? R.string.AccDescrExpanded : R.string.AccDescrCollapsed));
        }
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int desiredWidth = dp(FAB_SIZE_DP);
        for (int i = 0; i < ITEM_COUNT; i++) {
            desiredWidth = Math.max(desiredWidth, itemViews[i].getDesiredWidth());
        }
        final int width = resolveSizeAndState(desiredWidth, widthMeasureSpec, 0);
        final int height = resolveSizeAndState(dp(CONTAINER_HEIGHT_DP), heightMeasureSpec, 0);

        final int itemHeight = dp(ITEM_HEIGHT_DP);
        for (int i = 0; i < ITEM_COUNT; i++) {
            int itemWidth = Math.max(dp(ITEM_HEIGHT_DP),
                    Math.min(itemViews[i].getDesiredWidth(), width));
            itemViews[i].measure(
                    MeasureSpec.makeMeasureSpec(itemWidth, MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec(itemHeight, MeasureSpec.EXACTLY));
        }
        final int fabSize = dp(FAB_SIZE_DP);
        fabView.measure(
                MeasureSpec.makeMeasureSpec(fabSize, MeasureSpec.EXACTLY),
                MeasureSpec.makeMeasureSpec(fabSize, MeasureSpec.EXACTLY));
        setMeasuredDimension(width, height);
    }

    @Override
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        final int width = right - left;
        final int fabSize = dp(FAB_SIZE_DP);
        final int fabTop = dp(FAB_TOP_DP);
        final int fabLeft = rtl ? 0 : width - fabSize;
        fabView.layout(fabLeft, fabTop, fabLeft + fabSize, fabTop + fabSize);
        fabView.setPivotX(fabSize / 2f);
        fabView.setPivotY(fabSize / 2f);

        final int itemHeight = dp(ITEM_HEIGHT_DP);
        for (int i = 0; i < ITEM_COUNT; i++) {
            MenuItemView item = itemViews[i];
            final int itemWidth = item.getMeasuredWidth();
            final int itemLeft = rtl ? 0 : width - itemWidth;
            final int itemTop = dp(ITEM_TOP_DP[i]);
            item.layout(itemLeft, itemTop, itemLeft + itemWidth, itemTop + itemHeight);
            item.setPivotX(rtl ? 0f : itemWidth);
            item.setPivotY(itemHeight / 2f);
        }
        applyTransforms();
    }

    private boolean isTouchable() {
        return !destroyed && buttonVisible && buttonVisibleFactor > 0f;
    }

    @Override
    public boolean onInterceptTouchEvent(MotionEvent ev) {
        if (!isTouchable()) {
            return false;
        }
        if (ev.getActionMasked() == MotionEvent.ACTION_DOWN) {
            float x = ev.getX();
            float y = ev.getY();
            if (isPointInView(fabView, x, y)) {
                return true;
            }
            return expanded && findItemAt(x, y) >= 0;
        }
        return false;
    }

    @Override
    public boolean onTouchEvent(MotionEvent ev) {
        if (!isTouchable()) {
            return false;
        }
        final float x = ev.getX();
        final float y = ev.getY();
        switch (ev.getActionMasked()) {
            case MotionEvent.ACTION_DOWN: {
                fabTouch = isPointInView(fabView, x, y);
                activeItem = expanded ? findItemAt(x, y) : -1;
                if (fabTouch) {
                    animatePress(1f);
                } else if (activeItem >= 0) {
                    applyTransforms();
                }
                return fabTouch || activeItem >= 0;
            }
            case MotionEvent.ACTION_MOVE: {
                if (!fabTouch && activeItem < 0) {
                    return false;
                }
                int hit = expanded ? findItemAt(x, y) : -1;
                if (hit != activeItem) {
                    activeItem = hit;
                    if (hit >= 0) {
                        fabView.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                    }
                    applyTransforms();
                }
                return true;
            }
            case MotionEvent.ACTION_UP: {
                if (activeItem >= 0) {
                    int index = activeItem;
                    resetTouchState();
                    selectItem(index);
                } else if (fabTouch) {
                    boolean onFab = isPointInView(fabView, x, y);
                    resetTouchState();
                    if (onFab) {
                        handleFabClick();
                    }
                } else {
                    resetTouchState();
                }
                return true;
            }
            case MotionEvent.ACTION_CANCEL: {
                resetTouchState();
                return true;
            }
            default:
                return true;
        }
    }

    private void resetTouchState() {
        fabTouch = false;
        boolean hadActive = activeItem >= 0;
        activeItem = -1;
        animatePress(0f);
        if (hadActive) {
            applyTransforms();
        }
    }

    private void animatePress(float target) {
        final float from = pressProgress;
        if (pressAnimator != null) {
            pressAnimator.cancel();
            pressAnimator = null;
        }
        if (!animationsEnabled()) {
            pressProgress = target;
            applyTransforms();
            return;
        }
        pressAnimator = ValueAnimator.ofFloat(from, target);
        pressAnimator.setDuration(140);
        pressAnimator.setInterpolator(CubicBezierInterpolator.EASE_OUT);
        pressAnimator.addUpdateListener(animation -> {
            pressProgress = (float) animation.getAnimatedValue();
            applyTransforms();
        });
        pressAnimator.start();
    }

    private boolean isPointInView(View view, float x, float y) {
        if (view == null || view.getVisibility() != VISIBLE || view.getAlpha() <= 0f) {
            return false;
        }
        float pivotX = view == fabView ? view.getWidth() / 2f : view.getPivotX();
        float pivotY = view == fabView ? view.getHeight() / 2f : view.getPivotY();
        float left = view.getLeft() + view.getTranslationX() + pivotX * (1f - view.getScaleX());
        float top = view.getTop() + view.getTranslationY() + pivotY * (1f - view.getScaleY());
        float right = left + view.getWidth() * view.getScaleX();
        float bottom = top + view.getHeight() * view.getScaleY();
        return x >= left && x <= right && y >= top && y <= bottom;
    }

    private int findItemAt(float x, float y) {
        if (!expanded) {
            return -1;
        }
        for (int i = ITEM_COUNT - 1; i >= 0; i--) {
            MenuItemView item = itemViews[i];
            if (itemProgress[i] < 0.25f) {
                continue;
            }
            if (isPointInView(item, x, y)) {
                return i;
            }
        }
        return -1;
    }

    private static float clamp01(float value) {
        return value < 0f ? 0f : (value > 1f ? 1f : value);
    }

    private static float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }

    private static int dp(float value) {
        return AndroidUtilities.dp(value);
    }

    private final class GlassSurfaceView extends View {
        private final @Nullable BlurredBackgroundDrawable glassBackground;
        private final Drawable background;
        private final BlurredBackgroundProvider colorProvider;
        private int surfaceTintColor;
        private float surfacePressedFactor;

        GlassSurfaceView(Context context) {
            super(context);
            surfaceTintColor = tintColor;
            colorProvider = new BlurredBackgroundProviderBuilder(resourcesProvider)
                    .setBackgroundColor((r, isDark) -> Theme.multAlpha(
                            surfaceTintColor,
                            lerp(0.75f, 0.85f, surfacePressedFactor)))
                    .setStrokeColorTop(0x11000000, 0x06FFFFFF)
                    .setStrokeColorBottom(0x20000000, 0x11FFFFFF)
                    .setShadowColor(0x20000000, 0x04FFFFFF)
                    .setShadowLayer(AndroidUtilities.dpf2(2.667f), 0f, AndroidUtilities.dpf2(0.85f))
                    .setStrokeWidth(AndroidUtilities.dpf2(0.4f), AndroidUtilities.dpf2(0.4f))
                    .setShadowAlwaysVisible()
                    .build();
            if (glassFactory != null) {
                glassBackground = glassFactory.create(this, colorProvider);
                glassBackground.setRadius(dp(CORNER_RADIUS_DP));
                background = glassBackground;
            } else {
                glassBackground = null;
                GradientDrawable gradient = new GradientDrawable();
                gradient.setShape(GradientDrawable.RECTANGLE);
                gradient.setCornerRadius(dp(CORNER_RADIUS_DP));
                gradient.setColor(surfaceTintColor);
                background = gradient;
            }
            setBackground(background);
            setClipToOutline(true);
            setOutlineProvider(ViewOutlineProvider.BACKGROUND);
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        }

        void setGlassReservedBounds(int left, int top, int right, int bottom) {
            if (glassBackground != null) {
                glassBackground.setReservedBounds(left, top, right, bottom);
            }
        }

        void setTintColor(int color, float pressedFactor) {
            final float factor = clamp01(pressedFactor);
            if (surfaceTintColor != color || surfacePressedFactor != factor) {
                surfaceTintColor = color;
                surfacePressedFactor = factor;
                if (glassBackground != null) {
                    glassBackground.updateColors();
                } else if (background instanceof GradientDrawable) {
                    ((GradientDrawable) background).setColor(color);
                }
                invalidate();
            }
        }

        void unregisterGlassBackground() {
            if (glassEngine != null && glassBackground != null) {
                glassEngine.unregisterDrawable(glassBackground);
            }
        }
    }

    private final class MenuItemView extends FrameLayout {
        final GlassSurfaceView surface;
        final ImageView iconView;
        final TextView titleView;
        private int boundIcon;
        private String boundTitle;

        MenuItemView(Context context) {
            super(context);
            surface = new GlassSurfaceView(context);
            addView(surface);
            iconView = new ImageView(context);
            iconView.setScaleType(ImageView.ScaleType.CENTER);
            addView(iconView);
            titleView = new TextView(context);
            titleView.setSingleLine(true);
            titleView.setEllipsize(TextUtils.TruncateAt.END);
            titleView.setMaxLines(1);
            titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
            titleView.setTypeface(AndroidUtilities.getTypeface(AndroidUtilities.TYPEFACE_ROBOTO_MEDIUM));
            titleView.setGravity(Gravity.CENTER_VERTICAL);
            addView(titleView);
            setClickable(true);
            setFocusable(true);
            setClipChildren(false);
        }

        void bind(int iconRes, @Nullable String title) {
            boundIcon = iconRes;
            boundTitle = title;
            if (iconRes != 0) {
                iconView.setImageResource(iconRes);
            } else {
                iconView.setImageDrawable(null);
            }
            titleView.setText(title == null ? "" : title);
            setContentDescription(title == null ? null : title);
            iconView.setVisibility(iconRes != 0 ? VISIBLE : INVISIBLE);
            titleView.setVisibility(title == null || title.isEmpty() ? GONE : VISIBLE);
        }

        void updateColors(int color) {
            iconView.setColorFilter(color, PorterDuff.Mode.SRC_IN);
            titleView.setTextColor(color);
        }

        void setTintColor(int color, float pressedFactor) {
            surface.setTintColor(color, pressedFactor);
        }

        int getDesiredWidth() {
            final int iconSize = dp(ICON_SIZE_DP);
            final int padding = dp(ITEM_PADDING_DP) * 2;
            final int gap = dp(ICON_LABEL_GAP_DP);
            int textWidth = 0;
            if (!TextUtils.isEmpty(boundTitle)) {
                textWidth = (int) Math.ceil(titleView.getPaint().measureText(boundTitle));
            }
            int width = padding + iconSize + (textWidth > 0 ? gap + textWidth : 0);
            return Math.max(dp(ITEM_HEIGHT_DP), width);
        }

        @Override
        protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            final int width = MeasureSpec.getSize(widthMeasureSpec);
            final int height = MeasureSpec.getSize(heightMeasureSpec);
            surface.measure(
                    MeasureSpec.makeMeasureSpec(width, MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec(height, MeasureSpec.EXACTLY));
            final int iconSize = dp(ICON_SIZE_DP);
            iconView.measure(
                    MeasureSpec.makeMeasureSpec(iconSize, MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec(iconSize, MeasureSpec.EXACTLY));
            final int maxTextWidth = Math.max(0,
                    width - dp(ITEM_PADDING_DP) * 2 - iconSize - dp(ICON_LABEL_GAP_DP));
            titleView.measure(
                    MeasureSpec.makeMeasureSpec(maxTextWidth, MeasureSpec.AT_MOST),
                    MeasureSpec.makeMeasureSpec(height, MeasureSpec.AT_MOST));
            setMeasuredDimension(width, height);
        }

        @Override
        protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
            final int width = right - left;
            final int height = bottom - top;
            surface.layout(0, 0, width, height);

            final int padding = dp(ITEM_PADDING_DP);
            final int iconSize = dp(ICON_SIZE_DP);
            final int gap = dp(ICON_LABEL_GAP_DP);
            final int iconTop = (height - iconSize) / 2;
            final int textWidth = titleView.getMeasuredWidth();
            final int textHeight = titleView.getMeasuredHeight();
            final int textTop = (height - textHeight) / 2;

            if (rtl) {
                final int iconLeft = width - padding - iconSize;
                iconView.layout(iconLeft, iconTop, iconLeft + iconSize, iconTop + iconSize);
                final int textLeft = iconLeft - gap - textWidth;
                titleView.layout(textLeft, textTop, textLeft + textWidth, textTop + textHeight);
            } else {
                final int iconLeft = padding;
                iconView.layout(iconLeft, iconTop, iconLeft + iconSize, iconTop + iconSize);
                final int textLeft = iconLeft + iconSize + gap;
                titleView.layout(textLeft, textTop, textLeft + textWidth, textTop + textHeight);
            }
        }
    }

    private final class FabContainer extends FrameLayout {
        final GlassSurfaceView surface;
        final RLottieImageView iconView;
        final RadialProgressView progressView;

        FabContainer(Context context) {
            super(context);
            surface = new GlassSurfaceView(context);
            addView(surface, new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.MATCH_PARENT));

            iconView = new RLottieImageView(context);
            iconView.setScaleType(ImageView.ScaleType.CENTER);
            addView(iconView, new FrameLayout.LayoutParams(
                    dp(ICON_SIZE_DP), dp(ICON_SIZE_DP), Gravity.CENTER));

            progressView = new RadialProgressView(context, resourcesProvider);
            progressView.setSize(dp(18));
            progressView.setStrokeWidth(2);
            addView(progressView, new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.MATCH_PARENT));

            setClickable(true);
            setFocusable(true);
        }
    }
}
