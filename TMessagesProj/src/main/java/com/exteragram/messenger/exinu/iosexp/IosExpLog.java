package com.exteragram.messenger.exinu.iosexp;

import android.content.Context;

import org.telegram.messenger.ApplicationLoader;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Small debug log (app cache, last ~500 KB) used by View / Copy / Clear log in settings. */
public final class IosExpLog {
    private static final long MAX_BYTES = 500 * 1024L;
    private static final Object LOCK = new Object();
    private static File logFile;

    private IosExpLog() {
    }

    private static synchronized File file() {
        if (logFile != null) return logFile;
        try {
            Context ctx = ApplicationLoader.applicationContext;
            if (ctx == null) return null;
            File dir = new File(ctx.getCacheDir(), "iosexp");
            if (!dir.exists()) dir.mkdirs();
            logFile = new File(dir, "iosexp.log");
        } catch (Throwable ignored) {
        }
        return logFile;
    }

    public static void write(String tag, String message) {
        File f = file();
        if (f == null) return;
        String line = new SimpleDateFormat("MM-dd HH:mm:ss.SSS", Locale.US).format(new Date())
                + " [" + tag + "] " + message + "\n";
        synchronized (LOCK) {
            FileOutputStream out = null;
            try {
                if (f.length() + line.length() > MAX_BYTES) {
                    trimLocked(f);
                }
                out = new FileOutputStream(f, true);
                out.write(line.getBytes("UTF-8"));
            } catch (Throwable ignored) {
            } finally {
                if (out != null) try { out.close(); } catch (IOException ignored) { }
            }
        }
    }

    private static void trimLocked(File f) {
        try {
            byte[] all = readBytes(f);
            if (all.length <= MAX_BYTES / 2) return;
            int keep = (int) (MAX_BYTES / 2);
            int start = all.length - keep;
            while (start < all.length && (all[start] & 0xFF) != '\n') start++;
            File temp = new File(f.getParentFile(), f.getName() + ".tmp");
            FileOutputStream out = new FileOutputStream(temp, false);
            out.write(all, start, all.length - start);
            out.close();
            if (!temp.renameTo(f)) {
                f.delete();
                temp.renameTo(f);
            }
        } catch (Throwable ignored) {
        }
    }

    private static byte[] readBytes(File f) throws IOException {
        ByteArrayOutputStream bos = new ByteArrayOutputStream((int) Math.min(MAX_BYTES, f.length()));
        FileInputStream in = new FileInputStream(f);
        try {
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) bos.write(buf, 0, n);
        } finally {
            in.close();
        }
        return bos.toByteArray();
    }

    public static String read() {
        File f = file();
        if (f == null || !f.exists()) return "";
        synchronized (LOCK) {
            try {
                byte[] all = readBytes(f);
                int start = 0;
                if (all.length > MAX_BYTES) start = all.length - (int) MAX_BYTES;
                // drop a partial first line when trimmed
                if (start > 0) {
                    while (start < all.length && (all[start] & 0xFF) != '\n') start++;
                }
                return new String(all, start, all.length - start, "UTF-8");
            } catch (Throwable t) {
                return "";
            }
        }
    }

    public static void clear() {
        File f = file();
        if (f == null) return;
        synchronized (LOCK) {
            try {
                FileOutputStream out = new FileOutputStream(f, false);
                out.close();
            } catch (Throwable ignored) {
            }
        }
    }
}
