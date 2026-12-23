package com.itsrin.iosexp.dialogs;

import android.graphics.Canvas;
import android.graphics.LightingColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RecordingCanvas;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.RenderEffect;
import android.graphics.RenderNode;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.SystemClock;
import android.text.TextPaint;
import android.text.TextUtils;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import com.itsrin.iosexp.chat.HeaderLayout;
import com.itsrin.iosexp.chat.LiquidPress;
import com.itsrin.iosexp.core.Coalesce;
import com.itsrin.iosexp.core.GlassKeeper;
import com.itsrin.iosexp.core.HeaderState;
import com.itsrin.iosexp.core.Hooks;
import com.itsrin.iosexp.core.Lifecycle;
import com.itsrin.iosexp.core.LiveRefresh;
import com.itsrin.iosexp.core.Log;
import com.itsrin.iosexp.core.StateRegistry;
import com.itsrin.iosexp.core.Strings;
import com.itsrin.iosexp.dialogs.DialogsBarHooks;
import com.itsrin.iosexp.graphics.EdgeBlur;
import com.itsrin.iosexp.graphics.GlassPill;
import com.itsrin.iosexp.graphics.LiquidGlass;
import com.itsrin.iosexp.utils.Reflect;
import com.itsrin.iosexp.utils.StateMap;
import com.itsrin.iosexp.utils.Util;
import java.lang.ref.WeakReference;
import java.lang.reflect.Array;
import java.util.List;
/* loaded from: /tmp/opencode/ios_experience.dex */
public final class DialogsBar {
    public static final float EDGE_L = 14.0f;
    public static final float EDGE_R = 17.0f;
    public static final boolean EDIT_ACCENT = false;
    public static final float EDIT_PAD_DP = 25.0f;
    public static final float IOS_TITLE_DP = 17.0f;
    private static final Runnable KICK_PASS;
    private static final Coalesce KICK_PASSES;
    public static final float LEAD_GAP = 8.0f;
    public static final float MENU_GAP_DP = 7.0f;
    public static final float POPUP_PAD_DP = 8.0f;
    private static final int REFLECT_ALPHA = 150;
    private static final double REFLECT_BLUR_DP = 5.0d;
    public static final float SPIN_D = 22.0f;
    public static final float SPIN_GAP = 10.0f;
    public static final float STAR_DP = 18.0f;
    public static final float TITLE_DP = 17.0f;
    public static final StateMap I = new StateMap();
    public static final String[] PIDS = {"d_edit", "d_story", "d_new"};
    public static final double[][] HIT = (double[][]) Array.newInstance(Double.TYPE, 3, 4);
    public static final boolean[] HIT_ON = new boolean[3];
    public static final DialogsBarState ST = new DialogsBarState();
    private static final RectF refPill = new RectF();
    private static final RectF refCell = new RectF();
    private static final int[] refLoc = new int[2];
    public static final RectF plusOval = new RectF();
    public static final float[] barTx = new float[2];

    /* loaded from: /tmp/opencode/ios_experience.dex */
    public static final class Clip {
        public int layer = -1;
        public float fadeX = -1.0f;

        public void begin(Canvas canvas, View view) {
            this.layer = -1;
            this.fadeX = -1.0f;
            View view2 = DialogsBar.ST.barRef.get();
            if (!DialogsBar.ST.nameClip || view2 == null || DialogsBar.ST.stoLeft <= EdgeBlur.EDGE_EXTRA_DP) {
                return;
            }
            float left = view2.getLeft() + view.getLeft() + view.getTranslationX();
            float dp = (DialogsBar.ST.stoLeft - Util.dp(8.0d)) - left;
            float dp2 = (DialogsBar.ST.editRight + Util.dp(4.0d)) - left;
            int width = view.getWidth();
            int height = view.getHeight();
            float f = width;
            boolean z = dp < f - 0.5f;
            boolean z2 = dp2 > 0.5f;
            if (z || z2) {
                float f2 = height;
                this.layer = canvas.saveLayer(EdgeBlur.EDGE_EXTRA_DP, EdgeBlur.EDGE_EXTRA_DP, f, f2, null);
                canvas.clipRect(Math.max((float) EdgeBlur.EDGE_EXTRA_DP, dp2), EdgeBlur.EDGE_EXTRA_DP, Math.min(f, dp), f2);
                if (!z || dp <= EdgeBlur.EDGE_EXTRA_DP) {
                    return;
                }
                this.fadeX = dp;
            }
        }

        public void end(Canvas canvas) {
            if (this.layer < 0) {
                return;
            }
            float f = this.fadeX;
            if (f > EdgeBlur.EDGE_EXTRA_DP) {
                DialogsBar.fadeEdge(canvas, f, EdgeBlur.EDGE_EXTRA_DP, 4096.0f, Util.dp(14.0d));
            }
            canvas.restoreToCount(this.layer);
            this.layer = -1;
        }
    }

    static {
        Runnable runnable = new Runnable() { // from class: com.itsrin.iosexp.dialogs.DialogsBar.2
            @Override // java.lang.Runnable
            public void run() {
                try {
                    DialogsBar.settle();
                    LiveRefresh.invalidateAll();
                } catch (Throwable unused) {
                }
            }
        };
        KICK_PASS = runnable;
        KICK_PASSES = new Coalesce(GlassKeeper.UI_POSTER, runnable, 120, 400, 900);
    }

    public static int accent() {
        return Util.themeColor("key_chats_actionBackground", Util.themeColor("key_featuredStickers_addButton", -13397780));
    }

    public static View actionBar() {
        return ST.barRef.get();
    }

    public static float avatarsLeft(Object obj) {
        Object obj2 = Reflect.get(obj, "listViewMini");
        float f = Float.MAX_VALUE;
        if (obj2 instanceof ViewGroup) {
            ViewGroup viewGroup = (ViewGroup) obj2;
            for (int i = 0; i < viewGroup.getChildCount(); i++) {
                View childAt = viewGroup.getChildAt(i);
                if (StateMap.truthy(Reflect.get(childAt, "drawInParent"))) {
                    f = Math.min(f, viewGroup.getX() + childAt.getX());
                }
            }
        }
        return f;
    }

    public static float avatarsStockLeft(Object obj) {
        float avatarsLeft = avatarsLeft(obj);
        if (avatarsLeft != Float.MAX_VALUE) {
            ST.lastAvLeft = avatarsLeft;
            return avatarsLeft;
        }
        DialogsBarState dialogsBarState = ST;
        return dialogsBarState.lastAvLeft > EdgeBlur.EDGE_EXTRA_DP ? dialogsBarState.lastAvLeft : Util.dp(17.0d);
    }

    public static Typeface bold() {
        DialogsBarState dialogsBarState = ST;
        if (dialogsBarState.boldTf == null) {
            Object callStatic = Reflect.callStatic(Reflect.cls(HeaderLayout.AU_NAME), "bold", new Object[0]);
            dialogsBarState.boldTf = callStatic instanceof Typeface ? (Typeface) callStatic : Typeface.DEFAULT_BOLD;
        }
        return dialogsBarState.boldTf;
    }

    public static void call(Object obj, String str) {
        try {
            Reflect.call(obj, str, new Object[0]);
        } catch (Throwable thp1) {
            Log.once("dlg action FAILED " + str + " " + thp1);
        }
    }

    public static void cancelKick() {
        KICK_PASSES.cancel();
    }

        public static void capsule(int i, View view, Canvas canvas, int i2, int i3, int i4, int i5, int[] iArr, int i6) {
        String str = PIDS[i];
        int i7 = i3 - (i5 / 2);
        int i8 = i7 + i5;
        StateMap stateMap = I;
        double[] lqRect = LiquidPress.lqRect(stateMap, view, str, i2, i7, i4, i8, false);
        double[] lqContent = LiquidPress.lqContent(stateMap, str, i5);
        int rint = (int) Math.rint(lqRect[0]);
        int rint2 = (int) Math.rint(lqRect[1]);
        int rint3 = (int) Math.rint(lqRect[2]);
        int rint4 = (int) Math.rint(lqRect[3]);
        double[] hit = HIT[i];
        int i9 = iArr[0];
        hit[0] = i9 + i2;
        int i10 = iArr[1];
        hit[1] = i7 + i10;
        hit[2] = i9 + i4;
        hit[3] = i10 + i8;
        HIT_ON[i] = true;
        StateMap info = stateMap.info("h" + i);
        if (info == null) {
            info = new StateMap();
            stateMap.put("h" + i, info);
        }
        GlassPill.drawPill(info, view, stateMap.get("parent"), canvas, rint, rint2, rint3, rint4, true, 1.0d, null);
        if (i6 == 1) {
            reflectStories(canvas, rint, rint2, rint3, rint4, iArr);
        }
        try {
            LiquidPress.lqHighlight(stateMap, view, canvas, str, rint, rint2, rint3, rint4, 1.0d, false);
        } catch (Throwable unused) {
        }
        double tx = (((double) (i2 + i4)) / 2.0d) + lqContent[1];
        double ty = ((double) i3) + lqContent[2];
        float scale = (float) lqContent[0];
        int themeColor = Util.themeColor("key_actionBarDefaultIcon", -1);
        canvas.save();
        canvas.translate((float) tx, (float) ty);
        canvas.scale(scale, scale);
        if (i6 == 1) {
            DialogsBarState dialogsBarState = ST;
            dialogsBarState.txt.setColor(themeColor);
            dialogsBarState.txt.setTextAlign(Paint.Align.CENTER);
            Paint.FontMetrics fontMetrics = dialogsBarState.txt.getFontMetrics();
            canvas.drawText(editText(), EdgeBlur.EDGE_EXTRA_DP, (-(fontMetrics.ascent + fontMetrics.descent)) / 2.0f, dialogsBarState.txt);
        } else if (i6 == 2) {
            DialogsBarState dialogsBarState2 = ST;
            dialogsBarState2.stroke.setColor(themeColor);
            dialogsBarState2.stroke.setStrokeWidth(Util.density() * 1.5f);
            float dp = Util.dp(9.6d);
            RectF rectF = plusOval;
            float f2 = -dp;
            rectF.set(f2, f2, dp, dp);
            canvas.drawArc(rectF, 82.0f, 188.0f, false, dialogsBarState2.stroke);
            canvas.drawArc(rectF, 298.0f, 9.0f, false, dialogsBarState2.stroke);
            canvas.drawArc(rectF, 346.0f, 25.0f, false, dialogsBarState2.stroke);
            canvas.drawArc(rectF, 37.0f, 11.0f, false, dialogsBarState2.stroke);
            float dp2 = Util.dp(4.4d);
            float f3 = -dp2;
            canvas.drawLine(f3, EdgeBlur.EDGE_EXTRA_DP, dp2, EdgeBlur.EDGE_EXTRA_DP, dialogsBarState2.stroke);
            canvas.drawLine(EdgeBlur.EDGE_EXTRA_DP, f3, EdgeBlur.EDGE_EXTRA_DP, dp2, dialogsBarState2.stroke);
        } else {
            DialogsBarState dialogsBarState3 = ST;
            dialogsBarState3.fill.setStyle(Paint.Style.FILL);
            dialogsBarState3.fill.setColor(themeColor);
            float dp3 = Util.dp(2.4d);
            float dp4 = Util.dp(7.2d);
            for (int i11 = -1; i11 <= 1; i11++) {
                canvas.drawCircle(i11 * dp4, EdgeBlur.EDGE_EXTRA_DP, dp3, ST.fill);
            }
        }
        canvas.restore();
    }

    

