package com.itsrin.iosexp.chat;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.view.View;
import com.itsrin.iosexp.core.Log;
import com.itsrin.iosexp.graphics.EdgeBlur;
import com.itsrin.iosexp.utils.Reflect;
import com.itsrin.iosexp.utils.StateMap;
import com.itsrin.iosexp.utils.Util;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public final class MarqueeControl {
    public static final HashMap<String, Integer> CLIP_CACHE = new HashMap<>();
    public static final HashMap<String, Integer> CLIP_CACHE_R = new HashMap<>();
    public static final HashMap<Object, Double> HELD = new HashMap<>();
    public static final int HOLD_DELAY = 268435456;
    public static final double HOLD_EXPIRE_MS = 12000.0d;
    public static final boolean MARQ_HOLD_ON = false;
    public static boolean probing;

    private MarqueeControl() {
    }

    public static void calmFit(StateMap stateMap) {
        Object obj = stateMap.get("fit_views");
        if (obj instanceof ArrayList) {
            Iterator it = ((ArrayList) obj).iterator();
            while (it.hasNext()) {
                resetMarquee(it.next());
            }
        }
    }

    public static boolean isHeld(Object obj) {
        return false;
    }

    public static void marqFreeze(StateMap stateMap) {
    }

    public static void marqPark(Object obj) {
    }

    public static void marqRelease(StateMap stateMap, boolean z) {
        try {
            StateMap stateMapInfo = stateMap.info("cst");
            if (stateMapInfo != null && stateMapInfo.b("marq_hold_t")) {
                if (z || !ProfileTextTransition.profileOver(stateMapInfo.o("bar_key"))) {
                    Object objO = stateMapInfo.o("marq_held");
                    Collection arrayList = objO instanceof Collection ? (Collection) objO : new ArrayList();
                    Iterator it = arrayList.iterator();
                    while (it.hasNext()) {
                        HELD.remove(it.next());
                    }
                    stateMapInfo.put("marq_hold_t", Double.valueOf(0.0d));
                    stateMapInfo.put("marq_held", new ArrayList());
                    StateMap stateMapInfo2 = stateMapInfo.info("cfg");
                    if (stateMapInfo2 == null || !stateMapInfo2.isEmpty()) {
                        if (stateMapInfo2 != null && !stateMapInfo2.b("scrolling", true)) {
                            return;
                        }
                        for (Object obj : arrayList) {
                            try {
                                if (Reflect.has(obj, "setScrollNonFitText", 1)) {
                                    Reflect.call(obj, "setScrollNonFitText", Boolean.TRUE);
                                }
                                if (Reflect.has(obj, "setScrolling", 1)) {
                                    Reflect.call(obj, "setScrolling", Boolean.TRUE);
                                }
                                HeaderAvatar.zeroScrollDelay(obj);
                            } catch (Throwable unused) {
                            }
                        }
                        try {
                            ((View) stateMap.o("bar")).postInvalidateOnAnimation();
                        } catch (Throwable unused2) {
                        }
                    }
                }
            }
        } catch (Throwable thp1) {
            Util.err("marq_release", thp1);
        }
    }

    /* JADX WARN: Code duplicated, block: B:21:0x0044  */
    public static boolean resetMarquee(Object obj) {
        try {
            Field field = Reflect.field(obj.getClass(), "scrollingOffset");
            if (field == null) {
                return false;
            }
            Class<?> type = field.getType();
            boolean z = true;
            if (type == Float.TYPE) {
                if (field.getFloat(obj) != EdgeBlur.EDGE_EXTRA_DP) {
                    field.setFloat(obj, EdgeBlur.EDGE_EXTRA_DP);
                } else {
                    z = false;
                }
            } else if (type == Integer.TYPE) {
                if (field.getInt(obj) != 0) {
                    field.setInt(obj, 0);
                } else {
                    z = false;
                }
            } else if (type != Double.TYPE || field.getDouble(obj) == 0.0d) {
                z = false;
            } else {
                field.setDouble(obj, 0.0d);
            }
            if (z) {
                Field field2 = Reflect.field(obj.getClass(), "currentScrollDelay");
                if (field2 != null && field2.getType() == Integer.TYPE) {
                    field2.setInt(obj, 0);
                }
                ((View) obj).invalidate();
            }
            return z;
        } catch (Throwable thp2) {
            Util.err("marq_reset", thp2);
            return false;
        }
    }

    public static int scrollClipLeft(View view) {
        Throwable th = null;
        Bitmap bitmap;
        int i;
        try {
            Field field = Reflect.field(view.getClass(), "scrollingOffset");
            if (field != null && (field.getType() == Float.TYPE || field.getType() == Integer.TYPE)) {
                int iSafeInt = Util.safeInt(Integer.valueOf(view.getWidth()), 0);
                int iSafeInt2 = Util.safeInt(Integer.valueOf(view.getHeight()), 0);
                if (iSafeInt >= Util.dp(120.0d) && iSafeInt2 >= 4 && iSafeInt <= 4000 && iSafeInt2 <= 600) {
                    String string = "";
                    try {
                        Object objCall = Reflect.call(view, "getText", new Object[0]);
                        if (objCall != null) {
                            string = objCall.toString();
                        }
                    } catch (Throwable unused) {
                    }
                    String str = string;
                    String str2 = TextFit.drawSig(view) + "|" + iSafeInt2 + "|" + view.getClass().getSimpleName();
                    Integer num = CLIP_CACHE.get(str2);
                    if (num != null) {
                        return num.intValue();
                    }
                    int iTextLaidW = TextFit.textLaidW(view);
                    if (iTextLaidW < Util.dp(24.0d) + iSafeInt) {
                        return 0;
                    }
                    Field field2 = Reflect.field(view.getClass(), "currentScrollDelay");
                    float f = field.getType() == Float.TYPE ? field.getFloat(view) : field.getInt(view);
                    int i2 = (field2 == null || field2.getType() != Integer.TYPE) ? 0 : field2.getInt(view);
                    Bitmap bitmapCreateBitmap = Bitmap.createBitmap(iSafeInt, iSafeInt2, Bitmap.Config.ARGB_8888);
                    int[] iArr = new int[iSafeInt * iSafeInt2];
                    probing = true;
                    try {
                        float fMin = Math.min(iTextLaidW * 0.35f, Util.dp(160.0d));
                        if (field.getType() == Float.TYPE) {
                            field.setFloat(view, fMin);
                        } else {
                            field.setInt(view, (int) fMin);
                        }
                        if (field2 != null && field2.getType() == Integer.TYPE) {
                            field2.setInt(view, 1048576);
                        }
                        view.draw(new Canvas(bitmapCreateBitmap));
                        int[] iArr2 = iArr;
                        bitmap = bitmapCreateBitmap;
                        int i3 = i2;
                        try {
                            bitmapCreateBitmap.getPixels(iArr, 0, iSafeInt, 0, 0, iSafeInt, iSafeInt2);
                            probing = false;
                            try {
                                if (field.getType() == Float.TYPE) {
                                    field.setFloat(view, f);
                                } else {
                                    field.setInt(view, (int) f);
                                }
                                if (field2 != null && field2.getType() == Integer.TYPE) {
                                    field2.setInt(view, i3);
                                }
                            } catch (Throwable unused2) {
                            }
                            try {
                                bitmap.recycle();
                            } catch (Throwable unused3) {
                            }
                            int i4 = -1;
                            int i5 = 0;
                            int i6 = -1;
                            while (i5 < iSafeInt && i6 < 0) {
                                int[] iArr3 = iArr2;
                                if (TextFit.colAny(iArr3, i5, iSafeInt)) {
                                    i6 = i5;
                                }
                                i5++;
                                iArr2 = iArr3;
                            }
                            int[] iArr4 = iArr2;
                            if (i6 < 0) {
                                i6 = 0;
                            }
                            int i7 = iSafeInt - 1;
                            for (int i8 = i7; i8 >= 0 && i4 < 0; i8--) {
                                if (TextFit.colAny(iArr4, i8, iSafeInt)) {
                                    i4 = i8;
                                }
                            }
                            int iMax = i4 < 0 ? 0 : Math.max(0, i7 - i4);
                            HashMap<String, Integer> map = CLIP_CACHE;
                            if (map.size() > 40) {
                                map.clear();
                                CLIP_CACHE_R.clear();
                            }
                            map.put(str2, Integer.valueOf(i6));
                            CLIP_CACHE_R.put(str2, Integer.valueOf(iMax));
                            if (iMax > Util.dp(10.0d)) {
                                Log.once("scroll clip right " + iMax + "px of " + iSafeInt + " (" + str.length() + " chars, icons " + TextFit.drawSig(view) + ")");
                            }
                            if (i6 > Util.dp(10.0d)) {
                                Log.once("scroll clip left " + i6 + "px of " + iSafeInt + " (" + str.length() + " chars, icons " + TextFit.drawSig(view) + ")");
                            }
                            return i6;
                        } catch (Throwable thp3) {
                            thp3 = thp3;
                            i = i3;
                            probing = false;
                            try {
                                if (field.getType() == Float.TYPE) {
                                    field.setFloat(view, f);
                                } else {
                                    field.setInt(view, (int) f);
                                }
                                if (field2 != null && field2.getType() == Integer.TYPE) {
                                    field2.setInt(view, i);
                                }
                            } catch (Throwable unused4) {
                            }
                            try {
                                bitmap.recycle();
                                throw thp3;
                            } catch (Throwable unused5) {
                                throw thp3;
                            }
                        }
                    } catch (Throwable th2) {
                        th = th2;
                        bitmap = bitmapCreateBitmap;
                        i = i2;
                    }
                }
            }
            return 0;
        } catch (Throwable th3) {
            Util.err("scroll_clip", th3);
            return 0;
        }
    }

    public static int scrollClipRight(View view) {
        try {
            scrollClipLeft(view);
            Integer num = CLIP_CACHE_R.get(TextFit.drawSig(view) + "|" + Util.safeInt(Integer.valueOf(view.getHeight()), 0) + "|" + view.getClass().getSimpleName());
            if (num == null) {
                return 0;
            }
            return num.intValue();
        } catch (Throwable unused) {
            return 0;
        }
    }
}
