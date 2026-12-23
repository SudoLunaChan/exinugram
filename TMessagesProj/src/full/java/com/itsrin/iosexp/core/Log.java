package com.itsrin.iosexp.core;

import android.content.Context;
import android.os.Build;
import com.itsrin.iosexp.utils.Reflect;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.RandomAccessFile;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public final class Log {
    private static final long FILE_KEEP = 262144;
    private static final long FILE_MAX = 524288;
    private static final long MAX_AGE_MS = 86400000;
    private static final int REPORT_LINES = 60;
    public static final String TAG = "IOSExp";
    // ExInuGram: logging is disabled by default to avoid per-frame file/logcat overhead.
    public static volatile boolean ENABLED = false;
    private static final int TRACE_FRAMES = 12;
    private static File file;
    private static int head;
    private static int size;
    private static boolean started;
    private static final int RING = 4000;
    private static final String[] LINES = new String[RING];

    private Log() {
    }

    private static void append(String str) {
        File file2 = file();
        if (file2 == null) {
            return;
        }
        try {
            if (file2.exists() && file2.length() > FILE_MAX) {
                rotate(file2);
            }
            FileOutputStream fileOutputStream = new FileOutputStream(file2, true);
            try {
                fileOutputStream.write(str.getBytes("UTF-8"));
                fileOutputStream.close();
            } catch (Throwable thp1) {
                fileOutputStream.close();
                throw thp1;
            }
        } catch (Throwable unused) {
        }
    }

    public static synchronized void clear() {
        try {
            head = 0;
            size = 0;
            try {
                File file2 = file();
                if (file2 != null && file2.exists()) {
                    FileOutputStream fileOutputStream = new FileOutputStream(file2, false);
                    try {
                        fileOutputStream.write(new byte[0]);
                        fileOutputStream.close();
                    } catch (Throwable thp2) {
                        fileOutputStream.close();
                        throw thp2;
                    }
                }
            } catch (Throwable unused) {
            }
            started = false;
            start();
        } catch (Throwable th2) {
            throw th2;
        }
    }

    private static String clientVersion() {
        try {
            Class<?> cls = Reflect.cls("org.telegram.messenger.BuildVars");
            Object obj = cls == null ? null : Reflect.getStatic(cls, "BUILD_VERSION_STRING");
            return (!(obj instanceof String) || ((String) obj).length() <= 0) ? "?" : (String) obj;
        } catch (Throwable unused) {
            return "?";
        }
    }

    public static void crash(String str, Throwable th) {
        line("CRASH", "crash", str, th);
    }

    public static void d(String str) {
        line("DEBUG", "note", str, null);
    }

    public static void e(String str, String str2) {
        line("ERROR", str, str2, null);
    }

    public static void e(String str, String str2, Throwable th) {
        line("ERROR", str, str2, th);
    }

    private static synchronized File file() {
        try {
            File file2 = file;
            if (file2 != null) {
                return file2;
            }
            try {
                Class<?> cls = Reflect.cls("org.telegram.messenger.ApplicationLoader");
                Object obj = cls == null ? null : Reflect.getStatic(cls, "applicationContext");
                if (!(obj instanceof Context)) {
                    return null;
                }
                File file3 = new File(((Context) obj).getFilesDir(), "iosexp");
                if (!file3.exists()) {
                    file3.mkdirs();
                }
                File file4 = new File(file3, "log.txt");
                file = file4;
                return file4;
            } catch (Throwable unused) {
                return null;
            }
        } catch (Throwable thp3) {
            throw thp3;
        }
    }

    public static void i(String str) {
        line("INFO", "note", str, null);
    }

    private static void line(String str, String str2, String str3, Throwable th) {
        if (!ENABLED && !"CRASH".equals(str)) {
            return;
        }
        try {
            start();
            StringBuilder sb = new StringBuilder(160);
            sb.append(stamp());
            sb.append(" [");
            sb.append(str);
            sb.append("] ");
            sb.append(str2);
            sb.append(": ");
            sb.append(String.valueOf(str3));
            if (th != null) {
                sb.append(" :: ");
                sb.append(th);
            }
            sb.append('\n');
            if (th != null) {
                StackTraceElement[] stackTrace = th.getStackTrace();
                for (int i = 0; i < stackTrace.length && i < 12; i++) {
                    sb.append("    at ");
                    sb.append(stackTrace[i]);
                    sb.append('\n');
                }
                Throwable cause = th.getCause();
                if (cause != null && cause != th) {
                    sb.append("    caused by ");
                    sb.append(cause);
                    sb.append('\n');
                }
            }
            String string = sb.toString();
            synchronized (Log.class) {
                try {
                    LINES[(head + size) % RING] = string.replace("\n", "\n    ").trim();
                    int i2 = size;
                    if (i2 < RING) {
                        size = i2 + 1;
                    } else {
                        head = (head + 1) % RING;
                    }
                } catch (Throwable th2) {
                    throw th2;
                }
            }
            if (!"DEBUG".equals(str)) {
                append(string);
            }
            toLogcat(str, str2, str3, th);
        } catch (Throwable unused) {
        }
    }

    public static void once(String str) {
        line("DEBUG", "note", str, null);
    }

    public static String path() {
        try {
            File file2 = file();
            if (file2 == null) {
                return null;
            }
            return file2.getAbsolutePath();
        } catch (Throwable unused) {
            return null;
        }
    }

    public static synchronized String report() {
        StringBuilder sb;
        try {
            String strText = text();
            StringBuilder sb2 = new StringBuilder(220);
            ArrayList arrayList = new ArrayList();
            boolean z = false;
            for (String str : strText.split("\n")) {
                if (str.startsWith("====")) {
                    sb2.append(str);
                    sb2.append('\n');
                    z = true;
                } else if (!str.contains(" [DEBUG] ") && !str.trim().isEmpty()) {
                    arrayList.add(str);
                }
            }
            if (!z) {
                sb2.append(sessionLine());
                sb2.append('\n');
            }
            int iMax = Math.max(0, arrayList.size() - 60);
            sb = new StringBuilder(sb2);
            if (iMax > 0) {
                sb.append("... ");
                sb.append(iMax);
                sb.append(" older lines not shown\n");
            }
            if (arrayList.isEmpty()) {
                sb.append("no warnings or errors in this session\n");
            }
            while (iMax < arrayList.size()) {
                sb.append((String) arrayList.get(iMax));
                sb.append('\n');
                iMax++;
            }
        } catch (Throwable thp4) {
            throw thp4;
        }
        return sb.toString();
    }

    private static void rotate(File file2) {
        try {
            long length = file2.length();
            long jMin = Math.min(FILE_KEEP, length);
            byte[] bArr = new byte[(int) jMin];
            RandomAccessFile randomAccessFile = new RandomAccessFile(file2, "r");
            try {
                randomAccessFile.seek(length - jMin);
                randomAccessFile.readFully(bArr);
                randomAccessFile.close();
                FileOutputStream fileOutputStream = new FileOutputStream(file2, false);
                try {
                    fileOutputStream.write(("[log rotated, the last " + (jMin / 1024) + " KB are kept]\n").getBytes("UTF-8"));
                    fileOutputStream.write(bArr);
                    fileOutputStream.close();
                } catch (Throwable thp5) {
                    fileOutputStream.close();
                    throw thp5;
                }
            } catch (Throwable th2) {
                randomAccessFile.close();
                throw th2;
            }
        } catch (Throwable unused) {
        }
    }

    public static String sessionLine() {
        StringBuilder sb = new StringBuilder(180);
        sb.append("==== iOS Experience 2.0.0 | client ");
        sb.append(clientVersion());
        sb.append(" | Android ");
        sb.append(Build.VERSION.RELEASE);
        sb.append(" (");
        sb.append(Build.VERSION.SDK_INT);
        sb.append(") | ");
        sb.append(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date()));
        sb.append(" ====");
        return sb.toString();
    }

    private static String stamp() {
        return new SimpleDateFormat("HH:mm:ss", Locale.US).format(new Date());
    }

    private static void start() {
        if (started) {
            return;
        }
        started = true;
        try {
            File file2 = file();
            if (file2 == null) {
                return;
            }
            if (file2.exists() && System.currentTimeMillis() - file2.lastModified() > MAX_AGE_MS) {
                file2.delete();
            }
            append(sessionLine() + "\n");
        } catch (Throwable unused) {
        }
    }

    private static String tag(String str) {
        if ("Panel".equals(str)) {
            return "itsRin-iOSExp";
        }
        if ("Profile".equals(str)) {
            return "ItsRinProfile";
        }
        if ("Fade".equals(str)) {
            return "TopFade";
        }
        return "Py".equals(str) ? "iOSExperience" : TAG;
    }

    public static synchronized String text() {
        try {
            File file2 = file();
            if (file2 != null && file2.exists() && file2.length() > 0) {
                FileInputStream fileInputStream = new FileInputStream(file2);
                try {
                    int iMin = (int) Math.min(file2.length(), 786432L);
                    byte[] bArr = new byte[iMin];
                    int i = 0;
                    while (i < iMin) {
                        int i2 = fileInputStream.read(bArr, i, iMin - i);
                        if (i2 <= 0) {
                            break;
                        }
                        i += i2;
                    }
                    String str = new String(bArr, 0, i, "UTF-8");
                    fileInputStream.close();
                    return str;
                } catch (Throwable thp6) {
                    fileInputStream.close();
                    throw thp6;
                }
            }
        } catch (Throwable unused) {
        }
        try {
            StringBuilder sb = new StringBuilder(4096);
            for (int i3 = 0; i3 < size; i3++) {
                sb.append(LINES[(head + i3) % RING]);
                sb.append('\n');
            }
            return sb.toString();
        } catch (Throwable th2) {
            throw th2;
        }
    }

    private static void toLogcat(String str, String str2, String str3, Throwable th) {
        try {
            String strTag = tag(str2);
            String strValueOf = String.valueOf(str3);
            if ("WARN".equals(str)) {
                if (th != null) {
                    android.util.Log.w(strTag, strValueOf, th);
                } else {
                    android.util.Log.w(strTag, strValueOf);
                }
            } else if ("ERROR".equals(str) || "CRASH".equals(str)) {
                if (th != null) {
                    android.util.Log.e(strTag, strValueOf, th);
                } else {
                    android.util.Log.e(strTag, strValueOf);
                }
            } else if ("INFO".equals(str)) {
                android.util.Log.i(strTag, strValueOf);
            } else {
                android.util.Log.d(strTag, strValueOf);
            }
        } catch (Throwable unused) {
        }
    }

    public static void w(String str) {
        line("WARN", "note", str, null);
    }

    public static void w(String str, String str2) {
        line("WARN", str, str2, null);
    }

    public static void w(String str, String str2, Throwable th) {
        line("WARN", str, str2, th);
    }

    public static void w(String str, Throwable th) {
        line("WARN", "note", str, th);
    }
}