    public static boolean centering() {
        return on() && live();
    }

    public static int clipOutPreview(Canvas canvas, View view, Object obj) {
        try {
            Object call = Reflect.call(obj, "getParentLayout", new Object[0]);
            if (call == null) {
                return -1;
            }
            Object obj2 = Reflect.get(obj, "fragmentView");
            String[] strArr = {"containerView", "containerViewBack"};
            View view2 = null;
            for (int i = 0; i < 2; i++) {
                Object obj3 = Reflect.get(call, strArr[i]);
                if (obj3 instanceof ViewGroup) {
                    ViewGroup viewGroup = (ViewGroup) obj3;
                    for (int i2 = 0; i2 < viewGroup.getChildCount() && view2 == null; i2++) {
                        View childAt = viewGroup.getChildAt(i2);
                        if (childAt != null && childAt != obj2 && childAt.getVisibility() == 0 && childAt.getWidth() >= 8) {
                            view2 = childAt;
                        }
                    }
                    if (view2 != null) {
                        break;
                    }
                }
            }
            if (view2 == null) {
                return -1;
            }
            Rect rect = new Rect();
            if (view2.getGlobalVisibleRect(rect) && rect.width() >= 8 && rect.height() >= 8) {
                int[] iArr = new int[2];
                view.getLocationOnScreen(iArr);
                rect.offset(-iArr[0], -iArr[1]);
                int save = canvas.save();
                Path path = new Path();
                float dp = Util.dp(14.0d);
                path.addRoundRect(new RectF(rect), dp, dp, Path.Direction.CW);
                canvas.clipOutPath(path);
                return save;
            }
            return -1;
        } catch (Throwable thp2) {
            Util.err("dlgbar_preview_clip", thp2);
            return -1;
        }
    }

    public static void ctx(View view, Object obj) {
        StateMap stateMap = I;
        if (stateMap.has("parent") && stateMap.get("parent") == obj && stateMap.get("bar") == view) {
            return;
        }
        stateMap.put("parent", obj);
        stateMap.put("bar", view);
        stateMap.put("glass_tried", null);
        String[] strArr = {"h0", "h1", "h2", "hx"};
        for (int i = 0; i < 4; i++) {
            I.put(strArr[i], null);
        }
        try {
            if (Build.VERSION.SDK_INT >= 33) {
                LiquidGlass.resync();
            }
        } catch (Throwable unused) {
        }
    }

    public static String cut(String str) {
        if (str == null) {
            return "-";
        }
        if (str.length() > 14) {
            return str.substring(0, 14) + "~";
        }
        return str;
    }

