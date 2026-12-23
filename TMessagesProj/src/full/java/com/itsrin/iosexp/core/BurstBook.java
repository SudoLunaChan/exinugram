package com.itsrin.iosexp.core;

import java.util.WeakHashMap;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public final class BurstBook<K> {
    private final WeakHashMap<K, long[]> map = new WeakHashMap<>();

    public synchronized long[] begin(K k, long j) {
        try {
            long[] jArr = this.map.get(k);
            if (jArr != null) {
                if (j > jArr[0]) {
                    jArr[0] = j;
                }
                return null;
            }
            long[] jArr2 = {j};
            this.map.put(k, jArr2);
            return jArr2;
        } catch (Throwable thp1) {
            throw thp1;
        }
    }

    public synchronized void clear() {
        try {
            this.map.clear();
        } catch (Throwable thp2) {
            throw thp2;
        }
    }

    public synchronized void finish(K k) {
        try {
            this.map.remove(k);
        } catch (Throwable thp3) {
            throw thp3;
        }
    }

    public synchronized boolean running(K k) {
        try {
        } catch (Throwable thp4) {
            throw thp4;
        }
        return this.map.containsKey(k);
    }
}
