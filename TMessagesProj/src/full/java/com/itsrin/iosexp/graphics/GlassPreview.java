package com.itsrin.iosexp.graphics;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.RecordingCanvas;
import android.graphics.RectF;
import android.graphics.RenderEffect;
import android.graphics.RenderNode;
import android.graphics.RuntimeShader;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.widget.FrameLayout;
import com.itsrin.iosexp.chat.BackArrow;
import com.itsrin.iosexp.chat.HeaderLayout;
import com.itsrin.iosexp.core.GlassKeeper;
import com.itsrin.iosexp.core.Log;
import com.itsrin.iosexp.core.QualityTier;
import com.itsrin.iosexp.core.StateRegistry;
import com.itsrin.iosexp.utils.Reflect;
import com.itsrin.iosexp.utils.StateMap;
import com.itsrin.iosexp.utils.Util;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public final class GlassPreview extends View {
    private static final int CARD_HEIGHT_DP = 140;
    private static final int CARD_RADIUS_DP = 16;
    private static volatile String error;
    private static RuntimeShader sharedShader;
    private Object avatar;
    private boolean backdropChanged;
    private int backdropKey;
    private RenderNode backdropNode;
    private int badgeCache;
    private boolean broken;
    private int buttonsCache;
    private int capsuleCache;
    private final Path cardClip;
    private int cardClipH;
    private int cardClipW;
    private int cardH;
    private final RectF cardRect;
    private int cardW;
    private boolean cfgSlow;
    private Drawable chevron;
    private boolean dark;
    private long detachedAt;
    private String editLabel;
    private final int[] effectKey;
    private int fadeCache;
    private int fails;
    private int frameNo;
    private final long[] geomKey;
    private int headerCache;
    private String hint;
    private Drawable iconDots;
    private Drawable iconPlus;
    private int lastSig;
    private int lensEffect;
    private long lensGeom;
    private RenderNode lensNode;
    private String listTitle;
    private Drawable mic;
    private final int mode;
    private final RenderNode[] nodes;
    private String online;
    private final Paint paint;
    private final Path path;
    private final RectF rect;
    private int seenEpoch;
    private int sendColor;
    private boolean stockHdr;
    private int tabLensCache;
    private final Paint text;
    private final Runnable tick;
    private String title;
    private float underBarB;
    private float underBarL;
    private float underBarR;
    private float underBarT;
    private float underSlot;
    private Drawable wallpaper;

    private GlassPreview(Context context, int i) {
        super(context);
        this.paint = new Paint(1);
        Paint paint = new Paint(1);
        this.text = paint;
        this.rect = new RectF();
        this.path = new Path();
        this.cardClip = new Path();
        this.cardRect = new RectF();
        this.cardClipW = -1;
        this.cardClipH = -1;
        this.nodes = new RenderNode[4];
        this.dark = true;
        this.title = "";
        this.online = "online";
        this.hint = "Message";
        this.sendColor = -13657089;
        this.lastSig = HeaderLayout.AT_MOST;
        this.tick = new Runnable() { // from class: com.itsrin.iosexp.graphics.GlassPreview.1
            @Override // java.lang.Runnable
            public void run() {
                if ((GlassPreview.access$008(GlassPreview.this) & 7) == 0) {
                    GlassPreview.this.cfgSlow = true;
                }
                int iSignature = GlassPreview.this.signature();
                if (iSignature != GlassPreview.this.lastSig) {
                    GlassPreview.this.lastSig = iSignature;
                    GlassPreview.this.invalidate();
                }
                if (GlassPreview.this.isAttachedToWindow()) {
                    GlassPreview.this.postOnAnimation(this);
                }
            }
        };
        this.effectKey = new int[4];
        this.geomKey = new long[4];
        this.capsuleCache = 1;
        this.badgeCache = 1;
        this.buttonsCache = 1;
        this.headerCache = 1;
        this.fadeCache = 1;
        this.tabLensCache = 1;
        this.seenEpoch = HeaderLayout.AT_MOST;
        this.editLabel = "Edit";
        this.listTitle = "Chats";
        this.mode = i;
        paint.setTypeface(Typeface.create(Typeface.DEFAULT, 1));
        setContentDescription("Liquid glass preview");
        setOutlineProvider(new ViewOutlineProvider() { // from class: com.itsrin.iosexp.graphics.GlassPreview.3
            @Override // android.view.ViewOutlineProvider
            public void getOutline(View view, Outline outline) {
                outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), GlassPreview.radiusFor(view.getWidth(), view.getHeight()));
            }
        });
        setClipToOutline(true);
        loadTheme();
    }

    static /* synthetic */ int access$008(GlassPreview glassPreview) {
        int i = glassPreview.frameNo;
        glassPreview.frameNo = i + 1;
        return i;
    }

    private RenderNode backdrop(float f) {
        int width = getWidth();
        int height = getHeight();
        if (width <= 0 || height <= 0) {
            return null;
        }
        int iIdentityHashCode = (((width * 31) + height) * 31) + (this.dark ? 1 : 0) + (System.identityHashCode(this.wallpaper) * 7) + (this.mode * 13);
        this.backdropChanged = false;
        RenderNode renderNode = this.backdropNode;
        if (renderNode != null && this.backdropKey == iIdentityHashCode) {
            return renderNode;
        }
        if (renderNode == null) {
            this.backdropNode = new RenderNode("glassPreviewBackdrop");
        }
        this.backdropNode.setPosition(0, 0, width, height);
        try {
            drawBackdrop(this.backdropNode.beginRecording(width, height), width, height, f);
            this.backdropNode.endRecording();
            this.backdropKey = iIdentityHashCode;
            this.backdropChanged = true;
            return this.backdropNode;
        } catch (Throwable th) {
            this.backdropNode.endRecording();
            throw th;
        }
    }

    private boolean badgeOn() {
        refreshSwitches();
        return this.badgeCache != 0;
    }

    private void bubble(Canvas canvas, float f, float f2, float f3, float f4, boolean z, float f5) {
        bubble(canvas, f, f2, f3, f4, z, f5, EdgeBlur.EDGE_EXTRA_DP);
    }

    private void bubble(Canvas canvas, float f, float f2, float f3, float f4, boolean z, float f5, float f6) {
        int i;
        int i2;
        this.paint.setStyle(Paint.Style.FILL);
        Paint paint = this.paint;
        if (z) {
            i = -8626970;
        } else {
            i = this.dark ? -13947077 : -1;
        }
        paint.setColor(i);
        this.rect.set(f, f2, f3, f4);
        float f7 = 16.0f * f5;
        canvas.drawRoundRect(this.rect, f7, f7, this.paint);
        Paint paint2 = this.paint;
        if (z) {
            i2 = 1728053247;
        } else {
            i2 = this.dark ? 1442840575 : 1426063360;
        }
        paint2.setColor(i2);
        float f8 = (12.0f * f5) + f;
        this.rect.set(f8, (10.0f * f5) + f2 + f6, f3 - (34.0f * f5), (14.0f * f5) + f2 + f6);
        float f9 = 2.0f * f5;
        canvas.drawRoundRect(this.rect, f9, f9, this.paint);
        this.rect.set(f8, (20.0f * f5) + f2 + f6, f + ((f3 - f) * 0.55f), f2 + (f5 * 24.0f) + f6);
        canvas.drawRoundRect(this.rect, f9, f9, this.paint);
    }

    private boolean capsuleOn() {
        refreshSwitches();
        return this.capsuleCache != 0;
    }

    private static String clientString(Context context, String str, String str2) {
        try {
            Object objCallStatic = Reflect.callStatic(Reflect.cls("org.telegram.messenger.LocaleController"), "getString", str, Integer.valueOf(context.getResources().getIdentifier(str, "string", context.getPackageName())));
            if ((objCallStatic instanceof String) && !((String) objCallStatic).isEmpty()) {
                return (String) objCallStatic;
            }
        } catch (Throwable unused) {
        }
        return str2;
    }

    private void clipToCard(Canvas canvas, float f, float f2) {
        int iRound = Math.round(f);
        int iRound2 = Math.round(f2);
        if (iRound != this.cardClipW || iRound2 != this.cardClipH) {
            this.cardClipW = iRound;
            this.cardClipH = iRound2;
            this.cardRect.set(EdgeBlur.EDGE_EXTRA_DP, EdgeBlur.EDGE_EXTRA_DP, f, f2);
            this.cardClip.reset();
            this.cardClip.addRoundRect(this.cardRect, radiusFor(f, f2), radiusFor(f, f2), Path.Direction.CW);
        }
        canvas.clipPath(this.cardClip);
    }

    public static View create(Context context) {
        return create(context, 0);
    }

    public static View create(final Context context, final int i) {
        error = null;
        if (Build.VERSION.SDK_INT < 33) {
            return null;
        }
        if (Looper.myLooper() != Looper.getMainLooper()) {
            final FrameLayout frameLayoutShell = shell(context);
            new Handler(Looper.getMainLooper()).post(new Runnable() { // from class: com.itsrin.iosexp.graphics.GlassPreview.2
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        frameLayoutShell.addView(new GlassPreview(context, i), new FrameLayout.LayoutParams(-1, -2));
                    } catch (Throwable th) {
                        String unused = GlassPreview.error = th.toString();
                        Log.w("glass preview not created", th);
                    }
                }
            });
            return frameLayoutShell;
        }
        try {
            return host(context, new GlassPreview(context, i));
        } catch (Throwable th) {
            error = th.toString();
            Log.w("glass preview not created", th);
            return null;
        }
    }

    private void draw0(Canvas canvas) {
        float width = getWidth();
        float height = getHeight();
        float fDensity = Util.density();
        int iEpoch = GlassKeeper.epoch();
        if (iEpoch != this.seenEpoch) {
            this.seenEpoch = iEpoch;
            forgetRecords();
        }
        if (getWidth() != this.cardW || getHeight() != this.cardH) {
            this.cardW = getWidth();
            this.cardH = getHeight();
            forgetRecords();
        }
        if (isLayoutRequested()) {
            postInvalidateOnAnimation();
        }
        canvas.save();
        clipToCard(canvas, width, height);
        RenderNode renderNodeBackdrop = (!canvas.isHardwareAccelerated() || this.broken) ? null : backdrop(fDensity);
        if (renderNodeBackdrop != null) {
            canvas.drawRenderNode(renderNodeBackdrop);
        } else {
            drawBackdrop(canvas, width, height, fDensity);
        }
        float f = fDensity * 12.0f;
        if (this.mode == 1) {
            drawList(canvas, width, height, fDensity, f);
            canvas.restore();
            return;
        }
        if (fadeOn()) {
            float f2 = fDensity * 52.0f;
            boolean z = this.dark;
            int i = z ? -14606047 : -1;
            float f3 = z ? 0.72f : 0.68f;
            float[] fArr = {EdgeBlur.EDGE_EXTRA_DP, 0.28f, 0.46f, 0.62f, 0.76f, 0.88f, 0.95f, 1.0f};
            float[] fArr2 = {1.0f, 0.96f, 0.86f, 0.64f, 0.38f, 0.18f, 0.05f, EdgeBlur.EDGE_EXTRA_DP};
            int[] iArr = new int[8];
            for (int i2 = 0; i2 < 8; i2++) {
                iArr[i2] = (16777215 & i) | (Math.round((fArr2[i2] * f3) * 255.0f) << 24);
            }
            this.paint.setStyle(Paint.Style.FILL);
            this.paint.setShader(new LinearGradient(EdgeBlur.EDGE_EXTRA_DP, EdgeBlur.EDGE_EXTRA_DP, EdgeBlur.EDGE_EXTRA_DP, f2, iArr, fArr, Shader.TileMode.CLAMP));
            canvas.drawRect(EdgeBlur.EDGE_EXTRA_DP, EdgeBlur.EDGE_EXTRA_DP, width, f2, this.paint);
            this.paint.setShader(null);
        }
        float f4 = fDensity * 10.0f;
        float f5 = fDensity * 46.0f;
        boolean zBadgeOn = badgeOn();
        boolean zCapsuleOn = capsuleOn();
        float f6 = f + ((zBadgeOn ? 66 : 44) * fDensity);
        this.stockHdr = !zCapsuleOn;
        float f7 = fDensity * 8.0f;
        float fMax = Math.max(EdgeBlur.EDGE_EXTRA_DP, Math.min(170.0f * fDensity, (width - (((66.0f * fDensity) + f) * 2.0f)) - f7));
        float f8 = (width - fMax) / 2.0f;
        float f9 = width - f;
        float f10 = f9 - f5;
        float fMax2 = Math.max(f6 + (4.0f * fDensity), f10);
        float f11 = f4 + f5;
        pill(canvas, 0, f, f4, f6, f11);
        if (zCapsuleOn && fMax >= 24.0f * fDensity) {
            pill(canvas, 1, f8, f4, f8 + fMax, f11);
        }
        if (this.stockHdr) {
            float f12 = fDensity * 6.0f;
            float f13 = f6 + f12;
            float fMax3 = Math.max(f13 + (60.0f * fDensity), f10 - f12);
            pill(canvas, 1, f13, f4, fMax3, f11);
            pill(canvas, 2, f10, f4, f9, f11);
            float f14 = f13 + (3.0f * fDensity);
            float f15 = f14 + (f5 - f12) + f7;
            fMax = Math.max(EdgeBlur.EDGE_EXTRA_DP, (fMax3 - f15) - f7);
            fMax2 = f14;
            f8 = f15;
        }
        float f16 = 48.0f * fDensity;
        float fMax4 = Math.max(f11 + (6.0f * fDensity), (height - f4) - f16);
        pill(canvas, 3, f, fMax4, Math.max((40.0f * fDensity) + f, f9 - (56.0f * fDensity)), fMax4 + f16);
        drawContent(canvas, width, height, fDensity, f, f4, f5, f6, f8, fMax, fMax2, EdgeBlur.EDGE_EXTRA_DP, fMax4, zBadgeOn);
        canvas.restore();
    }

    private void drawAvatar(Canvas canvas, float f, float f2, float f3) {
        String upperCase;
        Object obj = this.avatar;
        if (obj != null) {
            Reflect.call(obj, "setRoundRadius", Integer.valueOf(Math.round(f3 / 2.0f)));
            Reflect.call(this.avatar, "setImageCoords", Float.valueOf(f), Float.valueOf(f2), Float.valueOf(f3), Float.valueOf(f3));
            if (Reflect.call(this.avatar, "draw", canvas) != null) {
                return;
            }
        }
        this.paint.setStyle(Paint.Style.FILL);
        this.paint.setColor(-8626970);
        float f4 = f3 / 2.0f;
        float f5 = f + f4;
        float f6 = f2 + f4;
        canvas.drawCircle(f5, f6, f4, this.paint);
        this.text.setColor(-1);
        this.text.setTextSize(Util.density() * 18.0f);
        this.text.setTextAlign(Paint.Align.CENTER);
        if (this.title.isEmpty()) {
            upperCase = "";
        } else {
            String str = this.title;
            upperCase = str.substring(0, str.offsetByCodePoints(0, 1)).toUpperCase();
        }
        canvas.drawText(upperCase, f5, f6 + (Util.density() * 6.5f), this.text);
    }

    private void drawBackdrop(Canvas canvas, float f, float f2, float f3) {
        Drawable drawable = this.wallpaper;
        boolean z = false;
        if (drawable != null) {
            try {
                if (!(drawable instanceof BitmapDrawable) || drawable.getIntrinsicWidth() <= 0 || this.wallpaper.getIntrinsicHeight() <= 0) {
                    this.wallpaper.setBounds(0, 0, (int) f, (int) f2);
                } else {
                    float fMax = Math.max(f / this.wallpaper.getIntrinsicWidth(), f2 / this.wallpaper.getIntrinsicHeight());
                    int iCeil = (int) Math.ceil(this.wallpaper.getIntrinsicWidth() * fMax);
                    int iCeil2 = (int) Math.ceil(this.wallpaper.getIntrinsicHeight() * fMax);
                    int i = (int) ((f - iCeil) / 2.0f);
                    int i2 = (int) ((f2 - iCeil2) / 2.0f);
                    this.wallpaper.setBounds(i, i2, iCeil + i, iCeil2 + i2);
                }
                this.wallpaper.setAlpha(255);
                try {
                    this.wallpaper.draw(canvas);
                    z = true;
                } catch (Throwable unused) {
                }
            } catch (Throwable unused2) {
            }
        }
        if (z) {
            return;
        }
        Paint paint = this.paint;
        boolean z2 = this.dark;
        paint.setShader(new LinearGradient(EdgeBlur.EDGE_EXTRA_DP, EdgeBlur.EDGE_EXTRA_DP, f, f2, z2 ? -15326918 : -4598798, z2 ? -12965282 : -1452555, Shader.TileMode.CLAMP));
        canvas.drawRect(EdgeBlur.EDGE_EXTRA_DP, EdgeBlur.EDGE_EXTRA_DP, f, f2, this.paint);
        this.paint.setShader(null);
    }

    private void drawContent(Canvas canvas, float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8, float f9, float f10, float f11, float f12, boolean z) {
        boolean z2 = this.dark;
        int i = z2 ? -1 : -16777216;
        int i2 = z2 ? -1426063361 : -1728053248;
        float f13 = f6 / 2.0f;
        float f14 = f5 + f13;
        if (this.chevron == null) {
            this.chevron = new BackArrow.Chevron();
        }
        this.chevron.setColorFilter(new PorterDuffColorFilter(i, PorterDuff.Mode.SRC_IN));
        float f15 = f4 + (z ? 16.0f * f3 : f3 * 22.0f);
        float f16 = f3 * 12.0f;
        this.chevron.setBounds(Math.round(f15 - f16), Math.round(f14 - f16), Math.round(f15 + f16), Math.round(f14 + f16));
        this.chevron.draw(canvas);
        if (z) {
            this.paint.setStyle(Paint.Style.FILL);
            this.paint.setColor(-1);
            float f17 = 10.0f * f3;
            this.rect.set(f4 + (28.0f * f3), f14 - f17, f7 - (8.0f * f3), f14 + f17);
            canvas.drawRoundRect(this.rect, f17, f17, this.paint);
            this.text.setColor(-16777216);
            this.text.setTextSize(13.0f * f3);
            this.text.setTextAlign(Paint.Align.CENTER);
            canvas.drawText("10", this.rect.centerX(), this.rect.centerY() + (4.6f * f3), this.text);
        }
        this.text.setColor(i);
        float f18 = 15.0f * f3;
        this.text.setTextSize(f18);
        if (this.stockHdr) {
            this.text.setTextAlign(Paint.Align.LEFT);
        }
        boolean z3 = this.stockHdr;
        float f19 = z3 ? f8 : f8 + (f9 / 2.0f);
        canvas.drawText(ellipsize(this.title, z3 ? f9 : f9 - (20.0f * f3), this.text), f19, f14 - (1.5f * f3), this.text);
        this.text.setTypeface(Typeface.DEFAULT);
        this.text.setColor(i2);
        this.text.setTextSize(f16);
        canvas.drawText(ellipsize(this.online, f9, this.text), f19, (14.0f * f3) + f14, this.text);
        this.text.setTypeface(Typeface.create(Typeface.DEFAULT, 1));
        this.text.setTextAlign(Paint.Align.CENTER);
        if (this.stockHdr) {
            drawAvatar(canvas, f10, f5 + (3.0f * f3), f6 - (6.0f * f3));
            this.paint.setStyle(Paint.Style.FILL);
            this.paint.setColor(i);
            float f20 = (f - f4) - f13;
            for (int i3 = -1; i3 <= 1; i3++) {
                canvas.drawCircle(f20, (i3 * 6 * f3) + f14, 1.7f * f3, this.paint);
            }
        } else {
            drawAvatar(canvas, f10, f5, f6);
        }
        this.text.setTypeface(Typeface.DEFAULT);
        this.text.setColor(i2);
        this.text.setTextSize(f18);
        this.text.setTextAlign(Paint.Align.LEFT);
        canvas.drawText(this.hint, f4 + (22.0f * f3), f12 + (29.0f * f3), this.text);
        this.text.setTypeface(Typeface.create(Typeface.DEFAULT, 1));
        float f21 = 24.0f * f3;
        float f22 = (f - f4) - f21;
        float f23 = f12 + f21;
        this.paint.setColor(this.sendColor);
        canvas.drawCircle(f22, f23, f21, this.paint);
        Drawable drawable = this.mic;
        if (drawable != null) {
            int intrinsicWidth = drawable.getIntrinsicWidth() > 0 ? this.mic.getIntrinsicWidth() : Util.dp(24.0d);
            int intrinsicHeight = this.mic.getIntrinsicHeight() > 0 ? this.mic.getIntrinsicHeight() : Util.dp(24.0d);
            this.mic.setColorFilter(new PorterDuffColorFilter(-1, PorterDuff.Mode.SRC_IN));
            float f24 = intrinsicWidth / 2.0f;
            float f25 = intrinsicHeight / 2.0f;
            this.mic.setBounds(Math.round(f22 - f24), Math.round(f23 - f25), Math.round(f22 + f24), Math.round(f23 + f25));
            this.mic.draw(canvas);
        }
        this.text.setTextAlign(Paint.Align.CENTER);
    }

    private void drawIcon(Canvas canvas, Drawable drawable, float f, float f2, int i) {
        if (drawable == null) {
            return;
        }
        int intrinsicWidth = drawable.getIntrinsicWidth() > 0 ? drawable.getIntrinsicWidth() : Util.dp(24.0d);
        int intrinsicHeight = drawable.getIntrinsicHeight() > 0 ? drawable.getIntrinsicHeight() : Util.dp(24.0d);
        drawable.setColorFilter(new PorterDuffColorFilter(i, PorterDuff.Mode.SRC_IN));
        float f3 = intrinsicWidth / 2.0f;
        float f4 = intrinsicHeight / 2.0f;
        drawable.setBounds(Math.round(f - f3), Math.round(f2 - f4), Math.round(f + f3), Math.round(f2 + f4));
        drawable.draw(canvas);
    }

    private void drawList(Canvas canvas, float f, float f2, float f3, float f4) {
        float f5;
        float f6;
        boolean zListButtonsOn = listButtonsOn();
        boolean z = !headerOn();
        int i = this.dark ? -1 : -16777216;
        float f7 = f3 * 10.0f;
        float f8 = f3 * 46.0f;
        this.text.setTextAlign(Paint.Align.CENTER);
        this.text.setTextSize(15.0f * f3);
        float fMeasureText = this.text.measureText(this.editLabel) + (30.0f * f3);
        float f9 = f8 / 2.0f;
        float f10 = f7 + f9;
        float f11 = f - f4;
        float f12 = f11 - f8;
        float f13 = f12 - (8.0f * f3);
        float f14 = f13 - f8;
        if (z) {
            this.paint.setStyle(Paint.Style.FILL);
            this.paint.setShadowLayer(EdgeBlur.EDGE_EXTRA_DP, EdgeBlur.EDGE_EXTRA_DP, EdgeBlur.EDGE_EXTRA_DP, 0);
            this.paint.setColor(this.dark ? -14737633 : -1);
            canvas.drawRect(EdgeBlur.EDGE_EXTRA_DP, EdgeBlur.EDGE_EXTRA_DP, f, f7 + f8 + (f3 * 6.0f), this.paint);
        }
        if (zListButtonsOn) {
            float f15 = f7 + f8;
            pill(canvas, 0, f4, f7, f4 + fMeasureText, f15);
            pill(canvas, 1, f14, f7, f13, f15);
            pill(canvas, 2, f12, f7, f11, f15);
        }
        this.text.setColor(i);
        if (zListButtonsOn) {
            canvas.drawText(this.editLabel, f4 + (fMeasureText / 2.0f), f10 + (5.5f * f3), this.text);
        }
        this.text.setTextSize(17.0f * f3);
        canvas.drawText(this.listTitle, f / 2.0f, f10 + (f3 * 6.0f), this.text);
        if (zListButtonsOn) {
            drawIcon(canvas, this.iconPlus, (f14 + f13) / 2.0f, f10, i);
        }
        Drawable drawable = this.iconDots;
        if (zListButtonsOn) {
            f5 = f11;
            f6 = (f12 + f5) / 2.0f;
        } else {
            f5 = f11;
            f6 = f5 - f9;
        }
        drawIcon(canvas, drawable, f6, f10, i);
        float f16 = f3 * 52.0f;
        float f17 = (f2 - f7) - f16;
        float f18 = f17 + f16;
        pill(canvas, 3, f4, f17, f5, f18);
        float f19 = (f - (f4 * 2.0f)) / 4.0f;
        this.paint.setStyle(Paint.Style.FILL);
        boolean zTabLensOn = tabLensOn();
        for (int i2 = 0; i2 < 4; i2++) {
            float f20 = f4 + ((i2 + 0.5f) * f19);
            if (i2 != 0 || !zTabLensOn) {
                slotIcon(canvas, f20, f17, i2 == 0 ? -11688961 : this.dark ? -1996488705 : -2013265920, f3);
            }
        }
        if (zTabLensOn) {
            float f21 = 58.0f * f3;
            float f22 = f21 / 2.0f;
            this.underBarL = f4;
            this.underBarT = f17;
            this.underBarR = f5;
            this.underBarB = f18;
            this.underSlot = f19;
            float f23 = (f21 - f16) / 2.0f;
            drawTabLens(canvas, f4, f17 - f23, f4 + f19, f18 + f23, f22, f4 + (f19 * 0.5f), f17 + (20.0f * f3), f3);
        }
        this.text.setTextAlign(Paint.Align.CENTER);
    }

    private void drawTabLens(Canvas canvas, float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8) {
        boolean zLens;
        float f9;
        if (LiquidGlass.enabled && !this.broken && canvas.isHardwareAccelerated()) {
            try {
                zLens = lens(canvas, f, f2, f3, f4, f5, 0, f8);
            } catch (Throwable th) {
                fail(th, "tab bar lens failed: flat glass");
                zLens = false;
            }
        } else {
            zLens = false;
        }
        if (zLens) {
            f9 = f5;
        } else {
            this.paint.setStyle(Paint.Style.FILL);
            this.paint.setShader(null);
            this.paint.setColor(this.dark ? 587202559 : 570425344);
            this.rect.set(f, f2, f3, f4);
            f9 = f5;
            canvas.drawRoundRect(this.rect, f9, f9, this.paint);
        }
        canvas.save();
        this.path.reset();
        this.path.addRoundRect(new RectF(f, f2, f3, f4), f9, f9, Path.Direction.CW);
        canvas.clipPath(this.path);
        canvas.translate(f6, f7);
        canvas.scale(1.45f, 1.45f);
        canvas.translate(-f6, -f7);
        this.paint.setStyle(Paint.Style.FILL);
        this.paint.setShader(null);
        this.paint.setColor(-11688961);
        canvas.drawCircle(f6, f7, 9.0f * f8, this.paint);
        float f10 = 14.0f * f8;
        this.rect.set(f6 - f10, (16.0f * f8) + f7, f10 + f6, (19.0f * f8) + f7);
        float f11 = 1.5f * f8;
        canvas.drawRoundRect(this.rect, f11, f11, this.paint);
        canvas.restore();
        this.paint.setStyle(Paint.Style.FILL);
    }

    private void drawUnderLens(Canvas canvas, float f) {
        if (this.underBarR <= this.underBarL) {
            return;
        }
        float f2 = (this.underBarB - this.underBarT) / 2.0f;
        this.paint.setStyle(Paint.Style.FILL);
        this.paint.setShader(null);
        this.paint.setColor(this.dark ? 1930695706 : -2130706433);
        this.rect.set(this.underBarL, this.underBarT, this.underBarR, this.underBarB);
        canvas.drawRoundRect(this.rect, f2, f2, this.paint);
        for (int i = 1; i < 4; i++) {
            slotIcon(canvas, this.underBarL + (this.underSlot * (i + 0.5f)), this.underBarT, this.dark ? -1996488705 : -2013265920, f);
        }
    }

    private static String ellipsize(String str, float f, Paint paint) {
        if (str == null || str.isEmpty()) {
            return "";
        }
        if (paint.measureText(str) <= f) {
            return str;
        }
        return str.substring(0, Math.max(0, paint.breakText(str, true, Math.max(EdgeBlur.EDGE_EXTRA_DP, f - paint.measureText("…")), null))) + "…";
    }

    private boolean fadeOn() {
        refreshSwitches();
        return this.fadeCache != 0;
    }

    private static boolean fadeOn0() {
        try {
            return StateRegistry.CFG_RAW.b("ios_fade", true);
        } catch (Throwable unused) {
            return true;
        }
    }

    private void fail(Throwable th, String str) {
        int i = this.fails + 1;
        this.fails = i;
        this.broken = i > 3;
        if (i == 1) {
            Log.w(str, th);
        }
        if (this.broken) {
            return;
        }
        postInvalidateDelayed(150L);
    }

    private void forgetRecords() {
        this.backdropNode = null;
        this.backdropKey = 0;
        for (int i = 0; i < this.nodes.length; i++) {
            this.geomKey[i] = 0;
            this.effectKey[i] = 0;
        }
        this.fails = 0;
        this.broken = false;
        this.lastSig = HeaderLayout.AT_MOST;
        invalidate();
    }

    private boolean headerOn() {
        refreshSwitches();
        return this.headerCache != 0;
    }

    private static boolean headerOn0() {
        try {
            return StateRegistry.CFG_RAW.b("ios_dialogs_header", true);
        } catch (Throwable unused) {
            return true;
        }
    }

    private static View host(Context context, View view) {
        FrameLayout frameLayoutShell = shell(context);
        frameLayoutShell.addView(view, new FrameLayout.LayoutParams(-1, -2));
        return frameLayoutShell;
    }

    private boolean lens(Canvas canvas, float f, float f2, float f3, float f4, float f5, int i, float f6) {
        int iRound = Math.round(f3 - f);
        int iRound2 = Math.round(f4 - f2);
        if (iRound < 2 || iRound2 < 2) {
            return false;
        }
        if (this.lensNode == null) {
            this.lensNode = new RenderNode("glassPreviewLens");
            this.lensGeom = 0L;
            this.lensEffect = 0;
        }
        long jRound = (((((((long) Math.round(f)) * 73856093) ^ (((long) Math.round(f2)) * 19349663)) ^ (((long) iRound) * 83492791)) ^ (((long) iRound2) * 2654435761L)) ^ (((long) getWidth()) * 40503)) ^ (((long) getHeight()) * 6151);
        RenderNode renderNode = this.backdropNode;
        if (renderNode == null) {
            return false;
        }
        if (this.lensGeom != jRound || this.backdropChanged) {
            this.lensNode.setPosition(Math.round(f), Math.round(f2), Math.round(f) + iRound, Math.round(f2) + iRound2);
            Outline outline = new Outline();
            outline.setRoundRect(0, 0, iRound, iRound2, f5);
            this.lensNode.setOutline(outline);
            this.lensNode.setClipToOutline(true);
            RecordingCanvas recordingCanvasBeginRecording = this.lensNode.beginRecording(iRound, iRound2);
            try {
                recordingCanvasBeginRecording.translate(-Math.round(f), -Math.round(f2));
                recordingCanvasBeginRecording.drawRenderNode(renderNode);
                drawUnderLens(recordingCanvasBeginRecording, f6);
                this.lensNode.endRecording();
                this.lensGeom = jRound;
                this.lensEffect = 0;
            } catch (Throwable th) {
                this.lensNode.endRecording();
                throw th;
            }
        }
        RuntimeShader runtimeShader = sharedShader;
        if (runtimeShader == null) {
            runtimeShader = new RuntimeShader("uniform shader img;\nuniform float2 resolution;   // node size\nuniform float2 center;       // shape centre\nuniform float2 halfSize;     // half width / height\nuniform float radius;\nuniform float edgeDist;      // width of the lens band\nuniform float mag;           // displacement at the very edge\nuniform float band;\nuniform float vibrance;\nuniform float4 fg;           // tint, premultiplied\nuniform float optics;        // 0 off, 0.6 soft, 1 normal, 1.5 strong\nuniform float disp;          // 1 = colour fringe (six extra taps), 0 = none (quality tier Medium / Low)\nuniform float lite;          // 1 = cheapest glass: no adaptive-contrast side taps (quality tier Low), 0 = full\nuniform float dpx;           // 1dp in node pixels\nuniform float rimGain;       // thin specular line gain (13.2+ draws its own rim, so less here)\nuniform float2 lightDir;     // unit vector TOWARDS the key light (screen space, y down)\nuniform float tintK;         // how much of the dark glass tint is kept (1 = the client's own tint, small = clear glass)\n\nfloat sdRect(float2 p) {\n  float2 q = abs(p) - halfSize + radius;\n  return length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - radius;\n}\n\nfloat2 sdGrad(float2 p) {\n  float2 q = abs(p) - halfSize + radius;\n  float2 n;\n  if (q.x > 0.0 && q.y > 0.0) {\n    n = q / max(length(q), 0.0001);\n  } else if (q.x > q.y) {\n    n = float2(1.0, 0.0);\n  } else {\n    n = float2(0.0, 1.0);\n  }\n  if (p.x < 0.0) n.x = -n.x;\n  if (p.y < 0.0) n.y = -n.y;\n  return n;\n}\n\nfloat bzA(float a1, float a2) { return 1.0 - 3.0 * a2 + 3.0 * a1; }\nfloat bzB(float a1, float a2) { return 3.0 * a2 - 6.0 * a1; }\nfloat bzC(float a1) { return 3.0 * a1; }\nfloat bzCalc(float t, float a1, float a2) { return ((bzA(a1, a2) * t + bzB(a1, a2)) * t + bzC(a1)) * t; }\nfloat bzSlope(float t, float a1, float a2) { return 3.0 * bzA(a1, a2) * t * t + 2.0 * bzB(a1, a2) * t + bzC(a1); }\n\nfloat bezierPoint(float x) {\n  const float x1 = 0.816137566137566;\n  const float y1 = 0.20502645502645533;\n  const float x2 = 0.5806878306878306;\n  const float y2 = 0.873015873015873;\n  float t = x;\n  for (int i = 0; i < 4; i++) {\n    float s = bzSlope(t, x1, x2);\n    if (s != 0.0) t -= (bzCalc(t, x1, x2) - x) / s;\n  }\n  float v = bzCalc(t, y1, y2);\n  return v >= 0.997 ? 1.0 : v;\n}\n\nfloat luma(float3 c) { return dot(c, float3(0.2126, 0.7152, 0.0722)); }\n\nfloat2 clampUv(float2 uv, float2 lo, float2 hi) {\n  return clamp(uv, lo, hi);\n}\n\nhalf4 main(float2 frag) {\n  float2 lo = max(center - halfSize + 0.5, float2(0.5));\n  float2 hi = max(min(center + halfSize - 0.5, resolution - 0.5), lo);\n  bool lightTint = fg.a > 0.02 && luma(fg.rgb / fg.a) > 0.5;      // light glass (worked out once; used by the fringe and the contrast step)\n  float2 p = frag - center;\n  float sd = sdRect(p);\n  float2 uv = frag;\n  float2 n = float2(0.0);\n  float w = 0.0;\n  float m = 0.0;\n  {\n    float d = max(-sd, 0.0);\n    w = clamp(1.0 - d / edgeDist, 0.0, 1.0);\n    if (w > 0.0) {\n      n = sdGrad(p);\n      m = bezierPoint(w);\n      float t = clamp((band - d) / band, 0.0, 1.0);\n      float boost = 1.0 + t * t * (3.0 - 2.0 * t) * 0.5;\n      uv -= n * (m * mag * boost);\n    }\n  }\n  uv = clampUv(uv, lo, hi);\n  float4 c = float4(img.eval(uv));\n\n  if (optics > 0.0 && disp > 0.5 && w > 0.0) {\n    float2 o = n * (m * mag * (lightTint ? 0.05 : 0.10) * optics);\n    float3 acc = float3(0.3451438, 0.0195822, 0.0000476) * float4(img.eval(clampUv(uv - o, lo, hi))).rgb\n               + float3(0.3671203, 0.0916364, 0.0009800) * float4(img.eval(clampUv(uv - o * 0.6666667, lo, hi))).rgb\n               + float3(0.2106365, 0.2313091, 0.0108827) * float4(img.eval(clampUv(uv - o * 0.3333333, lo, hi))).rgb\n               + float3(0.0651892, 0.3149446, 0.0651892) * c.rgb\n               + float3(0.0108827, 0.2313091, 0.2106365) * float4(img.eval(clampUv(uv + o * 0.3333333, lo, hi))).rgb\n               + float3(0.0009800, 0.0916364, 0.3671203) * float4(img.eval(clampUv(uv + o * 0.6666667, lo, hi))).rgb\n               + float3(0.0000476, 0.0195822, 0.3451438) * float4(img.eval(clampUv(uv + o, lo, hi))).rgb;\n    float3 dd = acc - c.rgb;\n    float dl = dot(dd, float3(0.2126, 0.7152, 0.0722));\n    c.rgb = c.rgb + float3(dl) + (dd - float3(dl)) * (0.5 * w * w);\n  }\n\n  if (c.a > 0.0) {\n    float3 rgb = c.rgb / c.a;\n    if (vibrance > 0.0) {\n      float3 o = float3(\n         2.6705 * rgb.r - 1.1088 * rgb.g - 0.1117 * rgb.b + 0.05,\n        -0.3295 * rgb.r + 1.8914 * rgb.g - 0.1119 * rgb.b + 0.05,\n        -0.3297 * rgb.r - 1.1084 * rgb.g + 2.8881 * rgb.b + 0.05);\n      rgb = mix(rgb, clamp(o, 0.0, 1.0), vibrance * 0.15);\n    }\n    float sat = max(max(rgb.r, rgb.g), rgb.b) - min(min(rgb.r, rgb.g), rgb.b);\n    rgb = mix(rgb, float3(luma(rgb)), 0.45 * smoothstep(0.25, 0.8, sat));\n    float lg = luma(rgb);\n    float ch = max(max(rgb.r, rgb.g), rgb.b) - min(min(rgb.r, rgb.g), rgb.b);\n    if (ch > 0.30) rgb = clamp(float3(lg) + (rgb - float3(lg)) * (0.30 / ch), 0.0, 1.0);\n    c = float4(rgb * c.a, c.a);\n  }\n\n  float lumA = 0.5;\n  float tone = 0.5;\n  float toneScale = 1.0;\n  float fgS = 1.0;\n  if (optics > 0.0) {\n    float a0 = max(c.a, 0.001);\n    float l0 = luma(c.rgb / a0);\n    if (lite > 0.5) {\n      lumA = l0;                                           // quality Low: no side samples\n    } else {\n      float dx = halfSize.x * 0.45;\n      float l1 = luma(float4(img.eval(clampUv(float2(center.x - dx, uv.y), lo, hi))).rgb);\n      float l2 = luma(float4(img.eval(clampUv(float2(center.x + dx, uv.y), lo, hi))).rgb);\n      lumA = mix(l0, 0.5 * (l1 + l2), 0.5);\n    }\n    if (fg.a > 0.02) {\n      tone = lightTint ? 1.0 : 0.0;\n      toneScale = tone < 0.5 ? 0.6 : 1.0;                 // dark glass carries softer highlights\n      fgS = tone > 0.5 ? 1.0 - 0.40 * min(optics, 1.0) : tintK;\n      float kmax = tone > 0.5 ? 0.30 : 0.12 + 0.25 * (1.0 - tintK);   // clearer glass: bright content behind it is pulled down instead\n      float k = optics * kmax * smoothstep(0.25, 0.9, abs(tone - lumA)) * min(1.0, fg.a * 2.0);\n      c.rgb = mix(c.rgb, float3(tone) * c.a, k);\n    }\n  }\n\n  float4 fgE = fg * fgS;\n  float3 outRGB = fgE.rgb + c.rgb * (1.0 - fgE.a);\n  float outA = fgE.a + (1.0 - fgE.a) * c.a;\n\n  if (optics > 0.0 && w > 0.0) {\n    float d = max(-sd, 0.0);\n    float f1 = max(dot(n, lightDir), 0.0);\n    float f2 = max(dot(n, -lightDir), 0.0);\n    float sigma = max(0.9 * dpx, 1.25);\n    float ridge = exp(-(d * d) / (2.0 * sigma * sigma)) * min(1.0, 0.9 * dpx / sigma);\n    float glow = exp(-d / max(5.0 * dpx, 1.25));\n    float fres = w * w * w;\n    float spec = ridge * (pow(f1, 1.6) + 0.45 * (f2 * f2)) * rimGain;\n    float soft = glow * (0.04 + 0.07 * pow(f1, 1.2));\n    float bright = smoothstep(0.55, 0.95, lumA);\n    float hi = (0.60 * spec + soft + 0.07 * fres) * optics * toneScale * mix(1.0, 0.55, bright);\n    hi = min(hi, 0.55);\n    if (tone > 0.5) hi *= 0.35;                              // light glass: much calmer reflections\n    float sh = glow * f2 * 0.16 * bright * optics;\n    float tw = max(0.7 * dpx, 1.25);\n    float edgeLine = exp(-(d * d) / (2.0 * tw * tw)) * min(1.0, 0.7 * dpx / tw);\n    sh += (tone > 0.5 ? 0.6 : 0.0) * edgeLine * (0.08 + 0.14 * f2) * optics;\n    outRGB = outRGB * (1.0 - min(sh, 0.5)) + float3(hi) * outA;\n\n    outRGB = min(outRGB, float3(outA));\n  }\n  return half4(half3(outRGB), half(outA));\n}\n");
            sharedShader = runtimeShader;
        }
        RuntimeShader runtimeShader2 = runtimeShader;
        int iSignature = (signature() * 31) + i + 7;
        if (this.lensEffect == iSignature && iSignature != 0) {
            canvas.drawRenderNode(this.lensNode);
            return true;
        }
        float f7 = iRound;
        float f8 = iRound2;
        float f9 = f7 / 2.0f;
        float f10 = f8 / 2.0f;
        LiquidGlass.drive(runtimeShader2, f7, f8, f9, f10, f9, f10, f5, f6, i, 1.0f, 2.0f);
        float f11 = LiquidGlass.blurK * 20.0f * f6;
        RenderEffect renderEffectCreateRuntimeShaderEffect = RenderEffect.createRuntimeShaderEffect(runtimeShader2, "img");
        RenderNode renderNode2 = this.lensNode;
        if (f11 >= 0.5f) {
            renderEffectCreateRuntimeShaderEffect = RenderEffect.createChainEffect(renderEffectCreateRuntimeShaderEffect, RenderEffect.createBlurEffect(f11, f11, Shader.TileMode.CLAMP));
        }
        renderNode2.setRenderEffect(renderEffectCreateRuntimeShaderEffect);
        this.lensEffect = iSignature == 0 ? 1 : iSignature;
        canvas.drawRenderNode(this.lensNode);
        return true;
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r3v5, types: [int[]] */
    /* JADX WARN: Type inference failed for: r9v3 */
    /* JADX WARN: Type inference failed for: r9v4 */
    /* JADX WARN: Type inference failed for: r9v5 */
    private boolean liquid(Canvas canvas, int i, float f, float f2, float f3, float f4, float f5, int i2, float f6) {
        boolean z;
        boolean z2;
        int iRound = Math.round(f3 - f);
        int iRound2 = Math.round(f4 - f2);
        if (iRound < 2 || iRound2 < 2) {
            return false;
        }
        RenderNode[] renderNodeArr = this.nodes;
        RenderNode renderNode = renderNodeArr[i];
        if (renderNode == null) {
            renderNode = new RenderNode("glassPreview" + i);
            renderNodeArr[i] = renderNode;
            this.geomKey[i] = 0;
            this.effectKey[i] = 0;
        }
        RenderNode renderNode2 = renderNode;
        long jRound = (((((((long) Math.round(f)) * 73856093) ^ (((long) Math.round(f2)) * 19349663)) ^ (((long) iRound) * 83492791)) ^ (((long) iRound2) * 2654435761L)) ^ (((long) getWidth()) * 40503)) ^ (((long) getHeight()) * 6151);
        RenderNode renderNode3 = this.backdropNode;
        if (renderNode3 == null) {
            return false;
        }
        if (this.geomKey[i] != jRound || this.backdropChanged) {
            renderNode2.setPosition(Math.round(f), Math.round(f2), Math.round(f) + iRound, Math.round(f2) + iRound2);
            Outline outline = new Outline();
            z = true;
            outline.setRoundRect(0, 0, iRound, iRound2, f5);
            renderNode2.setOutline(outline);
            renderNode2.setClipToOutline(true);
            RecordingCanvas recordingCanvasBeginRecording = renderNode2.beginRecording(iRound, iRound2);
            try {
                recordingCanvasBeginRecording.translate(-Math.round(f), -Math.round(f2));
                recordingCanvasBeginRecording.drawRenderNode(renderNode3);
                renderNode2.endRecording();
                this.geomKey[i] = jRound;
                this.effectKey[i] = 0;
            } catch (Throwable th) {
                renderNode2.endRecording();
                throw th;
            }
        } else {
            z = true;
        }
        RuntimeShader runtimeShader = sharedShader;
        if (runtimeShader == null) {
            runtimeShader = new RuntimeShader("uniform shader img;\nuniform float2 resolution;   // node size\nuniform float2 center;       // shape centre\nuniform float2 halfSize;     // half width / height\nuniform float radius;\nuniform float edgeDist;      // width of the lens band\nuniform float mag;           // displacement at the very edge\nuniform float band;\nuniform float vibrance;\nuniform float4 fg;           // tint, premultiplied\nuniform float optics;        // 0 off, 0.6 soft, 1 normal, 1.5 strong\nuniform float disp;          // 1 = colour fringe (six extra taps), 0 = none (quality tier Medium / Low)\nuniform float lite;          // 1 = cheapest glass: no adaptive-contrast side taps (quality tier Low), 0 = full\nuniform float dpx;           // 1dp in node pixels\nuniform float rimGain;       // thin specular line gain (13.2+ draws its own rim, so less here)\nuniform float2 lightDir;     // unit vector TOWARDS the key light (screen space, y down)\nuniform float tintK;         // how much of the dark glass tint is kept (1 = the client's own tint, small = clear glass)\n\nfloat sdRect(float2 p) {\n  float2 q = abs(p) - halfSize + radius;\n  return length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - radius;\n}\n\nfloat2 sdGrad(float2 p) {\n  float2 q = abs(p) - halfSize + radius;\n  float2 n;\n  if (q.x > 0.0 && q.y > 0.0) {\n    n = q / max(length(q), 0.0001);\n  } else if (q.x > q.y) {\n    n = float2(1.0, 0.0);\n  } else {\n    n = float2(0.0, 1.0);\n  }\n  if (p.x < 0.0) n.x = -n.x;\n  if (p.y < 0.0) n.y = -n.y;\n  return n;\n}\n\nfloat bzA(float a1, float a2) { return 1.0 - 3.0 * a2 + 3.0 * a1; }\nfloat bzB(float a1, float a2) { return 3.0 * a2 - 6.0 * a1; }\nfloat bzC(float a1) { return 3.0 * a1; }\nfloat bzCalc(float t, float a1, float a2) { return ((bzA(a1, a2) * t + bzB(a1, a2)) * t + bzC(a1)) * t; }\nfloat bzSlope(float t, float a1, float a2) { return 3.0 * bzA(a1, a2) * t * t + 2.0 * bzB(a1, a2) * t + bzC(a1); }\n\nfloat bezierPoint(float x) {\n  const float x1 = 0.816137566137566;\n  const float y1 = 0.20502645502645533;\n  const float x2 = 0.5806878306878306;\n  const float y2 = 0.873015873015873;\n  float t = x;\n  for (int i = 0; i < 4; i++) {\n    float s = bzSlope(t, x1, x2);\n    if (s != 0.0) t -= (bzCalc(t, x1, x2) - x) / s;\n  }\n  float v = bzCalc(t, y1, y2);\n  return v >= 0.997 ? 1.0 : v;\n}\n\nfloat luma(float3 c) { return dot(c, float3(0.2126, 0.7152, 0.0722)); }\n\nfloat2 clampUv(float2 uv, float2 lo, float2 hi) {\n  return clamp(uv, lo, hi);\n}\n\nhalf4 main(float2 frag) {\n  float2 lo = max(center - halfSize + 0.5, float2(0.5));\n  float2 hi = max(min(center + halfSize - 0.5, resolution - 0.5), lo);\n  bool lightTint = fg.a > 0.02 && luma(fg.rgb / fg.a) > 0.5;      // light glass (worked out once; used by the fringe and the contrast step)\n  float2 p = frag - center;\n  float sd = sdRect(p);\n  float2 uv = frag;\n  float2 n = float2(0.0);\n  float w = 0.0;\n  float m = 0.0;\n  {\n    float d = max(-sd, 0.0);\n    w = clamp(1.0 - d / edgeDist, 0.0, 1.0);\n    if (w > 0.0) {\n      n = sdGrad(p);\n      m = bezierPoint(w);\n      float t = clamp((band - d) / band, 0.0, 1.0);\n      float boost = 1.0 + t * t * (3.0 - 2.0 * t) * 0.5;\n      uv -= n * (m * mag * boost);\n    }\n  }\n  uv = clampUv(uv, lo, hi);\n  float4 c = float4(img.eval(uv));\n\n  if (optics > 0.0 && disp > 0.5 && w > 0.0) {\n    float2 o = n * (m * mag * (lightTint ? 0.05 : 0.10) * optics);\n    float3 acc = float3(0.3451438, 0.0195822, 0.0000476) * float4(img.eval(clampUv(uv - o, lo, hi))).rgb\n               + float3(0.3671203, 0.0916364, 0.0009800) * float4(img.eval(clampUv(uv - o * 0.6666667, lo, hi))).rgb\n               + float3(0.2106365, 0.2313091, 0.0108827) * float4(img.eval(clampUv(uv - o * 0.3333333, lo, hi))).rgb\n               + float3(0.0651892, 0.3149446, 0.0651892) * c.rgb\n               + float3(0.0108827, 0.2313091, 0.2106365) * float4(img.eval(clampUv(uv + o * 0.3333333, lo, hi))).rgb\n               + float3(0.0009800, 0.0916364, 0.3671203) * float4(img.eval(clampUv(uv + o * 0.6666667, lo, hi))).rgb\n               + float3(0.0000476, 0.0195822, 0.3451438) * float4(img.eval(clampUv(uv + o, lo, hi))).rgb;\n    float3 dd = acc - c.rgb;\n    float dl = dot(dd, float3(0.2126, 0.7152, 0.0722));\n    c.rgb = c.rgb + float3(dl) + (dd - float3(dl)) * (0.5 * w * w);\n  }\n\n  if (c.a > 0.0) {\n    float3 rgb = c.rgb / c.a;\n    if (vibrance > 0.0) {\n      float3 o = float3(\n         2.6705 * rgb.r - 1.1088 * rgb.g - 0.1117 * rgb.b + 0.05,\n        -0.3295 * rgb.r + 1.8914 * rgb.g - 0.1119 * rgb.b + 0.05,\n        -0.3297 * rgb.r - 1.1084 * rgb.g + 2.8881 * rgb.b + 0.05);\n      rgb = mix(rgb, clamp(o, 0.0, 1.0), vibrance * 0.15);\n    }\n    float sat = max(max(rgb.r, rgb.g), rgb.b) - min(min(rgb.r, rgb.g), rgb.b);\n    rgb = mix(rgb, float3(luma(rgb)), 0.45 * smoothstep(0.25, 0.8, sat));\n    float lg = luma(rgb);\n    float ch = max(max(rgb.r, rgb.g), rgb.b) - min(min(rgb.r, rgb.g), rgb.b);\n    if (ch > 0.30) rgb = clamp(float3(lg) + (rgb - float3(lg)) * (0.30 / ch), 0.0, 1.0);\n    c = float4(rgb * c.a, c.a);\n  }\n\n  float lumA = 0.5;\n  float tone = 0.5;\n  float toneScale = 1.0;\n  float fgS = 1.0;\n  if (optics > 0.0) {\n    float a0 = max(c.a, 0.001);\n    float l0 = luma(c.rgb / a0);\n    if (lite > 0.5) {\n      lumA = l0;                                           // quality Low: no side samples\n    } else {\n      float dx = halfSize.x * 0.45;\n      float l1 = luma(float4(img.eval(clampUv(float2(center.x - dx, uv.y), lo, hi))).rgb);\n      float l2 = luma(float4(img.eval(clampUv(float2(center.x + dx, uv.y), lo, hi))).rgb);\n      lumA = mix(l0, 0.5 * (l1 + l2), 0.5);\n    }\n    if (fg.a > 0.02) {\n      tone = lightTint ? 1.0 : 0.0;\n      toneScale = tone < 0.5 ? 0.6 : 1.0;                 // dark glass carries softer highlights\n      fgS = tone > 0.5 ? 1.0 - 0.40 * min(optics, 1.0) : tintK;\n      float kmax = tone > 0.5 ? 0.30 : 0.12 + 0.25 * (1.0 - tintK);   // clearer glass: bright content behind it is pulled down instead\n      float k = optics * kmax * smoothstep(0.25, 0.9, abs(tone - lumA)) * min(1.0, fg.a * 2.0);\n      c.rgb = mix(c.rgb, float3(tone) * c.a, k);\n    }\n  }\n\n  float4 fgE = fg * fgS;\n  float3 outRGB = fgE.rgb + c.rgb * (1.0 - fgE.a);\n  float outA = fgE.a + (1.0 - fgE.a) * c.a;\n\n  if (optics > 0.0 && w > 0.0) {\n    float d = max(-sd, 0.0);\n    float f1 = max(dot(n, lightDir), 0.0);\n    float f2 = max(dot(n, -lightDir), 0.0);\n    float sigma = max(0.9 * dpx, 1.25);\n    float ridge = exp(-(d * d) / (2.0 * sigma * sigma)) * min(1.0, 0.9 * dpx / sigma);\n    float glow = exp(-d / max(5.0 * dpx, 1.25));\n    float fres = w * w * w;\n    float spec = ridge * (pow(f1, 1.6) + 0.45 * (f2 * f2)) * rimGain;\n    float soft = glow * (0.04 + 0.07 * pow(f1, 1.2));\n    float bright = smoothstep(0.55, 0.95, lumA);\n    float hi = (0.60 * spec + soft + 0.07 * fres) * optics * toneScale * mix(1.0, 0.55, bright);\n    hi = min(hi, 0.55);\n    if (tone > 0.5) hi *= 0.35;                              // light glass: much calmer reflections\n    float sh = glow * f2 * 0.16 * bright * optics;\n    float tw = max(0.7 * dpx, 1.25);\n    float edgeLine = exp(-(d * d) / (2.0 * tw * tw)) * min(1.0, 0.7 * dpx / tw);\n    sh += (tone > 0.5 ? 0.6 : 0.0) * edgeLine * (0.08 + 0.14 * f2) * optics;\n    outRGB = outRGB * (1.0 - min(sh, 0.5)) + float3(hi) * outA;\n\n    outRGB = min(outRGB, float3(outA));\n  }\n  return half4(half3(outRGB), half(outA));\n}\n");
            sharedShader = runtimeShader;
        }
        int iSignature = (signature() * 31) + i2;
        if (this.effectKey[i] != iSignature || iSignature == 0) {
            z2 = z;
            float f7 = iRound;
            float f8 = iRound2;
            float f9 = f7 / 2.0f;
            float f10 = f8 / 2.0f;
            LiquidGlass.drive(runtimeShader, f7, f8, f9, f10, f9, f10, f5, f6, i2, 0.5f);
            float fBlurPx = LiquidGlass.blurPx(5.0f, f6);
            RenderEffect renderEffectCreateRuntimeShaderEffect = RenderEffect.createRuntimeShaderEffect(runtimeShader, "img");
            if (fBlurPx >= 0.5f) {
                renderEffectCreateRuntimeShaderEffect = RenderEffect.createChainEffect(renderEffectCreateRuntimeShaderEffect, RenderEffect.createBlurEffect(fBlurPx, fBlurPx, Shader.TileMode.CLAMP));
            }
            renderNode2.setRenderEffect(renderEffectCreateRuntimeShaderEffect);
            this.effectKey[i] = iSignature != 0 ? iSignature : 1;
        } else {
            z2 = z;
        }
        canvas.drawRenderNode(renderNode2);
        return z2;
    }

    private boolean listButtonsOn() {
        refreshSwitches();
        return this.buttonsCache != 0;
    }

    private static boolean listButtonsOn0() {
        try {
            return StateRegistry.CFG_RAW.b("ios_dialogs_buttons", true);
        } catch (Throwable unused) {
            return true;
        }
    }

    private void loadIdentity() {
        Context context = getContext();
        try {
            Class<?> cls = Reflect.cls("org.telegram.messenger.UserConfig");
            Object obj = Reflect.getStatic(cls, "selectedAccount");
            Object[] objArr = new Object[1];
            if (!(obj instanceof Integer)) {
                obj = 0;
            }
            objArr[0] = obj;
            Object objCall = Reflect.call(Reflect.callStatic(cls, "getInstance", objArr), "getCurrentUser", new Object[0]);
            if (objCall != null) {
                Object objCallStatic = Reflect.callStatic(Reflect.cls("org.telegram.messenger.UserObject"), "getUserName", objCall);
                if ((objCallStatic instanceof String) && !((String) objCallStatic).isEmpty()) {
                    this.title = (String) objCallStatic;
                }
                if (this.avatar == null) {
                    Object objNewObj = Reflect.newObj(Reflect.cls("org.telegram.ui.Components.AvatarDrawable"), new Object[0]);
                    Reflect.call(objNewObj, "setInfo", objCall);
                    Object objNewObj2 = Reflect.newObj(Reflect.cls("org.telegram.messenger.ImageReceiver"), this);
                    this.avatar = objNewObj2;
                    Reflect.call(objNewObj2, "setForUserOrChat", objCall, objNewObj);
                    if (isAttachedToWindow()) {
                        Reflect.call(this.avatar, "onAttachedToWindow", new Object[0]);
                    }
                }
            }
        } catch (Throwable th) {
            Log.w("glass preview identity", th);
        }
        this.editLabel = clientString(context, "Edit", this.editLabel);
        this.listTitle = clientString(context, "FilterChats", this.listTitle);
        try {
            int identifier = context.getResources().getIdentifier("msg_add", "drawable", context.getPackageName());
            int identifier2 = context.getResources().getIdentifier("ic_ab_other", "drawable", context.getPackageName());
            if (identifier != 0 && this.iconPlus == null) {
                this.iconPlus = context.getResources().getDrawable(identifier).mutate();
            }
            if (identifier2 != 0 && this.iconDots == null) {
                this.iconDots = context.getResources().getDrawable(identifier2).mutate();
            }
        } catch (Throwable unused) {
        }
        this.online = clientString(context, "Online", this.online);
        this.hint = clientString(context, "TypeMessage", this.hint);
        try {
            int identifier3 = context.getResources().getIdentifier("input_mic", "drawable", context.getPackageName());
            if (identifier3 != 0 && this.mic == null) {
                this.mic = context.getResources().getDrawable(identifier3).mutate();
            }
        } catch (Throwable unused2) {
        }
        try {
            Class<?> cls2 = Reflect.cls("org.telegram.ui.ActionBar.Theme");
            Object obj2 = Reflect.getStatic(cls2, "key_chat_messagePanelSend");
            Object objCallStatic2 = obj2 == null ? null : Reflect.callStatic(cls2, "getColor", obj2);
            if (objCallStatic2 instanceof Integer) {
                this.sendColor = ((Integer) objCallStatic2).intValue();
            }
        } catch (Throwable unused3) {
        }
    }

    private void loadTheme() {
        try {
            Class<?> cls = Reflect.cls("org.telegram.ui.ActionBar.Theme");
            Object objCallStatic = Reflect.callStatic(cls, "getCachedWallpaperNonBlocking", new Object[0]);
            this.wallpaper = objCallStatic instanceof Drawable ? (Drawable) objCallStatic : null;
            Object objCallStatic2 = Reflect.callStatic(cls, "isCurrentThemeDark", new Object[0]);
            this.dark = !(objCallStatic2 instanceof Boolean) || ((Boolean) objCallStatic2).booleanValue();
        } catch (Throwable unused) {
            this.wallpaper = null;
            this.dark = true;
        }
    }

    /* JADX WARN: Code duplicated, block: B:20:0x005f  */
    /* JADX WARN: Code duplicated, block: B:21:0x007e  */
    private void pill(Canvas canvas, int i, float f, float f2, float f3, float f4) {
        int i2;
        float f5;
        boolean zLiquid;
        float f6;
        float fDensity = Util.density();
        float fMin = Math.min(f3 - f, f4 - f2) / 2.0f;
        int i3 = this.dark ? 1930695706 : -2130706433;
        if (LiquidGlass.enabled && !this.broken && canvas.isHardwareAccelerated()) {
            i2 = i3;
            f5 = fMin;
            try {
                zLiquid = liquid(canvas, i, f, f2, f3, f4, fMin, i2, fDensity);
            } catch (Throwable th) {
                fail(th, "glass preview shader failed: flat glass");
                zLiquid = false;
            }
            if (zLiquid) {
                f6 = f5;
            } else {
                this.paint.setStyle(Paint.Style.FILL);
                this.paint.setColor(i2);
                this.rect.set(f, f2, f3, f4);
                f6 = f5;
                canvas.drawRoundRect(this.rect, f6, f6, this.paint);
            }
            rim(canvas, f, f2, f3, f4, f6, fDensity);
        }
        i2 = i3;
        f5 = fMin;
        zLiquid = false;
        if (zLiquid) {
            this.paint.setStyle(Paint.Style.FILL);
            this.paint.setColor(i2);
            this.rect.set(f, f2, f3, f4);
            f6 = f5;
            canvas.drawRoundRect(this.rect, f6, f6, this.paint);
        } else {
            f6 = f5;
        }
        rim(canvas, f, f2, f3, f4, f6, fDensity);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static float radiusFor(float f, float f2) {
        return Math.max(EdgeBlur.EDGE_EXTRA_DP, Math.min(Util.dp(16.0d), Math.min(f, f2) / 2.0f));
    }

    private void refreshSwitches() {
        int i = 1;
        if (this.cfgSlow || this.frameNo <= 1) {
            this.cfgSlow = false;
            try {
                StateMap stateMapLoadCfg = StateRegistry.loadCfg();
                this.capsuleCache = stateMapLoadCfg.b("bubble", true) ? 1 : 0;
                if (!stateMapLoadCfg.b("badge", true)) {
                    i = 0;
                }
                this.badgeCache = i;
            } catch (Throwable unused) {
            }
            this.buttonsCache = listButtonsOn0() ? 1 : 0;
            this.headerCache = headerOn0() ? 1 : 0;
            this.fadeCache = fadeOn0() ? 1 : 0;
            this.tabLensCache = tabLensOn0() ? 1 : 0;
        }
    }

    private void rim(Canvas canvas, float f, float f2, float f3, float f4, float f5, float f6) {
        int i;
        LinearGradient linearGradient;
        int i2 = GlassPill.GLARE[0];
        if (i2 == 2) {
            return;
        }
        this.paint.setStyle(Paint.Style.STROKE);
        this.paint.setStrokeWidth(Math.max(1.0f, (i2 == 0 ? 0.8f : 1.1f) * f6));
        float f7 = LiquidGlass.rimK;
        if (i2 == 1) {
            i = 90;
        } else if (i2 == 4) {
            i = 150;
        } else {
            i = i2 == 3 ? 130 : 60;
        }
        int iMax = Math.max(0, Math.min(255, Math.round(i * Math.min(1.6f, f7))));
        float[] fArrLightNow = LiquidGlass.lightNow();
        float f8 = (f + f3) / 2.0f;
        float f9 = (f2 + f4) / 2.0f;
        Paint paint = this.paint;
        if (i2 == 1) {
            linearGradient = null;
        } else {
            float f10 = fArrLightNow[0];
            float f11 = f3 - f;
            float f12 = fArrLightNow[1];
            float f13 = f4 - f2;
            linearGradient = new LinearGradient(f8 + ((f10 * f11) / 2.0f), f9 + ((f12 * f13) / 2.0f), f8 - ((f10 * f11) / 2.0f), f9 - ((f12 * f13) / 2.0f), (iMax << 24) | 16777215, ((iMax / 4) << 24) | 16777215, Shader.TileMode.CLAMP);
        }
        paint.setShader(linearGradient);
        this.paint.setColor((iMax << 24) | 16777215);
        this.rect.set(f + 0.5f, f2 + 0.5f, f3 - 0.5f, f4 - 0.5f);
        canvas.drawRoundRect(this.rect, f5, f5, this.paint);
        this.paint.setShader(null);
        if (i2 == 3) {
            this.paint.setStyle(Paint.Style.FILL);
            this.paint.setShader(new LinearGradient(EdgeBlur.EDGE_EXTRA_DP, f2, EdgeBlur.EDGE_EXTRA_DP, f2 + ((f4 - f2) * 0.62f), 822083583, 16777215, Shader.TileMode.CLAMP));
            this.rect.set(f + f6, f2 + f6, f3 - f6, f4 - f6);
            canvas.drawRoundRect(this.rect, f5, f5, this.paint);
            this.paint.setShader(null);
        }
        this.paint.setStyle(Paint.Style.FILL);
    }

    private static FrameLayout shell(Context context) {
        int iIntValue = 0;
        FrameLayout frameLayout = new FrameLayout(context);
        try {
            Class<?> cls = Reflect.cls("org.telegram.ui.ActionBar.Theme");
            Object obj = Reflect.getStatic(cls, "key_windowBackgroundWhite");
            Object objCallStatic = obj == null ? null : Reflect.callStatic(cls, "getColor", obj);
            iIntValue = objCallStatic instanceof Integer ? ((Integer) objCallStatic).intValue() : 0;
        } catch (Throwable unused) {
        }
        if (iIntValue != 0) {
            frameLayout.setBackgroundColor(iIntValue);
        }
        frameLayout.setPadding(0, 0, 0, 0);
        frameLayout.setClipToPadding(false);
        frameLayout.setMinimumHeight(Util.dp(140.0d));
        frameLayout.setLayoutParams(new ViewGroup.LayoutParams(-1, -2));
        return frameLayout;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int signature() {
        return ((((((((((((((((((((((((((((((527 + Float.floatToIntBits(LiquidGlass.strength)) * 31) + Float.floatToIntBits(LiquidGlass.optics)) * 31) + Float.floatToIntBits(LiquidGlass.tint)) * 31) + LiquidGlass.style) * 31) + GlassPill.GLARE[0]) * 31) + QualityTier.level()) * 31) + (LiquidGlass.enabled ? 1 : 0)) * 31) + (capsuleOn() ? 1 : 0)) * 31) + (badgeOn() ? 1 : 0)) * 31) + (listButtonsOn() ? 1 : 0)) * 31) + (headerOn() ? 1 : 0)) * 31) + (fadeOn() ? 1 : 0)) * 31) + (tabLensOn() ? 1 : 0)) * 31) + Float.floatToIntBits(LiquidGlass.rimK)) * 31) + Float.floatToIntBits(LiquidGlass.vibK)) * 31) + Float.floatToIntBits(LiquidGlass.blurK);
    }

    private void slotIcon(Canvas canvas, float f, float f2, int i, float f3) {
        this.paint.setStyle(Paint.Style.FILL);
        this.paint.setShader(null);
        this.paint.setColor(i);
        canvas.drawCircle(f, (20.0f * f3) + f2, 9.0f * f3, this.paint);
        float f4 = 14.0f * f3;
        this.rect.set(f - f4, (36.0f * f3) + f2, f + f4, f2 + (39.0f * f3));
        float f5 = f3 * 1.5f;
        canvas.drawRoundRect(this.rect, f5, f5, this.paint);
    }

    private boolean tabLensOn() {
        refreshSwitches();
        return this.tabLensCache != 0;
    }

    private static boolean tabLensOn0() {
        try {
            return StateRegistry.CFG_RAW.b("ios_tab_lens", true);
        } catch (Throwable unused) {
            return true;
        }
    }

    public static String why() {
        if (error != null) {
            return error;
        }
        return "api " + Build.VERSION.SDK_INT;
    }

    @Override // android.view.View
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        loadTheme();
        loadIdentity();
        Object obj = this.avatar;
        if (obj != null) {
            Reflect.call(obj, "onAttachedToWindow", new Object[0]);
        }
        removeCallbacks(this.tick);
        if (this.detachedAt == 0 || SystemClock.uptimeMillis() - this.detachedAt > 400) {
            forgetRecords();
        }
        this.detachedAt = 0L;
        postOnAnimation(this.tick);
    }

    @Override // android.view.View
    protected void onDetachedFromWindow() {
        removeCallbacks(this.tick);
        this.detachedAt = SystemClock.uptimeMillis();
        Object obj = this.avatar;
        if (obj != null) {
            Reflect.call(obj, "onDetachedFromWindow", new Object[0]);
        }
        super.onDetachedFromWindow();
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        try {
            draw0(canvas);
        } catch (Throwable th) {
            error = "draw: " + th;
            fail(th, "glass preview draw failed");
            canvas.drawColor(-14671832);
        }
    }

    @Override // android.view.View
    protected void onMeasure(int i, int i2) {
        int size = View.MeasureSpec.getSize(i);
        if (View.MeasureSpec.getMode(i) == 0 && (size = getResources().getDisplayMetrics().widthPixels) <= 0) {
            size = Util.dp(140.0d) * 2;
        }
        int size2 = View.MeasureSpec.getSize(i2);
        int iDp = Util.dp(140.0d);
        if (View.MeasureSpec.getMode(i2) != 0 && size2 > 0) {
            iDp = Math.max(Math.min(iDp, size2), Util.dp(120.0d));
        }
        setMeasuredDimension(size, iDp);
    }

    @Override // android.view.View
    protected void onSizeChanged(int i, int i2, int i3, int i4) {
        super.onSizeChanged(i, i2, i3, i4);
        invalidateOutline();
    }
}
