package com.itsrin.iosexp.core;

import android.app.Activity;
import android.os.Handler;
import android.os.HandlerThread;
import android.view.FrameMetrics;
import android.view.Window;
import com.itsrin.iosexp.graphics.LiquidGlass;
import com.itsrin.iosexp.utils.Reflect;
import com.itsrin.iosexp.utils.Util;
import de.robv.android.xposed.XC_MethodHook;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Locale;
import java.util.WeakHashMap;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public final class FramePerf {
    private static final long[] BUCKET;
    private static final double[] EDGE_MS;
    private static final Object LOCK = new Object();
    private static final WeakHashMap<Window, Object> REGISTERED = new WeakHashMap<>();
    private static final WeakHashMap<Activity, Object> RESUMED = new WeakHashMap<>();
    private static final UiTx.Poster UI_POSTER = new UiTx.Poster() { // from class: com.itsrin.iosexp.core.FramePerf.1
        @Override // com.itsrin.iosexp.core.UiTx.Poster
        public boolean post(Runnable runnable) {
            return Util.ui().post(runnable);
        }
    };
    private static long frames;
    private static Handler handler;
    private static Listener listener;
    private static long slowFrames;
    private static HandlerThread thread;
    private static long totalNs;
    private static long worstNs;

    private static final class Listener implements Window.OnFrameMetricsAvailableListener {
        final FrameAuto auto;
        final int gen;

        Listener(int i) {
            this.gen = i;
            this.auto = new FrameAuto(i);
        }

        @Override // android.view.Window.OnFrameMetricsAvailableListener
        public void onFrameMetricsAvailable(Window window, FrameMetrics frameMetrics, int i) {
            if (Lifecycle.valid(this.gen)) {
                long metric = frameMetrics.getMetric(8);
                double d = metric / 1000000.0d;
                int i2 = 0;
                while (i2 < FramePerf.EDGE_MS.length && d > FramePerf.EDGE_MS[i2]) {
                    i2++;
                }
                synchronized (FramePerf.LOCK) {
                    try {
                        if (Lifecycle.valid(this.gen)) {
                            long[] jArr = FramePerf.BUCKET;
                            jArr[i2] = jArr[i2] + 1;
                            FramePerf.access$308();
                            FramePerf.access$414(metric);
                            if (metric > FramePerf.worstNs) {
                                long unused = FramePerf.worstNs = metric;
                            }
                            if (d > 16.8d) {
                                FramePerf.access$608();
                            }
                            if (QualityTier.auto()) {
                                FramePerf.autoStep(this.auto, d);
                            }
                        }
                    } catch (Throwable thp1) {
                        throw thp1;
                    }
                }
            }
        }
    }

    private static final class PauseHook extends XC_MethodHook {
        private final int gen;

        PauseHook(int i) {
            this.gen = i;
        }

        public void beforeHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            if (Lifecycle.valid(this.gen)) {
                try {
                    Activity activity = (Activity) methodHookParam.thisObject;
                    synchronized (FramePerf.class) {
                        try {
                            FramePerf.RESUMED.remove(activity);
                        } catch (Throwable thp2) {
                            throw thp2;
                        }
                    }
                    FramePerf.detach(activity);
                } catch (Throwable th2) {
                    Util.err("perf_detach", th2);
                }
            }
        }
    }

    private static final class ResumeHook extends XC_MethodHook {
        private final int gen;

        ResumeHook(int i) {
            this.gen = i;
        }

        public void afterHookedMethod(XC_MethodHook.MethodHookParam methodHookParam) {
            if (Lifecycle.valid(this.gen)) {
                try {
                    Activity activity = (Activity) methodHookParam.thisObject;
                    synchronized (FramePerf.class) {
                        try {
                            FramePerf.RESUMED.put(activity, Boolean.TRUE);
                        } catch (Throwable thp3) {
                            throw thp3;
                        }
                    }
                    if (FramePerf.wanted()) {
                        FramePerf.attach(activity, this.gen);
                    }
                } catch (Throwable th2) {
                    Util.err("perf_attach", th2);
                }
            }
        }
    }

    static {
        double[] dArr = {8.4d, 16.8d, 25.0d, 33.5d, 50.0d};
        EDGE_MS = dArr;
        BUCKET = new long[dArr.length + 1];
    }

    private FramePerf() {
    }

    static /* synthetic */ long access$308() {
        long j = frames;
        frames = 1 + j;
        return j;
    }

    static /* synthetic */ long access$414(long j) {
        long j2 = totalNs + j;
        totalNs = j2;
        return j2;
    }

    static /* synthetic */ long access$608() {
        long j = slowFrames;
        slowFrames = 1 + j;
        return j;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static synchronized void attach(Activity activity, int i) {
        if (activity != null) {
            try {
                if (Lifecycle.valid(i)) {
                    Window window = activity.getWindow();
                    if (window != null) {
                        WeakHashMap<Window, Object> weakHashMap = REGISTERED;
                        if (!weakHashMap.containsKey(window)) {
                            Listener listener2 = listener;
                            if (listener2 == null || listener2.gen != i) {
                                listener = new Listener(i);
                            }
                            if (handler == null) {
                                HandlerThread handlerThread = new HandlerThread("iosexp-perf", 10);
                                thread = handlerThread;
                                handlerThread.start();
                                handler = new Handler(thread.getLooper());
                            }
                            window.addOnFrameMetricsAvailableListener(listener, handler);
                            weakHashMap.put(window, Boolean.TRUE);
                        }
                    }
                }
            } catch (Throwable thp4) {
                throw thp4;
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void autoStep(FrameAuto frameAuto, double d) {
        int iStep = frameAuto.step(d, new Runnable() { // from class: com.itsrin.iosexp.core.FramePerf.2
            @Override // java.lang.Runnable
            public void run() {
                try {
                    LiquidGlass.resync();
                    LiveRefresh.invalidateAll();
                } catch (Throwable unused) {
                }
            }
        }, UI_POSTER);
        if ((iStep == 1 || iStep == 2) && iStep == 2) {
            Log.once("auto quality: the UI thread refused the redraw");
        }
    }

    public static synchronized void clear() {
        try {
            for (Window window : new ArrayList<Window>(REGISTERED.keySet())) {
                try {
                    Listener listener2 = listener;
                    if (listener2 != null) {
                        window.removeOnFrameMetricsAvailableListener(listener2);
                    }
                } catch (Throwable unused) {
                }
            }
            REGISTERED.clear();
            RESUMED.clear();
            listener = null;
            HandlerThread handlerThread = thread;
            if (handlerThread != null) {
                handlerThread.quit();
                thread = null;
                handler = null;
            }
        } catch (Throwable unused2) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static synchronized void detach(Activity activity) {
        HandlerThread handlerThread;
        if (activity == null) {
            return;
        }
        try {
            Window window = activity.getWindow();
            if (window == null || REGISTERED.remove(window) == null) {
                return;
            }
            try {
                window.removeOnFrameMetricsAvailableListener(listener);
            } catch (Throwable unused) {
            }
            if (REGISTERED.isEmpty() && (handlerThread = thread) != null) {
                handlerThread.quit();
                thread = null;
                handler = null;
            }
        } catch (Throwable thp5) {
            throw thp5;
        }
    }

    public static int install() {
        int iCurrent = Lifecycle.current();
        return Hooks.all("android.app.Activity", "onResume", new ResumeHook(iCurrent)) + 0 + Hooks.all("android.app.Activity", "onPause", new PauseHook(iCurrent));
    }

    public static String report() {
        String str;
        synchronized (LOCK) {
            try {
                if (frames == 0) {
                    return "perf: no frames measured (switch \"Detailed trace\" on or use quality Auto to measure)";
                }
                StringBuilder sb = new StringBuilder(256);
                Locale locale = Locale.US;
                Object[] objArr = new Object[5];
                int i = 0;
                objArr[0] = Long.valueOf(frames);
                objArr[1] = Double.valueOf((totalNs / 1000000.0d) / frames);
                objArr[2] = Double.valueOf(worstNs / 1000000.0d);
                objArr[3] = Double.valueOf((slowFrames * 100.0d) / frames);
                if (QualityTier.level() == 2) {
                    str = "high";
                } else {
                    str = QualityTier.level() == 1 ? "medium" : "low";
                }
                objArr[4] = str;
                sb.append(String.format(locale, "perf: %d frames, avg %.1f ms, worst %.1f ms, over 16.8 ms: %.1f%%, tier %s\n", objArr));
                sb.append("perf histogram (ms):");
                String str2 = "0";
                while (true) {
                    long[] jArr = BUCKET;
                    if (i >= jArr.length) {
                        return sb.toString();
                    }
                    double[] dArr = EDGE_MS;
                    String strValueOf = i < dArr.length ? String.valueOf(dArr[i]) : "+";
                    sb.append(' ');
                    sb.append(str2);
                    sb.append("..");
                    sb.append(strValueOf);
                    sb.append('=');
                    sb.append(jArr[i]);
                    i++;
                    str2 = strValueOf;
                }
            } catch (Throwable thp6) {
                throw thp6;
            }
        }
    }

    public static synchronized void sync() {
        try {
            if (wanted()) {
                Iterator it = new ArrayList(RESUMED.keySet()).iterator();
                while (it.hasNext()) {
                    attach((Activity) it.next(), Lifecycle.current());
                }
                Object obj = Reflect.getStatic(Reflect.cls("org.telegram.ui.LaunchActivity"), "instance");
                if (obj instanceof Activity) {
                    attach((Activity) obj, Lifecycle.current());
                }
            } else {
                for (Window window : new ArrayList<Window>(REGISTERED.keySet())) {
                    try {
                        Listener listener2 = listener;
                        if (listener2 != null) {
                            window.removeOnFrameMetricsAvailableListener(listener2);
                        }
                    } catch (Throwable unused) {
                    }
                }
                REGISTERED.clear();
                HandlerThread handlerThread = thread;
                if (handlerThread != null) {
                    handlerThread.quit();
                    thread = null;
                    handler = null;
                }
                listener = null;
            }
        } catch (Throwable thp7) {
            try {
                Util.err("perf_sync", thp7);
            } catch (Throwable th2) {
                throw th2;
            }
        }
    }

    public static boolean wanted() {
        return QualityTier.needsMeasuring(QualityTier.pref);
    }
}
