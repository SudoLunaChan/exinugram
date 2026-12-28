package org.telegram.ui.ActionBar;

import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LightingColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.PorterDuffXfermode;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.NinePatchDrawable;

import androidx.core.graphics.ColorUtils;

import com.exteragram.messenger.exinu.ExInuConfig;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.SharedConfig;
import org.telegram.ui.Components.MotionBackgroundDrawable;
import org.telegram.ui.Components.blur3.utils.NinePatchBuilder;

import java.nio.ByteBuffer;
import java.util.Arrays;

public class MessageDrawable extends Drawable {

    private Shader gradientShader;
    private int currentBackgroundHeight;
    public Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private Paint selectedPaint;
    private int currentColor;
    private int colorAlpha = 255;
    private int currentGradientColor1;
    private int currentGradientColor2;
    private int currentGradientColor3;
    private boolean currentAnimateGradient;

    private RectF rect = new RectF();
    private Matrix matrix = new Matrix();
    private int currentType;
    public boolean isSelected;
    private Path path;

    public Path getPath() {
        return path;
    }

    private Rect backupRect = new Rect();

    private Theme.ResourcesProvider resourcesProvider;
    private final boolean isOut;

    private int topY;
    private boolean isTopNear;
    private boolean isBottomNear;
    private boolean botButtonsBottom;
    public boolean themePreview;

    public static MotionBackgroundDrawable[] motionBackground = new MotionBackgroundDrawable[3];

    public Integer overrideColor = null;
    public boolean shadow = true;
    public boolean previewIosTail;
    private boolean previewDrawable;
    private int[] currentShadowDrawableRadius = new int[]{-1, -1, -1, -1};
    private Bitmap[] shadowDrawableBitmap = new Bitmap[4];
    private Drawable[] shadowDrawable = new Drawable[4];
    private int[] shadowDrawableColor = new int[]{0xffffffff, 0xffffffff, 0xffffffff, 0xffffffff};

    private int[][] currentBackgroundDrawableRadius = new int[][]{
            {-1, -1, -1, -1},
            {-1, -1, -1, -1},
            {-1, -1, -1, -1},
            {-1, -1, -1, -1}
    };
    private Drawable[][] backgroundDrawable = new Drawable[4][4];
    private int[][] backgroundDrawableColor = new int[][]{
            {0xffffffff, 0xffffffff, 0xffffffff, 0xffffffff},
            {0xffffffff, 0xffffffff, 0xffffffff, 0xffffffff},
            {0xffffffff, 0xffffffff, 0xffffffff, 0xffffffff},
            {0xffffffff, 0xffffffff, 0xffffffff, 0xffffffff}
    };

    public static final int TYPE_TEXT = 0;
    public static final int TYPE_MEDIA = 1;
    public static final int TYPE_PREVIEW = 2;

    Drawable transitionDrawable;
    int transitionDrawableColor;
    private int alpha;
    private boolean drawFullBubble;

    public MessageDrawable crossfadeFromDrawable;
    public float crossfadeProgress;
    public boolean isCrossfadeBackground;
    public boolean lastDrawWithShadow;
    private Bitmap crosfadeFromBitmap;
    private Shader crosfadeFromBitmapShader;

    PathDrawParams pathDrawCacheParams;
    private int overrideRoundRadius;
    private float overrideRounding;
    private boolean forceRemoveMessageTail;
    public boolean forceInvalidatePath;

    public MessageDrawable(int type, boolean out, boolean selected) {
        this(type, out, selected, null);
    }

    public MessageDrawable(int type, boolean out, boolean selected, Theme.ResourcesProvider resourcesProvider) {
        super();
        this.resourcesProvider = resourcesProvider;
        isOut = out;
        currentType = type;
        isSelected = selected;
        path = new Path();
        selectedPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        alpha = 255;
    }

    // compact mode: incoming bubbles are not drawn, outgoing ones are a solid tint without gradient or shadow
    // the cached bubble bitmap is rendered through draw(), and must not be left empty by compact mode
    private boolean renderingBackgroundCache;

    private boolean isCompact() {
        return Theme.isCompactMode(resourcesProvider) && currentType != TYPE_PREVIEW && overrideColor == null && !previewDrawable;
    }

    public void setPreviewDrawable(boolean previewDrawable) {
        this.previewDrawable = previewDrawable;
    }

    private int getCompactOutColor() {
        int color = getColor(Theme.key_chat_compact_outBackground);
        if (isSelected) {
            color = ColorUtils.setAlphaComponent(color, Math.min(0xFF, Color.alpha(color) * 2));
        }
        return ColorUtils.compositeColors(color, getColor(Theme.key_chat_compact_background));
    }

    public boolean hasGradient() {
        return gradientShader != null && Theme.shouldDrawGradientIcons;
    }

    public void applyMatrixScale() {
        if (gradientShader instanceof BitmapShader) {
            if (isCrossfadeBackground && crosfadeFromBitmap != null) {
                int num = currentType == TYPE_PREVIEW ? 1 : 0;
                float scaleW = (crosfadeFromBitmap.getWidth() / (float) motionBackground[num].getBounds().width());
                float scaleH = (crosfadeFromBitmap.getHeight() / (float) motionBackground[num].getBounds().height());
                float scale = 1.0f / Math.min(scaleW, scaleH);
                matrix.postScale(scale, scale);
            } else {
                int num;
                if (themePreview) {
                    num = 2;
                } else {
                    num = currentType == TYPE_PREVIEW ? 1 : 0;
                }
                Bitmap bitmap = motionBackground[num].getBitmap();
                float scaleW = (bitmap.getWidth() / (float) motionBackground[num].getBounds().width());
                float scaleH = (bitmap.getHeight() / (float) motionBackground[num].getBounds().height());
                float scale = 1.0f / Math.min(scaleW, scaleH);
                matrix.postScale(scale, scale);
            }
        }
    }

    public Shader getGradientShader() {
        return gradientShader;
    }

    public Matrix getMatrix() {
        return matrix;
    }

    protected int getColor(int key) {
        if (currentType == TYPE_PREVIEW) {
            return Theme.getColor(key);
        }
        if (resourcesProvider != null) {
            return resourcesProvider.getColor(key);
        }
        return Theme.getColor(key);
    }

    protected int getCurrentColor(int key) {
        if (currentType == TYPE_PREVIEW) {
            return Theme.getColor(key);
        }
        return resourcesProvider != null ? resourcesProvider.getCurrentColor(key) : Theme.getCurrentColor(key);
    }

    public void setBotButtonsBottom(boolean botButtonsBottom) {
        this.botButtonsBottom = botButtonsBottom;
    }

    public void setTop(int top, int backgroundWidth, int backgroundHeight, boolean topNear, boolean bottomNear) {
        setTop(top, backgroundWidth, backgroundHeight, backgroundHeight, 0, 0, topNear, bottomNear);
    }

