package org.telegram.ui.Components;

import static org.telegram.messenger.AndroidUtilities.dp;
import static org.telegram.messenger.AndroidUtilities.dpf2;
import static org.telegram.messenger.AndroidUtilities.lerp;
import static org.telegram.messenger.LocaleController.formatString;
import static org.telegram.messenger.LocaleController.getString;
import static org.telegram.ui.ActionBar.Theme.multAlpha;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.text.TextUtils;
import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.FileLoader;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.R;
import org.telegram.messenger.SharedConfig;
import org.telegram.messenger.UserConfig;
import org.telegram.messenger.UserObject;
import org.telegram.messenger.Utilities;
import org.telegram.tgnet.TLRPC;
import org.telegram.ui.ActionBar.Theme;
import com.exteragram.messenger.exinu.ExInuConfig;
import com.exteragram.messenger.exinu.glass.ExInuProfileControlGlass;
import com.exteragram.messenger.exinu.glass.ExInuProfileGlassTone;
import org.telegram.ui.Components.blur3.BlurredBackgroundDrawableViewFactory;
import org.telegram.ui.Components.blur3.drawable.BlurredBackgroundDrawable;

public class ProfileMusicView extends View {

    private final Theme.ResourcesProvider resourcesProvider;

    private Text author, title;
    private ProfileMusicView trailingView, leadingView;
    private boolean paired;

    public void setPaired(boolean paired) {
        if (this.paired != paired) {
            this.paired = paired;
            invalidate();
            if (trailingView != null) {
                trailingView.paired = paired;
                trailingView.invalidate();
            }
        }
    }
    private final ExInuProfileControlGlass pill = new ExInuProfileControlGlass();
    private ExInuProfileControlGlass.Scene profileScene;

    /** Liquid-glass profile pills share the profile's refraction scene. */
    public void setProfileScene(ExInuProfileControlGlass.Scene scene) {
        profileScene = scene;
        if (trailingView != null) trailingView.setProfileScene(scene);
        invalidate();
    }

    /** Current visual height of the pill, in pixels. */
    public float getMusicVisibility() {
        return Utilities.clamp01(currentHeight / dp(21));
    }

    // The stacked music and balance pills share tint and fade but have separate positions.
    public void setTrailingView(ProfileMusicView view) {
        trailingView = view;
        if (view != null) view.leadingView = this;
        invalidate();
        view.invalidate();
    }

    private final Paint iconPaint = new Paint();

    private final RectF rect = new RectF();

    public void getButtonBoundsOnScreen(RectF bounds) {
        int[] location = new int[2];
        getLocationOnScreen(location);
        bounds.set(rect);
        bounds.offset(location[0], location[1]);
    }

    private final Paint backgroundPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path clipPath = new Path();

    private final ButtonBounce bounce = new ButtonBounce(this);

    public ProfileMusicView(Context context, Theme.ResourcesProvider resourcesProvider) {
        super(context);
        this.resourcesProvider = resourcesProvider;

        setColor(null);
        setText("", "");
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(
            MeasureSpec.makeMeasureSpec(
                MeasureSpec.getSize(widthMeasureSpec),
                MeasureSpec.EXACTLY
            ),
            MeasureSpec.makeMeasureSpec(
                dp(37),
                MeasureSpec.EXACTLY
            )
        );
    }

    protected int textColor = Color.WHITE;
    protected boolean hasProfileColor;
    private float parentExpanded;
    private int buttonColor;
    private boolean hasColorById;
    private RadialGradient radialGradient;
    private float radialGradientWidth;
    private final Paint shaderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Matrix matrix = new Matrix();

    public void setColor(MessagesController.PeerColor peerColor) {
        hasProfileColor = peerColor != null;
        if (trailingView != null) trailingView.setColor(peerColor);
        invalidate();
    }

