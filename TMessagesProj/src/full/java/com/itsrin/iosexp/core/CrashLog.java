package com.itsrin.iosexp.core;

import android.content.Context;
import android.os.Process;
import com.itsrin.iosexp.chat.LiquidPress;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public final class CrashLog {
    private static final long MAX_FILE = 65536;
    private static final int READ_CAP = 8192;

    private static final class Handler implements Thread.UncaughtExceptionHandler {
        private final Context app;
        private final Thread.UncaughtExceptionHandler prev;

        Handler(Context context, Thread.UncaughtExceptionHandler uncaughtExceptionHandler) {
            this.app = context;
            this.prev = uncaughtExceptionHandler;
        }

        private static void appendThrowable(StringBuilder sb, Throwable th, int i, String str) {
            sb.append(str);
            sb.append(th.getClass().getName());
            sb.append(": ");
            sb.append(String.valueOf(th.getMessage()));
            sb.append('\n');
            StackTraceElement[] stackTrace = th.getStackTrace();
            for (int i2 = 0; i2 < stackTrace.length && i2 < i; i2++) {
                sb.append(str);
                sb.append("  at ");
                sb.append(stackTrace[i2].toString());
                sb.append('\n');
            }
        }

        private void passOn(Thread thread, Throwable th) {
            Thread.UncaughtExceptionHandler uncaughtExceptionHandler = this.prev;
            if (uncaughtExceptionHandler != null) {
                uncaughtExceptionHandler.uncaughtException(thread, th);
            } else {
                Process.killProcess(Process.myPid());
                System.exit(10);
            }
        }

        private void record(Thread thread, Throwable th) {
            try {
                File file = CrashLog.file(this.app);
                if (!file.exists() || file.length() <= CrashLog.MAX_FILE) {
                    StringBuilder sb = new StringBuilder(1600);
                    sb.append("=== ios-experience crash ");
                    sb.append(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.US).format(new Date()));
                    sb.append(" thread=");
                    sb.append(thread.getName());
                    sb.append(" ===\n");
                    appendThrowable(sb, th, 25, "");
                    Throwable cause = th.getCause();
                    int i = 0;
                    while (cause != null) {
                        int i2 = i + 1;
                        if (i >= 12) {
                            break;
                        }
                        sb.append("caused by:\n");
                        appendThrowable(sb, cause, 10, "  ");
                        cause = cause.getCause();
                        i = i2;
                    }
                    FileOutputStream fileOutputStream = new FileOutputStream(file, true);
                    fileOutputStream.write(sb.toString().getBytes("UTF-8"));
                    fileOutputStream.close();
                }
            } catch (Throwable unused) {
            }
        }

        @Override // java.lang.Thread.UncaughtExceptionHandler
        public void uncaughtException(Thread thread, Throwable th) {
            try {
                if (CrashLog.isOurs(th)) {
                    record(thread, th);
                }
            } catch (Throwable unused) {
            }
            passOn(thread, th);
        }
    }

    private CrashLog() {
    }

    public static File file(Context context) {
        File file = new File(context.getFilesDir(), "iosexp");
        try {
            file.mkdirs();
        } catch (Throwable unused) {
        }
        return new File(file, "crash.log");
    }

    public static synchronized void install(Context context) {
        try {
            Thread.UncaughtExceptionHandler defaultUncaughtExceptionHandler = Thread.getDefaultUncaughtExceptionHandler();
            if (defaultUncaughtExceptionHandler instanceof Handler) {
            } else {
                Thread.setDefaultUncaughtExceptionHandler(new Handler(context.getApplicationContext(), defaultUncaughtExceptionHandler));
            }
        } catch (Throwable thp1) {
            try {
                Log.w("crash log install", thp1);
            } catch (Throwable th2) {
                throw th2;
            }
        }
    }

    public static boolean isOurs(Throwable th) {
        return OwnFrames.contains(th, "com.itsrin.iosexp.");
    }

    public static synchronized void reportPending(Context context) {
        try {
            File file = file(context);
            if (file.exists() && file.length() > 0) {
                int iMin = (int) Math.min(file.length(), 8192L);
                byte[] bArr = new byte[iMin];
                FileInputStream fileInputStream = new FileInputStream(file);
                int i = 0;
                while (i < iMin) {
                    int i2 = fileInputStream.read(bArr, i, iMin - i);
                    if (i2 < 0) {
                        break;
                    } else {
                        i += i2;
                    }
                }
                fileInputStream.close();
                for (String strSubstring : new String(bArr, 0, i, "UTF-8").split("\n")) {
                    if (strSubstring.length() > 380) {
                        strSubstring = strSubstring.substring(0, LiquidPress.CHIP_ANIM_MS);
                    }
                    Log.w("a previous run crashed: " + strSubstring);
                }
                file.delete();
            }
        } catch (Throwable thp2) {
            try {
                Log.w("crash log read", thp2);
            } catch (Throwable th2) {
                throw th2;
            }
        }
    }
}
