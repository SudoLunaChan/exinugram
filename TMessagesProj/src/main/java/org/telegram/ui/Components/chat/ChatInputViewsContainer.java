package org.telegram.ui.Components.chat;

import static org.telegram.messenger.AndroidUtilities.dp;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.os.Build;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.RoundedCorner;
import android.view.View;
import android.view.WindowInsets;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;

import com.exteragram.messenger.exinu.glass.ExInuLiquidPressEffect;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.Utilities;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.LayoutHelper;
import org.telegram.ui.Components.blur3.BlurredBackgroundWithFadeDrawable;
import org.telegram.ui.Components.blur3.drawable.BlurredBackgroundDrawable;
import org.telegram.ui.Components.inset.InAppKeyboardInsetView;
import org.telegram.ui.Components.inset.WindowInsetsProvider;

public class ChatInputViewsContainer extends FrameLayout implements Theme.Colorable {
    public static final int INPUT_BUBBLE_RADIUS = 24;
    public static final int INPUT_KEYBOARD_RADIUS = 20;

    public static final int INPUT_BUBBLE_BOTTOM = 9;

    private WindowInsetsProvider windowInsetsProvider;

    private final View fadeView;
    private final FrameLayout inputIslandBubbleContainer;
    private final FrameLayout inAppKeyboardBubbleContainer;

    public ChatInputViewsContainer(@NonNull Context context) {
        super(context);

        inputIslandBubbleContainer = new FrameLayout(context);
        addView(inputIslandBubbleContainer,
            LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, Gravity.BOTTOM));

        inAppKeyboardBubbleContainer = new FrameLayout(context) {
            @Override
            public void addView(View child, int width, int height) {
                super.addView(child, width, height);
                checkViewsPositions();
            }
        };
        addView(inAppKeyboardBubbleContainer,
            LayoutHelper.createFrame(LayoutHelper.MATCH_PARENT, LayoutHelper.WRAP_CONTENT, Gravity.BOTTOM));

