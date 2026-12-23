package com.itsrin.iosexp.chat;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Point;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.text.Layout;
import android.text.Spanned;
import android.text.TextPaint;
import android.view.View;
import com.itsrin.iosexp.core.Log;
import com.itsrin.iosexp.core.StateRegistry;
import com.itsrin.iosexp.graphics.EdgeBlur;
import com.itsrin.iosexp.utils.Reflect;
import com.itsrin.iosexp.utils.StateMap;
import com.itsrin.iosexp.utils.Util;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.WeakHashMap;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public final class TextFit {
    public static final int FIX_MAX_DP = 40;
    public static final int FIX_MIN_DP = 3;
    public static final double ICON_RISE_DP = 2.0d;
    public static final double MARQ_HOLD_MS = 4000.0d;
    public static final int TYPING_SHIFT_DP = 7;
    public static final HashMap<String, int[]> PROBE_CACHE = new HashMap<>();
    public static final HashMap<Integer, StateMap> CONT = StateRegistry.CONT;
    public static final HashMap<Integer, StateMap> BARS = StateRegistry.BARS;
    public static final HashMap<Integer, Object> PROF_FRAG = StateRegistry.PROF_FRAG;
    public static final String[] DR_SLOTS = {"leftDrawable", "rightDrawable", "rightDrawable2", "rightDrawableOuter"};
    public static final HashMap<String, int[]> COLS_CACHE = new HashMap<>();
    public static final WeakHashMap<View, Object[]> WIDE = new WeakHashMap<>();
    public static final HashMap<String, int[]> WIDE_CACHE = new HashMap<>();
    public static final HashMap<String, Integer> TRIM_CACHE = new HashMap<>();
    public static final HashMap<String, Integer> TRIM_TRIES = new HashMap<>();
    public static final WeakHashMap<Object, int[]> ICON_BASE = new WeakHashMap<>();
    public static final HashMap<Class<?>, Field[]> RISE_FIELDS = new HashMap<>();

    public static boolean colAny(int[] iArr, int i, int i2) {
        while (i < iArr.length) {
            if (((iArr[i] >> 24) & 255) > 24) {
                return true;
            }
            i += i2;
        }
        return false;
    }

    public static int colMax(byte[] bArr, int i, int i2) {
        int i3 = 0;
        while (i < bArr.length) {
            int i4 = bArr[i] & 255;
            if (i4 > i3) {
                i3 = i4;
            }
            i += i2;
        }
        return i3;
    }

    public static int[] contentCols(View view) {
        try {
            int iSafeInt = Util.safeInt(Integer.valueOf(view.getWidth()), 0);
            int iSafeInt2 = Util.safeInt(Integer.valueOf(view.getHeight()), 0);
            if (iSafeInt >= 8 && iSafeInt2 >= 4 && iSafeInt <= 4000 && iSafeInt2 <= 600) {
                String strValueOf = "";
                try {
                    if (Reflect.has(view, "getText", 0)) {
                        strValueOf = String.valueOf(Reflect.call(view, "getText", new Object[0]));
                    }
                } catch (Throwable unused) {
                }
                String str = strValueOf + "|" + iSafeInt + "|" + iSafeInt2 + "|" + drawSig(view);
                int[] iArr = COLS_CACHE.get(str);
                if (iArr != null) {
                    return iArr;
                }
                int[] iArrProbeColsFast = probeColsFast(view, iSafeInt, iSafeInt2);
                if (iArrProbeColsFast == null) {
                    return null;
                }
                int i = iArrProbeColsFast[0];
                int i2 = iArrProbeColsFast[1];
                for (String str2 : DR_SLOTS) {
                    try {
                        Object obj = Reflect.get(view, str2);
                        if ((obj instanceof Drawable) && ("leftDrawable".equals(str2) || emojiLike(obj))) {
                            Rect bounds = ((Drawable) obj).getBounds();
                            if (bounds.width() > 0 && bounds.right > 0 && bounds.left < iSafeInt) {
                                int iMax = Math.max(0, bounds.left);
                                int iMin = Math.min(iSafeInt - 1, bounds.right - 1);
                                if (i >= 0) {
                                    int iMin2 = Math.min(i, iMax);
                                    iMin = Math.max(i2, iMin);
                                    iMax = iMin2;
                                }
                                i2 = iMin;
                                i = iMax;
                            }
                        }
                    } catch (Throwable unused2) {
                    }
                }
                int[] iArr2 = {i, i2};
                if (i >= 0) {
                    HashMap<String, int[]> map = COLS_CACHE;
                    if (map.size() > 80) {
                        map.clear();
                    }
                    map.put(str, iArr2);
                }
                return iArr2;
            }
            return null;
        } catch (Throwable thp1) {
            Util.err("content_cols", thp1);
            return null;
        }
    }

    public static String drawSig(Object obj) {
        if (obj == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (String str : DR_SLOTS) {
            try {
                Object obj2 = Reflect.get(obj, str);
                if (obj2 instanceof Drawable) {
                    sb.append(str.charAt(str.length() - 1));
                    sb.append(obj2.getClass().getSimpleName());
                    sb.append(((Drawable) obj2).getIntrinsicWidth());
                    sb.append(';');
                }
            } catch (Throwable unused) {
            }
        }
        sb.append(fInt(obj, "drawablePadding", 0));
        sb.append('/');
        sb.append(fFloat(obj, "rightDrawableScale", 1.0f));
        sb.append('/');
        sb.append(fBool(obj, "rightDrawableHidden", false) ? 'h' : '-');
        return sb.toString();
    }

    public static int drawablePad(View view) {
        try {
            Object obj = Reflect.get(view, "drawablePadding");
            if ((obj instanceof Number) && ((Number) obj).intValue() > 0) {
                return ((Number) obj).intValue();
            }
        } catch (Throwable unused) {
        }
        return Util.dp(4.0d);
    }

    public static boolean emojiLike(Object obj) {
        String lowerCase = obj.getClass().getName().toLowerCase();
        return lowerCase.contains("emoji") || lowerCase.contains("swap") || lowerCase.contains("status");
    }

    public static int exactW(Object obj) {
        int[] iArrGroupCols;
        try {
            if ((obj instanceof View) && (iArrGroupCols = groupCols((View) obj)) != null) {
                return (iArrGroupCols[1] - iArrGroupCols[0]) + 1;
            }
        } catch (Throwable unused) {
        }
        try {
            if (Reflect.has(obj, "getExactWidthIncludeDrawables", 0)) {
                double dDoubleValue = ((Number) Reflect.call(obj, "getExactWidthIncludeDrawables", new Object[0])).doubleValue();
                if (dDoubleValue > 0.0d) {
                    return (int) Math.ceil(dDoubleValue);
                }
            }
        } catch (Throwable unused2) {
        }
        return 0;
    }

    public static int[] extent(View view, boolean z) {
        int iMin;
        int i;
        int[] iArrGroupCols = groupCols(view);
        if (iArrGroupCols != null) {
            return trimTrailingIcon(view, iArrGroupCols);
        }
        int[] iArrGeoColsLegacy = geoColsLegacy(view);
        if (z) {
            if (iArrGeoColsLegacy != null) {
                return iArrGeoColsLegacy;
            }
            return null;
        }
        int[] iArrContentCols = contentCols(view);
        if (iArrGeoColsLegacy == null) {
            return iArrContentCols;
        }
        if (iArrContentCols == null || (iMin = iArrContentCols[0]) < 0 || (i = iArrContentCols[1]) < iMin) {
            return iArrGeoColsLegacy;
        }
        int iMin2 = Math.min(i, iArrGeoColsLegacy[1] + Util.dp(8.0d));
        for (String str : DR_SLOTS) {
            try {
                Object obj = Reflect.get(view, str);
                if ((obj instanceof Drawable) && ("leftDrawable".equals(str) || emojiLike(obj))) {
                    Rect bounds = ((Drawable) obj).getBounds();
                    if (bounds.width() > 0 && bounds.right > 0) {
                        if (!(iArrContentCols[1] >= bounds.left + Util.dp(2.0d) && iArrContentCols[0] <= bounds.right - Util.dp(2.0d))) {
                            iMin = Math.min(iMin, Math.max(0, bounds.left));
                            iMin2 = Math.max(iMin2, Math.min(iArrGeoColsLegacy[1], bounds.right - 1));
                        }
                    }
                }
            } catch (Throwable unused) {
            }
        }
        return new int[]{iMin, Math.max(iMin, iMin2)};
    }

    public static boolean fBool(Object obj, String str, boolean z) {
        try {
            Object obj2 = Reflect.get(obj, str);
            if (obj2 instanceof Boolean) {
                return ((Boolean) obj2).booleanValue();
            }
        } catch (Throwable unused) {
        }
        return z;
    }

    public static float fFloat(Object obj, String str, float f) {
        try {
            Object obj2 = Reflect.get(obj, str);
            if (obj2 instanceof Number) {
                return ((Number) obj2).floatValue();
            }
        } catch (Throwable unused) {
        }
        return f;
    }

    public static int fInt(Object obj, String str, int i) {
        try {
            Object obj2 = Reflect.get(obj, str);
            if (obj2 instanceof Number) {
                return ((Number) obj2).intValue();
            }
        } catch (Throwable unused) {
        }
        return i;
    }

    public static int[] geoCols(View view) {
        int[] iArrGroupCols = groupCols(view);
        return iArrGroupCols != null ? iArrGroupCols : geoColsLegacy(view);
    }

    /* JADX WARN: Code duplicated, block: B:17:0x0055  */
    public static int[] geoColsLegacy(View view) {
        int iTextLaidW;
        int i;
        try {
            int iMax = Math.max(Util.safeInt(Integer.valueOf(view.getWidth()), 0), Util.safeInt(Integer.valueOf(view.getMeasuredWidth()), 0));
            if (iMax < 8 || (iTextLaidW = textLaidW(view)) <= 0) {
                return null;
            }
            int iDrawablePad = drawablePad(view);
            Object obj = Reflect.get(view, "leftDrawable");
            if (obj instanceof Drawable) {
                Drawable drawable = (Drawable) obj;
                int iWidth = drawable.getBounds().width() > 0 ? drawable.getBounds().width() : drawable.getIntrinsicWidth();
                if (iWidth > 0) {
                    i = iWidth + iDrawablePad;
                } else {
                    i = 0;
                }
            } else {
                i = 0;
            }
            int iMax2 = i + iTextLaidW;
            int intrinsicWidth = iMax2;
            for (String str : DR_SLOTS) {
                if (!"leftDrawable".equals(str)) {
                    Object obj2 = Reflect.get(view, str);
                    if (obj2 instanceof Drawable) {
                        Drawable drawable2 = (Drawable) obj2;
                        Rect bounds = drawable2.getBounds();
                        if (bounds.width() > 0 && bounds.right > 0 && bounds.left < Util.dp(40.0d) + iMax) {
                            iMax2 = Math.max(iMax2, bounds.right);
                            intrinsicWidth = Math.max(intrinsicWidth, bounds.right);
                        } else if (drawable2.getIntrinsicWidth() > 0) {
                            intrinsicWidth += drawable2.getIntrinsicWidth() + iDrawablePad;
                            iMax2 = Math.max(iMax2, intrinsicWidth);
                        }
                    }
                }
            }
            return new int[]{0, Math.max(0, Math.min(iMax2, iMax + Util.dp(40.0d)) - 1)};
        } catch (Throwable thp2) {
            Util.err("geo_cols", thp2);
            return null;
        }
    }

    public static int getTightWidth(Object obj, Object obj2) {
        float fMeasureText;
        int iDp;
        Object obj3;
        Object obj4;
        Object objCall;
        Object objCall2;
        String str = "";
        if (obj == null) {
            return 0;
        }
        try {
            String string = (Reflect.has(obj, "getText", 0) && (objCall2 = Reflect.call(obj, "getText", new Object[0])) != null && StateMap.truthy(objCall2.toString())) ? objCall2.toString() : "";
            try {
                if (string.isEmpty() && (obj4 = Reflect.get(obj, "drawable")) != null && Reflect.has(obj4, "getText", 0) && (objCall = Reflect.call(obj4, "getText", new Object[0])) != null && StateMap.truthy(objCall.toString())) {
                    string = objCall.toString();
                }
                if (string.isEmpty() || (!string.contains("@") && !string.contains("org.") && !string.contains("android."))) {
                    str = string;
                }
            } catch (Throwable unused) {
            }
        } catch (Throwable unused2) {
        }
        if (str.isEmpty()) {
            iDp = 0;
        } else {
            try {
                Object obj5 = Reflect.get(obj, "textPaint");
                if (obj5 == null && (obj3 = Reflect.get(obj, "drawable")) != null && (obj5 = Reflect.get(obj3, "textPaint")) == null) {
                    obj5 = Reflect.get(obj3, "paint");
                }
                if (obj5 != null) {
                    fMeasureText = ((Paint) obj5).measureText(str);
                } else {
                    TextPaint textPaint = new TextPaint(1);
                    double dDp = Util.dp(18.0d);
                    try {
                        if (Reflect.has(obj, "getTextSize", 0)) {
                            dDp = ((Number) Reflect.call(obj, "getTextSize", new Object[0])).doubleValue();
                        }
                    } catch (Throwable unused3) {
                    }
                    textPaint.setTextSize((float) dDp);
                    fMeasureText = textPaint.measureText(str);
                }
                iDp = (int) fMeasureText;
            } catch (Throwable unused4) {
                iDp = 0;
            }
        }
        if (iDp <= 0) {
            try {
                if (Reflect.has(obj, "getTextWidth", 0)) {
                    iDp = Util.safeInt(Reflect.call(obj, "getTextWidth", new Object[0]), 0);
                }
            } catch (Throwable unused5) {
            }
        }
        try {
            if (iDp > ((Point) Reflect.getStatic(Reflect.cls(HeaderLayout.AU_NAME), "displaySize")).x - Util.dp(120.0d)) {
                iDp = Util.dp(150.0d);
            }
        } catch (Throwable unused6) {
        }
        int iDp2 = Util.dp(4.0d);
        String[] strArr = {"leftDrawable", "rightDrawable", "rightDrawable2", "rightDrawableOuter"};
        int iDp3 = 0;
        for (int i = 0; i < 4; i++) {
            try {
                if (Reflect.get(obj, strArr[i]) != null) {
                    iDp3 += Util.dp(20.0d) + iDp2;
                }
            } catch (Throwable unused7) {
            }
        }
        return iDp + iDp3;
    }

    public static int[] groupCols(View view) {
        int iMax;
        int i;
        try {
            int iTextLaidW = textLaidW(view);
            if (iTextLaidW <= 0) {
                return null;
            }
            int iFInt = fInt(view, "drawablePadding", Util.dp(4.0d));
            float fFFloat = fFloat(view, "rightDrawableScale", 1.0f);
            Object obj = Reflect.get(view, "leftDrawable");
            boolean zFBool = fBool(view, "leftDrawableOutside", false);
            if (!(obj instanceof Drawable) || zFBool) {
                iMax = Math.max(0, view.getPaddingLeft());
                i = iMax;
            } else {
                int iIcon = icon(obj, 1.0f);
                iMax = iIcon > 0 ? iIcon + iFInt : 0;
                i = 0;
            }
            int iIcon2 = iMax + iTextLaidW;
            boolean zFBool2 = fBool(view, "rightDrawableHidden", false);
            boolean zFBool3 = fBool(view, "rightDrawableOutside", false);
            boolean zFBool4 = fBool(view, "rightDrawableInside", false);
            if (!zFBool2 && !zFBool3 && !zFBool4 && fFFloat > EdgeBlur.EDGE_EXTRA_DP) {
                Object obj2 = Reflect.get(view, "rightDrawable");
                Object obj3 = Reflect.get(view, "rightDrawable2");
                if (obj2 instanceof Drawable) {
                    iIcon2 += icon(obj2, fFFloat) + iFInt;
                }
                if (obj3 instanceof Drawable) {
                    iIcon2 += iFInt + icon(obj3, fFFloat);
                }
            }
            int iMax2 = Math.max(i, iIcon2 - 1);
            Object[] objArr = WIDE.get(view);
            if (objArr != null && wideKey(view).equals(objArr[0])) {
                int[] iArr = (int[]) objArr[1];
                int i2 = iArr[0];
                if (i2 < i) {
                    i = i2;
                }
                int i3 = iArr[1];
                if (i3 > iMax2) {
                    iMax2 = i3;
                }
            }
            return new int[]{i, iMax2};
        } catch (Throwable thp3) {
            Util.err("group_cols", thp3);
            return null;
        }
    }

    public static int icon(Object obj, float f) {
        if (!(obj instanceof Drawable)) {
            return -1;
        }
        Drawable drawable = (Drawable) obj;
        int intrinsicWidth = drawable.getIntrinsicWidth();
        int iWidth = drawable.getBounds().width();
        int i = (int) (intrinsicWidth * f);
        if (iWidth <= 0 || iWidth >= Util.dp(80.0d)) {
            iWidth = 0;
        }
        return Math.max(0, Math.max(i, iWidth));
    }

    public static boolean isChatFragment(Object obj) {
        if (obj == null) {
            return false;
        }
        try {
            return String.valueOf(obj.getClass().getName()).contains("ChatActivity");
        } catch (Throwable unused) {
            return true;
        }
    }

    public static boolean isSavedChat(Object obj) {
        if (obj != null) {
            try {
                long jSafeLong = safeLong(Reflect.call(obj, "getDialogId", new Object[0]));
                if (jSafeLong == 0) {
                    return false;
                }
                Class<?> cls = Reflect.cls("org.telegram.messenger.UserConfig");
                if (cls != null && jSafeLong == safeLong(Reflect.call(Reflect.callStatic(cls, "getInstance", Integer.valueOf(Util.safeInt(Reflect.call(obj, "getCurrentAccount", new Object[0]), 0))), "getClientUserId", new Object[0]))) {
                    return true;
                }
                if (Reflect.has(obj, "getChatMode", 0) && Util.safeInt(Reflect.call(obj, "getChatMode", new Object[0]), 0) == 4) {
                    return true;
                }
            } catch (Throwable unused) {
            }
        }
        return false;
    }

    public static boolean layoutStale(View view, String str) {
        CharSequence text;
        try {
            Object obj = Reflect.get(view, "layout");
            return (!(obj instanceof Layout) || (text = ((Layout) obj).getText()) == null || str.contentEquals(text)) ? false : true;
        } catch (Throwable unused) {
            return false;
        }
    }

    public static int probeCenterDelta(View view, double d, double d2) {
        String string;
        int i;
        int i2;
        try {
            int iSafeInt = Util.safeInt(Integer.valueOf(view.getWidth()), 0);
            int iSafeInt2 = Util.safeInt(Integer.valueOf(view.getHeight()), 0);
            if (iSafeInt >= 8 && iSafeInt2 >= 4 && iSafeInt <= 4000 && iSafeInt2 <= 600) {
                try {
                    if (!Reflect.has(view, "getText", 0)) {
                        throw new RuntimeException();
                    }
                    StringBuilder sb = new StringBuilder();
                    sb.append(String.valueOf(Reflect.call(view, "getText", new Object[0])));
                    sb.append("|");
                    sb.append(iSafeInt);
                    sb.append("|");
                    sb.append(iSafeInt2);
                    sb.append("|");
                    sb.append(Reflect.get(view, "leftDrawable") != null);
                    string = sb.toString();
                    int[] iArrProbeColsFast = string != null ? PROBE_CACHE.get(string) : null;
                    if (iArrProbeColsFast == null) {
                        iArrProbeColsFast = probeColsFast(view, iSafeInt, iSafeInt2);
                    }
                    if (iArrProbeColsFast == null) {
                        Bitmap bitmapCreateBitmap = Bitmap.createBitmap(iSafeInt, iSafeInt2, Bitmap.Config.ARGB_8888);
                        int[] iArr = new int[iSafeInt * iSafeInt2];
                        try {
                            view.draw(new Canvas(bitmapCreateBitmap));
                            bitmapCreateBitmap.getPixels(iArr, 0, iSafeInt, 0, 0, iSafeInt, iSafeInt2);
                        } catch (Throwable thp4) {
                            try {
                                bitmapCreateBitmap.recycle();
                            } catch (Throwable unused2) {
                            }
                            throw thp4;
                        }
                        try {
                            bitmapCreateBitmap.recycle();
                        } catch (Throwable unused) {
                        }
                        i = -1;
                        for (int i3 = 0; i3 < iSafeInt; i3++) {
                            if (colAny(iArr, i3, iSafeInt)) {
                                i = i3;
                                break;
                            }
                        }
                        i2 = -1;
                        if (i >= 0) {
                            for (int i3 = iSafeInt - 1; i3 >= i; i3--) {
                                if (colAny(iArr, i3, iSafeInt)) {
                                    i2 = i3;
                                    break;
                                }
                            }
                        }
                        iArrProbeColsFast = new int[]{i, i2};
                    }
                    if (string != null) {
                        HashMap<String, int[]> map = PROBE_CACHE;
                        if (!map.containsKey(string)) {
                            if (map.size() > 40) {
                                map.clear();
                            }
                            map.put(string, iArrProbeColsFast);
                        }
                    }
                    int i4 = iArrProbeColsFast[0];
                    int i5 = iArrProbeColsFast[1];
                    if (i4 < 0 || i5 < i4) {
                        return 0;
                    }
                    double d3 = d2 - (d + (((double) ((i4 + i5) + 1)) / 2.0d));
                    if (Math.abs(d3) >= Util.dp(3.0d) && Math.abs(d3) <= Util.dp(40.0d)) {
                        return (int) Math.rint(d3);
                    }
                } catch (Throwable unused3) {
                    string = null;
                }
            }
            return 0;
        } catch (Throwable th2) {
            Util.err("probe", th2);
            return 0;
        }
    }

    public static int[] probeColsFast(View view, int i, int i2) {
        int i3;
        try {
            Bitmap bitmapCreateBitmap = Bitmap.createBitmap(i, i2, Bitmap.Config.ALPHA_8);
            try {
                view.draw(new Canvas(bitmapCreateBitmap));
                int i4 = i2 * i;
                ByteBuffer byteBufferAllocate = ByteBuffer.allocate(i4);
                bitmapCreateBitmap.copyPixelsToBuffer(byteBufferAllocate);
                byte[] bArrArray = byteBufferAllocate.array();
                try {
                    bitmapCreateBitmap.recycle();
                } catch (Throwable unused) {
                }
                if (bArrArray.length < i4) {
                    return null;
                }
                int i5 = 0;
                while (true) {
                    i3 = -1;
                    if (i5 >= i) {
                        i5 = -1;
                        break;
                    }
                    if (colMax(bArrArray, i5, i) > 24) {
                        break;
                    }
                    i5++;
                }
                if (i5 < 0) {
                    return new int[]{-1, -1};
                }
                for (int i6 = i - 1; i6 >= i5; i6--) {
                    if (colMax(bArrArray, i6, i) > 24) {
                        i3 = i6;
                        break;
                    }
                }
                return new int[]{i5, i3};
            } catch (Throwable thp5) {
                try {
                    bitmapCreateBitmap.recycle();
                } catch (Throwable unused2) {
                }
                throw thp5;
            }
        } catch (Throwable unused3) {
            return null;
        }
    }

    public static int[] probeColsFast(View view, int i, int i2, int i3, int i4) {
        try {
            Bitmap bitmapCreateBitmap = Bitmap.createBitmap(i, i2, Bitmap.Config.ALPHA_8);
            try {
                view.draw(new Canvas(bitmapCreateBitmap));
                int i5 = i2 * i;
                ByteBuffer byteBufferAllocate = ByteBuffer.allocate(i5);
                bitmapCreateBitmap.copyPixelsToBuffer(byteBufferAllocate);
                byte[] bArrArray = byteBufferAllocate.array();
                try {
                    bitmapCreateBitmap.recycle();
                } catch (Throwable unused) {
                }
                if (bArrArray.length < i5) {
                    return null;
                }
                int i6 = -1;
                int i7 = -1;
                for (int iMax = Math.max(0, i3); iMax <= Math.min(i - 1, i4); iMax++) {
                    if (colMax(bArrArray, iMax, i) > 24) {
                        if (i6 < 0) {
                            i6 = iMax;
                        }
                        i7 = iMax;
                    }
                }
                if (i6 < 0) {
                    return null;
                }
                return new int[]{i6, i7};
            } catch (Throwable thp6) {
                try {
                    bitmapCreateBitmap.recycle();
                } catch (Throwable unused2) {
                }
                throw thp6;
            }
        } catch (Throwable unused3) {
            return null;
        }
    }

    public static void raiseIcons(View view) {
        try {
            Field[] fieldArrRiseFields = riseFields(view.getClass());
            if (fieldArrRiseFields.length == 0) {
                return;
            }
            int iDp = Util.dp(2.0d);
            WeakHashMap<Object, int[]> weakHashMap = ICON_BASE;
            int[] iArr = weakHashMap.get(view);
            if (iArr == null || iArr.length != fieldArrRiseFields.length) {
                iArr = new int[fieldArrRiseFields.length];
                Arrays.fill(iArr, HeaderLayout.AT_MOST);
                weakHashMap.put(view, iArr);
            }
            boolean z = false;
            for (int i = 0; i < fieldArrRiseFields.length; i++) {
                int i2 = fieldArrRiseFields[i].getInt(view);
                int i3 = iArr[i];
                if (i3 == Integer.MIN_VALUE || (i2 != i3 && i2 != i3 - iDp)) {
                    iArr[i] = i2;
                    i3 = i2;
                }
                int i4 = i3 - iDp;
                if (i2 != i4) {
                    fieldArrRiseFields[i].setInt(view, i4);
                    z = true;
                }
            }
            if (z) {
                view.invalidate();
            }
        } catch (Throwable thp7) {
            Util.err("raise_icons", thp7);
        }
    }

    public static Field[] riseFields(Class<?> cls) {
        int i;
        Field[] fieldArr = RISE_FIELDS.get(cls);
        if (fieldArr != null) {
            return fieldArr;
        }
        ArrayList arrayList = new ArrayList();
        Class<?> superclass = cls;
        while (true) {
            i = 0;
            if (superclass == null || superclass == View.class || superclass == Object.class) {
                break;
            }
            try {
                Field[] declaredFields = superclass.getDeclaredFields();
                int length = declaredFields.length;
                while (i < length) {
                    Field field = declaredFields[i];
                    String name = field.getName();
                    if (field.getType() == Integer.TYPE && name.endsWith("TopPadding") && name.contains("Drawable") && !Modifier.isStatic(field.getModifiers())) {
                        try {
                            field.setAccessible(true);
                            arrayList.add(field);
                        } catch (Throwable unused) {
                        }
                    }
                    i++;
                }
            } catch (Throwable unused2) {
            }
            superclass = superclass.getSuperclass();
        }
        Field[] fieldArr2 = (Field[]) arrayList.toArray(new Field[0]);
        int length2 = fieldArr2.length;
        while (i < length2) {
            fieldArr2[i].getName();
            i++;
        }
        HashMap<Class<?>, Field[]> map = RISE_FIELDS;
        if (map.size() > 32) {
            map.clear();
        }
        map.put(cls, fieldArr2);
        return fieldArr2;
    }

    public static long safeLong(Object obj) {
        if (obj instanceof Number) {
            return ((Number) obj).longValue();
        }
        return 0L;
    }

    public static void setFadeWidth(Object obj, int i) {
        if (obj == null) {
            return;
        }
        try {
            if (Reflect.has(obj, "setFadeWidth", 1)) {
                Reflect.call(obj, "setFadeWidth", Integer.valueOf(i));
            }
            Reflect.set(obj, "fadeWidth", Integer.valueOf(i));
        } catch (Throwable unused) {
        }
    }

    public static int statusShiftDp(Object obj) {
        try {
            return Reflect.get(obj, "leftDrawable") != null ? 7 : 0;
        } catch (Throwable unused) {
            return 0;
        }
    }

    public static int textLaidW(View view) {
        int iSafeInt = 0;
        int iCeil;
        Object objCall;
        try {
            iSafeInt = Reflect.has(view, "getTextWidth", 0) ? Util.safeInt(Reflect.call(view, "getTextWidth", new Object[0]), 0) : 0;
        } catch (Throwable unused) {
        }
        try {
            if (iSafeInt <= 0) {
                String string = "";
                if (Reflect.has(view, "getText", 0) && (objCall = Reflect.call(view, "getText", new Object[0])) != null) {
                    string = objCall.toString();
                }
                Paint paintTextPaintOf = textPaintOf(view);
                return (string.isEmpty() || paintTextPaintOf == null) ? iSafeInt : (int) Math.ceil(paintTextPaintOf.measureText(string));
            }
            Object objCall2 = Reflect.has(view, "getText", 0) ? Reflect.call(view, "getText", new Object[0]) : null;
            Paint paintTextPaintOf2 = textPaintOf(view);
            if (objCall2 == null || paintTextPaintOf2 == null || (objCall2 instanceof Spanned) || (iCeil = (int) Math.ceil(paintTextPaintOf2.measureText(objCall2.toString()))) <= iSafeInt) {
                return iSafeInt;
            }
            boolean zLayoutStale = layoutStale(view, objCall2.toString());
            if (!zLayoutStale && iCeil >= Util.dp(60.0d) + iSafeInt) {
                return iSafeInt;
            }
            if (zLayoutStale && iCeil - iSafeInt > Util.dp(6.0d)) {
                Log.once("text layout stale laid=" + iSafeInt + " measured=" + iCeil);
            }
            return iCeil;
        } catch (Throwable unused2) {
            return iSafeInt;
        }
    }

    public static Paint textPaintOf(View view) {
        try {
            Object obj = Reflect.get(view, "textPaint");
            if (obj instanceof Paint) {
                return (Paint) obj;
            }
            if (Reflect.has(view, "getPaint", 0)) {
                Object objCall = Reflect.call(view, "getPaint", new Object[0]);
                if (objCall instanceof Paint) {
                    return (Paint) objCall;
                }
            }
            if (!Reflect.has(view, "getTextPaint", 0)) {
                return null;
            }
            Object objCall2 = Reflect.call(view, "getTextPaint", new Object[0]);
            if (objCall2 instanceof Paint) {
                return (Paint) objCall2;
            }
            return null;
        } catch (Throwable unused) {
            return null;
        }
    }

    public static int tightBoxWidth(Object obj, Object obj2) {
        try {
            if (Reflect.has(obj, "getExactWidthIncludeDrawables", 0)) {
                double dDoubleValue = ((Number) Reflect.call(obj, "getExactWidthIncludeDrawables", new Object[0])).doubleValue();
                if (dDoubleValue > 0.0d) {
                    return ((int) Math.ceil(dDoubleValue)) + Util.safeInt(Reflect.call(obj, "getPaddingLeft", new Object[0]), 0) + Util.safeInt(Reflect.call(obj, "getPaddingRight", new Object[0]), 0) + Util.dp(2.0d);
                }
            }
        } catch (Throwable unused) {
        }
        return getTightWidth(obj, obj2);
    }

    public static Object trailingIcon(View view) {
        try {
            if (fBool(view, "rightDrawableHidden", false) || fBool(view, "rightDrawableOutside", false) || fBool(view, "rightDrawableInside", false) || fFloat(view, "rightDrawableScale", 1.0f) <= EdgeBlur.EDGE_EXTRA_DP) {
                return null;
            }
            Object obj = Reflect.get(view, "rightDrawable2");
            if (obj instanceof Drawable) {
                return obj;
            }
            Object obj2 = Reflect.get(view, "rightDrawable");
            if (obj2 instanceof Drawable) {
                return obj2;
            }
        } catch (Throwable unused) {
        }
        return null;
    }

    public static String trimKey(View view, int[] iArr) {
        String strValueOf = "";
        try {
            if (Reflect.has(view, "getText", 0)) {
                strValueOf = String.valueOf(Reflect.call(view, "getText", new Object[0]));
            }
        } catch (Throwable unused) {
        }
        return strValueOf + "|" + view.getWidth() + "|" + view.getHeight() + "|" + drawSig(view) + "|" + iArr[0] + "," + iArr[1];
    }

    public static boolean trimPending(View view) {
        try {
            int[] iArrGroupCols = groupCols(view);
            return (iArrGroupCols == null || trailingIcon(view) == null || TRIM_CACHE.get(trimKey(view, iArrGroupCols)) != null) ? false : true;
        } catch (Throwable unused) {
            return false;
        }
    }

    public static Integer trimProbe(View view, int[] iArr, Object obj, String str) {
        int iIcon;
        int iMax;
        int iMin;
        int width = view.getWidth();
        int height = view.getHeight();
        if (width < 8 || height < 4 || width > 4000 || height > 600 || (iIcon = icon((Drawable) obj, fFloat(view, "rightDrawableScale", 1.0f))) <= 0 || (iMin = Math.min(width - 1, iArr[1])) <= (iMax = Math.max(0, (iArr[1] + 1) - iIcon))) {
            return null;
        }
        int[] iArrProbeColsFast = probeColsFast(view, width, height, iMax, iMin);
        HashMap<String, Integer> map = TRIM_TRIES;
        Integer num = map.get(str);
        int iIntValue = num == null ? 1 : num.intValue() + 1;
        if (iArrProbeColsFast != null && iArrProbeColsFast[1] >= iMax + Math.max(1, iIcon / 4)) {
            HashMap<String, Integer> map2 = TRIM_CACHE;
            if (map2.size() > 80) {
                map2.clear();
            }
            Integer numValueOf = Integer.valueOf(iArrProbeColsFast[1]);
            map2.put(str, numValueOf);
            return numValueOf;
        }
        if (map.size() > 80) {
            map.clear();
        }
        map.put(str, Integer.valueOf(iIntValue));
        if (iIntValue >= 12) {
            HashMap<String, Integer> map3 = TRIM_CACHE;
            if (map3.size() > 80) {
                map3.clear();
            }
            map3.put(str, -1);
            return -1;
        }
        return null;
    }

    public static boolean trimResolve(View view) {
        try {
            int[] iArrGroupCols = groupCols(view);
            Object objTrailingIcon = trailingIcon(view);
            if (iArrGroupCols != null && objTrailingIcon != null) {
                String strTrimKey = trimKey(view, iArrGroupCols);
                return (TRIM_CACHE.containsKey(strTrimKey) || trimProbe(view, iArrGroupCols, objTrailingIcon, strTrimKey) == null) ? false : true;
            }
            return false;
        } catch (Throwable thp8) {
            Util.err("trim_resolve", thp8);
            return false;
        }
    }

    public static int[] trimTrailingIcon(View view, int[] iArr) {
        try {
            Object objTrailingIcon = trailingIcon(view);
            if (objTrailingIcon == null) {
                return iArr;
            }
            String strTrimKey = trimKey(view, iArr);
            Integer numTrimProbe = TRIM_CACHE.get(strTrimKey);
            if (numTrimProbe == null) {
                numTrimProbe = trimProbe(view, iArr, objTrailingIcon, strTrimKey);
            }
            if (numTrimProbe != null && numTrimProbe.intValue() >= 0) {
                return new int[]{iArr[0], Math.max(iArr[0], Math.min(iArr[1], numTrimProbe.intValue() + Util.dp(1.0d)))};
            }
            return iArr;
        } catch (Throwable thp9) {
            Util.err("trim_icon", thp9);
            return iArr;
        }
    }

    public static String wideKey(View view) {
        String strValueOf = "";
        try {
            if (Reflect.has(view, "getText", 0)) {
                strValueOf = String.valueOf(Reflect.call(view, "getText", new Object[0]));
            }
        } catch (Throwable unused) {
        }
        return strValueOf + "|" + drawSig(view);
    }

    public static void wideProbe(View view, int i) {
        int i2;
        try {
            int measuredHeight = view.getMeasuredHeight();
            if (measuredHeight >= 4 && measuredHeight <= 600 && i >= 40) {
                int iMin = Math.min(i, 2400);
                String str = wideKey(view) + "|" + iMin + "|" + measuredHeight;
                int[] iArr = WIDE_CACHE.get(str);
                if (iArr == null) {
                    int left = view.getLeft();
                    int top = view.getTop();
                    int right = view.getRight();
                    int bottom = view.getBottom();
                    int measuredWidth = view.getMeasuredWidth();
                    int measuredHeight2 = view.getMeasuredHeight();
                    int iDp = Util.dp(120.0d);
                    try {
                        view.measure(View.MeasureSpec.makeMeasureSpec(iMin, HeaderLayout.EXACTLY), View.MeasureSpec.makeMeasureSpec(measuredHeight, HeaderLayout.EXACTLY));
                        view.layout(left, top, left + iMin, top + measuredHeight);
                        Bitmap bitmapCreateBitmap = Bitmap.createBitmap(iMin + iDp, measuredHeight, Bitmap.Config.ALPHA_8);
                        try {
                            Canvas canvas = new Canvas(bitmapCreateBitmap);
                            canvas.translate(iDp, EdgeBlur.EDGE_EXTRA_DP);
                            view.draw(canvas);
                            ByteBuffer byteBufferAllocate = ByteBuffer.allocate(bitmapCreateBitmap.getWidth() * bitmapCreateBitmap.getHeight());
                            bitmapCreateBitmap.copyPixelsToBuffer(byteBufferAllocate);
                            byte[] bArrArray = byteBufferAllocate.array();
                            int width = bitmapCreateBitmap.getWidth();
                            int i3 = 0;
                            while (true) {
                                if (i3 >= width) {
                                    i3 = -1;
                                    break;
                                } else if (colMax(bArrArray, i3, width) > 24) {
                                    break;
                                } else {
                                    i3++;
                                }
                            }
                            if (i3 < 0) {
                                i2 = -1;
                            } else {
                                i2 = width - 1;
                                while (true) {
                                    if (i2 < i3) {
                                        i2 = -1;
                                        break;
                                    } else if (colMax(bArrArray, i2, width) > 24) {
                                        break;
                                    } else {
                                        i2--;
                                    }
                                }
                            }
                            int[] iArr2 = (i3 < 0 || i2 < i3) ? null : new int[]{i3 - iDp, i2 - iDp};
                            try {
                                bitmapCreateBitmap.recycle();
                            } catch (Throwable unused) {
                            }
                            view.measure(View.MeasureSpec.makeMeasureSpec(measuredWidth, HeaderLayout.EXACTLY), View.MeasureSpec.makeMeasureSpec(measuredHeight2, HeaderLayout.EXACTLY));
                            view.layout(left, top, right, bottom);
                            if (iArr2 != null) {
                                HashMap<String, int[]> map = WIDE_CACHE;
                                if (map.size() > 60) {
                                    map.clear();
                                }
                                map.put(str, iArr2);
                            }
                            iArr = iArr2;
                        } catch (Throwable thp10) {
                            try {
                                bitmapCreateBitmap.recycle();
                            } catch (Throwable unused2) {
                            }
                            throw thp10;
                        }
                    } catch (Throwable th2) {
                        view.measure(View.MeasureSpec.makeMeasureSpec(measuredWidth, HeaderLayout.EXACTLY), View.MeasureSpec.makeMeasureSpec(measuredHeight2, HeaderLayout.EXACTLY));
                        view.layout(left, top, right, bottom);
                        throw th2;
                    }
                }
                if (iArr != null) {
                    WIDE.put(view, new Object[]{wideKey(view), iArr});
                }
            }
        } catch (Throwable th3) {
            Util.err("wide_probe", th3);
        }
    }
}