    // Same color as ProfileActionsView buttons.
    public void setButtonColor(int color, boolean hasColorById) {
        if (trailingView != null) trailingView.setButtonColor(color, hasColorById);
        if (buttonColor == color && this.hasColorById == hasColorById) return;
        buttonColor = color;
        this.hasColorById = hasColorById;
        radialGradient = null;
        backgroundPaint.setColor(color);
        checkTextColor();
    }

    private boolean isButtonColorLight() {
        return AndroidUtilities.computePerceivedBrightness(buttonColor) > 0.72f;
    }

    private void checkTextColor() {
        final boolean useBlackText = parentExpanded < .8f &&
                (hasColorById ? isButtonColorLight() : !Theme.isCurrentThemeDark());
        textColor = useBlackText ? Color.BLACK : Color.WHITE;
        iconPaint.setColor(textColor);
        invalidate();
    }

    private boolean keepColorsOnPhoto;

    public void setKeepColorsOnPhoto(boolean keep) {
        keepColorsOnPhoto = keep;
        if (trailingView != null) trailingView.setKeepColorsOnPhoto(keep);
    }

    public void setParentExpanded(float expanded) {
        if (trailingView != null) trailingView.setParentExpanded(expanded);
        if (keepColorsOnPhoto) {
            expanded = 0f;
        }
        if (parentExpanded != expanded) {
            parentExpanded = expanded;
            checkTextColor();
            invalidate();
        }
    }



    public void setMusicDocument(TLRPC.Document document) {
        final CharSequence artist = getAuthor(document);
        final CharSequence song = getTitle(document);
        final boolean named = !TextUtils.isEmpty(song);
        final CharSequence first = named ? song : !TextUtils.isEmpty(artist) ? artist : getString(R.string.AudioUnknownTitle);
        setText(first, named && !TextUtils.isEmpty(artist) ? " – " + artist : "");
    }

    public static CharSequence getTitle(TLRPC.Document document) {
        if (document == null) {
            return null;
        }
        for (int a = 0; a < document.attributes.size(); a++) {
            TLRPC.DocumentAttribute attribute = document.attributes.get(a);
            if (attribute instanceof TLRPC.TL_documentAttributeAudio) {
                String title = attribute.title;
                if (title == null || title.length() == 0) {
                    title = FileLoader.getDocumentFileName(document);
                }
                return title;
            }
        }
        String fileName = FileLoader.getDocumentFileName(document);
        if (!TextUtils.isEmpty(fileName)) {
            return fileName;
        }
//        return getString(R.string.AudioUnknownTitle);
        return null;
    }

    public static CharSequence getAuthor(TLRPC.Document document) {
        if (document == null) {
            return null;
        }
        for (int a = 0; a < document.attributes.size(); a++) {
            TLRPC.DocumentAttribute attribute = document.attributes.get(a);
            if (attribute instanceof TLRPC.TL_documentAttributeAudio) {
                if (!attribute.voice) {
                    return attribute.performer;
                }
            }
        }
        return null;
    }

    public void setText(CharSequence author, CharSequence title) {
        this.author = new Text(author, 12, AndroidUtilities.getTypeface("fonts/rmedium.ttf"));
        this.title = new Text(title, 12);
        invalidate();

        setContentDescription(getString(R.string.AccDescrProfileMusic) + " " + author + " — " + title);
    }

    /** The pill's glass, like the action buttons'; without it the pill is filled with their color. */
    @Nullable
    private BlurredBackgroundDrawable glass;
    private float glassRadius;

    /** The pill on glass, see {@link ProfileButtonsGlass#actionsFactory}. */
    public void setGlassFactory(@Nullable BlurredBackgroundDrawableViewFactory factory) {
        if (trailingView != null) trailingView.setGlassFactory(factory);
        glass = profileScene == null && factory != null ? factory.create(this, ProfileButtonsGlass.NO_COLORS) : null;
        glassRadius = -1;
        invalidate();
    }

    private float currentHeight;

