package com.itsrin.iosexp.graphics;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Rect;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import com.itsrin.iosexp.core.Compat;
import com.itsrin.iosexp.core.Log;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.ui.ActionBar.Theme;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public class TopFade {
    private static final String TAG = "TopFade";
    private static final int TAG_KEY = 2131357697;
    private static XC_MethodHook.Unhook unhookDrawOverScrim;
    private static XC_MethodHook.Unhook unhookOnDraw;
    private static XC_MethodHook.Unhook unhookSetupChatTopFade;
    private static final Map<View, FadeBlurHolder> holders = new WeakHashMap();
    private static volatile FadeBlurHolder fastHolder = null;

    private static class FadeBlurHolder {
        private final WeakReference hostView;
        private final Paint maskPaint;
        private final Paint tintPaint;
        private static final float[] POSITIONS = {EdgeBlur.EDGE_EXTRA_DP, 0.28f, 0.46f, 0.62f, 0.76f, 0.88f, 0.95f, 1.0f};
        private static final float[] BLUR_ALPHAS = {1.0f, 1.0f, 0.92f, 0.7f, 0.4f, 0.18f, 0.05f, EdgeBlur.EDGE_EXTRA_DP};
        private static final float[] TINT_ALPHAS_DARK = {1.0f, 0.96f, 0.86f, 0.64f, 0.38f, 0.18f, 0.05f, EdgeBlur.EDGE_EXTRA_DP};
        private static final float[] TINT_ALPHAS_LIGHT = {1.0f, 0.95f, 0.84f, 0.6f, 0.35f, 0.16f, 0.04f, EdgeBlur.EDGE_EXTRA_DP};
        private Object lastFactory = null;
        private Drawable blurredDrawable = null;
        private Drawable cachedTopDrawable = null;
        private int color = 0;
        private boolean shadersReady = false;
        private int lastWidth = -1;
        private int lastHeight = -1;
        private int lastColor = -1;
        private boolean lastIsDark = false;
        private int lastBoundsWidth = -1;
        private int lastBoundsHeight = -1;
        private int savedAlpha = 255;
        private int cachedRawZone = -1;
        private int cachedFadeZoneTop = -1;
        private int dp4 = -1;
        private int extraX = -1;
        private int extraY = -1;
        private final Rect boundsRect = new Rect();
        private Field fadeDrawableTopField = null;
        private Field fadeZoneTopField = null;
        private Method getFadeZoneTopMethod = null;

        FadeBlurHolder(View view) {
            this.hostView = new WeakReference(view);
            Paint paint = new Paint(1);
            this.maskPaint = paint;
            paint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.DST_IN));
            Paint paint2 = new Paint(1);
            this.tintPaint = paint2;
            paint2.setStyle(Paint.Style.FILL);
            resolveReflection(view.getClass());
        }

        static View access$000(FadeBlurHolder fadeBlurHolder) {
            return (View) fadeBlurHolder.hostView.get();
        }

        private int getDp4() {
            if (this.dp4 < 0) {
                this.dp4 = AndroidUtilities.dp(4.0f);
            }
            return this.dp4;
        }

        private int getExtraX() {
            if (this.extraX < 0) {
                this.extraX = AndroidUtilities.dp(56.0f);
            }
            return this.extraX;
        }

        private int getExtraY() {
            if (this.extraY < 0) {
                this.extraY = AndroidUtilities.dp(24.0f);
            }
            return this.extraY;
        }

        private int getFadeZoneTop(View view) {
            int iDp;
            Method method;
            Field field = this.fadeZoneTopField;
            if (field != null) {
                try {
                    iDp = field.getInt(view);
                } catch (Throwable unused) {
                    iDp = 0;
                }
            } else {
                iDp = 0;
            }
            if (iDp != this.cachedRawZone || this.cachedFadeZoneTop < 0) {
                if (iDp <= 0 && (method = this.getFadeZoneTopMethod) != null) {
                    try {
                        iDp = ((Integer) method.invoke(view, new Object[0])).intValue();
                    } catch (Throwable unused2) {
                    }
                }
                if (iDp <= 0) {
                    iDp = AndroidUtilities.dp(120.0f);
                }
                this.cachedRawZone = iDp;
                this.cachedFadeZoneTop = Math.max(0, iDp - getDp4());
            }
            return this.cachedFadeZoneTop;
        }

        private boolean isDarkTheme() {
            try {
                if (Theme.isCurrentThemeDark()) {
                    return true;
                }
            } catch (Throwable unused) {
            }
            try {
                return AndroidUtilities.computePerceivedBrightness(this.color) < 0.5f;
            } catch (Throwable unused2) {
                return false;
            }
        }

        private void resolveReflection(Class<?> cls) {
            try {
                Field declaredField = cls.getDeclaredField("fadeDrawableTop");
                this.fadeDrawableTopField = declaredField;
                declaredField.setAccessible(true);
            } catch (Throwable unused) {
            }
            try {
                Field declaredField2 = cls.getDeclaredField("fadeZoneTop");
                this.fadeZoneTopField = declaredField2;
                declaredField2.setAccessible(true);
            } catch (Throwable unused2) {
            }
            try {
                this.getFadeZoneTopMethod = cls.getMethod("getFadeZoneTop", new Class[0]);
            } catch (Throwable unused3) {
            }
        }

        private void sanitizeDrawable(Drawable drawable) {
            Object obj;
            Paint paint;
            Paint paint2;
            Paint paint3;
            Paint paint4;
            if (drawable == null) {
                return;
            }
            try {
                Method methodFindMethodAnywhere = TopFade.findMethodAnywhere(drawable.getClass(), "setStrokeWidth", Float.TYPE, Float.TYPE);
                if (methodFindMethodAnywhere != null) {
                    methodFindMethodAnywhere.invoke(drawable, Float.valueOf(EdgeBlur.EDGE_EXTRA_DP), Float.valueOf(EdgeBlur.EDGE_EXTRA_DP));
                }
            } catch (Throwable unused) {
            }
            try {
                Method methodFindMethodAnywhere2 = TopFade.findMethodAnywhere(drawable.getClass(), "setShadowAlpha", Float.TYPE);
                if (methodFindMethodAnywhere2 != null) {
                    methodFindMethodAnywhere2.invoke(drawable, Float.valueOf(EdgeBlur.EDGE_EXTRA_DP));
                }
            } catch (Throwable unused2) {
            }
            try {
                Method methodFindMethodAnywhere3 = TopFade.findMethodAnywhere(drawable.getClass(), "setPadding", Integer.TYPE);
                if (methodFindMethodAnywhere3 != null) {
                    methodFindMethodAnywhere3.invoke(drawable, 0);
                }
            } catch (Throwable unused3) {
            }
            try {
                Field fieldFindFieldAnywhere = TopFade.findFieldAnywhere(drawable.getClass(), "strokeColorFull");
                if (fieldFindFieldAnywhere != null) {
                    fieldFindFieldAnywhere.setInt(drawable, 0);
                }
            } catch (Throwable unused4) {
            }
            try {
                Field fieldFindFieldAnywhere2 = TopFade.findFieldAnywhere(drawable.getClass(), "strokeColorTop");
                if (fieldFindFieldAnywhere2 != null) {
                    fieldFindFieldAnywhere2.setInt(drawable, 0);
                }
            } catch (Throwable unused5) {
            }
            try {
                Field fieldFindFieldAnywhere3 = TopFade.findFieldAnywhere(drawable.getClass(), "strokeColorBottom");
                if (fieldFindFieldAnywhere3 != null) {
                    fieldFindFieldAnywhere3.setInt(drawable, 0);
                }
            } catch (Throwable unused6) {
            }
            try {
                Field fieldFindFieldAnywhere4 = TopFade.findFieldAnywhere(drawable.getClass(), "shadowColor");
                if (fieldFindFieldAnywhere4 != null) {
                    fieldFindFieldAnywhere4.setInt(drawable, 0);
                }
            } catch (Throwable unused7) {
            }
            try {
                Field fieldFindFieldAnywhere5 = TopFade.findFieldAnywhere(drawable.getClass(), "shadowAlpha");
                if (fieldFindFieldAnywhere5 != null) {
                    fieldFindFieldAnywhere5.setFloat(drawable, EdgeBlur.EDGE_EXTRA_DP);
                }
            } catch (Throwable unused8) {
            }
            try {
                Field fieldFindFieldAnywhere6 = TopFade.findFieldAnywhere(drawable.getClass(), "paintStrokeFull");
                if (fieldFindFieldAnywhere6 != null && (paint4 = (Paint) fieldFindFieldAnywhere6.get(drawable)) != null) {
                    paint4.setColor(0);
                }
            } catch (Throwable unused9) {
            }
            try {
                Field fieldFindFieldAnywhere7 = TopFade.findFieldAnywhere(drawable.getClass(), "paintStrokeTop");
                if (fieldFindFieldAnywhere7 != null && (paint3 = (Paint) fieldFindFieldAnywhere7.get(drawable)) != null) {
                    paint3.setColor(0);
                    paint3.setStrokeWidth(EdgeBlur.EDGE_EXTRA_DP);
                }
            } catch (Throwable unused10) {
            }
            try {
                Field fieldFindFieldAnywhere8 = TopFade.findFieldAnywhere(drawable.getClass(), "paintStrokeBottom");
                if (fieldFindFieldAnywhere8 != null && (paint2 = (Paint) fieldFindFieldAnywhere8.get(drawable)) != null) {
                    paint2.setColor(0);
                    paint2.setStrokeWidth(EdgeBlur.EDGE_EXTRA_DP);
                }
            } catch (Throwable unused11) {
            }
            try {
                Field fieldFindFieldAnywhere9 = TopFade.findFieldAnywhere(drawable.getClass(), "paintShadow");
                if (fieldFindFieldAnywhere9 != null && (paint = (Paint) fieldFindFieldAnywhere9.get(drawable)) != null) {
                    paint.setColor(0);
                }
            } catch (Throwable unused12) {
            }
            try {
                Field fieldFindFieldAnywhere10 = TopFade.findFieldAnywhere(drawable.getClass(), "boundProps");
                if (fieldFindFieldAnywhere10 != null && (obj = fieldFindFieldAnywhere10.get(drawable)) != null) {
                    Class<?> cls = obj.getClass();
                    try {
                        Field declaredField = cls.getDeclaredField("strokeWidthTop");
                        declaredField.setAccessible(true);
                        declaredField.setFloat(obj, EdgeBlur.EDGE_EXTRA_DP);
                    } catch (Throwable unused13) {
                    }
                    try {
                        Field declaredField2 = cls.getDeclaredField("strokeWidthBottom");
                        declaredField2.setAccessible(true);
                        declaredField2.setFloat(obj, EdgeBlur.EDGE_EXTRA_DP);
                    } catch (Throwable unused14) {
                    }
                    try {
                        Field declaredField3 = cls.getDeclaredField("strokeWidthFull");
                        declaredField3.setAccessible(true);
                        declaredField3.setFloat(obj, EdgeBlur.EDGE_EXTRA_DP);
                    } catch (Throwable unused15) {
                    }
                    try {
                        Field declaredField4 = cls.getDeclaredField("useFullStroke");
                        declaredField4.setAccessible(true);
                        declaredField4.setBoolean(obj, false);
                    } catch (Throwable unused16) {
                    }
                    try {
                        Field declaredField5 = cls.getDeclaredField("padding");
                        declaredField5.setAccessible(true);
                        declaredField5.setInt(obj, 0);
                    } catch (Throwable unused17) {
                    }
                    try {
                        Field declaredField6 = cls.getDeclaredField("hasPadding");
                        declaredField6.setAccessible(true);
                        declaredField6.setBoolean(obj, false);
                    } catch (Throwable unused18) {
                    }
                    try {
                        Field declaredField7 = cls.getDeclaredField("strokePathTop");
                        declaredField7.setAccessible(true);
                        Path path = (Path) declaredField7.get(obj);
                        if (path != null) {
                            path.rewind();
                        }
                    } catch (Throwable unused19) {
                    }
                    Field declaredField8 = cls.getDeclaredField("strokePathBottom");
                    declaredField8.setAccessible(true);
                    Path path2 = (Path) declaredField8.get(obj);
                    if (path2 != null) {
                        path2.rewind();
                    }
                }
            } catch (Throwable unused20) {
            }
        }

        private static int setAlpha(int i, int i2) {
            if (i2 < 0) {
                i2 = 0;
            }
            if (i2 > 255) {
                i2 = 255;
            }
            return (i & 16777215) | (i2 << 24);
        }

        private void updateShadersIfNeeded(int i, int i2) {
            float[] fArr;
            if (this.shadersReady && i == this.lastWidth && i2 == this.lastHeight && this.color == this.lastColor) {
                return;
            }
            boolean zIsDarkTheme = isDarkTheme();
            this.lastWidth = i;
            this.lastHeight = i2;
            int color = this.color;
            this.lastColor = color;
            this.lastIsDark = zIsDarkTheme;
            if (color == 0) {
                try {
                    color = Theme.getColor(zIsDarkTheme ? Theme.key_windowBackgroundGray : Theme.key_windowBackgroundWhite);
                } catch (Throwable unused) {
                    color = zIsDarkTheme ? -15195603 : -1;
                }
            }
            int[] iArr = new int[POSITIONS.length];
            int i3 = 0;
            while (true) {
                fArr = POSITIONS;
                if (i3 >= fArr.length) {
                    break;
                }
                iArr[i3] = Math.round(BLUR_ALPHAS[i3] * 255.0f) << 24;
                i3++;
            }
            float f = i2;
            this.maskPaint.setShader(new LinearGradient(EdgeBlur.EDGE_EXTRA_DP, EdgeBlur.EDGE_EXTRA_DP, EdgeBlur.EDGE_EXTRA_DP, f, iArr, fArr, Shader.TileMode.CLAMP));
            float f2 = zIsDarkTheme ? 0.72f : 0.68f;
            float[] fArr2 = zIsDarkTheme ? TINT_ALPHAS_DARK : TINT_ALPHAS_LIGHT;
            int[] iArr2 = new int[fArr.length];
            int i4 = 0;
            while (true) {
                float[] fArr3 = POSITIONS;
                if (i4 >= fArr3.length) {
                    this.tintPaint.setShader(new LinearGradient(EdgeBlur.EDGE_EXTRA_DP, EdgeBlur.EDGE_EXTRA_DP, EdgeBlur.EDGE_EXTRA_DP, f, iArr2, fArr3, Shader.TileMode.CLAMP));
                    this.shadersReady = true;
                    return;
                } else {
                    iArr2[i4] = setAlpha(color, Math.round(fArr2[i4] * f2 * 255.0f));
                    i4++;
                }
            }
        }

        void draw(Canvas canvas, View view, int i) {
            int fadeZoneTop;
            if (i <= 0) {
                return;
            }
            int width = view.getWidth();
            if (width <= 0) {
                width = view.getMeasuredWidth();
            }
            if (width <= 0 || (fadeZoneTop = getFadeZoneTop(view)) <= 0) {
                return;
            }
            updateShadersIfNeeded(width, fadeZoneTop);
            float f = i / 255.0f;
            if (this.blurredDrawable != null) {
                int extraX = getExtraX();
                int extraY = getExtraY();
                if (width != this.lastBoundsWidth || fadeZoneTop != this.lastBoundsHeight) {
                    this.lastBoundsWidth = width;
                    this.lastBoundsHeight = fadeZoneTop;
                    this.boundsRect.set(-extraX, -extraY, extraX + width, extraY + fadeZoneTop);
                    this.blurredDrawable.setBounds(this.boundsRect);
                    sanitizeDrawable(this.blurredDrawable);
                }
                float f2 = width;
                float f3 = fadeZoneTop;
                int iSaveLayer = canvas.saveLayer(EdgeBlur.EDGE_EXTRA_DP, EdgeBlur.EDGE_EXTRA_DP, f2, f3, null);
                try {
                    this.blurredDrawable.draw(canvas);
                    this.maskPaint.setAlpha(Math.round(f * 255.0f));
                    canvas.drawRect(EdgeBlur.EDGE_EXTRA_DP, EdgeBlur.EDGE_EXTRA_DP, f2, f3, this.maskPaint);
                    canvas.restoreToCount(iSaveLayer);
                } catch (Throwable thp1) {
                    canvas.restoreToCount(iSaveLayer);
                    throw thp1;
                }
            }
            this.tintPaint.setAlpha(Math.round(f * 255.0f));
            canvas.drawRect(EdgeBlur.EDGE_EXTRA_DP, EdgeBlur.EDGE_EXTRA_DP, width, fadeZoneTop, this.tintPaint);
        }

        boolean isReady() {
            return this.blurredDrawable != null;
        }

        int restoreOriginalTopFade(View view) {
            int i = this.savedAlpha;
            Drawable drawable = this.cachedTopDrawable;
            if (drawable != null) {
                drawable.setAlpha(i);
            }
            return i;
        }

        void setup(Object obj, int i) {
            if (this.color != i) {
                this.color = i;
                this.shadersReady = false;
            }
            if (this.blurredDrawable == null || this.lastFactory != obj) {
                this.lastFactory = obj;
                try {
                    try {
                        this.blurredDrawable = (Drawable) obj.getClass().getMethod("create", View.class).invoke(obj, access$000(this));
                    } catch (Throwable unused) {
                        this.blurredDrawable = (Drawable) obj.getClass().getMethod("create", new Class[0]).invoke(obj, new Object[0]);
                    }
                } catch (Throwable unused2) {
                }
                sanitizeDrawable(this.blurredDrawable);
                this.lastBoundsWidth = -1;
                this.lastBoundsHeight = -1;
                View viewAccess$000 = access$000(this);
                if (viewAccess$000 != null) {
                    viewAccess$000.invalidate();
                }
            }
        }

        int suppressOriginalTopFade(View view) {
            Field field;
            Drawable drawable = this.cachedTopDrawable;
            if (drawable == null && (field = this.fadeDrawableTopField) != null) {
                try {
                    Drawable drawable2 = (Drawable) field.get(view);
                    try {
                        this.cachedTopDrawable = drawable2;
                    } catch (Throwable unused) {
                    }
                    drawable = drawable2;
                } catch (Throwable unused2) {
                }
            }
            if (drawable == null) {
                this.savedAlpha = 255;
                return 255;
            }
            this.savedAlpha = drawable.getAlpha();
            drawable.setAlpha(0);
            return this.savedAlpha;
        }
    }

    private static Class<?> findClass(ClassLoader classLoader, String... strArr) {
        for (String str : strArr) {
            try {
                return classLoader.loadClass(str);
            } catch (Throwable unused) {
            }
        }
        return null;
    }

    public static Field findFieldAnywhere(Class<?> cls, String str) {
        while (cls != null && cls != Object.class) {
            try {
                Field declaredField = cls.getDeclaredField(str);
                declaredField.setAccessible(true);
                return declaredField;
            } catch (Throwable unused) {
                cls = cls.getSuperclass();
            }
        }
        return null;
    }

    public static Method findMethodAnywhere(Class<?> cls, String str, Class<?>... clsArr) {
        while (cls != null && cls != Object.class) {
            try {
                Method declaredMethod = cls.getDeclaredMethod(str, clsArr);
                declaredMethod.setAccessible(true);
                return declaredMethod;
            } catch (Throwable unused) {
                cls = cls.getSuperclass();
            }
        }
        return null;
    }

    public static String getAuthor() {
        return "@itsRin";
    }

    public static String getDescription() {
        return "iOS-style blur fade at the top of the chat";
    }

    public static FadeBlurHolder getHolder(View view) {
        FadeBlurHolder fadeBlurHolder;
        FadeBlurHolder fadeBlurHolder2 = fastHolder;
        if (fadeBlurHolder2 != null && FadeBlurHolder.access$000(fadeBlurHolder2) == view) {
            return fadeBlurHolder2;
        }
        try {
            Object tag = view.getTag(TAG_KEY);
            if (tag instanceof FadeBlurHolder) {
                FadeBlurHolder fadeBlurHolder3 = (FadeBlurHolder) tag;
                fastHolder = fadeBlurHolder3;
                return fadeBlurHolder3;
            }
        } catch (Throwable unused) {
        }
        Map<View, FadeBlurHolder> map = holders;
        synchronized (map) {
            try {
                fadeBlurHolder = map.get(view);
            } catch (Throwable thp2) {
                throw thp2;
            }
        }
        if (fadeBlurHolder != null) {
            fastHolder = fadeBlurHolder;
        }
        return fadeBlurHolder;
    }

    public static String getIcon() {
        return "UtyaDuckFull/62";
    }

    public static String getName() {
        return TAG;
    }

    public static String getVersion() {
        return "1.0";
    }

    public static boolean hasSettings() {
        return false;
    }

    private static void installHooks(ClassLoader classLoader) {
        Method method;
        Class<?> clsFindClass = findClass(classLoader, "com.exteragram.messenger.utils.ui.ChatHeaderUiHelper", "com.exteragram.messenger.utils.p021ui.ChatHeaderUiHelper");
        Class<?> clsFindClass2 = findClass(classLoader, "org.telegram.ui.Components.chat.layouts.ChatActivityFadeView", "org.telegram.p038ui.Components.chat.layouts.ChatActivityFadeView");
        if (clsFindClass == null) {
            Compat.missing("class ChatHeaderUiHelper (chat top fade)");
        }
        if (clsFindClass2 == null) {
            Compat.missing("class ChatActivityFadeView (chat top fade)");
        }
        Method method2 = null;
        if (clsFindClass != null) {
            Method[] declaredMethods = clsFindClass.getDeclaredMethods();
            int length = declaredMethods.length;
            int i = 0;
            while (true) {
                if (i >= length) {
                    method = null;
                    break;
                }
                method = declaredMethods[i];
                if (method.getName().equals("setupChatTopFade") && method.getParameterTypes().length == 4) {
                    break;
                } else {
                    i++;
                }
            }
            if (method == null) {
                Compat.missing("ChatHeaderUiHelper.setupChatTopFade with 4 arguments");
            } else {
                Compat.feature(TAG, 1);
            }
            if (method != null) {
                unhookSetupChatTopFade = XposedBridge.hookMethod(method, new XC_MethodHook() { // from class: com.itsrin.iosexp.graphics.TopFade.2
                    public void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                        Object objInvoke;
                        FadeBlurHolder fadeBlurHolder;
                        try {
                            Object obj = methodHookParam.args[0];
                            Object obj2 = methodHookParam.args[1];
                            int iIntValue = methodHookParam.args[2] instanceof Integer ? ((Integer) methodHookParam.args[2]).intValue() : 0;
                            if (!(obj instanceof View) || obj2 == null) {
                                return;
                            }
                            View view = (View) obj;
                            Object obj3 = null;
                            try {
                                try {
                                    Field declaredField = obj2.getClass().getDeclaredField("parentFragment");
                                    declaredField.setAccessible(true);
                                    objInvoke = declaredField.get(obj2);
                                } catch (Throwable unused) {
                                    objInvoke = obj2.getClass().getMethod("getParentFragment", new Class[0]).invoke(obj2, new Object[0]);
                                }
                            } catch (Throwable unused2) {
                                objInvoke = null;
                            }
                            if (objInvoke == null) {
                                return;
                            }
                            String[] strArr = {"glassBackgroundDrawableFactory", "glassBackgroundDrawableFactoryFrosted", "navbarContentDrawableFactory"};
                            for (int i2 = 0; i2 < 3; i2++) {
                                try {
                                    Field declaredField2 = objInvoke.getClass().getDeclaredField(strArr[i2]);
                                    declaredField2.setAccessible(true);
                                    obj3 = declaredField2.get(objInvoke);
                                } catch (Throwable unused3) {
                                }
                                if (obj3 != null) {
                                    break;
                                }
                            }
                            if (obj3 != null) {
                                synchronized (TopFade.holders) {
                                    try {
                                        fadeBlurHolder = (FadeBlurHolder) TopFade.holders.get(view);
                                        if (fadeBlurHolder == null) {
                                            fadeBlurHolder = new FadeBlurHolder(view);
                                            TopFade.holders.put(view, fadeBlurHolder);
                                        }
                                    } catch (Throwable thp3) {
                                        throw thp3;
                                    }
                                }
                                try {
                                    view.setTag(TopFade.TAG_KEY, fadeBlurHolder);
                                } catch (Throwable unused4) {
                                }
                                FadeBlurHolder unused5 = TopFade.fastHolder = fadeBlurHolder;
                                fadeBlurHolder.setup(obj3, iIntValue);
                            }
                        } catch (Throwable th2) {
                            TopFade.logErr("setupChatTopFade hook", th2);
                        }
                    }
                });
            }
        }
        if (clsFindClass2 != null) {
            Method method3 = null;
            for (Method method4 : clsFindClass2.getDeclaredMethods()) {
                String name = method4.getName();
                Class<?>[] parameterTypes = method4.getParameterTypes();
                if (name.equals("onDraw") && parameterTypes.length == 1 && parameterTypes[0] == Canvas.class) {
                    method2 = method4;
                } else if (name.equals("drawOverScrim") && parameterTypes.length >= 5) {
                    method3 = method4;
                }
            }
            if (method2 == null) {
                try {
                    method2 = clsFindClass2.getMethod("onDraw", Canvas.class);
                } catch (Throwable unused) {
                }
            }
            if (method2 != null) {
                unhookOnDraw = XposedBridge.hookMethod(method2, new XC_MethodHook() { // from class: com.itsrin.iosexp.graphics.TopFade.3
                    public void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                        int iRestoreOriginalTopFade;
                        Canvas canvas;
                        try {
                            View view = (View) methodHookParam.thisObject;
                            FadeBlurHolder holder = TopFade.fastHolder;
                            if (holder == null || FadeBlurHolder.access$000(holder) != view) {
                                holder = TopFade.getHolder(view);
                            }
                            if (holder != null && holder.isReady() && (iRestoreOriginalTopFade = holder.restoreOriginalTopFade(view)) > 0 && (canvas = (Canvas) methodHookParam.args[0]) != null) {
                                holder.draw(canvas, view, iRestoreOriginalTopFade);
                            }
                        } catch (Throwable thp4) {
                            TopFade.logErr("onDraw hook", thp4);
                        }
                    }

                    public void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                        try {
                            View view = (View) methodHookParam.thisObject;
                            FadeBlurHolder holder = TopFade.fastHolder;
                            if (holder == null || FadeBlurHolder.access$000(holder) != view) {
                                holder = TopFade.getHolder(view);
                            }
                            if (holder != null && holder.isReady()) {
                                holder.suppressOriginalTopFade(view);
                            }
                        } catch (Throwable unused2) {
                        }
                    }
                });
            }
            if (method3 != null) {
                unhookDrawOverScrim = XposedBridge.hookMethod(method3, new XC_MethodHook() { // from class: com.itsrin.iosexp.graphics.TopFade.4
                    public void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                        try {
                            View view = (View) methodHookParam.thisObject;
                            FadeBlurHolder holder = TopFade.fastHolder;
                            if (holder == null || FadeBlurHolder.access$000(holder) != view) {
                                holder = TopFade.getHolder(view);
                            }
                            if (holder != null && holder.isReady()) {
                                holder.restoreOriginalTopFade(view);
                            }
                        } catch (Throwable unused2) {
                        }
                    }

                    public void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
                        try {
                            View view = (View) methodHookParam.thisObject;
                            FadeBlurHolder holder = TopFade.fastHolder;
                            if (holder == null || FadeBlurHolder.access$000(holder) != view) {
                                holder = TopFade.getHolder(view);
                            }
                            if (holder != null && holder.isReady()) {
                                holder.suppressOriginalTopFade(view);
                            }
                        } catch (Throwable unused2) {
                        }
                    }
                });
            }
        }
    }

    public static void logErr(String str, Throwable th) {
        try {
            Log.e("Fade", "❌ Error in " + str, th);
            XposedBridge.log(th);
        } catch (Throwable unused) {
        }
    }

    public void onLoad(Context context, Object obj) {
        try {
            onUnload();
            installHooks(context != null ? context.getClassLoader() : getClass().getClassLoader());
        } catch (Throwable thp5) {
            logErr("onLoad", thp5);
        }
    }

    public void onUnload() {
        FadeBlurHolder fadeBlurHolder;
        try {
            fastHolder = null;
            XC_MethodHook.Unhook unhook = unhookSetupChatTopFade;
            if (unhook != null) {
                unhook.unhook();
                unhookSetupChatTopFade = null;
            }
            XC_MethodHook.Unhook unhook2 = unhookOnDraw;
            if (unhook2 != null) {
                unhook2.unhook();
                unhookOnDraw = null;
            }
            XC_MethodHook.Unhook unhook3 = unhookDrawOverScrim;
            if (unhook3 != null) {
                unhook3.unhook();
                unhookDrawOverScrim = null;
            }
            ArrayList arrayList = new ArrayList();
            Map<View, FadeBlurHolder> map = holders;
            synchronized (map) {
                try {
                    for (View view : map.keySet()) {
                        if (view != null && (fadeBlurHolder = map.get(view)) != null) {
                            arrayList.add(view);
                            arrayList.add(fadeBlurHolder);
                        }
                    }
                    map.clear();
                } catch (Throwable thp6) {
                    throw thp6;
                }
            }
            if (arrayList.isEmpty()) {
                return;
            }
            Runnable runnable = new Runnable() { // from class: com.itsrin.iosexp.graphics.TopFade.1
                private final List items = arrayList;


                @Override // java.lang.Runnable
                public void run() {
                    List list = this.items;
                    int size = list.size();
                    int i = 0;
                    int i2 = 0;
                    Throwable th2 = null;
                    while (true) {
                        int i3 = i + 1;
                        if (i3 >= size) {
                            break;
                        }
                        try {
                            View view2 = (View) list.get(i);
                            FadeBlurHolder fadeBlurHolder2 = (FadeBlurHolder) list.get(i3);
                            Object tag = view2.getTag(TopFade.TAG_KEY);
                            if (tag == null || tag == fadeBlurHolder2) {
                                fadeBlurHolder2.restoreOriginalTopFade(view2);
                                view2.setTag(TopFade.TAG_KEY, null);
                                view2.invalidate();
                            }
                        } catch (Throwable th3) {
                            i2++;
                            if (th2 == null) {
                                th2 = th3;
                            }
                        }
                        i += 2;
                    }
                    list.clear();
                    if (i2 != 0) {
                        TopFade.logErr("view cleanup failed on " + i2 + " view(s), first error", th2);
                    }
                }
            };
            Looper mainLooper = Looper.getMainLooper();
            if (mainLooper == Looper.myLooper()) {
                runnable.run();
            } else {
                new Handler(mainLooper).post(runnable);
            }
        } catch (Throwable th2) {
            logErr("onUnload", th2);
        }
    }
}
