package com.itsrin.iosexp.graphics;

import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Shader;
import android.os.SystemClock;
import android.view.View;
import com.itsrin.iosexp.chat.MarqueeControl;
import com.itsrin.iosexp.core.Hooks;
import com.itsrin.iosexp.utils.Reflect;
import com.itsrin.iosexp.utils.Util;
import de.robv.android.xposed.XC_MethodHook;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.util.ArrayList;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public final class MarqueeFade {
    private static final Paint E;
    public static final double FADE_DP = 18.0d;
    private static final int[] STACK_LAYER;
    private static final boolean[] STACK_TR;
    private static final View[] STACK_VIEW;
    private static int depth;
    private static boolean ready;
    private static final ArrayList<Slot> SLOTS = new ArrayList<>();
    private static final Paint P = new Paint(1);

    private static final class DrawHook extends XC_MethodHook {
        public DrawHook() {
            super(40);
        }

        public void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            if (MarqueeFade.depth == 0 || MarqueeFade.STACK_VIEW[MarqueeFade.depth - 1] != methodHookParam.thisObject) {
                return;
            }
            MarqueeFade.access$310();
            int i = MarqueeFade.STACK_LAYER[MarqueeFade.depth];
            boolean z = MarqueeFade.STACK_TR[MarqueeFade.depth];
            MarqueeFade.STACK_VIEW[MarqueeFade.depth] = null;
            MarqueeFade.STACK_TR[MarqueeFade.depth] = false;
            Canvas canvas = (Canvas) methodHookParam.args[0];
            if (z) {
                try {
                    canvas.restoreToCount(i + 1);
                } catch (Throwable unused) {
                }
            }
            try {
                View view = (View) methodHookParam.thisObject;
                Slot slotFind = MarqueeFade.find(view);
                if (slotFind == null) {
                    try {
                        canvas.restoreToCount(i);
                        return;
                    } catch (Throwable unused2) {
                        return;
                    }
                }
                float width = view.getWidth();
                float height = view.getHeight();
                float fMin = (float) Math.min(Util.dp(18.0d), ((double) width) / 3.0d);
                float fMax = Math.max(EdgeBlur.EDGE_EXTRA_DP, Math.min(1.0f, MarqueeFade.offset(slotFind, view) / fMin));
                if (fMax < slotFind.left) {
                    fMax = Math.max(fMax, slotFind.left - 0.12f);
                }
                slotFind.left = fMax;
                if (slotFind.left > 0.01f) {
                    if (slotFind.clipL > 0) {
                        MarqueeFade.E.setAlpha(Math.round(slotFind.left * 255.0f));
                        float fMin2 = Math.min(slotFind.clipL, (int) (width / 2.0f)) - slotFind.cur;
                        if (fMin2 > 0.5f) {
                            canvas.drawRect(EdgeBlur.EDGE_EXTRA_DP, EdgeBlur.EDGE_EXTRA_DP, fMin2, height, MarqueeFade.E);
                        }
                    }
                    MarqueeFade.P.setAlpha(Math.round(slotFind.left * 255.0f));
                    canvas.save();
                    canvas.translate(Math.max(EdgeBlur.EDGE_EXTRA_DP, Math.min(slotFind.clipL, (int) (width / 2.0f)) - slotFind.cur), EdgeBlur.EDGE_EXTRA_DP);
                    canvas.scale(fMin, 1.0f);
                    canvas.drawRect(EdgeBlur.EDGE_EXTRA_DP, EdgeBlur.EDGE_EXTRA_DP, 1.0f, height, MarqueeFade.P);
                    canvas.restore();
                }
                MarqueeFade.P.setAlpha(255);
                canvas.save();
                int i2 = (int) (width / 3.0f);
                canvas.translate(width - Math.min(slotFind.rshift, i2), EdgeBlur.EDGE_EXTRA_DP);
                canvas.scale(-fMin, 1.0f);
                canvas.drawRect(EdgeBlur.EDGE_EXTRA_DP, EdgeBlur.EDGE_EXTRA_DP, 1.0f, height, MarqueeFade.P);
                canvas.restore();
                if (slotFind.rshift > 0) {
                    MarqueeFade.E.setAlpha(255);
                    canvas.drawRect(width - Math.min(slotFind.rshift, i2), EdgeBlur.EDGE_EXTRA_DP, width, height, MarqueeFade.E);
                }
            } catch (Throwable thp1) {
                try {
                    Util.err("fade_after", thp1);
                } catch (Throwable th2) {
                    try {
                        canvas.restoreToCount(i);
                    } catch (Throwable unused3) {
                    }
                    throw th2;
                }
            }
            try {
                canvas.restoreToCount(i);
            } catch (Throwable unused4) {
            }
        }

        /* JADX WARN: Code duplicated, block: B:43:0x00c6 A[Catch: all -> 0x010b, TryCatch #0 {all -> 0x010b, blocks: (B:7:0x0010, B:10:0x0019, B:12:0x002c, B:15:0x0035, B:17:0x005a, B:19:0x0060, B:20:0x0064, B:21:0x0066, B:23:0x006e, B:24:0x0070, B:26:0x0074, B:30:0x008e, B:32:0x0096, B:34:0x009b, B:36:0x00a8, B:37:0x00af, B:41:0x00c0, B:43:0x00c6, B:44:0x00c9, B:46:0x00cf, B:38:0x00b2, B:40:0x00b8, B:29:0x0083, B:47:0x00d9, B:49:0x00e4, B:50:0x0106), top: B:56:0x0010 }] */
        /* JADX WARN: Code duplicated, block: B:46:0x00cf A[Catch: all -> 0x010b, TryCatch #0 {all -> 0x010b, blocks: (B:7:0x0010, B:10:0x0019, B:12:0x002c, B:15:0x0035, B:17:0x005a, B:19:0x0060, B:20:0x0064, B:21:0x0066, B:23:0x006e, B:24:0x0070, B:26:0x0074, B:30:0x008e, B:32:0x0096, B:34:0x009b, B:36:0x00a8, B:37:0x00af, B:41:0x00c0, B:43:0x00c6, B:44:0x00c9, B:46:0x00cf, B:38:0x00b2, B:40:0x00b8, B:29:0x0083, B:47:0x00d9, B:49:0x00e4, B:50:0x0106), top: B:56:0x0010 }] */
        public void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            float fMax = 0.0f;
            if (MarqueeFade.SLOTS.isEmpty() || MarqueeControl.probing) {
                return;
            }
            try {
                Slot slotFind = MarqueeFade.find(methodHookParam.thisObject);
                if (slotFind == null) {
                    return;
                }
                View view = (View) methodHookParam.thisObject;
                boolean z = false;
                Canvas canvas = (Canvas) methodHookParam.args[0];
                if (view.getWidth() >= 8 && view.getHeight() >= 4) {
                    int iSaveLayer = canvas.saveLayer(EdgeBlur.EDGE_EXTRA_DP, EdgeBlur.EDGE_EXTRA_DP, view.getWidth(), view.getHeight(), null);
                    float fOffset = MarqueeFade.offset(slotFind, view);
                    if (fOffset < slotFind.lastOff - Util.dp(20.0d)) {
                        if (slotFind.maxOff > EdgeBlur.EDGE_EXTRA_DP) {
                            slotFind.cycle = slotFind.maxOff;
                        }
                        slotFind.maxOff = EdgeBlur.EDGE_EXTRA_DP;
                    }
                    slotFind.lastOff = fOffset;
                    if (fOffset > slotFind.maxOff) {
                        slotFind.maxOff = fOffset;
                    }
                    if (slotFind.shift > 0) {
                        long jUptimeMillis = SystemClock.uptimeMillis();
                        float fMin = slotFind.lastT == 0 ? 16.0f : Math.min(48.0f, jUptimeMillis - slotFind.lastT);
                        slotFind.lastT = jUptimeMillis;
                        float f = fOffset > 0.5f ? slotFind.shift : 0.0f;
                        float f2 = (slotFind.shift * fMin) / 180.0f;
                        fMax = slotFind.cur;
                        if (slotFind.cur < f) {
                            fMax = Math.min(f, slotFind.cur + f2);
                        } else if (slotFind.cur > f) {
                            fMax = Math.max(f, slotFind.cur - f2);
                        } else {
                            if (slotFind.cur != f) {
                                view.postInvalidateOnAnimation();
                            }
                            if (slotFind.cur > 0.5f) {
                                canvas.save();
                                canvas.translate(-slotFind.cur, EdgeBlur.EDGE_EXTRA_DP);
                                z = true;
                            }
                        }
                        slotFind.cur = fMax;
                        if (slotFind.cur != f) {
                            view.postInvalidateOnAnimation();
                        }
                        if (slotFind.cur > 0.5f) {
                            canvas.save();
                            canvas.translate(-slotFind.cur, EdgeBlur.EDGE_EXTRA_DP);
                            z = true;
                        }
                    }
                    if (MarqueeFade.depth >= MarqueeFade.STACK_VIEW.length) {
                        canvas.restoreToCount(iSaveLayer);
                        return;
                    }
                    MarqueeFade.STACK_VIEW[MarqueeFade.depth] = view;
                    MarqueeFade.STACK_LAYER[MarqueeFade.depth] = iSaveLayer;
                    MarqueeFade.STACK_TR[MarqueeFade.depth] = z;
                    MarqueeFade.access$308();
                }
            } catch (Throwable thp2) {
                Util.err("fade_before", thp2);
            }
        }
    }

    private static final class Slot {
        public int clipL;
        public float cur;
        public float cycle;
        public float lastOff;
        public long lastT;
        public float left;
        public float maxOff;
        public final Field off;
        public final WeakReference<View> ref;
        public int rshift;
        public int shift;

        public Slot(View view, Field field) {
            this.ref = new WeakReference<>(view);
            this.off = field;
        }
    }

    static {
        Paint paint = new Paint();
        E = paint;
        paint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.DST_OUT));
        paint.setColor(-16777216);
        STACK_VIEW = new View[3];
        STACK_LAYER = new int[3];
        STACK_TR = new boolean[3];
    }

    private MarqueeFade() {
    }

    static /* synthetic */ int access$308() {
        int i = depth;
        depth = i + 1;
        return i;
    }

    static /* synthetic */ int access$310() {
        int i = depth;
        depth = i - 1;
        return i;
    }

    public static void clear() {
        SLOTS.clear();
        int i = 0;
        while (true) {
            View[] viewArr = STACK_VIEW;
            if (i >= viewArr.length) {
                return;
            }
            viewArr[i] = null;
            i++;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static Slot find(Object obj) {
        int i = 0;
        while (true) {
            ArrayList<Slot> arrayList = SLOTS;
            if (i >= arrayList.size()) {
                return null;
            }
            Slot slot = arrayList.get(i);
            if (slot.ref.get() == obj) {
                return slot;
            }
            i++;
        }
    }

    private static void init() {
        if (ready) {
            return;
        }
        ready = true;
        Paint paint = P;
        paint.setShader(new LinearGradient(EdgeBlur.EDGE_EXTRA_DP, EdgeBlur.EDGE_EXTRA_DP, 1.0f, EdgeBlur.EDGE_EXTRA_DP, new int[]{-16777216, -1342177280, 0}, new float[]{EdgeBlur.EDGE_EXTRA_DP, 0.45f, 1.0f}, Shader.TileMode.CLAMP));
        paint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.DST_OUT));
    }

    public static int install() {
        return Hooks.all("org.telegram.ui.ActionBar.SimpleTextView", "onDraw", new DrawHook());
    }

    public static boolean mark(View view, boolean z) {
        try {
            Slot slotFind = find(view);
            if (!z) {
                if (slotFind != null) {
                    SLOTS.remove(slotFind);
                }
                return false;
            }
            if (slotFind != null) {
                return true;
            }
            Field field = Reflect.field(view.getClass(), "scrollingOffset");
            if (field == null) {
                return false;
            }
            Class<?> type = field.getType();
            if (type != Float.TYPE && type != Integer.TYPE && type != Double.TYPE) {
                return false;
            }
            for (int size = SLOTS.size() - 1; size >= 0; size--) {
                ArrayList<Slot> arrayList = SLOTS;
                if (arrayList.get(size).ref.get() == null) {
                    arrayList.remove(size);
                }
            }
            ArrayList<Slot> arrayList2 = SLOTS;
            if (arrayList2.size() >= 6) {
                arrayList2.remove(0);
            }
            arrayList2.add(new Slot(view, field));
            init();
            return true;
        } catch (Throwable thp3) {
            Util.err("fade_mark", thp3);
            return false;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static float offset(Slot slot, View view) {
        try {
            Class<?> type = slot.off.getType();
            if (type == Float.TYPE) {
                return slot.off.getFloat(view);
            }
            return type == Integer.TYPE ? slot.off.getInt(view) : (float) slot.off.getDouble(view);
        } catch (Throwable unused) {
            return EdgeBlur.EDGE_EXTRA_DP;
        }
    }

    public static void setClipLeft(View view, int i) {
        Slot slotFind = find(view);
        if (slotFind != null) {
            slotFind.clipL = Math.max(0, i);
        }
    }

    public static void setShift(View view, int i) {
        Slot slotFind = find(view);
        if (slotFind != null) {
            slotFind.shift = Math.max(0, i);
        }
    }

    public static void setShiftRight(View view, int i) {
        Slot slotFind = find(view);
        if (slotFind != null) {
            slotFind.rshift = Math.max(0, i);
        }
    }
}