    /* JADX WARN: Can't wrap try/catch for region: R(49:60|61|(1:65)|66|(2:67|68)|(2:70|(41:72|73|(1:75)(1:272)|(1:77)(1:271)|78|79|80|(1:269)(1:84)|(1:86)|87|88|89|90|91|92|(1:94)|(2:96|97)(1:263)|98|(6:251|252|253|254|255|256)(3:100|101|102)|103|(5:105|(2:107|108)|157|158|159)(5:(3:236|237|238)(1:247)|239|240|(1:242)(2:245|246)|(1:244))|(4:161|(1:163)|164|165)(1:233)|166|167|(2:169|170)|171|(1:173)(1:229)|174|175|176|177|(3:216|217|218)|179|(3:211|212|213)(1:181)|182|183|(1:207)|189|(5:199|200|201|(1:203)|204)|(2:195|196)|(3:193|118|119)(1:194)))|274|73|(0)(0)|(0)(0)|78|79|80|(1:82)|269|(0)|87|88|89|90|91|92|(0)|(0)(0)|98|(0)(0)|103|(0)(0)|(0)(0)|166|167|(0)|171|(0)(0)|174|175|176|177|(0)|179|(0)(0)|182|183|(1:185)|207|189|(0)|(0)|(0)(0)) */
    /* JADX WARN: Can't wrap try/catch for region: R(50:60|61|(1:65)|66|67|68|(2:70|(41:72|73|(1:75)(1:272)|(1:77)(1:271)|78|79|80|(1:269)(1:84)|(1:86)|87|88|89|90|91|92|(1:94)|(2:96|97)(1:263)|98|(6:251|252|253|254|255|256)(3:100|101|102)|103|(5:105|(2:107|108)|157|158|159)(5:(3:236|237|238)(1:247)|239|240|(1:242)(2:245|246)|(1:244))|(4:161|(1:163)|164|165)(1:233)|166|167|(2:169|170)|171|(1:173)(1:229)|174|175|176|177|(3:216|217|218)|179|(3:211|212|213)(1:181)|182|183|(1:207)|189|(5:199|200|201|(1:203)|204)|(2:195|196)|(3:193|118|119)(1:194)))|274|73|(0)(0)|(0)(0)|78|79|80|(1:82)|269|(0)|87|88|89|90|91|92|(0)|(0)(0)|98|(0)(0)|103|(0)(0)|(0)(0)|166|167|(0)|171|(0)(0)|174|175|176|177|(0)|179|(0)(0)|182|183|(1:185)|207|189|(0)|(0)|(0)(0)) */
    /* JADX WARN: Code restructure failed: missing block: B:183:0x02e7, code lost:
        r0 = th;
     */
    /* JADX WARN: Code restructure failed: missing block: B:184:0x02e8, code lost:
        r11 = r1;
        r8 = r2;
     */
    /* JADX WARN: Code restructure failed: missing block: B:185:0x02eb, code lost:
        r0 = th;
     */
    /* JADX WARN: Code restructure failed: missing block: B:186:0x02ec, code lost:
        r2 = r26;
        r3 = r27;
        r11 = r1;
     */
    /* JADX WARN: Code restructure failed: missing block: B:206:0x032a, code lost:
        r11.restoreToCount(r13);
     */
    /* JADX WARN: Code restructure failed: missing block: B:295:?, code lost:
        return;
     */
    /* JADX WARN: Code restructure failed: missing block: B:90:0x019f, code lost:
        r25 = r8;
     */
    /* JADX WARN: Code restructure failed: missing block: B:91:0x01a1, code lost:
        r12 = false;
     */
    /* JADX WARN: Removed duplicated region for block: B:114:0x01dd  */
    /* JADX WARN: Removed duplicated region for block: B:121:0x01f7  */
    /* JADX WARN: Removed duplicated region for block: B:137:0x025f  */
    /* JADX WARN: Removed duplicated region for block: B:142:0x0271  */
    /* JADX WARN: Removed duplicated region for block: B:146:0x0288  */
    /* JADX WARN: Removed duplicated region for block: B:150:0x0294 A[Catch: all -> 0x0215, TRY_ENTER, TRY_LEAVE, TryCatch #24 {all -> 0x0215, blocks: (B:139:0x0263, B:140:0x026b, B:147:0x028a, B:150:0x0294, B:123:0x0211, B:130:0x022d, B:135:0x0258), top: B:283:0x0211 }] */
    /* JADX WARN: Removed duplicated region for block: B:152:0x0297  */
    /* JADX WARN: Removed duplicated region for block: B:163:0x02ac  */
    /* JADX WARN: Removed duplicated region for block: B:166:0x02b3 A[Catch: all -> 0x02e7, TryCatch #4 {all -> 0x02e7, blocks: (B:164:0x02ad, B:166:0x02b3, B:168:0x02b7, B:170:0x02c2), top: B:243:0x02ad }] */
    /* JADX WARN: Removed duplicated region for block: B:181:0x02e3 A[Catch: all -> 0x032d, TRY_ENTER, TRY_LEAVE, TryCatch #9 {all -> 0x032d, blocks: (B:181:0x02e3, B:206:0x032a), top: B:254:0x0010 }] */
    /* JADX WARN: Removed duplicated region for block: B:206:0x032a A[Catch: all -> 0x032d, TRY_ENTER, TRY_LEAVE, TryCatch #9 {all -> 0x032d, blocks: (B:181:0x02e3, B:206:0x032a), top: B:254:0x0010 }] */
    /* JADX WARN: Removed duplicated region for block: B:235:0x02de A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:239:0x029f A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:247:0x0325 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:249:0x02a7 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:262:0x01d4 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:273:0x02c9 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:277:0x01ba A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:281:0x030f A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:294:? A[RETURN, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:295:? A[RETURN, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:29:0x0052 A[Catch: all -> 0x001f, TRY_LEAVE, TryCatch #27 {all -> 0x001f, blocks: (B:10:0x0017, B:17:0x0027, B:27:0x0046, B:29:0x0052, B:44:0x0082, B:46:0x0091, B:48:0x0095, B:60:0x00ba, B:62:0x00be, B:94:0x01a8, B:96:0x01af), top: B:289:0x0017 }] */
    /* JADX WARN: Removed duplicated region for block: B:57:0x00b0 A[Catch: all -> 0x02fe, TRY_ENTER, TRY_LEAVE, TryCatch #15 {all -> 0x02fe, blocks: (B:7:0x0010, B:21:0x0032, B:57:0x00b0, B:63:0x00c4, B:70:0x011c, B:75:0x0161, B:77:0x0164, B:92:0x01a2, B:76:0x0163), top: B:254:0x0010 }] */
    /* JADX WARN: Removed duplicated region for block: B:72:0x015a  */
    /* JADX WARN: Removed duplicated region for block: B:73:0x015d  */
    /* JADX WARN: Removed duplicated region for block: B:75:0x0161 A[Catch: all -> 0x02fe, TryCatch #15 {all -> 0x02fe, blocks: (B:7:0x0010, B:21:0x0032, B:57:0x00b0, B:63:0x00c4, B:70:0x011c, B:75:0x0161, B:77:0x0164, B:92:0x01a2, B:76:0x0163), top: B:254:0x0010 }] */
    /* JADX WARN: Removed duplicated region for block: B:76:0x0163 A[Catch: all -> 0x02fe, TryCatch #15 {all -> 0x02fe, blocks: (B:7:0x0010, B:21:0x0032, B:57:0x00b0, B:63:0x00c4, B:70:0x011c, B:75:0x0161, B:77:0x0164, B:92:0x01a2, B:76:0x0163), top: B:254:0x0010 }] */
    /* JADX WARN: Removed duplicated region for block: B:85:0x018d A[Catch: all -> 0x019f, TryCatch #26 {all -> 0x019f, blocks: (B:78:0x016f, B:80:0x017a, B:85:0x018d, B:86:0x0191), top: B:287:0x016f }] */
    /* JADX WARN: Removed duplicated region for block: B:94:0x01a8 A[Catch: all -> 0x001f, TRY_ENTER, TryCatch #27 {all -> 0x001f, blocks: (B:10:0x0017, B:17:0x0027, B:27:0x0046, B:29:0x0052, B:44:0x0082, B:46:0x0091, B:48:0x0095, B:60:0x00ba, B:62:0x00be, B:94:0x01a8, B:96:0x01af), top: B:289:0x0017 }] */
    /* JADX WARN: Removed duplicated region for block: B:96:0x01af A[Catch: all -> 0x001f, TRY_LEAVE, TryCatch #27 {all -> 0x001f, blocks: (B:10:0x0017, B:17:0x0027, B:27:0x0046, B:29:0x0052, B:44:0x0082, B:46:0x0091, B:48:0x0095, B:60:0x00ba, B:62:0x00be, B:94:0x01a8, B:96:0x01af), top: B:289:0x0017 }] */
    /* JADX WARN: Removed duplicated region for block: B:98:0x01b5  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
        public static void draw(Object obj, View view, Canvas canvas) {
        Object obj2;
        try {
            obj2 = Reflect.get(obj, "this$0");
        } catch (Throwable unused) {
            obj2 = null;
        }
        boolean draw = on() && eligible(obj2, view, true);
        boolean selectionMode = draw && DialogsSelection.modeNow(obj2);
        DialogsBarState st = ST;
        Object act = st.actRef.get();
        if (draw != st.lastElig && (draw || act == null || act == obj2)) {
            st.lastElig = draw;
            st.settleUntil = SystemClock.uptimeMillis() + 1000;
        }
        if (!draw) {
            Object current = st.actRef.get();
            if (current != null && obj2 != null && obj2 != current) {
                if (st.peekRec) {
                    try {
                        st.peekNode.endRecording();
                    } catch (Throwable unused2) {
                    }
                    st.peekRec = false;
                    if (st.peekReal != null) {
                        canvas = st.peekReal;
                    }
                    st.peekReal = null;
                }
                return;
            }
            boolean actionMode = false;
            try {
                actionMode = StateMap.truthy(Reflect.call(view, "isActionModeShowed", new Object[0]));
            } catch (Throwable unused3) {
            }
            restore(actionMode);
            long now = SystemClock.uptimeMillis();
            DialogsBarState st2 = ST;
            if (now < st2.settleUntil && (obj instanceof View)) {
                ((View) obj).postInvalidateOnAnimation();
            }
            if (st2.peekRec) {
                try {
                    st2.peekNode.endRecording();
                } catch (Throwable unused4) {
                }
                st2.peekRec = false;
                if (st2.peekReal != null) {
                    canvas = st2.peekReal;
                }
                st2.peekReal = null;
            }
            return;
        }
        Canvas canvas3 = canvas;
        int iSave = -1;
        int iClip = -1;
        try {
            if (SystemClock.uptimeMillis() < ST.settleUntil && (obj instanceof View)) {
                ((View) obj).postInvalidateOnAnimation();
            }
            paints();
            View content = (View) obj;
            ST.contentRef = new WeakReference<>(content);
            ST.barRef = new WeakReference<>(view);
            ST.actRef = new WeakReference<>(obj2);
            ctx(content, obj2);
            int width = view.getWidth();
            int left = view.getLeft();
            int top = view.getTop() + rowCenter(view);
            int dp = Util.dp(42.0d);
            int dp2 = Util.dp(12.0d);
            int dp3 = Util.dp(8.0d);
            boolean backVisible = false;
            try {
                Object back = Reflect.call(view, "getBackButton", new Object[0]);
                backVisible = back instanceof View && ((View) back).getVisibility() == 0;
            } catch (Throwable unused5) {
            }
            DialogsBarState st3 = ST;
            st3.txt.setTextSize(Util.dp(17.0d));
            String edit = editText();
            int measureEdit = (int) Math.ceil(st3.txt.measureText(edit));
            int pad = Util.dp(25.0d);
            int i3 = left + dp2;
            int iMax = i3 + Math.max(measureEdit + pad, dp + Util.dp(8.0d));
            int i4 = (width + left) - dp2;
            int i5 = i4 - dp;
            int i6 = i5 - dp3;
            int i7 = i6 - dp;
            boolean editAtStart = !backVisible;
            st3.editRight = backVisible ? iMax : left;
            st3.stoLeft = i7;
            int[] loc = new int[2];
            content.getLocationOnScreen(loc);
            boolean preview = false;
            try {
                Object parent = Reflect.call(obj2, "getParentLayout", new Object[0]);
                if (parent != null && StateMap.truthy(Reflect.call(parent, "isInPreviewMode", new Object[0]))) {
                    preview = true;
                }
            } catch (Throwable unused6) {
            }
            if (!preview) {
                st3.peekClosedAt = 0L;
            }
            boolean peek = false;
            try {
                peek = HeaderState.peekActive(preview, SystemClock.uptimeMillis(), st3.peekClosedAt);
            } catch (Throwable unused7) {
            }
            DialogsBarState st4 = ST;
            if (peek != st4.peekWas) {
                st4.peekWas = peek;
                flushStock();
            }
            if (peek) {
                iClip = clipOutPreview(canvas3, content, obj2);
            }
            if (peek) {
                st4.peekSince = 0L;
                st4.peekA = 1.0f;
                iSave = canvas3.save();
                canvas3.clipRect(0, 0, 0, 0);
            } else {
                st4.peekSince = 0L;
                st4.peekA = EdgeBlur.EDGE_EXTRA_DP;
                iSave = -1;
            }
            if (selectionMode) {
                for (int i = 0; i < 3; i++) {
                    HIT_ON[i] = false;
                }
                ST.pressed = -1;
            } else {
                if (editAtStart) {
                    capsule(0, content, canvas3, i3, top, iMax, dp, loc, 1);
                }
                if (DialogsSelection.editIdle()) {
                    HIT_ON[1] = false;
                    HIT_ON[2] = false;
                } else {
                    capsule(1, content, canvas3, i7, top, i6, dp, loc, 2);
                    capsule(2, content, canvas3, i5, top, i4, dp, loc, 3);
                }
                if (!editAtStart) {
                    HIT_ON[0] = false;
                }
            }
            if (peek) {
                for (int i = 0; i < 3; i++) {
                    HIT_ON[i] = false;
                }
                ST.pressed = -1;
            }
            hideMenu(view, true);
            titleSizes(view, true);
            DialogsBarState st5 = ST;
            st5.active = true;
            st5.wasActive = false;
            layoutGroup(view);
            syncStock();
            if (!selectionMode) {
                drawTexts(canvas3, top);
            }
            endPeekNode();
            Canvas canvas2 = st5.peekReal != null ? st5.peekReal : canvas3;
            st5.peekReal = null;
            if (iSave >= 0) {
                try {
                    canvas2.restoreToCount(iSave);
                } catch (Throwable unused8) {
                }
                iSave = -1;
            }
            if (iClip >= 0) {
                try {
                    canvas2.restoreToCount(iClip);
                } catch (Throwable unused9) {
                }
                iClip = -1;
            }
            if (ST.pressed < 0 || ST.ownActive || SystemClock.uptimeMillis() - ST.lastTouch < 1000) {
                content.postInvalidateOnAnimation();
            }
            if (ST.peekRec) {
                try {
                    ST.peekNode.endRecording();
                } catch (Throwable unused10) {
                }
                ST.peekRec = false;
                if (ST.peekReal != null) {
                    canvas2 = ST.peekReal;
                }
                ST.peekReal = null;
            }
            if (iSave >= 0) {
                try {
                    canvas2.restoreToCount(iSave);
                } catch (Throwable unused11) {
                }
            }
            if (iClip >= 0) {
                canvas2.restoreToCount(iClip);
            }
        } catch (Throwable th) {
            Util.err("dlgbar_draw", th);
            restore();
            DialogsBarState st6 = ST;
            if (st6.peekRec) {
                try {
                    st6.peekNode.endRecording();
                } catch (Throwable unused12) {
                }
                st6.peekRec = false;
                if (st6.peekReal != null) {
                    canvas3 = st6.peekReal;
                }
                st6.peekReal = null;
            }
            if (iSave >= 0) {
                try {
                    canvas3.restoreToCount(iSave);
                } catch (Throwable unused13) {
                }
            }
            if (iClip >= 0) {
                canvas3.restoreToCount(iClip);
            }
        }
    }

    

    public static void drawTexts(Canvas canvas, int i) {
        String str;
        TextPaint textPaint;
        try {
            DialogsBarState dialogsBarState = ST;
            if (dialogsBarState.ownTitle && dialogsBarState.connPaint != null) {
                dialogsBarState.connPaint.setTextSize(Util.dp(17.0d));
                dialogsBarState.connPaint.setTextAlign(Paint.Align.LEFT);
                Paint.FontMetrics fontMetrics = dialogsBarState.connPaint.getFontMetrics();
                float f = i;
                float f2 = f - ((fontMetrics.ascent + fontMetrics.descent) / 2.0f);
                float f3 = dialogsBarState.connAlpha;
                float f4 = 1.0f - f3;
                if (f4 > 0.01f && dialogsBarState.titleDraw != null) {
                    float f5 = dialogsBarState.titleG + dialogsBarState.titleLead;
                    Util.pcolor(dialogsBarState.connPaint, dialogsBarState.titleColor, f4);
                    canvas.drawText(dialogsBarState.titleDraw, f5, f2, dialogsBarState.connPaint);
                    if (dialogsBarState.titleStarW > EdgeBlur.EDGE_EXTRA_DP && dialogsBarState.statusDr != null) {
                        int dp = Util.dp(18.0d);
                        int round = Math.round(f5 + dialogsBarState.titleTextW + Util.dp(4.0d));
                        Rect copyBounds = dialogsBarState.statusDr.copyBounds();
                        float f6 = dp / 2.0f;
                        dialogsBarState.statusDr.setBounds(round, Math.round(f - f6), dp + round, Math.round(f6 + f));
                        dialogsBarState.statusDr.setAlpha(Math.round(f4 * 255.0f));
                        dialogsBarState.statusDr.draw(canvas);
                        dialogsBarState.statusDr.setAlpha(255);
                        dialogsBarState.statusDr.setBounds(copyBounds);
                    }
                }
                if (f3 <= 0.01f || dialogsBarState.connDrawCur == null) {
                    return;
                }
                float f7 = dialogsBarState.connG + dialogsBarState.connLead;
                float dp2 = Util.dp(22.0d);
                if (dialogsBarState.spin == null) {
                    dialogsBarState.spin = new Paint(1);
                    dialogsBarState.spin.setStyle(Paint.Style.STROKE);
                    dialogsBarState.spin.setStrokeCap(Paint.Cap.ROUND);
                }
                float density = Util.density() * 1.5f;
                dialogsBarState.spin.setStrokeWidth(density);
                float f8 = dp2 / 2.0f;
                float f9 = f8 - (density / 2.0f);
                float f10 = f8 + f7;
                Util.pcolor(dialogsBarState.spin, Util.lum(dialogsBarState.connColor) > 127.0d ? -7826742 : (dialogsBarState.connColor & 16777215) | (-1728053248), f3);
                canvas.drawArc(f10 - f9, f - f9, f10 + f9, f + f9, (((float) (SystemClock.uptimeMillis() % 490)) / 490.0f) * 360.0f, 285.0f, false, dialogsBarState.spin);
                float f11 = f7 + dialogsBarState.connSpinW;
                if (dialogsBarState.connDrawPrev == null) {
                    float f12 = dialogsBarState.connWCur;
                } else {
                    float f13 = dialogsBarState.connWPrev;
                    float f14 = dialogsBarState.connWCur;
                    float f15 = dialogsBarState.connWPrev;
                    float f16 = dialogsBarState.connK;
                }
                if (dialogsBarState.connDrawPrev == null || dialogsBarState.connK >= 1.0f) {
                    Util.pcolor(dialogsBarState.connPaint, dialogsBarState.connColor, f3);
                    str = dialogsBarState.connDrawCur;
                    textPaint = dialogsBarState.connPaint;
                } else {
                    Util.pcolor(dialogsBarState.connPaint, dialogsBarState.connColor, (1.0f - dialogsBarState.connK) * f3);
                    canvas.drawText(dialogsBarState.connDrawPrev, f11, f2, dialogsBarState.connPaint);
                    Util.pcolor(dialogsBarState.connPaint, dialogsBarState.connColor, f3 * dialogsBarState.connK);
                    str = dialogsBarState.connDrawCur;
                    textPaint = dialogsBarState.connPaint;
                }
                canvas.drawText(str, f11, f2, textPaint);
            }
        } catch (Throwable thp4) {
            Util.err("dlgbar_texts", thp4);
        }
    }

    public static void edit(Object obj) {
        try {
            Object obj2 = Reflect.get(obj, "viewPages");
            View view = null;
            Object obj3 = obj2 instanceof Object[] ? ((Object[]) obj2)[0] : null;
            Object obj4 = obj3 == null ? null : Reflect.get(obj3, "listView");
            if (!(obj4 instanceof ViewGroup)) {
                Log.once("dlg edit: no list");
                return;
            }
            ViewGroup viewGroup = (ViewGroup) obj4;
            Class<?> cls = Reflect.cls("org.telegram.ui.Cells.DialogCell");
            for (int i = 0; i < viewGroup.getChildCount(); i++) {
                View childAt = viewGroup.getChildAt(i);
                if (cls != null && cls.isInstance(childAt) && ((childAt.getTop() >= viewGroup.getPaddingTop() - 2 || view == null) && (view == null || (childAt.getTop() < view.getTop() && childAt.getTop() >= 0)))) {
                    view = childAt;
                }
            }
            if (view == null) {
                Log.once("dlg edit: no dialog cell");
                return;
            }
            Object call = Reflect.call(view, "getDialogId", new Object[0]);
            if ((call instanceof Number) && ((Number) call).longValue() != 0) {
                Reflect.call(obj, "showOrUpdateActionMode", Long.valueOf(((Number) call).longValue()), view);
                return;
            }
            Log.once("dlg edit: no dialog id");
        } catch (Throwable thp5) {
            Log.once("dlg action FAILED edit " + thp5);
        }
    }

    public static int editInk() {
        return Util.themeColor("key_actionBarDefaultIcon", -1);
    }

    public static String editRaw() {
        DialogsBarState dialogsBarState = ST;
        if (dialogsBarState.editLabel != null) {
            return dialogsBarState.editLabel;
        }
        String str = null;
        try {
            Object obj = Reflect.getStatic(Reflect.cls("org.telegram.messenger.R$string"), "Edit");
            if (obj instanceof Number) {
                Object callStatic = Reflect.callStatic(Reflect.cls("org.telegram.messenger.LocaleController"), "getString", Integer.valueOf(((Number) obj).intValue()));
                if (callStatic instanceof CharSequence) {
                    str = callStatic.toString();
                }
            }
        } catch (Throwable unused) {
        }
        DialogsBarState dialogsBarState2 = ST;
        if (str == null || str.length() == 0) {
            str = Strings.get("engine.edit", "Edit");
        }
        dialogsBarState2.editLabel = str;
        return dialogsBarState2.editLabel;
    }

    public static String editText() {
        return DialogsSelection.editOn() ? DialogsSelection.done() : editRaw();
    }

    public static boolean eligible(Object obj, View view) {
        return eligible(obj, view, false);
    }

    public static boolean eligible(Object obj, View view, boolean z) {
        String str;
        if (obj == null) {
            str = "no activity (this$0)";
        } else if (view == null || !view.isShown()) {
            str = "bar hidden";
        } else if (StateMap.truthy(Reflect.get(obj, "onlySelect"))) {
            return no("onlySelect");
        } else {
            if (forumOpen(obj)) {
                str = "forum open";
            } else if (Util.safeInt(Reflect.get(obj, "folderId"), 0) != 0) {
                str = "archive";
            } else if (StateMap.truthy(Reflect.call(view, "isActionModeShowed", new Object[0])) && (!z || !DialogsSelection.modeNow(obj))) {
                str = "action mode";
            } else if (!StateMap.truthy(Reflect.call(view, "isSearchFieldVisible", new Object[0]))) {
                if (StateMap.truthy(Reflect.get(obj, "searching"))) {
                    return no("searching");
                }
                if (StateMap.truthy(Reflect.get(obj, "searchIsShowed"))) {
                    return no("searchIsShowed");
                }
                return true;
            } else {
                str = "search field";
            }
        }
        return no(str);
    }

    public static void endPeekNode() {
        DialogsBarState dialogsBarState = ST;
        if (dialogsBarState.peekRec) {
            dialogsBarState.peekRec = false;
            try {
                dialogsBarState.peekNode.endRecording();
                float max = Math.max(0.1f, dialogsBarState.peekA * Util.dp(8.0d));
                dialogsBarState.peekNode.setRenderEffect(RenderEffect.createBlurEffect(max, max, Shader.TileMode.CLAMP));
                if (dialogsBarState.peekDim == null) {
                    dialogsBarState.peekDim = new Paint();
                }
                int round = Math.round((1.0f - (dialogsBarState.peekA * 0.45f)) * 255.0f);
                dialogsBarState.peekDim.setColorFilter(new LightingColorFilter(round | (round << 16) | (-16777216) | (round << 8), 0));
                dialogsBarState.peekNode.setUseCompositingLayer(true, dialogsBarState.peekDim);
                dialogsBarState.peekReal.drawRenderNode(dialogsBarState.peekNode);
            } catch (Throwable thp6) {
                Util.err("dlgbar_peek_draw", thp6);
            }
        }
    }

    public static void enforceTitleSize(View view) {
    }

    public static float f(Object obj, String str) {
        Object obj2 = Reflect.get(obj, str);
        return obj2 instanceof Number ? ((Number) obj2).floatValue() : EdgeBlur.EDGE_EXTRA_DP;
    }

    public static void fadeEdge(Canvas canvas, float f, float f2, float f3, float f4) {
        DialogsBarState dialogsBarState = ST;
        if (dialogsBarState.fadePaint == null) {
            dialogsBarState.fadePaint = new Paint(1);
            dialogsBarState.fadePaint.setShader(new LinearGradient((float) EdgeBlur.EDGE_EXTRA_DP, (float) EdgeBlur.EDGE_EXTRA_DP, 1.0f, (float) EdgeBlur.EDGE_EXTRA_DP, new int[]{16711680, -65536}, new float[]{EdgeBlur.EDGE_EXTRA_DP, 1.0f}, Shader.TileMode.CLAMP));
            dialogsBarState.fadePaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.DST_OUT));
            dialogsBarState.fadeMatrix = new Matrix();
        }
        dialogsBarState.fadeMatrix.reset();
        dialogsBarState.fadeMatrix.setScale(f4, 1.0f);
        float f5 = f - f4;
        dialogsBarState.fadeMatrix.postTranslate(f5, EdgeBlur.EDGE_EXTRA_DP);
        ((LinearGradient) dialogsBarState.fadePaint.getShader()).setLocalMatrix(dialogsBarState.fadeMatrix);
        canvas.drawRect(f5, f2, f + 1.0f, f3, dialogsBarState.fadePaint);
    }

    public static void fire(final int i) {
        DialogsBarState dialogsBarState = ST;
        final Object obj = dialogsBarState.actRef.get();
        View view = dialogsBarState.barRef.get();
        if (obj == null || view == null) {
            return;
        }
        final int current = Lifecycle.current();
        view.post(new Runnable() { // from class: com.itsrin.iosexp.dialogs.DialogsBar.1
            @Override // java.lang.Runnable
            public void run() {
                if (Lifecycle.valid(current)) {
                    try {
                        int i2 = i;
                        if (i2 == 0) {
                            if (DialogsSelection.editOn()) {
                                DialogsSelection.exitEdit(obj);
                            } else {
                                DialogsSelection.enterEdit(obj);
                            }
                        } else if (i2 == 1) {
                            DialogsBar.call(obj, "openStoriesRecorder");
                        } else {
                            DialogsBar.openOptions(obj);
                        }
                    } catch (Throwable thp7) {
                        Util.err("dlgbar_fire", thp7);
                    }
                }
            }
        });
    }

    public static String fit(String str, float f) {
        if (str == null) {
            return null;
        }
        DialogsBarState dialogsBarState = ST;
        return dialogsBarState.connPaint.measureText(str) <= ((float) Util.dp(1.0d)) + f ? str : TextUtils.ellipsize(str, dialogsBarState.connPaint, Math.max((float) EdgeBlur.EDGE_EXTRA_DP, f), TextUtils.TruncateAt.END).toString();
    }

    public static void flushStock() {
        DialogsBarState dialogsBarState = ST;
        Object[] objArr = {dialogsBarState.t0Ref.get(), dialogsBarState.t1Ref.get(), dialogsBarState.ttlViewRef.get(), dialogsBarState.logoRef.get(), dialogsBarState.statusRef.get(), dialogsBarState.cellRef.get()};
        for (int i = 0; i < 6; i++) {
            Object obj = objArr[i];
            try {
                if (obj instanceof View) {
                    ((View) obj).postInvalidateOnAnimation();
                }
            } catch (Throwable unused) {
            }
        }
    }

    public static boolean forumOpen(Object obj) {
        Object obj2;
        if (obj == null) {
            obj2 = null;
        } else {
            try {
                obj2 = Reflect.get(obj, "rightSlidingDialogContainer");
            } catch (Throwable unused) {
                return false;
            }
        }
        if (obj2 == null) {
            return false;
        }
        return Reflect.has(obj2, "hasFragment", 0) ? StateMap.truthy(Reflect.call(obj2, "hasFragment", new Object[0])) : Reflect.get(obj2, "fragment") != null;
    }

    public static float groupLeft(float f, float f2, float f3) {
        float f4 = f + f2;
        DialogsBarState dialogsBarState = ST;
        float dp = dialogsBarState.editRight + Util.dp(14.0d);
        float dp2 = (dialogsBarState.stoLeft - Util.dp(17.0d)) - f4;
        return dp2 < dp ? dp : Math.max(dp, Math.min(dp2, (f3 - f4) / 2.0f));
    }

    public static void hideMenu(View view, boolean z) {
        try {
            Object obj = Reflect.get(view, "menu");
            if (obj instanceof View) {
                View view2 = (View) obj;
                DialogsBarState dialogsBarState = ST;
                dialogsBarState.menuRef = new WeakReference<>(view2);
                if (z && view2.getVisibility() == 0) {
                    view2.setVisibility(4);
                    dialogsBarState.menuHidden = true;
                } else if (!z && dialogsBarState.menuHidden) {
                    view2.setVisibility(0);
                    dialogsBarState.menuHidden = false;
                }
            }
        } catch (Throwable thp8) {
            Util.err("dlgbar_menu", thp8);
        }
    }

    public static int hit(MotionEvent motionEvent, double d) {
        float rawX = motionEvent.getRawX();
        float rawY = motionEvent.getRawY();
        for (int i = 0; i < 3; i++) {
            if (HIT_ON[i]) {
                double[] dArr = HIT[i];
                double d2 = rawX;
                if (d2 >= dArr[0] - d && d2 <= dArr[2] + d) {
                    double d3 = rawY;
                    if (d3 >= dArr[1] - d && d3 <= dArr[3] + d) {
                        return i;
                    }
                }
            }
        }
        return -1;
    }

    public static int install() {
        int all = Hooks.all("org.telegram.ui.ActionBar.ActionBarLayout", "finishPreviewFragment", new DialogsBarHooks.PreviewClose()) + 0 + Hooks.all("org.telegram.ui.ActionBar.ActionBarLayout", "onBackPressed", new DialogsBarHooks.PreviewBack()) + Hooks.all("org.telegram.ui.ActionBar.ActionBarLayout", "closeLastFragment", new DialogsBarHooks.PreviewBack()) + Hooks.all("org.telegram.ui.LaunchActivity", "onBackPressed", new DialogsBarHooks.PreviewBack()) + Hooks.all(HeaderLayout.AB_NAME, "hideActionMode", new DialogsBarHooks.ExitHide());
        if (Reflect.cls("org.telegram.ui.Components.AnimatedTextView") != null) {
            all += Hooks.all("org.telegram.ui.Components.AnimatedTextView", "setTextSize", new DialogsBarHooks.CellTitleSizeHook());
        }
        if (Reflect.cls("org.telegram.ui.DialogsActivity$ContentView") != null) {
            all += Hooks.all("org.telegram.ui.DialogsActivity$ContentView", "dispatchDraw", new DialogsBarHooks.AfterContent());
        }
        if (Reflect.cls("org.telegram.ui.Stories.DialogStoriesCell") != null) {
            all += Hooks.all("org.telegram.ui.Stories.DialogStoriesCell", "dispatchDraw", new DialogsBarHooks.CellDraw());
        }
        if (Reflect.cls("org.telegram.ui.Components.AnimatedTextView") != null) {
            all += Hooks.all("org.telegram.ui.Components.AnimatedTextView", "onDraw", new DialogsBarHooks.CellTitleDraw());
        }
        if (Reflect.cls("org.telegram.ui.ActionBar.SimpleTextView") != null) {
            all += Hooks.all("org.telegram.ui.ActionBar.SimpleTextView", "onDraw", new DialogsBarHooks.TitleDraw());
        }
        int all2 = all + Hooks.all("android.widget.ImageView", "onDraw", new DialogsBarHooks.IconSkip());
        if (Reflect.cls("org.telegram.ui.Components.ItemOptions") != null) {
            all2 = all2 + Hooks.all("org.telegram.ui.Components.ItemOptions", "setTranslationY", new DialogsBarHooks.NoDotsShift()) + Hooks.all("org.telegram.ui.Components.ItemOptions", "show", new DialogsBarHooks.ScrimOff());
        }
        if (Reflect.cls("org.telegram.ui.ActionBar.SimpleTextView") != null) {
            all2 += Hooks.all("org.telegram.ui.ActionBar.SimpleTextView", "setTextSize", new DialogsBarHooks.TitleSizeHook());
        }
        String[] strArr = {"onResume", "onTransitionAnimationEnd", "onBecomeFullyVisible", "createView"};
        for (int i = 0; i < 4; i++) {
            all2 += Hooks.all("org.telegram.ui.DialogsActivity", strArr[i], new DialogsBarHooks.Kick());
        }
        return all2 + Hooks.all("org.telegram.ui.LaunchActivity", "onResume", new DialogsBarHooks.Kick());
    }

    public static void inval() {
        DialogsBarState dialogsBarState = ST;
        dialogsBarState.lastTouch = SystemClock.uptimeMillis();
        View view = dialogsBarState.contentRef.get();
        if (view != null) {
            view.postInvalidateOnAnimation();
        }
    }

    public static boolean isBarTitle(Object obj) {
        if (obj != null) {
            DialogsBarState dialogsBarState = ST;
            if (obj == dialogsBarState.t0Ref.get() || obj == dialogsBarState.t1Ref.get()) {
                return true;
            }
        }
        return false;
    }

    public static boolean isOverlayStr(String str) {
        if (str != null) {
            DialogsBarState dialogsBarState = ST;
            if (str.equals(dialogsBarState.connCur) || str.equals(dialogsBarState.connPrev) || str.equals(dialogsBarState.connLocalized)) {
                return true;
            }
        }
        return false;
    }

    public static boolean isStoriesCell(Object obj) {
        DialogsBarState dialogsBarState = ST;
        if (!dialogsBarState.cellClsSet) {
            dialogsBarState.cellCls = Reflect.cls("org.telegram.ui.Stories.DialogStoriesCell");
            dialogsBarState.cellClsSet = true;
        }
        Class<?> cls = obj.getClass();
        return dialogsBarState.cellCls != null ? cls == dialogsBarState.cellCls || dialogsBarState.cellCls.isAssignableFrom(cls) : cls.getName().endsWith("DialogStoriesCell");
    }

    public static void kick() {
        settle();
        LiveRefresh.invalidateAll();
        KICK_PASSES.fire();
    }

    public static void labelsChanged() {
        ST.editLabel = null;
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Removed duplicated region for block: B:122:0x0233 A[Catch: all -> 0x02e1, TryCatch #1 {all -> 0x02e1, blocks: (B:2:0x0000, B:4:0x0006, B:7:0x0011, B:9:0x001d, B:16:0x003d, B:18:0x0047, B:19:0x0055, B:21:0x0069, B:22:0x006f, B:24:0x0074, B:29:0x0082, B:31:0x00a5, B:33:0x00ab, B:35:0x00af, B:38:0x00b7, B:40:0x00c6, B:44:0x00e6, B:46:0x00ee, B:47:0x00f5, B:53:0x0107, B:55:0x010f, B:57:0x0113, B:61:0x011e, B:63:0x0126, B:65:0x012c, B:66:0x0134, B:70:0x014b, B:72:0x0151, B:75:0x0158, B:80:0x0165, B:82:0x0169, B:84:0x016f, B:86:0x0175, B:88:0x017b, B:90:0x018a, B:92:0x018e, B:96:0x01a5, B:101:0x01ba, B:103:0x01c0, B:105:0x01c6, B:100:0x01b0, B:106:0x01c8, B:116:0x0204, B:119:0x020c, B:120:0x0210, B:122:0x0233, B:124:0x0243, B:126:0x0268, B:128:0x026c, B:132:0x02a0, B:134:0x02ae, B:135:0x02b2, B:137:0x02b8, B:139:0x02c2, B:143:0x02d4, B:144:0x02dd, B:138:0x02bb, B:131:0x029c, B:69:0x013d, B:50:0x00fc, B:15:0x002f), top: B:154:0x0000 }] */
    /* JADX WARN: Removed duplicated region for block: B:123:0x0242  */
    /* JADX WARN: Removed duplicated region for block: B:126:0x0268 A[Catch: all -> 0x02e1, TryCatch #1 {all -> 0x02e1, blocks: (B:2:0x0000, B:4:0x0006, B:7:0x0011, B:9:0x001d, B:16:0x003d, B:18:0x0047, B:19:0x0055, B:21:0x0069, B:22:0x006f, B:24:0x0074, B:29:0x0082, B:31:0x00a5, B:33:0x00ab, B:35:0x00af, B:38:0x00b7, B:40:0x00c6, B:44:0x00e6, B:46:0x00ee, B:47:0x00f5, B:53:0x0107, B:55:0x010f, B:57:0x0113, B:61:0x011e, B:63:0x0126, B:65:0x012c, B:66:0x0134, B:70:0x014b, B:72:0x0151, B:75:0x0158, B:80:0x0165, B:82:0x0169, B:84:0x016f, B:86:0x0175, B:88:0x017b, B:90:0x018a, B:92:0x018e, B:96:0x01a5, B:101:0x01ba, B:103:0x01c0, B:105:0x01c6, B:100:0x01b0, B:106:0x01c8, B:116:0x0204, B:119:0x020c, B:120:0x0210, B:122:0x0233, B:124:0x0243, B:126:0x0268, B:128:0x026c, B:132:0x02a0, B:134:0x02ae, B:135:0x02b2, B:137:0x02b8, B:139:0x02c2, B:143:0x02d4, B:144:0x02dd, B:138:0x02bb, B:131:0x029c, B:69:0x013d, B:50:0x00fc, B:15:0x002f), top: B:154:0x0000 }] */
    /* JADX WARN: Removed duplicated region for block: B:142:0x02d2 A[ADDED_TO_REGION] */
    /* JADX WARN: Removed duplicated region for block: B:152:0x01cc A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:68:0x0138  */
    /* JADX WARN: Removed duplicated region for block: B:69:0x013d A[Catch: all -> 0x02e1, TryCatch #1 {all -> 0x02e1, blocks: (B:2:0x0000, B:4:0x0006, B:7:0x0011, B:9:0x001d, B:16:0x003d, B:18:0x0047, B:19:0x0055, B:21:0x0069, B:22:0x006f, B:24:0x0074, B:29:0x0082, B:31:0x00a5, B:33:0x00ab, B:35:0x00af, B:38:0x00b7, B:40:0x00c6, B:44:0x00e6, B:46:0x00ee, B:47:0x00f5, B:53:0x0107, B:55:0x010f, B:57:0x0113, B:61:0x011e, B:63:0x0126, B:65:0x012c, B:66:0x0134, B:70:0x014b, B:72:0x0151, B:75:0x0158, B:80:0x0165, B:82:0x0169, B:84:0x016f, B:86:0x0175, B:88:0x017b, B:90:0x018a, B:92:0x018e, B:96:0x01a5, B:101:0x01ba, B:103:0x01c0, B:105:0x01c6, B:100:0x01b0, B:106:0x01c8, B:116:0x0204, B:119:0x020c, B:120:0x0210, B:122:0x0233, B:124:0x0243, B:126:0x0268, B:128:0x026c, B:132:0x02a0, B:134:0x02ae, B:135:0x02b2, B:137:0x02b8, B:139:0x02c2, B:143:0x02d4, B:144:0x02dd, B:138:0x02bb, B:131:0x029c, B:69:0x013d, B:50:0x00fc, B:15:0x002f), top: B:154:0x0000 }] */
    /* JADX WARN: Removed duplicated region for block: B:72:0x0151 A[Catch: all -> 0x02e1, TryCatch #1 {all -> 0x02e1, blocks: (B:2:0x0000, B:4:0x0006, B:7:0x0011, B:9:0x001d, B:16:0x003d, B:18:0x0047, B:19:0x0055, B:21:0x0069, B:22:0x006f, B:24:0x0074, B:29:0x0082, B:31:0x00a5, B:33:0x00ab, B:35:0x00af, B:38:0x00b7, B:40:0x00c6, B:44:0x00e6, B:46:0x00ee, B:47:0x00f5, B:53:0x0107, B:55:0x010f, B:57:0x0113, B:61:0x011e, B:63:0x0126, B:65:0x012c, B:66:0x0134, B:70:0x014b, B:72:0x0151, B:75:0x0158, B:80:0x0165, B:82:0x0169, B:84:0x016f, B:86:0x0175, B:88:0x017b, B:90:0x018a, B:92:0x018e, B:96:0x01a5, B:101:0x01ba, B:103:0x01c0, B:105:0x01c6, B:100:0x01b0, B:106:0x01c8, B:116:0x0204, B:119:0x020c, B:120:0x0210, B:122:0x0233, B:124:0x0243, B:126:0x0268, B:128:0x026c, B:132:0x02a0, B:134:0x02ae, B:135:0x02b2, B:137:0x02b8, B:139:0x02c2, B:143:0x02d4, B:144:0x02dd, B:138:0x02bb, B:131:0x029c, B:69:0x013d, B:50:0x00fc, B:15:0x002f), top: B:154:0x0000 }] */
    /* JADX WARN: Removed duplicated region for block: B:73:0x0155  */
    /* JADX WARN: Removed duplicated region for block: B:82:0x0169 A[Catch: all -> 0x02e1, TryCatch #1 {all -> 0x02e1, blocks: (B:2:0x0000, B:4:0x0006, B:7:0x0011, B:9:0x001d, B:16:0x003d, B:18:0x0047, B:19:0x0055, B:21:0x0069, B:22:0x006f, B:24:0x0074, B:29:0x0082, B:31:0x00a5, B:33:0x00ab, B:35:0x00af, B:38:0x00b7, B:40:0x00c6, B:44:0x00e6, B:46:0x00ee, B:47:0x00f5, B:53:0x0107, B:55:0x010f, B:57:0x0113, B:61:0x011e, B:63:0x0126, B:65:0x012c, B:66:0x0134, B:70:0x014b, B:72:0x0151, B:75:0x0158, B:80:0x0165, B:82:0x0169, B:84:0x016f, B:86:0x0175, B:88:0x017b, B:90:0x018a, B:92:0x018e, B:96:0x01a5, B:101:0x01ba, B:103:0x01c0, B:105:0x01c6, B:100:0x01b0, B:106:0x01c8, B:116:0x0204, B:119:0x020c, B:120:0x0210, B:122:0x0233, B:124:0x0243, B:126:0x0268, B:128:0x026c, B:132:0x02a0, B:134:0x02ae, B:135:0x02b2, B:137:0x02b8, B:139:0x02c2, B:143:0x02d4, B:144:0x02dd, B:138:0x02bb, B:131:0x029c, B:69:0x013d, B:50:0x00fc, B:15:0x002f), top: B:154:0x0000 }] */
    /* JADX WARN: Removed duplicated region for block: B:98:0x01ab  */
    /* JADX WARN: Type inference failed for: r2v45 */
    /* JADX WARN: Type inference failed for: r2v46, types: [android.graphics.drawable.Drawable] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
        public static void layoutGroup(View view) {
        try {
            if (!centering()) {
                return;
            }
            DialogsBarState st = ST;
            if (st.stoLeft <= EdgeBlur.EDGE_EXTRA_DP) {
                return;
            }
            long nanoTime = System.nanoTime();
            long last = st.frameKey;
            if (last == 0 || nanoTime - last >= 4000000L) {
                float dt = last == 0 ? 16.0f : Math.max(EdgeBlur.EDGE_EXTRA_DP, Math.min(64.0f, ((float) (nanoTime - last)) / 1000000.0f));
                st.frameKey = nanoTime;
                paints();
                if (st.connPaint == null) {
                    TextPaint textPaint = new TextPaint(1);
                    st.connPaint = textPaint;
                    textPaint.setTypeface(bold());
                }
                st.connPaint.setTextSize(Util.dp(17.0d));
                Object obj2 = st.actRef.get();
                if (obj2 != null) {
                    obj2 = Reflect.get(obj2, "dialogStoriesCell");
                }
                boolean z2 = (obj2 instanceof View) && ((View) obj2).getVisibility() == 0;
                if (obj2 != null) {
                    st.cellRef = new WeakReference<>(obj2);
                    st.logoRef = new WeakReference<>(Reflect.get(obj2, "telegramLogoView"));
                    st.statusRef = new WeakReference<>(Reflect.get(obj2, "emojiStatusView"));
                }
                float progress = z2 ? progress(obj2) : 0.0f;
                st.lastProg = progress;
                int mini = z2 ? miniCount(obj2) : 0;
                float strip = mini > 0 ? (stripWidth(mini) + Util.dp(8.0d)) * progress : 0.0f;
                float width = view.getWidth() + (view.getLeft() * 2.0f);
                View title = titleViews(view)[0];
                String overlay = overlayText(view, obj2, z2);
                float target = overlay != null ? 1.0f : 0.0f;
                float alpha = st.connAlpha;
                if (alpha >= target) {
                    if (alpha > target) {
                        alpha = Math.max(target, alpha - (dt / 180.0f));
                    }
                } else {
                    alpha = Math.min(target, alpha + (dt / 180.0f));
                }
                st.connAlpha = alpha;
                if (overlay != null && !overlay.equals(st.connCur)) {
                    st.connPrev = (st.connCur != null && st.connAlpha > 0.05f) ? st.connCur : null;
                    st.connCur = overlay;
                    st.connChangeNs = nanoTime;
                }
                if (overlay == null && st.connAlpha <= EdgeBlur.EDGE_EXTRA_DP) {
                    st.connCur = null;
                    st.connPrev = null;
                    st.connDrawCur = null;
                    st.connDrawPrev = null;
                }
                float k;
                if (st.connPrev == null) {
                    k = 1.0f;
                } else {
                    k = Math.min(1.0f, ((nanoTime - st.connChangeNs) / 1000000.0f) / 160.0f);
                }
                st.connK = k;
                if (k >= 1.0f) {
                    st.connPrev = null;
                }
                st.ownActive = overlay == null || st.connAlpha > 0.01f;
                if (title != null) {
                    String titleText = textOf(title);
                    if (overlay == null && titleText.length() > 0 && !isOverlayStr(titleText)) {
                        st.baseTitle = titleText;
                        Object right = Reflect.call(title, "getRightDrawable", new Object[0]);
                        st.statusDr = right instanceof Drawable ? (Drawable) right : null;
                    }
                    try {
                        Object color = Reflect.call(title, "getTextColor", new Object[0]);
                        if (color instanceof Number) {
                            st.titleColor = ((Number) color).intValue();
                        }
                    } catch (Throwable unused) {
                    }
                }
                if (st.baseTitle == null) {
                    String fromCell = obj2 == null ? "" : textOf(Reflect.get(obj2, "titleView"));
                    if (fromCell.length() > 0 && !isOverlayStr(fromCell)) {
                        st.baseTitle = fromCell;
                    }
                }
                if (st.baseTitle == null) {
                    String fallback = null;
                    try {
                        Object id = Reflect.getStatic(Reflect.cls("org.telegram.messenger.R$string"), "FilterChats");
                        if (id instanceof Number) {
                            Object localized = Reflect.callStatic(Reflect.cls("org.telegram.messenger.LocaleController"), "getString", Integer.valueOf(((Number) id).intValue()));
                            if (localized instanceof CharSequence) {
                                fallback = localized.toString();
                            }
                        }
                    } catch (Throwable unused2) {
                    }
                    if (fallback == null || fallback.length() == 0) {
                        fallback = "Chats";
                    }
                    st.baseTitle = fallback;
                }
                st.ownTitle = true;
                st.hideCell = false;
                st.nameClip = false;
                float avail = ((st.stoLeft - st.editRight) - Util.dp(14.0d)) - Util.dp(17.0d);
                float star = st.statusDr != null ? Util.dp(18.0d) + Util.dp(4.0d) : EdgeBlur.EDGE_EXTRA_DP;
                String titleFit = fit(st.baseTitle, Math.max(EdgeBlur.EDGE_EXTRA_DP, (avail - strip) - star));
                st.titleDraw = titleFit;
                float titleWidth = measure(titleFit);
                st.titleTextW = titleWidth;
                st.titleStarW = star;
                st.titleLead = strip;
                st.titleG = groupLeft(strip, titleWidth + star, width);
                float cellDx = EdgeBlur.EDGE_EXTRA_DP;
                if (!st.ownActive && st.connCur != null) {
                    st.connColor = st.titleColor;
                    st.connSize = Util.dp(17.0d);
                    float spin = Util.dp(22.0d) + Util.dp(10.0d);
                    st.connSpinW = spin;
                    float maxConn = Math.max(EdgeBlur.EDGE_EXTRA_DP, avail - spin);
                    st.connDrawCur = fit(st.connCur, maxConn);
                    st.connDrawPrev = st.connPrev != null ? fit(st.connPrev, maxConn) : null;
                    float wCur = measure(st.connDrawCur);
                    st.connWCur = wCur;
                    float wPrev = st.connDrawPrev != null ? measure(st.connDrawPrev) : wCur;
                    st.connWPrev = wPrev;
                    float lead = st.connDrawPrev == null ? wCur : wPrev + ((wCur - wPrev) * st.connK);
                    st.connLead = EdgeBlur.EDGE_EXTRA_DP;
                    st.connG = groupLeft(EdgeBlur.EDGE_EXTRA_DP, spin + lead, width);
                }
                if (mini > 0 && z2) {
                    cellDx = (st.titleG - avatarsStockLeft(obj2)) * progress;
                }
                st.normalCellDx = cellDx;
            }
        } catch (Throwable th) {
            Util.err("dlgbar_group", th);
        }
    }

    

    public static boolean live() {
        DialogsBarState dialogsBarState = ST;
        View view = dialogsBarState.contentRef.get();
        return dialogsBarState.active && view != null && view.isShown();
    }

    public static float measure(String str) {
        return str == null ? EdgeBlur.EDGE_EXTRA_DP : ST.connPaint.measureText(str);
    }

    public static int miniCount(Object obj) {
        Object obj2 = Reflect.get(obj, "miniItems");
        if (obj2 instanceof List) {
            return ((List) obj2).size();
        }
        return 0;
    }

    public static boolean no(String str) {
        Log.once("dlg buttons skipped: " + str);
        return false;
    }

    public static float num(Object obj) {
        return obj instanceof Number ? ((Number) obj).floatValue() : EdgeBlur.EDGE_EXTRA_DP;
    }

    public static boolean on() {
        try {
            return StateRegistry.CFG_RAW.b("ios_dialogs_buttons", true);
        } catch (Throwable unused) {
            return true;
        }
    }

    public static void openOptions(Object obj) {
        DialogsBarState dialogsBarState = ST;
        dialogsBarState.dotsOpening = true;
        dialogsBarState.lastIo = null;
        try {
            Object obj2 = Reflect.get(obj, "optionsItem");
            if (obj2 instanceof View) {
                ((View) obj2).performClick();
            } else {
                Reflect.call(obj, "showItemOptions", new Object[0]);
            }
            dialogsBarState.dotsOpening = false;
        } catch (Throwable thp10) {
            try {
                Log.once("dlg dots FAILED " + thp10);
            } finally {
                ST.dotsOpening = false;
            }
        }
        DialogsBarState dialogsBarState2 = ST;
        Object obj3 = dialogsBarState2.lastIo;
        dialogsBarState2.lastIo = null;
        if (obj3 != null) {
            try {
                Object obj4 = Reflect.get(obj3, "offsetY");
                Reflect.call(obj3, "setTranslationY", Float.valueOf(((obj4 instanceof Number) && HIT_ON[2]) ? Math.max(-Util.dp(40.0d), Math.min(Util.dp(10.0d), ((float) (HIT[2][3] + Util.dp(7.0d))) - (((Number) obj4).floatValue() + Util.dp(8.0d)))) : -Util.dp(8.0d)));
            } catch (Throwable th2) {
                Log.once("dlg dots reset FAILED " + th2);
            }
        }
    }

    public static String overlayText(View view, Object obj, boolean z) {
        Object obj2 = Reflect.get(view, "overlayTitleToSet");
        String str = null;
        if (obj2 instanceof Object[]) {
            Object[] objArr = (Object[]) obj2;
            if (objArr.length >= 2) {
                Object obj3 = objArr[0];
                String str2 = obj3 instanceof String ? (String) obj3 : null;
                Object obj4 = objArr[1];
                int intValue = obj4 instanceof Number ? ((Number) obj4).intValue() : 0;
                if (str2 == null || intValue == proxyStringId()) {
                    return null;
                }
                DialogsBarState dialogsBarState = ST;
                if (!str2.equals(dialogsBarState.connKey) || intValue != dialogsBarState.connId || dialogsBarState.connLocalized == null) {
                    try {
                        Object callStatic = Reflect.callStatic(Reflect.cls("org.telegram.messenger.LocaleController"), "getString", str2, Integer.valueOf(intValue));
                        if (callStatic instanceof CharSequence) {
                            str = callStatic.toString();
                        }
                    } catch (Throwable unused) {
                    }
                    DialogsBarState dialogsBarState2 = ST;
                    if (str == null || str.length() == 0) {
                        str = str2;
                    }
                    dialogsBarState2.connLocalized = str;
                    dialogsBarState2.connKey = str2;
                    dialogsBarState2.connId = intValue;
                }
                return ST.connLocalized;
            }
        }
        if (z && StateMap.truthy(Reflect.get(obj, "hasOverlayText"))) {
            String textOf = textOf(Reflect.get(obj, "titleView"));
            if (textOf.length() == 0) {
                return null;
            }
            return textOf;
        }
        return null;
    }

    public static void paints() {
        DialogsBarState dialogsBarState = ST;
        if (dialogsBarState.txt != null) {
            return;
        }
        Paint paint = new Paint(1);
        dialogsBarState.txt = paint;
        paint.setTypeface(Typeface.create("sans-serif-medium", 0));
        Paint paint2 = new Paint(1);
        dialogsBarState.stroke = paint2;
        paint2.setStyle(Paint.Style.STROKE);
        dialogsBarState.stroke.setStrokeCap(Paint.Cap.ROUND);
        dialogsBarState.stroke.setStrokeJoin(Paint.Join.ROUND);
        Paint paint3 = new Paint(1);
        dialogsBarState.fill = paint3;
        paint3.setStyle(Paint.Style.FILL);
    }

    public static boolean peekNow() {
        Object call;
        try {
            DialogsBarState dialogsBarState = ST;
            Object obj = dialogsBarState.actRef.get();
            if (obj != null && (call = Reflect.call(obj, "getParentLayout", new Object[0])) != null && StateMap.truthy(Reflect.call(call, "isInPreviewMode", new Object[0]))) {
                return HeaderState.peekActive(true, SystemClock.uptimeMillis(), dialogsBarState.peekClosedAt);
            }
            return false;
        } catch (Throwable unused) {
            return false;
        }
    }

    public static void poke() {
        View view = ST.contentRef.get();
        if (view != null) {
            view.postInvalidateOnAnimation();
        }
    }

    public static void pre(View view) {
        if (view != null) {
            layoutGroup(view);
        }
    }

    public static float progress(Object obj) {
        return Math.max((float) EdgeBlur.EDGE_EXTRA_DP, Math.min(1.0f, Math.min(f(obj, "collapsedProgress"), f(obj, "collapsedProgress2"))));
    }

    public static int proxyStringId() {
        DialogsBarState dialogsBarState = ST;
        if (dialogsBarState.proxyId == Integer.MIN_VALUE) {
            Object obj = Reflect.getStatic(Reflect.cls("org.telegram.messenger.R$string"), "ConnectingToProxyWithDots");
            dialogsBarState.proxyId = obj instanceof Number ? ((Number) obj).intValue() : -1;
        }
        return dialogsBarState.proxyId;
    }

    public static String r2(float f) {
        return String.valueOf(Math.round(f * 100.0f) / 100.0f);
    }

    static void reflectStories(Canvas canvas, int i, int i2, int i3, int i4, int[] iArr) {
        try {
            DialogsBarState dialogsBarState = ST;
            Object obj = dialogsBarState.cellRef.get();
            if (obj instanceof View) {
                View view = (View) obj;
                int width = view.getWidth();
                int height = view.getHeight();
                if (view.isShown() && width >= 4 && height >= 4) {
                    int[] iArr2 = refLoc;
                    view.getLocationOnScreen(iArr2);
                    float f = iArr2[0] - iArr[0];
                    float f2 = iArr2[1] - iArr[1];
                    RectF rectF = refCell;
                    rectF.set(f, f2, width + f, height + f2);
                    int max = Math.max(1, Util.dp(1.5d));
                    RectF rectF2 = refPill;
                    rectF2.set(i + max, i2 + max, i3 - max, i4 - max);
                    if (!rectF2.isEmpty() && RectF.intersects(rectF2, rectF)) {
                        int round = Math.round(rectF2.width());
                        int round2 = Math.round(rectF2.height());
                        if (round >= 4 && round2 >= 4) {
                            if (dialogsBarState.refNode == null) {
                                dialogsBarState.refNode = new RenderNode("iosexp-dlg-stories");
                            }
                            RecordingCanvas beginRecording = dialogsBarState.refNode.beginRecording(round, round2);
                            beginRecording.translate(f - rectF2.left, f2 - rectF2.top);
                            view.draw(beginRecording);
                            dialogsBarState.refNode.endRecording();
                            dialogsBarState.refNode.setPosition(Math.round(rectF2.left), Math.round(rectF2.top), Math.round(rectF2.left) + round, Math.round(rectF2.top) + round2);
                            float dp = Util.dp(REFLECT_BLUR_DP);
                            dialogsBarState.refNode.setRenderEffect(RenderEffect.createBlurEffect(dp, dp, Shader.TileMode.CLAMP));
                            long j = (((i2 << 28) ^ (i << 40)) ^ (i3 << 16)) ^ i4;
                            if (dialogsBarState.refPath == null || j != dialogsBarState.refKey) {
                                dialogsBarState.refKey = j;
                                Path path = new Path();
                                float max2 = Math.max((float) EdgeBlur.EDGE_EXTRA_DP, rectF2.height() / 2.0f);
                                path.addRoundRect(rectF2, max2, max2, Path.Direction.CW);
                                dialogsBarState.refPath = path;
                            }
                            int save = canvas.save();
                            canvas.clipPath(dialogsBarState.refPath);
                            canvas.saveLayerAlpha(rectF2.left, rectF2.top, rectF2.right, rectF2.bottom, REFLECT_ALPHA);
                            canvas.drawRenderNode(dialogsBarState.refNode);
                            canvas.restore();
                            canvas.restoreToCount(save);
                        }
                    }
                }
            }
        } catch (Throwable thp11) {
            Util.err("dlg_stories_reflect", thp11);
        }
    }

    public static void resetTitles() {
        try {
            DialogsBarState dialogsBarState = ST;
            View view = dialogsBarState.t0Ref.get();
            View view2 = dialogsBarState.t1Ref.get();
            if (view != null && barTx[0] != EdgeBlur.EDGE_EXTRA_DP) {
                view.setTranslationX(EdgeBlur.EDGE_EXTRA_DP);
            }
            if (view2 != null && barTx[1] != EdgeBlur.EDGE_EXTRA_DP) {
                view2.setTranslationX(EdgeBlur.EDGE_EXTRA_DP);
            }
        } catch (Throwable unused) {
        }
        float[] fArr = barTx;
        fArr[0] = 0.0f;
        fArr[1] = 0.0f;
    }

    public static void restore() {
        restore(false);
    }

    /* JADX WARN: Code restructure failed: missing block: B:11:0x0019, code lost:
        if (r4 == false) goto L9;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public static void restore(boolean z) {
        try {
            DialogsBarState dialogsBarState = ST;
            View view = dialogsBarState.menuRef.get();
            if (view != null && dialogsBarState.menuHidden && !z) {
                view.setVisibility(0);
            }
            dialogsBarState.menuHidden = false;
        } catch (Throwable unused) {
        }
        for (int i = 0; i < 3; i++) {
            HIT_ON[i] = false;
        }
        DialogsBarState dialogsBarState2 = ST;
        dialogsBarState2.pressed = -1;
        if (dialogsBarState2.active) {
            dialogsBarState2.wasActive = true;
        }
        dialogsBarState2.active = false;
        dialogsBarState2.normalCellDx = EdgeBlur.EDGE_EXTRA_DP;
        dialogsBarState2.groupDx = EdgeBlur.EDGE_EXTRA_DP;
        dialogsBarState2.ownActive = false;
        dialogsBarState2.ownTitle = false;
        dialogsBarState2.hideCell = false;
        dialogsBarState2.connAlpha = EdgeBlur.EDGE_EXTRA_DP;
        dialogsBarState2.connCur = null;
        dialogsBarState2.connPrev = null;
        dialogsBarState2.frameKey = 0L;
        View view2 = dialogsBarState2.barRef.get();
        if (view2 != null && dialogsBarState2.barIos) {
            titleSizes(view2, false);
        }
        resetTitles();
        syncStock();
    }

    public static int rowCenter(View view) {
        int i = 0;
        int safeInt = Util.safeInt(Reflect.callStatic(Reflect.cls(HeaderLayout.AB_NAME), "getCurrentActionBarHeight", new Object[0]), Util.dp(56.0d));
        if (StateMap.truthy(Reflect.call(view, "getOccupyStatusBar", new Object[0]))) {
            Object obj = Reflect.getStatic(Reflect.cls(HeaderLayout.AU_NAME), "statusBarHeight");
            if (obj instanceof Number) {
                i = ((Number) obj).intValue();
            }
        }
        return i + (safeInt / 2);
    }

    public static void settle() {
        DialogsBarState dialogsBarState = ST;
        dialogsBarState.settleUntil = SystemClock.uptimeMillis() + 1000;
        View view = dialogsBarState.contentRef.get();
        if (view != null) {
            view.postInvalidateOnAnimation();
        }
    }

    public static float stripWidth(int i) {
        return Util.dp(28.0d) + ((Math.max(1, Math.min(i, 3)) - 1) * Util.dp(16.0d));
    }

    public static void syncStock() {
        DialogsBarState dialogsBarState = ST;
        int i = (dialogsBarState.ownTitle ? 1 : 0) | (dialogsBarState.ownActive ? 2 : 0) | (dialogsBarState.hideCell ? 4 : 0) | (centering() ? 8 : 0);
        if (i == dialogsBarState.stockSig) {
            return;
        }
        dialogsBarState.stockSig = i;
        flushStock();
    }

    public static String textOf(Object obj) {
        try {
            Object call = Reflect.call(obj, "getText", new Object[0]);
            return call instanceof CharSequence ? call.toString() : "";
        } catch (Throwable unused) {
            return "";
        }
    }

    public static void titleSizes(View view, boolean z) {
        DialogsBarState dialogsBarState = ST;
        if (z == dialogsBarState.barIos) {
            if (z) {
                enforceTitleSize(view);
                return;
            }
            return;
        }
        try {
            Object call = Reflect.call(view, "getTitleTextView", new Object[0]);
            if (call == null) {
                return;
            }
            if (z) {
                Object call2 = Reflect.call(call, "getTextPaint", new Object[0]);
                if (call2 instanceof Paint) {
                    dialogsBarState.origBar = ((Paint) call2).getTextSize();
                }
                Reflect.call(call, "setTextSize", 17);
            } else if (dialogsBarState.origBar > EdgeBlur.EDGE_EXTRA_DP) {
                Reflect.call(call, "setTextSizePx", Integer.valueOf(Math.round(dialogsBarState.origBar)));
            }
            dialogsBarState.barIos = z;
        } catch (Throwable thp12) {
            Util.err("dlgbar_size", thp12);
        }
    }

    /* JADX WARN: Removed duplicated region for block: B:12:0x001f  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public static View[] titleViews(View view) {
        View view2;
        View view3;
        Object obj = Reflect.get(view, "titleTextView");
        View view4 = null;
        if (obj instanceof Object[]) {
            Object[] objArr = (Object[]) obj;
            if (objArr.length > 0) {
                Object obj2 = objArr[0];
                if (obj2 instanceof View) {
                    view3 = (View) obj2;
                    if (objArr.length > 1) {
                        Object obj3 = objArr[1];
                        if (obj3 instanceof View) {
                            view4 = (View) obj3;
                        }
                    }
                    view2 = view4;
                    view4 = view3;
                }
            }
            view3 = null;
            if (objArr.length > 1) {
            }
            view2 = view4;
            view4 = view3;
        } else {
            view2 = null;
        }
        if (view4 == null) {
            Object call = Reflect.call(view, "getTitleTextView", new Object[0]);
            if (call instanceof View) {
                view4 = (View) call;
            }
        }
        DialogsBarState dialogsBarState = ST;
        dialogsBarState.t0Ref = new WeakReference<>(view4);
        dialogsBarState.t1Ref = new WeakReference<>(view2);
        return new View[]{view4, view2};
    }

    public static boolean touch(MotionEvent motionEvent, int i) {
        try {
        } catch (Throwable thp13) {
            ST.pressed = -1;
            Util.err("dlgbar_touch", thp13);
        }
        if (i != 0) {
            DialogsBarState dialogsBarState = ST;
            if (dialogsBarState.pressed < 0) {
                if (dialogsBarState.shiftTouch != EdgeBlur.EDGE_EXTRA_DP) {
                    motionEvent.offsetLocation(dialogsBarState.shiftTouch, EdgeBlur.EDGE_EXTRA_DP);
                    if (i == 1 || i == 3) {
                        dialogsBarState.shiftTouch = EdgeBlur.EDGE_EXTRA_DP;
                    }
                }
                return false;
            } else if (i == 2) {
                LiquidPress.lqMoveTo(I, PIDS[dialogsBarState.pressed], motionEvent);
                inval();
                return true;
            } else {
                if (i == 1 || i == 3) {
                    int i2 = dialogsBarState.pressed;
                    dialogsBarState.pressed = -1;
                    LiquidPress.lqUp(I, PIDS[i2]);
                    inval();
                    if (i == 1 && hit(motionEvent, Util.dp(10.0d)) == i2) {
                        fire(i2);
                    }
                    return true;
                }
                return false;
            }
        }
        DialogsBarState dialogsBarState2 = ST;
        dialogsBarState2.pressed = -1;
        dialogsBarState2.shiftTouch = EdgeBlur.EDGE_EXTRA_DP;
        if (on() && live()) {
            int hit = hit(motionEvent, 0.0d);
            if (hit >= 0) {
                dialogsBarState2.pressed = hit;
                double[] dArr = HIT[hit];
                double d = dArr[0];
                LiquidPress.lqDown(I, PIDS[hit], motionEvent.getRawX(), motionEvent.getRawY(), Math.max(0.0d, Math.min(1.0d, (motionEvent.getRawX() - d) / Math.max(1.0d, dArr[2] - d))), dArr[2] - dArr[0]);
                inval();
                return true;
            }
            Object obj = dialogsBarState2.cellRef.get();
            View view = dialogsBarState2.barRef.get();
            if ((obj instanceof View) && view != null && dialogsBarState2.groupDx != EdgeBlur.EDGE_EXTRA_DP && ((View) obj).isShown()) {
                int[] iArr = new int[2];
                view.getLocationOnScreen(iArr);
                if (Math.abs(motionEvent.getRawY() - (iArr[1] + rowCenter(view))) <= Util.dp(27.0d)) {
                    dialogsBarState2.shiftTouch = -dialogsBarState2.groupDx;
                }
            }
            if (dialogsBarState2.shiftTouch != EdgeBlur.EDGE_EXTRA_DP) {
                motionEvent.offsetLocation(dialogsBarState2.shiftTouch, EdgeBlur.EDGE_EXTRA_DP);
            }
            return false;
        }
        return false;
    }

    public static String traceState() {
        StringBuilder sb = new StringBuilder(360);
        try {
            sb.append("own=");
            DialogsBarState dialogsBarState = ST;
            int i = 1;
            sb.append(dialogsBarState.ownTitle ? 1 : 0);
            sb.append(dialogsBarState.ownActive ? 1 : 0);
            if (!dialogsBarState.hideCell) {
                i = 0;
            }
            sb.append(i);
            sb.append(" title='");
            sb.append(cut(dialogsBarState.titleDraw));
            sb.append("' G=");
            sb.append(Math.round(dialogsBarState.titleG));
            sb.append(" lead=");
            sb.append(Math.round(dialogsBarState.titleLead));
            sb.append(" tw=");
            sb.append(Math.round(dialogsBarState.titleTextW));
            sb.append(" star=");
            sb.append(dialogsBarState.statusDr != null ? Math.round(dialogsBarState.titleStarW) : 0);
            sb.append(" conn=");
            sb.append(r2(dialogsBarState.connAlpha));
            sb.append(" cur='");
            sb.append(cut(dialogsBarState.connCur));
            sb.append("' prev='");
            sb.append(cut(dialogsBarState.connPrev));
            sb.append("' k=");
            sb.append(r2(dialogsBarState.connK));
            sb.append(" cg=");
            sb.append(Math.round(dialogsBarState.connG));
            sb.append(" prog=");
            sb.append(r2(dialogsBarState.lastProg));
            sb.append(" cellDx=");
            sb.append(Math.round(dialogsBarState.normalCellDx));
            sb.append(" grpDx=");
            sb.append(Math.round(dialogsBarState.groupDx));
            sb.append(" band=");
            sb.append(Math.round(dialogsBarState.editRight));
            sb.append("..");
            sb.append(Math.round(dialogsBarState.stoLeft));
            sb.append(" t0[");
            sb.append(vs(dialogsBarState.t0Ref.get()));
            sb.append("] t1[");
            sb.append(vs(dialogsBarState.t1Ref.get()));
            sb.append("]");
            Object obj = dialogsBarState.cellRef.get();
            sb.append(" cell[");
            sb.append(vs(obj));
            sb.append(" cp=");
            float f = EdgeBlur.EDGE_EXTRA_DP;
            sb.append(r2(obj == null ? 0.0f : f(obj, "collapsedProgress")));
            sb.append("/");
            if (obj != null) {
                f = f(obj, "collapsedProgress2");
            }
            sb.append(r2(f));
            sb.append("]");
            sb.append(" cTitle[");
            sb.append(vs(dialogsBarState.ttlViewRef.get()));
            sb.append("] logo[");
            sb.append(vs(dialogsBarState.logoRef.get()));
            sb.append("] status[");
            sb.append(vs(dialogsBarState.statusRef.get()));
            sb.append("]");
        } catch (Throwable thp14) {
            sb.append(" (state error ");
            sb.append(thp14);
            sb.append(')');
        }
        return sb.toString();
    }

    public static void unloadAll() {
        restore();
        try {
            Object obj = ST.cellRef.get();
            if (obj instanceof View) {
                ((View) obj).invalidate();
            }
        } catch (Throwable unused) {
        }
        I.clear();
        DialogsBarState dialogsBarState = ST;
        dialogsBarState.lastIo = null;
        dialogsBarState.statusDr = null;
        dialogsBarState.peekRec = false;
        dialogsBarState.peekReal = null;
        dialogsBarState.barRef = new WeakReference<>(null);
        dialogsBarState.actRef = new WeakReference<>(null);
        dialogsBarState.contentRef = new WeakReference<>(null);
        dialogsBarState.menuRef = new WeakReference<>(null);
        dialogsBarState.cellRef = new WeakReference<>(null);
        for (int i = 0; i < 3; i++) {
            HIT_ON[i] = false;
        }
    }

    public static String vs(Object obj) {
        View view = obj instanceof View ? (View) obj : null;
        if (obj instanceof View) {
            String str = "";
            try {
                if (Reflect.has((View) obj, "getText", 0)) {
                    str = " '" + cut(textOf(view)) + "'";
                }
            } catch (Throwable unused) {
            }
            return "v" + view.getVisibility() + " a" + r2(view.getAlpha()) + " x" + Math.round(view.getTranslationX()) + " y" + Math.round(view.getTranslationY()) + " s" + r2(view.getScaleX()) + " l" + view.getLeft() + " w" + view.getWidth() + str;
        }
        return "-";
    }
}
