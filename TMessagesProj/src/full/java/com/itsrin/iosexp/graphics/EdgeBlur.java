package com.itsrin.iosexp.graphics;

import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Rect;
import android.graphics.Shader;
import com.itsrin.iosexp.core.StateRegistry;
import com.itsrin.iosexp.utils.Reflect;
import com.itsrin.iosexp.utils.Util;
import de.robv.android.xposed.XposedBridge;
import java.lang.reflect.Member;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public final class EdgeBlur {
    public static final float EDGE_LEN_DP = 56.0f;
    public static final float PEAK = 0.78f;
    public static final int SCRIM_ALPHA = 56;
    private static Paint mask;
    private static int[] maskCol;
    private static int maskKey;
    private static float[] maskPos;
    private static Paint scrimPaint;
    public static final float EDGE_EXTRA_DP = 0.0f;
    private static final float[] EDGE_A = {1.0f, 0.9954f, 0.9907f, 0.9861f, 0.9815f, 0.9769f, 0.9722f, 0.9676f, 0.963f, 0.9583f, 0.9537f, 0.9491f, 0.9444f, 0.9398f, 0.9352f, 0.9306f, 0.9259f, 0.9213f, 0.9167f, 0.912f, 0.9074f, 0.9028f, 0.8981f, 0.8935f, 0.8889f, 0.8843f, 0.8796f, 0.875f, 0.8704f, 0.8657f, 0.8611f, 0.8565f, 0.8519f, 0.8472f, 0.8426f, 0.838f, 0.8287f, 0.8194f, 0.8102f, 0.8009f, 0.7917f, 0.7778f, 0.7685f, 0.7593f, 0.7454f, 0.7361f, 0.7269f, 0.713f, 0.7037f, 0.6944f, 0.6806f, 0.6667f, 0.6528f, 0.6389f, 0.625f, 0.6111f, 0.5972f, 0.5833f, 0.5741f, 0.5602f, 0.5463f, 0.537f, 0.5231f, 0.5093f, 0.4954f, 0.4861f, 0.4722f, 0.4583f, 0.4444f, 0.4306f, 0.4167f, 0.4028f, 0.3889f, 0.375f, 0.3611f, 0.3472f, 0.3333f, 0.3194f, 0.3056f, 0.287f, 0.2731f, 0.2546f, 0.2361f, 0.213f, 0.1898f, 0.1667f, 0.1389f, 0.1065f, 0.0556f, EDGE_EXTRA_DP};
    private static final float[] EDGE_P = {EDGE_EXTRA_DP, 0.0209059f, 0.0592334f, 0.087108f, 0.108014f, 0.121951f, 0.132404f, 0.142857f, 0.15331f, 0.160279f, 0.170732f, 0.181185f, 0.191638f, 0.202091f, 0.209059f, 0.212544f, 0.219512f, 0.226481f, 0.233449f, 0.236934f, 0.243902f, 0.247387f, 0.254355f, 0.25784f, 0.261324f, 0.268293f, 0.271777f, 0.275261f, 0.28223f, 0.285714f, 0.289199f, 0.292683f, 0.296167f, 0.299652f, 0.303136f, 0.30662f, 0.313589f, 0.320557f, 0.327526f, 0.334495f, 0.341463f, 0.348432f, 0.355401f, 0.362369f, 0.369338f, 0.376307f, 0.379791f, 0.38676f, 0.393728f, 0.397213f, 0.404181f, 0.41115f, 0.418118f, 0.425087f, 0.432056f, 0.439024f, 0.445993f, 0.452962f, 0.456446f, 0.463415f, 0.470383f, 0.473868f, 0.480836f, 0.487805f, 0.494774f, 0.498258f, 0.505226f, 0.512195f, 0.519164f, 0.526132f, 0.533101f, 0.54007f, 0.547038f, 0.554007f, 0.560976f, 0.567944f, 0.574913f, 0.581882f, 0.58885f, 0.599303f, 0.606272f, 0.616725f, 0.627178f, 0.641115f, 0.658537f, 0.675958f, 0.696864f, 0.728223f, 0.790941f, 1.0f};
    private static final Rect NR = new Rect();

    private EdgeBlur() {
    }

    public static boolean apply(Canvas canvas, Member member, Object obj, Object[] objArr, int i, int i2) {
        Throwable th = null;
        Object obj2 = null;
        int iSaveLayer = -1;
        try {
            Rect rect = (Rect) objArr[2];
            try {
                int iMax = Math.max(i2, rect.top);
                int i3 = rect.bottom + i;
                if (i3 <= iMax) {
                    if (rect != null) {
                        objArr[2] = rect;
                    }
                    return false;
                }
                Rect rect2 = NR;
                rect2.set(rect.left, rect.top, rect.right, i3);
                objArr[2] = rect2;
                iSaveLayer = canvas.saveLayer(rect.left, iMax, rect.right, i3, null);
                canvas.clipRect(rect.left, iMax, rect.right, i3);
                Object obj3 = objArr[3];
                Paint paint = obj3 instanceof Paint ? (Paint) obj3 : null;
                int alpha = paint != null ? paint.getAlpha() : 0;
                if (paint != null) {
                    paint.setAlpha(Math.round(alpha * 0.45f));
                }
                try {
                    XposedBridge.invokeOriginalMethod(member, obj, objArr);
                    if (paint != null) {
                        paint.setAlpha(alpha);
                    }
                    drawMask(canvas, rect.left, iMax, rect.right, i3);
                    if (rect != null) {
                        objArr[2] = rect;
                    }
                    if (iSaveLayer < 0) {
                        return true;
                    }
                    try {
                        canvas.restoreToCount(iSaveLayer);
                        return true;
                    } catch (Throwable unused) {
                        return true;
                    }
                } catch (Throwable thp1) {
                    if (paint == null) {
                        throw thp1;
                    }
                    paint.setAlpha(alpha);
                    throw thp1;
                }
            } catch (Throwable th2) {
                th = th2;
                obj2 = rect;
                try {
                    Util.err("edgefx", th);
                    if (obj2 != null) {
                        objArr[2] = obj2;
                    }
                    if (iSaveLayer >= 0) {
                        try {
                            canvas.restoreToCount(iSaveLayer);
                        } catch (Throwable unused2) {
                        }
                    }
                    return false;
                } catch (Throwable th3) {
                    if (obj2 != null) {
                        objArr[2] = obj2;
                    }
                    if (iSaveLayer >= 0) {
                        try {
                            canvas.restoreToCount(iSaveLayer);
                        } catch (Throwable unused3) {
                        }
                    }
                    throw th3;
                }
            }
        } catch (Throwable th4) {
            th = th4;
            if (obj2 != null) {
                objArr[2] = obj2;
            }
            if (iSaveLayer >= 0) {
                try {
                    canvas.restoreToCount(iSaveLayer);
                } catch (Throwable unused4) {
                }
            }
        }
        Util.err("edgefx", th);
        return false;
    }

    /* JADX WARN: Code duplicated, block: B:49:0x00b6 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    public static boolean applySource(Canvas canvas, Object obj, int i, int i2, int i3, int i4, int i5, int i6, float f, float f2) {
        Throwable th = null;
        int iSaveLayer;
        int i7;
        if (obj == null || i4 <= i2 || i3 <= i) {
            return false;
        }
        float f3 = i;
        float f4 = i2;
        float f5 = i3;
        float f6 = i4;
        try {
            iSaveLayer = canvas.saveLayer(f3, f4, f5, f6, null);
            try {
                canvas.clipRect(i, i2, i3, i4);
                canvas.save();
                canvas.translate(-f, -f2);
                Reflect.call(obj, "draw", canvas, Float.valueOf(f3 + f), Float.valueOf(f4 + f2), Float.valueOf(f5 + f), Float.valueOf(f6 + f2));
                canvas.restore();
                if (i6 > 0) {
                    if (scrimPaint == null) {
                        try {
                            scrimPaint = new Paint();
                        } catch (Throwable thp2) {
                            thp2 = thp2;
                            try {
                                Util.err("edgefx_src", thp2);
                                if (iSaveLayer >= 0) {
                                    try {
                                        canvas.restoreToCount(iSaveLayer);
                                    } catch (Throwable unused) {
                                    }
                                }
                                return false;
                            } catch (Throwable th2) {
                                if (iSaveLayer >= 0) {
                                    try {
                                        canvas.restoreToCount(iSaveLayer);
                                    } catch (Throwable unused2) {
                                    }
                                }
                                throw th2;
                            }
                        }
                    }
                    scrimPaint.setColor((i5 & 16777215) | (i6 << 24));
                    i7 = iSaveLayer;
                    try {
                        canvas.drawRect(f3, f4, f5, f6, scrimPaint);
                    } catch (Throwable th3) {
                        th = th3;
                        iSaveLayer = i7;
                        Util.err("edgefx_src", th);
                        if (iSaveLayer >= 0) {
                            canvas.restoreToCount(iSaveLayer);
                        }
                        return false;
                    }
                } else {
                    i7 = iSaveLayer;
                }
                drawMask(canvas, i, i2, i3, i4);
                if (i7 >= 0) {
                    try {
                        canvas.restoreToCount(i7);
                    } catch (Throwable unused3) {
                    }
                }
                return true;
            } catch (Throwable th4) {
                th = th4;
            }
        } catch (Throwable th5) {
            th = th5;
            iSaveLayer = -1;
        }
        Util.err("edgefx_src", th);
        if (iSaveLayer >= 0) {
            try {
                canvas.restoreToCount(iSaveLayer);
            } catch (Throwable unused4) {
            }
        }
        return false;
    }

    private static void drawMask(Canvas canvas, int i, int i2, int i3, int i4) {
        float f = i4 - i2;
        float fMin = Math.min(Util.dp(56.0d), f);
        int iRound = (((i2 * 31) + i4) * 31) + Math.round(fMin);
        if (mask == null) {
            Paint paint = new Paint();
            mask = paint;
            paint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.DST_IN));
        }
        if (iRound != maskKey || mask.getShader() == null) {
            int length = EDGE_A.length;
            if (maskCol == null) {
                maskCol = new int[length + 1];
            }
            if (maskPos == null) {
                maskPos = new float[length + 1];
            }
            float f2 = (f - fMin) / f;
            int i5 = 0;
            maskCol[0] = Math.round(198.9f) << 24;
            maskPos[0] = 0.0f;
            while (i5 < length) {
                int i6 = i5 + 1;
                maskCol[i6] = Math.round(EDGE_A[i5] * 198.9f) << 24;
                maskPos[i6] = Math.min(1.0f, ((1.0f - f2) * EDGE_P[i5]) + f2);
                i5 = i6;
            }
            for (int i7 = 1; i7 <= length; i7++) {
                float[] fArr = maskPos;
                float f3 = fArr[i7];
                float f4 = fArr[i7 - 1];
                if (f3 <= f4) {
                    fArr[i7] = Math.min(1.0f, f4 + 1.0E-5f);
                }
            }
            mask.setShader(new LinearGradient(EDGE_EXTRA_DP, i2, EDGE_EXTRA_DP, i4, maskCol, maskPos, Shader.TileMode.CLAMP));
            maskKey = iRound;
        }
        canvas.drawRect(i, i2, i3, i4, mask);
    }

    public static boolean on() {
        try {
            return StateRegistry.CFG_RAW.b("ios_edge_effect", true);
        } catch (Throwable unused) {
            return true;
        }
    }
}