    @Override
    public void setAlpha(float alpha) {
        super.setAlpha(alpha);
        if (trailingView != null) trailingView.setAlpha(alpha);
    }

    protected boolean isOnProfilePhoto() {
        return parentExpanded >= 0.8f;
    }

    public void updatePosition(float y, float newHeight) {
        currentHeight = Math.max(0f, newHeight);
        setTranslationY(y + currentHeight * .5f - dp(37) * .5f);
        invalidate();
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent event) {
        final float alpha = Utilities.clamp01((currentHeight) / dp(21));
        if (alpha <= 0 || getAlpha() <= 0f) return false;
        final boolean wasPressed = bounce.isPressed();
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            bounce.setPressed(rect.contains(event.getX(), event.getY()));
        } else if (event.getAction() == MotionEvent.ACTION_MOVE && bounce.isPressed()) {
            if (!rect.contains(event.getX(), event.getY())) {
                bounce.setPressed(false);
            }
        } else if (event.getAction() == MotionEvent.ACTION_CANCEL) {
            bounce.setPressed(false);
        } else if (event.getAction() == MotionEvent.ACTION_UP) {
            if (bounce.isPressed() && rect.contains(event.getX(), event.getY())) {
                performClick();
            }
            bounce.setPressed(false);
        }
        return wasPressed || bounce.isPressed();
    }

    protected float getContentWidth(float maxWidth) {
        final float textWidth = Math.max(0f, maxWidth - dp(16 + 17));
        author.ellipsize(-1);
        title.ellipsize(-1);
        final float reserved = Math.min(textWidth * .38f, title.getWidth());
        author.ellipsize(textWidth - reserved);
        title.ellipsize(Math.max(0f, textWidth - author.getWidth()));
        return dp(17) + author.getWidth() + title.getWidth();
    }

    protected void drawContent(Canvas canvas, float alpha) {
        final float cy = getHeight() / 2f;
        final float x = dpf2(2.1f);
        final float t = (android.view.animation.AnimationUtils.currentAnimationTimeMillis() % 9000L) * (float) (Math.PI / 450);
        final boolean moving = org.telegram.messenger.LiteMode.isEnabled(org.telegram.messenger.LiteMode.FLAG_PARTICLES)
                && android.animation.ValueAnimator.areAnimatorsEnabled() && !ExInuConfig.getAnimeReducedMotion() && isShown();
        iconPaint.setAntiAlias(true);
        iconPaint.setStrokeCap(Paint.Cap.ROUND);
        iconPaint.setStrokeWidth(dpf2(1.85f));
        iconPaint.setAlpha(Math.round(alpha * 255));
        for (int i = 0; i < 4; ++i) {
            final float cx = x + i * dpf2(3);
            final float h = dpf2(1.2f + (i == 1 ? 1.0f : 0f) + (moving ? 1.35f * (1f + (float) Math.sin(t + i * 1.8f)) : (3 - i) * .8f));
            canvas.drawLine(cx, cy - h, cx, cy + h, iconPaint);
        }
        if (moving) postInvalidateDelayed(40);
        canvas.translate(dp(17), 0);
        author.draw(canvas, 0, cy, textColor, alpha);
        canvas.translate(author.getWidth(), 0);
        title.draw(canvas, 0, cy, textColor, .79f * alpha);
    }

    private float getPillWidth(float maxWidth) {
        return Math.min(maxWidth, dp(16) + getContentWidth(maxWidth));
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        if (this.author == null || this.title == null) return;

        final float alpha = Utilities.clamp01((currentHeight) / dp(21));
        final float scale = bounce.getScale(0.02f);
        if (alpha <= 0) {
            if (glass != null) {
                glass.setAlpha(0);
            }
            return;
        }

        final int padding = dp(12);
        final int maxWidth = Math.max(1, Math.min(Math.min(getWidth() - padding * 2, dp(294)), Math.round(getWidth() * .72f)));

        final boolean balance = this instanceof ProfileBalanceView;
        final boolean strip = profileScene == null && !balance;
        float width = getPillWidth(maxWidth);
        float left = (getWidth() - width) * .5f;
        float contentLeft = left;
        if (paired && (balance ? leadingView : trailingView) != null) {
            final ProfileMusicView track = balance ? leadingView : this;
            final ProfileMusicView wallet = balance ? this : trailingView;
            final float gap = dp(7);
            final float available = Math.max(1f, getWidth() - dp(32) - gap);
            final float rightWidth = wallet.getPillWidth(available * .43f);
            final float leftWidth = track.getPillWidth(Math.min(available - rightWidth, getWidth() * .50f));
            left = (getWidth() - leftWidth - rightWidth - gap) * .5f + (balance ? leftWidth + gap : 0);
            width = balance ? rightWidth : leftWidth;
            contentLeft = left;
        } else if (strip) {
            width = getWidth();
            left = 0;
        } else if (balance && profileScene == null && parentExpanded > 0) {
            width = getPillWidth(Math.min(getWidth() * .44f, maxWidth));
            left = (getWidth() - width) * .5f * (1f - parentExpanded) + (getWidth() - dp(16) - width) * parentExpanded;
            contentLeft = left;
        }
        final float widthDp = getWidth() / AndroidUtilities.density;
        final float half = dpf2(strip ? 12f : balance ? 10.5f : ExInuProfileGlassTone.musicDp(widthDp) * .5f) * alpha;
        rect.set(left, getHeight() / 2f - half, left + width, getHeight() / 2f + half);
        final float rounding = strip ? 0f : half;
        canvas.save();
        canvas.scale(scale, scale, rect.centerX(), getHeight() / 2f);

        if (profileScene != null) {
            pill.draw(canvas, profileScene, this, rect, alpha, textColor == Color.WHITE,
                    Math.max(0f, (1f - scale) * 50f));
        } else if (glass != null) {
            final float radius = rounding;
            if (glassRadius != radius) {
                glassRadius = radius;
                glass.setRadius(radius);
            }
            glass.setBounds((int) rect.left, (int) rect.top, (int) Math.ceil(rect.right), (int) Math.ceil(rect.bottom));
            glass.setAlpha((int) (0xFF * alpha));
            glass.draw(canvas);
        } else {
            final float bgAlpha = hasColorById ? 0.1f : 1f;
            backgroundPaint.setShadowLayer(0, 0, 0, 0);
            int wasAlpha = backgroundPaint.getAlpha();
            backgroundPaint.setAlpha((int) (wasAlpha * alpha * bgAlpha));
            canvas.drawRoundRect(rect, rounding, rounding, backgroundPaint);
            backgroundPaint.setAlpha(wasAlpha);
            if (hasColorById && buttonColor != 0) {
                if (radialGradient == null || radialGradientWidth != rect.width()) {
                    radialGradientWidth = rect.width();
                    radialGradient = new RadialGradient(
                        rect.width() / 2f, dp(17) / 2f, rect.width() * 0.65f,
                        Theme.multAlpha(buttonColor, 0.8f), buttonColor,
                        Shader.TileMode.CLAMP
                    );
                    shaderPaint.setShader(radialGradient);
                }
                matrix.setTranslate(rect.left, rect.top);
                radialGradient.setLocalMatrix(matrix);
                shaderPaint.setAlpha((int) (0xFF * alpha));
                canvas.drawRoundRect(rect, rounding, rounding, shaderPaint);
            }
        }

        clipPath.rewind();
        clipPath.addRoundRect(rect, rounding, rounding, Path.Direction.CW);

        canvas.save();
        canvas.clipPath(clipPath);
        canvas.translate(contentLeft + dp(8), 0);
        drawContent(canvas, alpha);

        canvas.restore();

        canvas.restore();
    }
}