    public void setTop(int top, int backgroundWidth, int backgroundHeight, int heightOffset, int blurredViewTopOffset, int blurredViewBottomOffset, boolean topNear, boolean bottomNear) {
        if (crossfadeFromDrawable != null) {
            crossfadeFromDrawable.setTop(top, backgroundWidth, backgroundHeight, heightOffset, blurredViewTopOffset, blurredViewBottomOffset, topNear, bottomNear);
        }
        int color;
        int gradientColor1;
        int gradientColor2;
        int gradientColor3;
        boolean animatedGradient;
        if (overrideColor != null) {
            color = overrideColor;
            gradientColor1 = 0;
            gradientColor2 = 0;
            gradientColor3 = 0;
            animatedGradient = false;
        } else if (isOut && isCompact()) {
            color = getCompactOutColor();
            gradientColor1 = 0;
            gradientColor2 = 0;
            gradientColor3 = 0;
            animatedGradient = false;
        } else if (isOut) {
            color = getColor(isSelected ? Theme.key_chat_outBubbleSelected : Theme.key_chat_outBubble);
            gradientColor1 = getCurrentColor(Theme.key_chat_outBubbleGradient1);
            gradientColor2 = getCurrentColor(Theme.key_chat_outBubbleGradient2);
            gradientColor3 = getCurrentColor(Theme.key_chat_outBubbleGradient3);
            animatedGradient = getCurrentColor(Theme.key_chat_outBubbleGradientAnimated) != 0;
        } else {
            color = getColor(isSelected ? Theme.key_chat_inBubbleSelected : Theme.key_chat_inBubble);
            gradientColor1 = 0;
            gradientColor2 = 0;
            gradientColor3 = 0;
            animatedGradient = false;
        }
        if (gradientColor1 != 0) {
            color = getColor(Theme.key_chat_outBubble);
        }
        int num = 0;
        if (themePreview) {
            num = 2;
        } else {
            num = currentType == TYPE_PREVIEW ? 1 : 0;
        }
        if (!isCrossfadeBackground && gradientColor2 != 0 && animatedGradient && motionBackground[num] != null) {
            int[] colors = motionBackground[num].getColors();
            currentColor = colors[0];
            currentGradientColor1 = colors[1];
            currentGradientColor2 = colors[2];
            currentGradientColor3 = colors[3];
        }
        if (isCrossfadeBackground && gradientColor2 != 0 && animatedGradient) {
            if (backgroundHeight != currentBackgroundHeight || crosfadeFromBitmapShader == null || currentColor != color || currentGradientColor1 != gradientColor1 || currentGradientColor2 != gradientColor2 || currentGradientColor3 != gradientColor3 || currentAnimateGradient != animatedGradient) {
                if (crosfadeFromBitmap == null) {
                    crosfadeFromBitmap = Bitmap.createBitmap(60, 80, Bitmap.Config.ARGB_8888);
                    crosfadeFromBitmap.setHasAlpha(false);
                    crosfadeFromBitmapShader = new BitmapShader(crosfadeFromBitmap, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
                }
                if (motionBackground[num] == null) {
                    motionBackground[num] = new MotionBackgroundDrawable();
                    if (currentType != TYPE_PREVIEW) {
                        motionBackground[num].setPostInvalidateParent(true);
                    }
                    motionBackground[num].setRoundRadius(dp(1));
                }
                motionBackground[num].setColors(color, gradientColor1, gradientColor2, gradientColor3, crosfadeFromBitmap);
                crosfadeFromBitmapShader.setLocalMatrix(matrix);
            }
            gradientShader = crosfadeFromBitmapShader;
            paint.setShader(gradientShader);
            paint.setColor(0xffffffff);
            currentColor = color;
            currentAnimateGradient = animatedGradient;
            currentGradientColor1 = gradientColor1;
            currentGradientColor2 = gradientColor2;
            currentGradientColor3 = gradientColor3;
        } else if (gradientColor1 != 0 && (gradientShader == null || backgroundHeight != currentBackgroundHeight || currentColor != color || currentGradientColor1 != gradientColor1 || currentGradientColor2 != gradientColor2 || currentGradientColor3 != gradientColor3 || currentAnimateGradient != animatedGradient)) {
            if (gradientColor2 != 0 && animatedGradient) {
                if (motionBackground[num] == null) {
                    motionBackground[num] = new MotionBackgroundDrawable();
                    if (currentType != TYPE_PREVIEW) {
                        motionBackground[num].setPostInvalidateParent(true);
                    }
                    motionBackground[num].setRoundRadius(dp(1));
                }
                motionBackground[num].setColors(color, gradientColor1, gradientColor2, gradientColor3);
                gradientShader = motionBackground[num].getBitmapShader();
            } else {
                if (gradientColor2 != 0) {
                    if (gradientColor3 != 0) {
                        int[] colors = new int[]{gradientColor3, gradientColor2, gradientColor1, color};
                        gradientShader = new LinearGradient(0, blurredViewTopOffset, 0, backgroundHeight, colors, null, Shader.TileMode.CLAMP);
                    } else {
                        int[] colors = new int[]{gradientColor2, gradientColor1, color};
                        gradientShader = new LinearGradient(0, blurredViewTopOffset, 0, backgroundHeight, colors, null, Shader.TileMode.CLAMP);
                    }
                } else {
                    int[] colors = new int[]{gradientColor1, color};
                    gradientShader = new LinearGradient(0, blurredViewTopOffset, 0, backgroundHeight, colors, null, Shader.TileMode.CLAMP);
                }
            }
            paint.setShader(gradientShader);
            currentColor = color;
            currentAnimateGradient = animatedGradient;
            currentGradientColor1 = gradientColor1;
            currentGradientColor2 = gradientColor2;
            currentGradientColor3 = gradientColor3;
            paint.setColor(0xffffffff);
        } else if (gradientColor1 == 0) {
            if (gradientShader != null) {
                gradientShader = null;
                paint.setShader(null);
            }
            colorAlpha = Color.alpha(color);
            paint.setColor(color);
        }
        if (gradientShader instanceof BitmapShader) {
            motionBackground[num].setBounds(0, blurredViewTopOffset, backgroundWidth, backgroundHeight - heightOffset);
        }
        currentBackgroundHeight = backgroundHeight;

        topY = top - (gradientShader instanceof BitmapShader ? heightOffset : 0);
        isTopNear = topNear;
        isBottomNear = bottomNear;
    }

    public void setTopBottomNear(boolean topNear, boolean bottomNear) {
        isTopNear = topNear;
        isBottomNear = bottomNear;
    }

    public int getTopY() {
        return topY;
    }

    private int dp(float value) {
        if (currentType == TYPE_PREVIEW) {
            return (int) Math.ceil(3 * value);
        } else {
            return AndroidUtilities.dp(value);
        }
    }

    public Paint getPaint() {
        return paint;
    }

    public Drawable[] getShadowDrawables() {
        return shadowDrawable;
    }

    public Drawable getBackgroundDrawable() {
        cgCheckBubbleSettings();
        int newRad;
        if (overrideRoundRadius != 0) {
            newRad = overrideRoundRadius;
        } else if (overrideRounding > 0) {
            newRad = 0;
        } else {
            newRad = dp(SharedConfig.bubbleRadius);
        }
        int idx;
        if (isTopNear && isBottomNear) {
            idx = 3;
        } else if (isTopNear) {
            idx = 2;
        } else if (isBottomNear) {
            idx = 1;
        } else {
            idx = 0;
        }
        int idx2;
        if (isSelected && botButtonsBottom) {
            idx2 = 3;
        } else if (isSelected) {
            idx2 = 1;
        } else if (botButtonsBottom) {
            idx2 = 2;
        } else {
            idx2 = 0;
        }
        int color;
        if (overrideColor != null) {
            color = overrideColor;
        } else if (isOut && isCompact()) {
            color = getCompactOutColor();
        } else if (isSelected) {
            color = getColor(isOut ? Theme.key_chat_outBubbleSelected : Theme.key_chat_inBubbleSelected);
        } else {
            color = getColor(isOut ? Theme.key_chat_outBubble : Theme.key_chat_inBubble);
        }

        // Keep ExInuGram's base behaviour (bubble shadows disabled); the shadow
        // cache below is still tail-outset aware if they are enabled later.
        boolean drawWithShadow = false && shadow && gradientShader == null && !isSelected && !isCrossfadeBackground && !isCompact();
        int shadowColor = getColor(isOut ? Theme.key_chat_outBubbleShadow : Theme.key_chat_inBubbleShadow);
        final int cgOutset = cgGetTailOutset();
        final int cgStyle = cgEffectiveTailStyle();
        if (lastDrawWithShadow != drawWithShadow || currentBackgroundDrawableRadius[idx2][idx] != newRad || (drawWithShadow && shadowDrawableColor[idx] != shadowColor) || backgroundDrawableColor[idx2][idx] != color || cgBackgroundOutset[idx2][idx] != cgOutset || cgBackgroundStyle[idx2][idx] != cgStyle) {
            currentBackgroundDrawableRadius[idx2][idx] = newRad;
            cgBackgroundOutset[idx2][idx] = cgOutset;
            cgBackgroundStyle[idx2][idx] = cgStyle;
            renderingBackgroundCache = true;
            try {
                Bitmap bitmap = Bitmap.createBitmap(dp(50) + cgOutset, dp(40), Bitmap.Config.ARGB_8888);
                Canvas canvas = new Canvas(bitmap);
                final int cgWidth = cgPrepareTailBitmap(canvas, bitmap, cgOutset);

                backupRect.set(getBounds());

                if (drawWithShadow) {
                    shadowDrawableColor[idx] = shadowColor;

                    Paint shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

                    LinearGradient gradientShader = new LinearGradient(0, 0, 0, dp(40), new int[]{0x155F6569, 0x295F6569}, null, Shader.TileMode.CLAMP);
                    shadowPaint.setShader(gradientShader);
                    shadowPaint.setColorFilter(new PorterDuffColorFilter(shadowColor, PorterDuff.Mode.MULTIPLY));

                    shadowPaint.setShadowLayer(2, 0, 1, 0xffffffff);
                    if (AndroidUtilities.density > 1) {
                        setBounds(-1, -1, cgWidth + 1, bitmap.getHeight() + 1);
                    } else {
                        setBounds(0, 0, cgWidth, bitmap.getHeight());
                    }
                    draw(canvas, shadowPaint);

                    if (AndroidUtilities.density > 1) {
                        shadowPaint.setColor(0);
                        shadowPaint.setShadowLayer(0, 0, 0, 0);
                        shadowPaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.CLEAR));
                        setBounds(0, 0, cgWidth, bitmap.getHeight());
                        draw(canvas, shadowPaint);
                    }
                }

                Paint shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
                shadowPaint.setColor(color);
                setBounds(0, 0, cgWidth, bitmap.getHeight());
                draw(canvas, shadowPaint);
                if (cgHasStroke()) draw(canvas, cgGetStrokePaint(color, 255));

                backgroundDrawable[idx2][idx] = new NinePatchDrawable(bitmap, getByteBuffer(bitmap.getWidth() / 2 - 1, bitmap.getWidth() / 2 + 1, bitmap.getHeight() / 2 - 1, bitmap.getHeight() / 2 + 1, color).array(), new Rect(), null);
                setBounds(backupRect);
            } catch (Throwable ignore) {

            }
            renderingBackgroundCache = false;
        }
        lastDrawWithShadow = drawWithShadow;
        backgroundDrawableColor[idx2][idx] = color;
        return backgroundDrawable[idx2][idx];
    }

    public Drawable getTransitionDrawable(int color) {
        cgCheckBubbleSettings();
        if (transitionDrawable == null) {
            final int cgOutset = cgGetTailOutset();
            Bitmap bitmap = Bitmap.createBitmap(dp(50) + cgOutset, dp(40), Bitmap.Config.ARGB_8888);
            Canvas canvas = new Canvas(bitmap);
            final int cgWidth = cgPrepareTailBitmap(canvas, bitmap, cgOutset);

            backupRect.set(getBounds());

            Paint shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            shadowPaint.setColor(0xffffffff);
            setBounds(0, 0, cgWidth, bitmap.getHeight());
            draw(canvas, shadowPaint);

            Drawable ninePatch = new NinePatchDrawable(bitmap, getByteBuffer(bitmap.getWidth() / 2 - 1, bitmap.getWidth() / 2 + 1, bitmap.getHeight() / 2 - 1, bitmap.getHeight() / 2 + 1, Color.WHITE).array(), new Rect(), null);
            transitionDrawable = cgWrapTailOutset(ninePatch, cgOutset);
            setBounds(backupRect);
        }
        if (transitionDrawableColor != color) {
            transitionDrawableColor = color;
            transitionDrawable.setColorFilter(new PorterDuffColorFilter(color, PorterDuff.Mode.MULTIPLY));
        }

        return transitionDrawable;
    }

    public MotionBackgroundDrawable getMotionBackgroundDrawable() {
        if (themePreview) {
            return motionBackground[2];
        }
        return motionBackground[currentType == TYPE_PREVIEW ? 1 : 0];
    }

    public Drawable getShadowDrawable() {
        if (true || isCrossfadeBackground || isCompact()) {
            return null;
        }
        if (gradientShader == null && !isSelected && crossfadeFromDrawable == null) {
            return null;
        }
        cgCheckBubbleSettings();
        int newRad = dp(SharedConfig.bubbleRadius);
        int idx;
        if (isTopNear && isBottomNear) {
            idx = 3;
        } else if (isTopNear) {
            idx = 2;
        } else if (isBottomNear) {
            idx = 1;
        } else {
            idx = 0;
        }
        boolean forceSetColor = false;
        final int cgOutset = cgGetTailOutset();
        if (currentShadowDrawableRadius[idx] != newRad || cgShadowOutset[idx] != cgOutset) {
            currentShadowDrawableRadius[idx] = newRad;
            cgShadowOutset[idx] = cgOutset;
            if (shadowDrawableBitmap[idx] != null) {
                shadowDrawableBitmap[idx].recycle();
            }
            try {
                Bitmap bitmap = Bitmap.createBitmap(dp(50) + cgOutset, dp(40), Bitmap.Config.ARGB_8888);
                Canvas canvas = new Canvas(bitmap);
                final int cgWidth = cgPrepareTailBitmap(canvas, bitmap, cgOutset);

                Paint shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

                LinearGradient gradientShader = new LinearGradient(0, 0, 0, dp(40), new int[]{0x155F6569, 0x295F6569}, null, Shader.TileMode.CLAMP);
                shadowPaint.setShader(gradientShader);

                shadowPaint.setShadowLayer(2, 0, 1, 0xffffffff);
                if (AndroidUtilities.density > 1) {
                    setBounds(-1, -1, cgWidth + 1, bitmap.getHeight() + 1);
                } else {
                    setBounds(0, 0, cgWidth, bitmap.getHeight());
                }
                draw(canvas, shadowPaint);

                int centralColorHint = NinePatchBuilder.NO_COLOR;
                if (AndroidUtilities.density > 1) {
                    centralColorHint = NinePatchBuilder.TRANSPARENT_COLOR;
                    shadowPaint.setColor(0);
                    shadowPaint.setShadowLayer(0, 0, 0, 0);
                    shadowPaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.CLEAR));
                    setBounds(0, 0, cgWidth, bitmap.getHeight());
                    draw(canvas, shadowPaint);
                }

                shadowDrawableBitmap[idx] = bitmap;
                shadowDrawable[idx] = new NinePatchDrawable(bitmap, getByteBuffer(bitmap.getWidth() / 2 - 1, bitmap.getWidth() / 2 + 1, bitmap.getHeight() / 2 - 1, bitmap.getHeight() / 2 + 1, centralColorHint).array(), new Rect(), null);
                shadowDrawable[idx] = cgWrapTailOutset(shadowDrawable[idx], cgOutset);
                forceSetColor = true;
            } catch (Throwable ignore) {

            }
        }
        int color = getColor(isOut ? Theme.key_chat_outBubbleShadow : Theme.key_chat_inBubbleShadow);
        if (shadowDrawable[idx] != null && (shadowDrawableColor[idx] != color || forceSetColor)) {
            shadowDrawable[idx].setColorFilter(new PorterDuffColorFilter(color, PorterDuff.Mode.MULTIPLY));
            shadowDrawableColor[idx] = color;
        }
        return shadowDrawable[idx];
    }

    @Override
    protected void finalize() throws Throwable {
        super.finalize();

        for (Bitmap bitmap : shadowDrawableBitmap) {
            if (bitmap != null) {
                bitmap.recycle();
            }
        }
        Arrays.fill(shadowDrawableBitmap, null);
        Arrays.fill(shadowDrawable, null);
        Arrays.fill(currentShadowDrawableRadius, -1);
        Arrays.fill(cgShadowOutset, -1);
    }

    private static ByteBuffer getByteBuffer(int x1, int x2, int y1, int y2, int centralColorHint) {
        return NinePatchBuilder.createNinePatchChunk(x1, x2, y1, y2, 0, 0, 0, 0, centralColorHint);
    }

    public void drawCached(Canvas canvas, PathDrawParams patchDrawCacheParams, Paint paintToUse) {
        this.pathDrawCacheParams = patchDrawCacheParams;
        if (crossfadeFromDrawable != null) {
            crossfadeFromDrawable.pathDrawCacheParams = patchDrawCacheParams;
        }
        draw(canvas, paintToUse);
        this.pathDrawCacheParams = null;
        if (crossfadeFromDrawable != null) {
            crossfadeFromDrawable.pathDrawCacheParams = null;
        }
    }

    public void drawCached(Canvas canvas, PathDrawParams patchDrawCacheParams, Paint paintToUse, boolean forceRemoveMessageTail) {
        this.forceRemoveMessageTail = forceRemoveMessageTail;
        try {
            drawCached(canvas, patchDrawCacheParams, paintToUse);
        } finally {
            this.forceRemoveMessageTail = false;
        }
    }

    public void drawCached(Canvas canvas, PathDrawParams patchDrawCacheParams) {
        drawCached(canvas, patchDrawCacheParams, null);
    }

    public void drawCached(Canvas canvas, PathDrawParams patchDrawCacheParams, boolean forceRemoveMessageTail) {
        drawCached(canvas, patchDrawCacheParams, null, forceRemoveMessageTail);
    }

    public void draw(Canvas canvas, boolean forceRemoveMessageTail) {
        this.forceRemoveMessageTail = forceRemoveMessageTail;
        try {
            draw(canvas);
        } finally {
            this.forceRemoveMessageTail = false;
        }
    }

    @Override
    public void draw(Canvas canvas) {
        if (crossfadeFromDrawable != null) {
            crossfadeFromDrawable.draw(canvas, forceRemoveMessageTail);
            setAlpha((int) (255 * crossfadeProgress));
            draw(canvas, null);
            setAlpha(255);
        } else {
            draw(canvas, null);
        }
    }

    public void draw(Canvas canvas, Paint paintToUse) {
        if (!isOut && isCompact() && !renderingBackgroundCache) {
            return;
        }
        Rect bounds = getBounds();
        if (paintToUse == null && !forceRemoveMessageTail && !previewIosTail && cgTailProgress >= 1f && paint.getStyle() == Paint.Style.FILL && gradientShader == null && overrideRoundRadius == 0 && overrideRounding <= 0) {
            Drawable background = getBackgroundDrawable();
            if (background != null) {
                cgSetBackgroundBounds(background, bounds);
                background.draw(canvas);
                return;
            }
        }

        int padding = dp(2);
        int rad;
        int nearRad;
        if (overrideRoundRadius != 0) {
            rad = overrideRoundRadius;
            nearRad = overrideRoundRadius;
        } else if (overrideRounding > 0) {
            rad = AndroidUtilities.lerp(dp(SharedConfig.bubbleRadius), Math.min(bounds.width(), bounds.height()) / 2, overrideRounding);
            nearRad = AndroidUtilities.lerp(dp(Math.min(6, SharedConfig.bubbleRadius)), Math.min(bounds.width(), bounds.height()) / 2, overrideRounding);
        } else if (currentType == TYPE_PREVIEW) {
            rad = dp(6);
            nearRad = dp(6);
        } else {
            rad = dp(SharedConfig.bubbleRadius);
            nearRad = dp(Math.min(6, SharedConfig.bubbleRadius));
        }
        int smallRad = dp(6);

        Paint p = paintToUse == null ? paint : paintToUse;

        if (paintToUse == null && gradientShader != null) {
            matrix.reset();
            applyMatrixScale();
            matrix.postTranslate(0, -topY);
            gradientShader.setLocalMatrix(matrix);
        }

        int top = Math.max(bounds.top, 0);
        boolean drawFullBottom, drawFullTop;
        if (pathDrawCacheParams != null && bounds.height() < currentBackgroundHeight) {
            drawFullBottom = true;
            drawFullTop = true;
        } else {
            drawFullBottom = true; //currentType == TYPE_MEDIA ? topY + bounds.bottom - smallRad * 2 < currentBackgroundHeight : topY + bounds.bottom - rad < currentBackgroundHeight;
            drawFullTop = true; // topY + rad * 2 >= 0;
        }
        Path path;
        boolean invalidatePath;
        if (pathDrawCacheParams != null) {
            path = pathDrawCacheParams.path;
            invalidatePath = pathDrawCacheParams.invalidatePath(bounds, drawFullBottom, drawFullTop, rad, nearRad, smallRad, shouldRemoveMessageTail(), useIosTail());
        } else {
            path = this.path;
            invalidatePath = true;
        }
        if (invalidatePath || overrideRoundRadius != 0) {
            generatePath(path, bounds, padding, rad, smallRad, nearRad, top, drawFullBottom, drawFullTop, paintToUse != null);
        }

        if (paintToUse == null && gradientShader == null) {
            if (overrideColor != null) {
                colorAlpha = Color.alpha(overrideColor);
                paint.setColor(overrideColor);
            }
            int wasAlpha = paint.getAlpha();
            paint.setAlpha(colorAlpha * alpha / 255);
            canvas.drawPath(path, paint);
            paint.setAlpha(wasAlpha);
        } else {
            canvas.drawPath(path, p);
        }
        if (gradientShader != null && isSelected && paintToUse == null) {
            int color = getColor(Theme.key_chat_outBubbleGradientSelectedOverlay);
            selectedPaint.setColor(ColorUtils.setAlphaComponent(color, (int) (Color.alpha(color) * alpha / 255f)));
            canvas.drawPath(path, selectedPaint);
        }
        if (paintToUse == null && cgHasStroke()) {
            canvas.drawPath(path, cgGetStrokePaint(getColor(isOut ? (isSelected ? Theme.key_chat_outBubbleSelected : Theme.key_chat_outBubble) : (isSelected ? Theme.key_chat_inBubbleSelected : Theme.key_chat_inBubble)), alpha));
        }
    }

    public Path makePath() {
        return makePath(pathDrawCacheParams);
    }

    public Path makePath(PathDrawParams pathDrawCacheParams) {
        Rect bounds = getBounds();
        int padding = dp(2);
        int rad;
        int nearRad;
        if (overrideRoundRadius != 0) {
            rad = overrideRoundRadius;
            nearRad = overrideRoundRadius;
        } else if (overrideRounding > 0) {
            rad = AndroidUtilities.lerp(dp(SharedConfig.bubbleRadius), Math.min(bounds.width(), bounds.height()) / 2, overrideRounding);
            nearRad = AndroidUtilities.lerp(dp(Math.min(6, SharedConfig.bubbleRadius)), Math.min(bounds.width(), bounds.height()) / 2, overrideRounding);
        } else if (currentType == TYPE_PREVIEW) {
            rad = dp(6);
            nearRad = dp(6);
        } else {
            rad = dp(SharedConfig.bubbleRadius);
            nearRad = dp(Math.min(6, SharedConfig.bubbleRadius));
        }
        int smallRad = dp(6);
        int top = Math.max(bounds.top, 0);
        boolean drawFullBottom, drawFullTop;
        if (pathDrawCacheParams != null && bounds.height() < currentBackgroundHeight) {
            drawFullBottom = true;
            drawFullTop = true;
        } else {
            drawFullBottom = currentType == TYPE_MEDIA ? topY + bounds.bottom - smallRad * 2 < currentBackgroundHeight : topY + bounds.bottom - rad < currentBackgroundHeight;
            drawFullTop = topY + rad * 2 >= 0;
        }
        Path path;
        boolean invalidatePath;
        if (pathDrawCacheParams != null) {
            path = pathDrawCacheParams.path;
            invalidatePath = pathDrawCacheParams.invalidatePath(bounds, drawFullBottom, drawFullTop, rad, nearRad, smallRad, shouldRemoveMessageTail(), useIosTail());
        } else {
            path = this.path;
            invalidatePath = true;
        }
        if (invalidatePath || overrideRoundRadius != 0) {
            generatePath(path, bounds, padding, rad, smallRad, nearRad, top, drawFullBottom, drawFullTop, true);
        }
        return path;
    }

    private void generatePath(Path path, Rect bounds, int padding, int rad, int smallRad, int nearRad, int top, boolean drawFullBottom, boolean drawFullTop, boolean customPaint) {
        path.rewind();
        int heightHalf = (bounds.height() - padding) >> 1;
        if (rad > heightHalf) {
            rad = heightHalf;
        }
        if (isOut) {
            // LEFT-BOTTOM <- RIGHT-BOTTOM
            if (drawFullBubble || currentType == TYPE_PREVIEW || customPaint || drawFullBottom) {
                int radToUse = botButtonsBottom ? nearRad : rad;
                if (cgMoveToTail(path, bounds, padding, rad, nearRad)) {

                } else if (currentType == TYPE_MEDIA) {
                    path.moveTo(bounds.right - dp(8) - radToUse, bounds.bottom - padding);
                } else {
                    path.moveTo(bounds.right - dp(2.6f), bounds.bottom - padding);
                }
                path.lineTo(bounds.left + padding + radToUse, bounds.bottom - padding);
                rect.set(bounds.left + padding, bounds.bottom - padding - radToUse * 2, bounds.left + padding + radToUse * 2, bounds.bottom - padding);
                path.arcTo(rect, 90, 90, false);
            } else {
                path.moveTo(bounds.right - dp(8), top - topY + currentBackgroundHeight);
                path.lineTo(bounds.left + padding, top - topY + currentBackgroundHeight);
            }
            if (drawFullBubble || currentType == TYPE_PREVIEW || customPaint || drawFullTop) {
                // LEFT-BOTTOM -> LEFT-TOP
                path.lineTo(bounds.left + padding, bounds.top + padding + rad);
                rect.set(bounds.left + padding, bounds.top + padding, bounds.left + padding + rad * 2, bounds.top + padding + rad * 2);
                path.arcTo(rect, 180, 90, false);

                // LEFT-TOP -> RIGHT-TOP
                int radToUse = isTopNear ? nearRad : rad;
                if (currentType == TYPE_MEDIA) {
                    path.lineTo(bounds.right - padding - radToUse, bounds.top + padding);
                    rect.set(bounds.right - padding - radToUse * 2, bounds.top + padding, bounds.right - padding, bounds.top + padding + radToUse * 2);
                } else {
                    path.lineTo(bounds.right - dp(8) - radToUse, bounds.top + padding);
                    rect.set(bounds.right - dp(8) - radToUse * 2, bounds.top + padding, bounds.right - dp(8), bounds.top + padding + radToUse * 2);
                }
                path.arcTo(rect, 270, 90, false);
            } else {
                // LEFT-BOTTOM -> LEFT-TOP
                path.lineTo(bounds.left + padding, top - topY - dp(2));

                // LEFT-TOP -> RIGHT-TOP
                if (currentType == TYPE_MEDIA) {
                    path.lineTo(bounds.right - padding, top - topY - dp(2));
                } else {
                    path.lineTo(bounds.right - dp(8), top - topY - dp(2));
                }
            }
            // RIGHT-TOP -> RIGHT-BOTTOM
            if (currentType == TYPE_MEDIA) {
                if (cgLineToTail(path, bounds, padding, rad, nearRad)) {

                } else if (customPaint || drawFullBottom) {
                    int radToUse = isBottomNear ? nearRad : rad;

                    path.lineTo(bounds.right - padding, bounds.bottom - padding - radToUse);
                    rect.set(bounds.right - padding - radToUse * 2, bounds.bottom - padding - radToUse * 2, bounds.right - padding, bounds.bottom - padding);
                    path.arcTo(rect, 0, 90, false);
                } else {
                    path.lineTo(bounds.right - padding, top - topY + currentBackgroundHeight);
                }
            } else {
                if (drawFullBubble || currentType == TYPE_PREVIEW || customPaint || drawFullBottom) {
                    if (!cgLineToTail(path, bounds, padding, rad, nearRad)) {
                        path.lineTo(bounds.right - dp(8), bounds.bottom - padding - smallRad - dp(3));
                        rect.set(bounds.right - dp(8), bounds.bottom - padding - smallRad * 2 - dp(9), bounds.right - dp(7) + smallRad * 2, bounds.bottom - padding - dp(1));
                        path.arcTo(rect, 180, -83, false);
                    }
                } else {
                    path.lineTo(bounds.right - dp(8), top - topY + currentBackgroundHeight);
                }
            }
        } else {
            if (drawFullBubble || currentType == TYPE_PREVIEW || customPaint || drawFullBottom) {
                int radToUse = botButtonsBottom ? nearRad : rad;

                if (cgMoveToTail(path, bounds, padding, rad, nearRad)) {

                } else if (currentType == TYPE_MEDIA) {
                    path.moveTo(bounds.left + dp(8) + radToUse, bounds.bottom - padding);
                } else {
                    path.moveTo(bounds.left + dp(2.6f), bounds.bottom - padding);
                }
                path.lineTo(bounds.right - padding - radToUse, bounds.bottom - padding);
                rect.set(bounds.right - padding - radToUse * 2, bounds.bottom - padding - radToUse * 2, bounds.right - padding, bounds.bottom - padding);
                path.arcTo(rect, 90, -90, false);
            } else {
                path.moveTo(bounds.left + dp(8), top - topY + currentBackgroundHeight);
                path.lineTo(bounds.right - padding, top - topY + currentBackgroundHeight);
            }
            if (drawFullBubble || currentType == TYPE_PREVIEW || customPaint || drawFullTop) {
                path.lineTo(bounds.right - padding, bounds.top + padding + rad);
                rect.set(bounds.right - padding - rad * 2, bounds.top + padding, bounds.right - padding, bounds.top + padding + rad * 2);
                path.arcTo(rect, 0, -90, false);

                int radToUse = isTopNear ? nearRad : rad;
                if (currentType == TYPE_MEDIA) {
                    path.lineTo(bounds.left + padding + radToUse, bounds.top + padding);
                    rect.set(bounds.left + padding, bounds.top + padding, bounds.left + padding + radToUse * 2, bounds.top + padding + radToUse * 2);
                } else {
                    path.lineTo(bounds.left + dp(8) + radToUse, bounds.top + padding);
                    rect.set(bounds.left + dp(8), bounds.top + padding, bounds.left + dp(8) + radToUse * 2, bounds.top + padding + radToUse * 2);
                }
                path.arcTo(rect, 270, -90, false);
            } else {
                path.lineTo(bounds.right - padding, top - topY - dp(2));
                if (currentType == TYPE_MEDIA) {
                    path.lineTo(bounds.left + padding, top - topY - dp(2));
                } else {
                    path.lineTo(bounds.left + dp(8), top - topY - dp(2));
                }
            }
            if (currentType == TYPE_MEDIA) {
                if (cgLineToTail(path, bounds, padding, rad, nearRad)) {

                } else if (customPaint || drawFullBottom) {
                    int radToUse = isBottomNear || botButtonsBottom ? nearRad : rad;

                    path.lineTo(bounds.left + padding, bounds.bottom - padding - radToUse);
                    rect.set(bounds.left + padding, bounds.bottom - padding - radToUse * 2, bounds.left + padding + radToUse * 2, bounds.bottom - padding);
                    path.arcTo(rect, 180, -90, false);
                } else {
                    path.lineTo(bounds.left + padding, top - topY + currentBackgroundHeight);
                }
            } else {
                if (drawFullBubble || currentType == TYPE_PREVIEW || customPaint || drawFullBottom) {
                    if (!cgLineToTail(path, bounds, padding, rad, nearRad)) {
                        path.lineTo(bounds.left + dp(8), bounds.bottom - padding - smallRad - dp(3));
                        rect.set(bounds.left + dp(7) - smallRad * 2, bounds.bottom - padding - smallRad * 2 - dp(9), bounds.left + dp(8), bounds.bottom - padding - dp(1));
                        path.arcTo(rect, 0, 83, false);
                    }
                } else {
                    path.lineTo(bounds.left + dp(8), top - topY + currentBackgroundHeight);
                }
            }
        }
        path.close();
    }

    private boolean shouldRemoveMessageTail() {
        return forceRemoveMessageTail || cgEffectiveTailStyle() == ExInuConfig.TAIL_NONE;
    }

    private boolean useIosTail() {
        return cgEffectiveTailStyle() == ExInuConfig.TAIL_IOS;
    }

    public void setPreviewIosTail(boolean value) {
        if (previewIosTail != value) {
            previewIosTail = value;
            transitionDrawable = null;
            transitionDrawableColor = 0;
        }
    }

    public void setDrawFullBubble(boolean drawFullBuble) {
        this.drawFullBubble = drawFullBuble;
    }

    @Override
    public void setAlpha(int alpha) {
        if (this.alpha != alpha || this.paint.getAlpha() != alpha) {
            this.alpha = alpha;
            paint.setAlpha(alpha);
            if (isOut) {
                selectedPaint.setAlpha((int) (Color.alpha(getColor(Theme.key_chat_outBubbleGradientSelectedOverlay)) * (alpha / 255.0f)));
            }
        }
        if (gradientShader == null) {
            Drawable background = getBackgroundDrawable();
            if (background.getAlpha() != alpha) {
                background.setAlpha(alpha);
            }
        }
    }

    @Override
    public void setColorFilter(int color, PorterDuff.Mode mode) {

    }

    @Override
    public void setColorFilter(ColorFilter colorFilter) {

    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSPARENT;
    }

    @Override
    public void setBounds(int left, int top, int right, int bottom) {
        super.setBounds(left, top, right, bottom);
        if (crossfadeFromDrawable != null) {
            crossfadeFromDrawable.setBounds(left, top, right, bottom);
        }
    }

    public void setRoundRadius(int radius) {
        this.overrideRoundRadius = radius;
    }

    public void setRoundingRadius(float rounding) {
        this.overrideRounding = rounding;
    }

    public void setResourceProvider(Theme.ResourcesProvider resourcesProvider) {
        this.resourcesProvider = resourcesProvider;
    }

    public static class PathDrawParams {
        Path path = new Path();
        Rect lastRect = new Rect();
        boolean lastDrawFullTop;
        boolean lastDrawFullBottom;
        int lastRad;
        int lastNearRad;
        int lastSmallRad;
        boolean lastRemoveMessageTail;
        boolean lastIosTail;
        int cgSettingsVersion = -1;

        public boolean invalidatePath(Rect bounds, boolean drawFullBottom, boolean drawFullTop, int rad, int nearRad, int smallRad, boolean removeMessageTail, boolean iosTail) {
            boolean invalidate = lastRect.isEmpty() || lastRect.top != bounds.top || lastRect.bottom != bounds.bottom || lastRect.right != bounds.right || lastRect.left != bounds.left || lastDrawFullTop != drawFullTop || lastDrawFullBottom != drawFullBottom || lastRad != rad || lastNearRad != nearRad || lastSmallRad != smallRad || lastRemoveMessageTail != removeMessageTail || lastIosTail != iosTail || !drawFullTop || !drawFullBottom || cgSettingsVersion != cgGlobalSettingsVersion;
            cgSettingsVersion = cgGlobalSettingsVersion;
            lastDrawFullTop = drawFullTop;
            lastDrawFullBottom = drawFullBottom;
            lastRad = rad;
            lastNearRad = nearRad;
            lastSmallRad = smallRad;
            lastRemoveMessageTail = removeMessageTail;
            lastIosTail = iosTail;
            lastRect.set(bounds);
            return invalidate;
        }

        public Path getPath() {
            return path;
        }
    }

    /** Cherrygram start
     * Bubble tail + stroke engine ported from Cherrygram
     * (https://github.com/arsLan4k1390/Cherrygram).
     * Copyright github.com/arsLan4k1390, 2022-2026.
     * Licensed under GNU GPL v3 or later, with the additional terms in
     * ADDITIONAL_TERMS.md at the root of the repository.
     */
    private boolean cgTailStarted;
    private static int cgTailStyle = ExInuConfig.getBubbleTailStyle();
    private static int cgStrokeWidth = ExInuConfig.getBubbleStroke() ? ExInuConfig.getBubbleStrokeWidth() : 0;
    private static int cgStrokeColorIn = ExInuConfig.getBubbleStrokeColorIn();
    private static int cgStrokeColorOut = ExInuConfig.getBubbleStrokeColorOut();
    private static int cgGlobalSettingsVersion;
    private int cgTailFromStyle;
    private float cgTailProgress = 1f;
    private int cgSettingsVersion;

    private Paint cgStrokePaint;
    private static final ColorFilter CG_STROKE_DARKEN = new LightingColorFilter(0xD1D1D1, 0);
    private static final ColorFilter CG_STROKE_LIGHTEN = new LightingColorFilter(0xCCCCCC, 0x333333);
    private final int[][] cgBackgroundOutset = new int[4][4];
    private final int[][] cgBackgroundStyle = new int[][]{
            {-1, -1, -1, -1},
            {-1, -1, -1, -1},
            {-1, -1, -1, -1},
            {-1, -1, -1, -1}
    };
    private final int[] cgShadowOutset = new int[]{-1, -1, -1, -1};
    private final Path cgFullPath = new Path();
    private final float[] cgTail = new float[14];
    private final float[] cgTailFrom = new float[14];

    public static void cgReloadBubbleSettings() {
        cgTailStyle = ExInuConfig.getBubbleTailStyle();
        cgStrokeWidth = ExInuConfig.getBubbleStroke() ? ExInuConfig.getBubbleStrokeWidth() : 0;
        cgStrokeColorIn = ExInuConfig.getBubbleStrokeColorIn();
        cgStrokeColorOut = ExInuConfig.getBubbleStrokeColorOut();
        cgGlobalSettingsVersion++;
    }

    /** Preview-local morph state; never mutates persistent settings or shared caches. */
    public void cgSetTailMorph(int fromStyle, float progress) {
        cgTailFromStyle = fromStyle;
        cgTailProgress = Math.max(0f, Math.min(1f, progress));
    }

    private void cgCheckBubbleSettings() {
        if (cgSettingsVersion != cgGlobalSettingsVersion) {
            cgSettingsVersion = cgGlobalSettingsVersion;
            for (int[] radius : currentBackgroundDrawableRadius) {
                Arrays.fill(radius, -1);
            }
            Arrays.fill(currentShadowDrawableRadius, -1);
            transitionDrawable = null;
            transitionDrawableColor = 0;
            if (pathDrawCacheParams != null) {
                pathDrawCacheParams.cgSettingsVersion = -1;
            }
        }
    }

    private int cgEffectiveTailStyle() {
        if (forceRemoveMessageTail) {
            return ExInuConfig.TAIL_NONE;
        }
        if (previewIosTail) {
            return ExInuConfig.TAIL_IOS;
        }
        return cgTailStyle;
    }

    private float cgEffectiveTailProgress() {
        if (forceRemoveMessageTail || previewIosTail) {
            return 1f;
        }
        return cgTailProgress;
    }

    private boolean cgHasStroke() {
        return cgHasStroke(currentType, isCompact(), overrideColor != null);
    }

    private static boolean cgHasStroke(int type, boolean compact, boolean hasOverrideColor) {
        return cgStrokeWidth > 0 && type != TYPE_PREVIEW && !hasOverrideColor && !compact;
    }

    private Paint cgGetStrokePaint(int bubbleColor, int alpha) {
        if (cgStrokePaint == null) {
            cgStrokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            cgStrokePaint.setStyle(Paint.Style.STROKE);
            cgStrokePaint.setStrokeJoin(Paint.Join.ROUND);
        }
        int color = isOut ? cgStrokeColorOut : cgStrokeColorIn;
        final boolean gradient = color == 0 && gradientShader != null && !renderingBackgroundCache;
        if (gradient) {
            color = 0xFFFFFFFF;
            cgStrokePaint.setShader(gradientShader);
            cgStrokePaint.setColorFilter(cgGetGradientBrightness() > 0.5f ? CG_STROKE_DARKEN : CG_STROKE_LIGHTEN);
        } else {
            cgStrokePaint.setShader(null);
            cgStrokePaint.setColorFilter(null);
            if (color == 0) {
                bubbleColor = ColorUtils.setAlphaComponent(bubbleColor, 0xFF);
                color = ColorUtils.compositeColors(AndroidUtilities.computePerceivedBrightness(bubbleColor) > 0.5f ? 0x2E000000 : 0x33FFFFFF, bubbleColor);
            }
        }
        cgStrokePaint.setStrokeWidth(AndroidUtilities.dpf2(cgStrokeWidth / 4f));
        cgStrokePaint.setColor(color);
        cgStrokePaint.setAlpha((int) (Color.alpha(color) * alpha / 255f));
        return cgStrokePaint;
    }

    private float cgGetGradientBrightness() {
        float sum = AndroidUtilities.computePerceivedBrightness(ColorUtils.setAlphaComponent(currentColor, 0xFF));
        int count = 1;
        if (currentGradientColor1 != 0) {
            sum += AndroidUtilities.computePerceivedBrightness(ColorUtils.setAlphaComponent(currentGradientColor1, 0xFF));
            count++;
        }
        if (currentGradientColor2 != 0) {
            sum += AndroidUtilities.computePerceivedBrightness(ColorUtils.setAlphaComponent(currentGradientColor2, 0xFF));
            count++;
        }
        if (currentGradientColor3 != 0) {
            sum += AndroidUtilities.computePerceivedBrightness(ColorUtils.setAlphaComponent(currentGradientColor3, 0xFF));
            count++;
        }
        return sum / count;
    }

    private float cgDpf(float value) {
        return currentType == TYPE_PREVIEW ? 3 * value : AndroidUtilities.dpf2(value);
    }

    private float cgTailX(float edgeX, float x) {
        return isOut ? edgeX + x : edgeX - x;
    }

    private void cgFillTail(float[] p, int style, int r) {
        if (style == ExInuConfig.TAIL_NONE) {
            float s = (float) Math.sin(Math.PI / 4);
            float k = (float) (4 / 3.0 * Math.tan(Math.PI / 16));
            float mx = -r + r * s;
            float mh = r - r * s;
            p[0] = mx;
            p[1] = mh;
            p[2] = mx;
            p[3] = mh;
            p[4] = 0;
            p[5] = 0;
            p[6] = 45;
            p[7] = r;
            p[8] = 0;
            p[9] = r - k * r;
            p[10] = mx + k * r * s;
            p[11] = mh + k * r * s;
            p[12] = mx;
            p[13] = mh;
        } else if (style == ExInuConfig.TAIL_IOS) {
            float notch = Math.min(cgDpf(7.3f), r);
            float th = r > 0 ? (float) Math.toDegrees(Math.acos((r - notch) / r)) : 90;
            float ph = r - r * (float) Math.sin(Math.toRadians(th));
            float d0 = cgDpf(5.3f);
            float d1 = -cgDpf(4.4f);
            float d2 = cgDpf(0.94f);
            float d3 = -0.05f * ph;
            float d4 = th;
            float d5 = cgDpf(8.7f);
            float d6 = 0;
            float d7 = cgDpf(4.6f);
            float d8 = cgDpf(3.4f);
            float d9 = cgDpf(0.46f);
            float d10 = cgDpf(5.3f);
            p[0] = d0;
            p[1] = 0;
            p[2] = d1;
            p[3] = 0;
            p[4] = d2;
            p[5] = d3;
            p[6] = d4;
            p[7] = d5;
            p[8] = d6;
            p[9] = d7;
            p[10] = d8;
            p[11] = d9;
            p[12] = d10;
            p[13] = 0;
        } else {
            float tip = cgDpf(5.4f);
            float third = (tip + r) / 3;
            float d0 = cgDpf(11f);
            float d1 = cgDpf(5.95f);
            float d2 = cgDpf(2.45f);
            float d3 = cgDpf(1.69f);
            float d4 = cgDpf(5.71f);
            float d5 = cgDpf(1.07f);
            p[0] = tip;
            p[1] = 0;
            p[2] = tip - third;
            p[3] = 0;
            p[4] = third;
            p[5] = 0;
            p[6] = 90;
            p[7] = d0;
            p[8] = 0;
            p[9] = d1;
            p[10] = d2;
            p[11] = d3;
            p[12] = d4;
            p[13] = d5;
        }
    }

    private boolean cgHasMediaTail() {
        return currentType == TYPE_MEDIA && !isBottomNear && overrideRoundRadius == 0 && overrideRounding <= 0;
    }

    private int cgGetTailOutset() {
        final int style = cgEffectiveTailStyle();
        final float progress = cgEffectiveTailProgress();
        return cgHasMediaTail() && !(style == ExInuConfig.TAIL_NONE && progress >= 1f) ? dp(6) : 0;
    }

    private int cgPrepareTailBitmap(Canvas canvas, Bitmap bitmap, int outset) {
        if (!isOut) {
            canvas.translate(outset, 0);
        }
        return bitmap.getWidth() - outset;
    }

    private Drawable cgWrapTailOutset(Drawable drawable, int outset) {
        return outset == 0 ? drawable : new InsetDrawable(drawable, isOut ? 0 : -outset, 0, isOut ? -outset : 0, 0);
    }

    private void cgSetBackgroundBounds(Drawable background, Rect bounds) {
        final int outset = cgGetTailOutset();
        background.setBounds(bounds.left - (isOut ? 0 : outset), bounds.top, bounds.right + (isOut ? outset : 0), bounds.bottom);
    }

    private float cgTailEdgeX(Rect bounds, int padding) {
        final int inset = currentType == TYPE_MEDIA ? padding : dp(8);
        return isOut ? bounds.right - inset : bounds.left + inset;
    }

    private boolean cgMoveToTail(Path path, Rect bounds, int padding, int rad, int nearRad) {
        final int style = cgEffectiveTailStyle();
        final float progress = cgEffectiveTailProgress();
        cgTailStarted = currentType == TYPE_MEDIA ? cgGetTailOutset() > 0 : !(style == ExInuConfig.TAIL_TELEGRAM && progress >= 1f);
        if (!cgTailStarted) {
            return false;
        }
        int r = isBottomNear || botButtonsBottom ? nearRad : rad;
        float[] p = cgTail;
        cgFillTail(p, style, r);
        if (progress < 1f) {
            cgFillTail(cgTailFrom, cgTailFromStyle, r);
            for (int i = 0; i < p.length; i++) {
                p[i] = AndroidUtilities.lerp(cgTailFrom[i], p[i], progress);
            }
        }
        float bottom = bounds.bottom - padding;
        float edgeX = cgTailEdgeX(bounds, padding);
        double th = Math.toRadians(p[6]);
        float px = -r + r * (float) Math.cos(th);
        float ph = r - r * (float) Math.sin(th);
        path.moveTo(cgTailX(edgeX, p[0]), bottom - p[1]);
        path.cubicTo(cgTailX(edgeX, p[2]), bottom - p[3], cgTailX(edgeX, px + p[4]), bottom - ph - p[5], cgTailX(edgeX, px), bottom - ph);
        if (p[6] < 90 && r > 0) {
            if (isOut) {
                rect.set(edgeX - r * 2, bottom - r * 2, edgeX, bottom);
                path.arcTo(rect, p[6], 90 - p[6], false);
            } else {
                rect.set(edgeX, bottom - r * 2, edgeX + r * 2, bottom);
                path.arcTo(rect, 180 - p[6], p[6] - 90, false);
            }
        }
        return true;
    }

    private boolean cgLineToTail(Path path, Rect bounds, int padding, int rad, int nearRad) {
        if (!cgTailStarted) {
            return false;
        }
        cgTailStarted = false;
        float[] p = cgTail;
        float bottom = bounds.bottom - padding;
        float edgeX = cgTailEdgeX(bounds, padding);
        path.lineTo(edgeX, bottom - Math.min(p[7], bottom - bounds.top - padding - (isTopNear ? nearRad : rad)));
        path.cubicTo(cgTailX(edgeX, p[8]), bottom - p[9], cgTailX(edgeX, p[10]), bottom - p[11], cgTailX(edgeX, p[12]), bottom - p[13]);
        path.lineTo(cgTailX(edgeX, p[0]), bottom - p[1]);
        return true;
    }

    public Path cgMakeFullPath() {
        Rect bounds = getBounds();
        int rad;
        int nearRad;
        if (overrideRoundRadius != 0) {
            rad = overrideRoundRadius;
            nearRad = overrideRoundRadius;
        } else if (overrideRounding > 0) {
            rad = AndroidUtilities.lerp(dp(SharedConfig.bubbleRadius), Math.min(bounds.width(), bounds.height()) / 2, overrideRounding);
            nearRad = AndroidUtilities.lerp(dp(Math.min(6, SharedConfig.bubbleRadius)), Math.min(bounds.width(), bounds.height()) / 2, overrideRounding);
        } else {
            rad = dp(SharedConfig.bubbleRadius);
            nearRad = dp(Math.min(6, SharedConfig.bubbleRadius));
        }
        generatePath(cgFullPath, bounds, dp(2), rad, dp(6), nearRad, Math.max(bounds.top, 0), true, true, true);
        return cgFullPath;
    }

    private static int cgGetStrokeWidthGap() {
        return cgStrokeWidth > 0 ? (int) Math.ceil(AndroidUtilities.dpf2(cgStrokeWidth / 4f)) : 0;
    }

    public int cgGetStrokeGap() {
        return cgHasStroke() ? cgGetStrokeWidthGap() : 0;
    }

    public static int cgGetStrokeGap(int type, boolean compact, boolean hasOverrideColor) {
        return cgHasStroke(type, compact, hasOverrideColor) ? cgGetStrokeWidthGap() : 0;
    }
    /** Cherrygram finish */

}