        fadeView = new View(context) {
            @Override
            protected void dispatchDraw(@NonNull Canvas canvas) {
                if (backgroundWithFadeDrawable != null) {
                    backgroundWithFadeDrawable.draw(canvas);
                }
                super.dispatchDraw(canvas);
            }
        };
    }

    public View getFadeView() {
        return fadeView;
    }

    public void setWindowInsetsProvider(WindowInsetsProvider windowInsetsProvider) {
        this.windowInsetsProvider = windowInsetsProvider;
    }



    public boolean drawInputBackground = true;
    public BlurredBackgroundDrawable blurredBackgroundDrawable;
    private BlurredBackgroundDrawable underKeyboardBackgroundDrawable;
    public void setInputIslandBubbleDrawable(BlurredBackgroundDrawable drawable) {
        blurredBackgroundDrawable = drawable;
        blurredBackgroundDrawable.setPadding(dp(7));
        blurredBackgroundDrawable.setRadius(dp(INPUT_BUBBLE_RADIUS));
    }

    public void setUnderKeyboardBackgroundDrawable(BlurredBackgroundDrawable drawable) {
        underKeyboardBackgroundDrawable = drawable;
        underKeyboardBackgroundDrawable.enableInAppKeyboardOptimization();
        underKeyboardBackgroundDrawable.setRadius(dp(INPUT_KEYBOARD_RADIUS), dp(INPUT_KEYBOARD_RADIUS), 0, 0);
        underKeyboardBackgroundDrawable.setThickness(dp(32));
        underKeyboardBackgroundDrawable.setIntensity(0.4f);
    }

    /** also called on every theme update (Theme.Colorable) */
    @Override
    public void updateColors() {
        if (blurredBackgroundDrawable != null) {
            blurredBackgroundDrawable.updateColors();
        }
        if (underKeyboardBackgroundDrawable != null) {
            underKeyboardBackgroundDrawable.updateColors();
        }
        for (BlurredBackgroundDrawable drawable : exinuSegmentDrawables) {
            if (drawable != null) {
                drawable.updateColors();
            }
        }
        invalidate();
    }

    /* ExInu: split input glass pieces (menu, attach, field, send) */

    /**
     * Provides the visible bounds of the composer's pieces as [left, right] pairs in this view's
     * coordinates. A negative left skips that piece. Returning false draws the single island.
     */
    public interface ExInuSegmentsProvider {
        boolean getSegments(float[] out);

        /** The liquid press effect of a piece, or null. */
        default ExInuLiquidPressEffect getPress(int segment) {
            return null;
        }
    }

    public static final int EXINU_SEGMENT_MENU = 0, EXINU_SEGMENT_ATTACH = 1, EXINU_SEGMENT_FIELD = 2, EXINU_SEGMENT_SEND = 3;
    public static final int EXINU_SEGMENT_COUNT = 4;
    /** After the pairs: the height of the attach piece when it also carries the AI button. */
    public static final int EXINU_SEGMENT_ATTACH_HEIGHT = EXINU_SEGMENT_COUNT * 2;
    public static final int EXINU_SEGMENT_VALUES = EXINU_SEGMENT_COUNT * 2 + 1;

    private ExInuSegmentsProvider exinuSegmentsProvider;
    private Utilities.Callback0Return<BlurredBackgroundDrawable> exinuSegmentFactory;
    private final BlurredBackgroundDrawable[] exinuSegmentDrawables = new BlurredBackgroundDrawable[EXINU_SEGMENT_COUNT];
    private final float[] exinuSegments = new float[EXINU_SEGMENT_VALUES];
    private final RectF exinuMovedRect = new RectF();
    private int exinuSegmentsAlpha = 255;

    public void setExInuSegments(Utilities.Callback0Return<BlurredBackgroundDrawable> factory, ExInuSegmentsProvider provider) {
        exinuSegmentFactory = factory;
        exinuSegmentsProvider = provider;
        invalidate();
    }

    private BlurredBackgroundDrawable exinuSegmentDrawable(int index) {
        BlurredBackgroundDrawable drawable = exinuSegmentDrawables[index];
        if (drawable == null && exinuSegmentFactory != null) {
            drawable = exinuSegmentDrawables[index] = exinuSegmentFactory.run();
            if (drawable != null) {
                drawable.setPadding(dp(7));
                drawable.setRadius(dp(INPUT_BUBBLE_RADIUS));
            }
        }
        return drawable;
    }

    /** Draws the pieces around the island bounds; false when the split is inactive. */
    private boolean drawExInuSegments(Canvas canvas, Rect island) {
        if (exinuSegmentsProvider == null || inputBubbleOffsetLeft != 0 || inputBubbleOffsetRight != 0
                || !exinuSegmentsProvider.getSegments(exinuSegments)) {
            return false;
        }
        final int pad = dp(7);
        final int buttonTop = Math.max(island.top, island.bottom - dp(INPUT_BUBBLE_RADIUS * 2) - pad * 2);
        for (int i = 0; i < EXINU_SEGMENT_COUNT; i++) {
            final float left = exinuSegments[i * 2], right = exinuSegments[i * 2 + 1];
            if (left < 0 || right - left < dp(8)) {
                continue;
            }
            final BlurredBackgroundDrawable drawable = exinuSegmentDrawable(i);
            if (drawable == null) {
                return false;
            }
            int top = i == EXINU_SEGMENT_FIELD ? island.top : buttonTop;
            int bottom = island.bottom;
            if (i == EXINU_SEGMENT_ATTACH && exinuSegments[EXINU_SEGMENT_ATTACH_HEIGHT] > dp(INPUT_BUBBLE_RADIUS * 2)) {
                top = Math.max(island.top, island.bottom - Math.round(exinuSegments[EXINU_SEGMENT_ATTACH_HEIGHT]) - pad * 2);
            } else if (i == EXINU_SEGMENT_ATTACH || i == EXINU_SEGMENT_SEND) {
                final int inset = Math.max(0, Math.round((bottom - top - pad * 2 - (right - left)) / 2f));
                top += inset;
                bottom -= inset;
            }
            drawable.setAlpha(exinuSegmentsAlpha);
            final ExInuLiquidPressEffect press = exinuSegmentsProvider.getPress(i);
            if (press == null || !press.isActive()) {
                drawable.setRadius(dp(INPUT_BUBBLE_RADIUS));
                drawable.setBounds(Math.round(left) - pad, top, Math.round(right) + pad, bottom);
                drawable.draw(canvas);
                continue;
            }
            final float visibleTop = top + pad, visibleBottom = bottom - pad;
            press.mapRect(left, visibleTop, right, visibleBottom, exinuMovedRect);
            drawable.setRadius(dp(INPUT_BUBBLE_RADIUS) * ExInuLiquidPressEffect.radiusScale(right - left, visibleBottom - visibleTop, exinuMovedRect));
            drawable.setBounds(
                Math.round(exinuMovedRect.left) - pad, Math.round(exinuMovedRect.top) - pad,
                Math.round(exinuMovedRect.right) + pad, Math.round(exinuMovedRect.bottom) + pad);
            drawable.draw(canvas);
            canvas.save();
            canvas.translate(exinuMovedRect.left, exinuMovedRect.top);
            press.drawGlow(canvas, exinuMovedRect.width(), exinuMovedRect.height(),
                Math.min(Math.min(exinuMovedRect.width(), exinuMovedRect.height()) / 2f,
                    dp(INPUT_BUBBLE_RADIUS) * ExInuLiquidPressEffect.radiusScale(right - left, visibleBottom - visibleTop, exinuMovedRect)));
            canvas.restore();
        }
        return true;
    }


    @NonNull
    public FrameLayout getInputIslandBubbleContainer() {
        return inputIslandBubbleContainer;
    }

    @NonNull
    public FrameLayout getInAppKeyboardBubbleContainer() {
        return inAppKeyboardBubbleContainer;
    }

    @Override
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        super.onLayout(changed, left, top, right, bottom);
        checkViewsPositions();
        checkInAppKeyboardChild();
    }



    private void checkInAppKeyboardViewHeight() {
        LayoutParams lp = (LayoutParams) inAppKeyboardBubbleContainer.getLayoutParams();

        final int oldHeight = lp.height;
        final int newHeight = windowInsetsProvider.getInAppKeyboardRecommendedViewHeight();

        if (oldHeight != newHeight) {
            lp.height = newHeight;
            requestLayout();
        }
    }

    private final Path underKeyboardPath = new Path();

    private int currentBlurredHeight;
    private void checkBlurredHeight(boolean force) {
        checkViewsPositions();

        final int blurredHeight = inputBubbleHeightRound + dp(INPUT_BUBBLE_BOTTOM) + Math.round(maxBottomInset);
        if (currentBlurredHeight != blurredHeight || force) {
            currentBlurredHeight = blurredHeight;

            final int r = dp(INPUT_KEYBOARD_RADIUS);
            tmpRectF.set(0, getMeasuredHeight() - imeBottomInset, getMeasuredWidth(), getMeasuredHeight());
            underKeyboardPath.rewind();
            underKeyboardPath.addRoundRect(tmpRectF, new float[] {r, r, r, r, 0, 0, 0, 0}, Path.Direction.CW);
            underKeyboardPath.close();
            invalidate();
        }
    }

    private float maxBottomInset;
    private float imeBottomInset;
    private boolean needDrawInAppKeyboard;

    public void checkInsets() {
        maxBottomInset = windowInsetsProvider.getAnimatedMaxBottomInset();
        imeBottomInset = windowInsetsProvider.getAnimatedImeBottomInset();

        needDrawInAppKeyboard = windowInsetsProvider.inAppViewIsVisible();

        if ((inAppKeyboardBubbleContainer.getVisibility() == VISIBLE) != needDrawInAppKeyboard) {
            inAppKeyboardBubbleContainer.setVisibility(needDrawInAppKeyboard ? VISIBLE : GONE);
            if (needDrawInAppKeyboard && AndroidUtilities.isInMultiwindow) {
                post(() -> {
                    if (isAttachedToWindow()) {
                        requestLayout();
                    }
                });
            }
        }

        checkInAppKeyboardViewHeight();
        checkBlurredHeight(false);
        checkInAppKeyboardChild();

        if (underKeyboardBackgroundDrawable != null) {
            int leftBottomRadius = 0;
            int rightBottomRadius = 0;
            if (Build.VERSION.SDK_INT >= 31) {
                final WindowInsets insets = getRootWindowInsets();
                if (insets != null) {
                    final RoundedCorner bottomLeft = insets.getRoundedCorner(RoundedCorner.POSITION_BOTTOM_LEFT);
                    final RoundedCorner bottomRight = insets.getRoundedCorner(RoundedCorner.POSITION_BOTTOM_RIGHT);
                    leftBottomRadius = bottomLeft == null ? 0 : bottomLeft.getRadius();
                    rightBottomRadius = bottomRight == null ? 0 : bottomRight.getRadius();
                }
            }
            underKeyboardBackgroundDrawable.setRadius(dp(INPUT_KEYBOARD_RADIUS), dp(INPUT_KEYBOARD_RADIUS), rightBottomRadius, leftBottomRadius, true);
        }
    }

    private void checkViewsPositions() {
        inputIslandBubbleContainer.setTranslationY(-maxBottomInset - dp(INPUT_BUBBLE_BOTTOM));
        inAppKeyboardBubbleContainer.setTranslationY(inAppKeyboardBubbleContainer.getMeasuredHeight() - imeBottomInset);
    }


    private void checkInAppKeyboardChild() {
        final int navbarHeight = windowInsetsProvider.getCurrentNavigationBarInset();
        final float keyboardHeight = windowInsetsProvider.getAnimatedImeBottomInset();

        for (int a = 0, N = inAppKeyboardBubbleContainer.getChildCount(); a < N; a++) {
            final View child = inAppKeyboardBubbleContainer.getChildAt(a);
            if (child instanceof InAppKeyboardInsetView) {
                InAppKeyboardInsetView insetView = (InAppKeyboardInsetView) child;
                insetView.applyNavigationBarHeight(navbarHeight);
                insetView.applyInAppKeyboardAnimatedHeight(keyboardHeight);
            }
        }
    }



    /* */

    private float inputBubbleOffsetLeft;
    private float inputBubbleOffsetRight;

    private float inputBubbleHeight;
    private int inputBubbleHeightRound;
    public void setInputBubbleHeight(float height) {
        inputBubbleHeight = height;
        inputBubbleHeightRound = Math.round(inputBubbleHeight);
        checkBlurredHeight(false);
    }

    public void setInputBubbleOffsets(float left, float right) {
        inputBubbleOffsetLeft = left;
        inputBubbleOffsetRight = right;
        invalidate();
    }

    public float getInputBubbleHeight() {
        return inputBubbleHeight;
    }

    public float getInputBubbleTop() {
        return getInputBubbleBottom() - getInputBubbleHeight();
    }

    public float getInputBubbleBottom() {
        return getMeasuredHeight() - maxBottomInset - dp(INPUT_BUBBLE_BOTTOM);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
        checkBlurredHeight(true);
        checkDrawableBounds();
        checkViewsPositions();
        checkInAppKeyboardChild();
    }

    /* Render */

    private final Rect tmpRect = new Rect();
    private final RectF tmpRectF = new RectF();

    @Override
    protected void dispatchDraw(@NonNull Canvas canvas) {
        if (underKeyboardBackgroundDrawable != null) underKeyboardBackgroundDrawable.setBounds(
            0,
            getMeasuredHeight() - (int) imeBottomInset,
            getMeasuredWidth(),
            Math.max(getMeasuredHeight(), getMeasuredHeight() - (int) imeBottomInset + dp(INPUT_KEYBOARD_RADIUS * 2))
        );

        final int blurTop = getMeasuredHeight() - currentBlurredHeight;

        tmpRect.set(
            Math.round(inputBubbleOffsetLeft),
            0,
            getMeasuredWidth() - Math.round(inputBubbleOffsetRight),
            inputBubbleHeightRound
        );
        tmpRect.inset(0, -dp(7));
        tmpRect.offset(0, blurTop + (int) bubbleInputTranlationY);

        blurredBackgroundDrawable.setBounds(tmpRect);
        if (drawInputBackground) {
            if (!drawExInuSegments(canvas, tmpRect)) {
                blurredBackgroundDrawable.draw(canvas);
            }
        }

        if (needDrawInAppKeyboard) {
            underKeyboardBackgroundDrawable.draw(canvas);
        }

        super.dispatchDraw(canvas);
    }

    @Override
    protected boolean drawChild(@NonNull Canvas canvas, View child, long drawingTime) {
        final boolean needClip = child == inAppKeyboardBubbleContainer;
        if (needClip) {
            canvas.save();
            canvas.clipPath(underKeyboardBackgroundDrawable.getPath());
        }

        final boolean result = super.drawChild(canvas, child, drawingTime);
        if (needClip) {
            canvas.restore();
        }

        return result;
    }





    private BlurredBackgroundWithFadeDrawable backgroundWithFadeDrawable;

    public void setBackgroundWithFadeDrawable(BlurredBackgroundWithFadeDrawable backgroundWithFadeDrawable) {
        this.backgroundWithFadeDrawable = backgroundWithFadeDrawable;
    }

    private float blurredBottomHeight;
    public void setBlurredBottomHeight(float height) {
        if (blurredBottomHeight != height) {
            blurredBottomHeight = height;
            checkDrawableBounds();
        }
    }

    private float bubbleInputTranlationY;
    public void setInputBubbleTranslationY(float translationY) {
        this.bubbleInputTranlationY = translationY;
        invalidate();
    }

    public void setInputBubbleAlpha(int alpha) {
        exinuSegmentsAlpha = alpha;
        if (blurredBackgroundDrawable != null) {
            blurredBackgroundDrawable.setAlpha(alpha);
        }
    }

    private void checkDrawableBounds() {
        if (backgroundWithFadeDrawable == null) {
            return;
        }

        final int oldBound = backgroundWithFadeDrawable.getBounds().top;
        final int newBound = getMeasuredHeight() - Math.round(blurredBottomHeight);

        if (oldBound != newBound) {
            backgroundWithFadeDrawable.setBounds(0, newBound, getMeasuredWidth(), getMeasuredHeight());
            fadeView.invalidate(0, Math.max(0, Math.min(oldBound, newBound)), getMeasuredWidth(), getMeasuredHeight());
            invalidate(0, Math.max(0, Math.min(oldBound, newBound)), getMeasuredWidth(), getMeasuredHeight());
        }
    }


    private boolean captured;

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        final int action = event.getAction();

        if (action == MotionEvent.ACTION_DOWN) {
            final int x = (int) event.getX();
            final int y = (int) event.getY();

            captured = blurredBackgroundDrawable != null && blurredBackgroundDrawable.getAlpha() == 255 && blurredBackgroundDrawable.getBounds().contains(x, y)
                || underKeyboardBackgroundDrawable != null && underKeyboardBackgroundDrawable.getBounds().contains(x, y);

        }
        if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
            captured = false;
        }

        return captured;
    }
}
