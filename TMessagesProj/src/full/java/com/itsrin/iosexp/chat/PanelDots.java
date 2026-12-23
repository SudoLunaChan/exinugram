package com.itsrin.iosexp.chat;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageView;
import com.itsrin.iosexp.core.Hooks;
import com.itsrin.iosexp.core.StateRegistry;
import com.itsrin.iosexp.graphics.EdgeBlur;
import com.itsrin.iosexp.utils.HeaderMath;
import com.itsrin.iosexp.utils.Reflect;
import com.itsrin.iosexp.utils.Util;
import de.robv.android.xposed.XC_MethodHook;
import java.util.ArrayList;
import java.util.Map;
import java.util.WeakHashMap;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public final class PanelDots {
    private static final WeakHashMap<ImageView, Object[]> DONE = new WeakHashMap<>();

    public static final class Attached extends XC_MethodHook {
        public void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            try {
                if (PanelDots.on() && methodHookParam.thisObject != null) {
                    PanelDots.setup(methodHookParam.thisObject);
                }
            } catch (Throwable thp1) {
                Util.err("panel_dots", thp1);
            }
        }
    }

    static final class Disc extends Drawable {
        private final Paint p;
        private float press;

        Disc() {
            Paint paint = new Paint(1);
            this.p = paint;
            paint.setColor(-1);
        }

        @Override // android.graphics.drawable.Drawable
        public void draw(Canvas canvas) {
            Rect bounds = getBounds();
            this.p.setAlpha((int) (((this.press * 0.12f) + 0.16f) * 255.0f));
            canvas.drawCircle(bounds.exactCenterX(), bounds.exactCenterY(), Math.min(bounds.width(), bounds.height()) / 2.0f, this.p);
        }

        @Override // android.graphics.drawable.Drawable
        public int getOpacity() {
            return -3;
        }

        @Override // android.graphics.drawable.Drawable
        public void setAlpha(int i) {
        }

        @Override // android.graphics.drawable.Drawable
        public void setColorFilter(ColorFilter colorFilter) {
        }

        void setPress(float f) {
            this.press = f;
            invalidateSelf();
        }
    }

    static final class Dots extends Drawable {
        private final Paint p;
        private double t0;

        Dots() {
            Paint paint = new Paint(1);
            this.p = paint;
            paint.setColor(-1);
        }

        @Override // android.graphics.drawable.Drawable
        public void draw(Canvas canvas) {
            Rect bounds = getBounds();
            double dNow = Util.now();
            double d = this.t0;
            double d2 = 0.0d;
            int i = 0;
            boolean z = d > 0.0d && dNow - d < 846.1538461538461d;
            float fDensity = Util.density();
            float f = 2.4f * fDensity;
            float f2 = 7.2f * fDensity;
            float f3 = fDensity * 3.3f;
            float fExactCenterX = bounds.exactCenterX();
            float fExactCenterY = bounds.exactCenterY();
            while (i < 3) {
                double dEllipsisWave = z ? HeaderMath.ellipsisWave(((((dNow - this.t0) / 1000.0d) * 1.3d) - 0.07d) - (((double) i) * 0.065d)) : d2;
                canvas.drawCircle(((i - 1) * f2) + fExactCenterX, fExactCenterY - ((float) (((double) f3) * dEllipsisWave)), (float) (((double) f) * ((Math.max(0.0d, dEllipsisWave) * 0.27d) + 1.0d)), this.p);
                i++;
                fExactCenterY = fExactCenterY;
                d2 = 0.0d;
                dNow = dNow;
                f = f;
            }
            if (z) {
                invalidateSelf();
            }
        }

        @Override // android.graphics.drawable.Drawable
        public int getIntrinsicHeight() {
            return Util.dp(24.0d);
        }

        @Override // android.graphics.drawable.Drawable
        public int getIntrinsicWidth() {
            return Util.dp(24.0d);
        }

        @Override // android.graphics.drawable.Drawable
        public int getOpacity() {
            return -3;
        }

        void play() {
            this.t0 = Util.now();
            invalidateSelf();
        }

        @Override // android.graphics.drawable.Drawable
        public void setAlpha(int i) {
            this.p.setAlpha(i);
            invalidateSelf();
        }

        @Override // android.graphics.drawable.Drawable
        public void setColorFilter(ColorFilter colorFilter) {
            this.p.setColorFilter(colorFilter);
            invalidateSelf();
        }
    }

    private PanelDots() {
    }

    public static void clear() {
        for (Map.Entry entry : new ArrayList<Map.Entry>(DONE.entrySet())) {
            try {
                ImageView imageView = (ImageView) entry.getKey();
                if (imageView != null) {
                    imageView.setOnTouchListener(null);
                    imageView.setImageDrawable((Drawable) ((Object[]) entry.getValue())[0]);
                    imageView.setBackground((Drawable) ((Object[]) entry.getValue())[1]);
                    imageView.setScaleX(1.0f);
                    imageView.setScaleY(1.0f);
                }
            } catch (Throwable unused) {
            }
        }
        DONE.clear();
    }

    public static int install() {
        return Hooks.all("org.telegram.ui.Components.TopicsSidePanel", "onAttachedToWindow", new Attached());
    }

    public static boolean on() {
        try {
            return StateRegistry.CFG_RAW.b("ios_panel_dots", true);
        } catch (Throwable unused) {
            return true;
        }
    }

    public static void press(View view, Disc disc, boolean z) {
        disc.setPress(z ? 1.0f : EdgeBlur.EDGE_EXTRA_DP);
    }

    public static void setup(Object obj) {
        Object obj2 = Reflect.get(obj, "menuButton");
        if (obj2 instanceof ImageView) {
            WeakHashMap<ImageView, Object[]> weakHashMap = DONE;
            if (weakHashMap.containsKey(obj2)) {
                return;
            }
            ImageView imageView = (ImageView) obj2;
            final Dots dots = new Dots();
            final Disc disc = new Disc();
            weakHashMap.put(imageView, new Object[]{imageView.getDrawable(), imageView.getBackground()});
            imageView.setImageDrawable(dots);
            imageView.setBackground(disc);
            imageView.setOnTouchListener(new View.OnTouchListener() { // from class: com.itsrin.iosexp.chat.PanelDots.1
                @Override // android.view.View.OnTouchListener
                public boolean onTouch(View view, MotionEvent motionEvent) {
                    ProfilePress.viewTouch(view, motionEvent);
                    int actionMasked = motionEvent.getActionMasked();
                    if (actionMasked == 0) {
                        PanelDots.press(view, disc, true);
                    } else if (actionMasked == 1) {
                        PanelDots.press(view, disc, false);
                        dots.play();
                    } else if (actionMasked == 3) {
                        PanelDots.press(view, disc, false);
                    }
                    return false;
                }
            });
        }
    }
}
