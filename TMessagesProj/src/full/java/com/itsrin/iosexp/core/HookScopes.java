package com.itsrin.iosexp.core;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public final class HookScopes<T> {
    private final ArrayList<T> active = new ArrayList<>();
    private final IdentityHashMap<T, Boolean> claimed = new IdentityHashMap<>();
    private final ThreadLocal<Scope<T>> current = new ThreadLocal<>();

    public interface Remover<T> {
        void remove(T t);
    }

    public static final class Result {
        public final int failed;
        public final int removed;
        public final Status status;

        Result(int i, int i2) {
            this.removed = i;
            this.failed = i2;
            this.status = i + i2 == 0 ? Status.NONE : i2 == 0 ? Status.COMPLETE : i == 0 ? Status.FAILED : Status.PARTIAL;
        }

        public boolean complete() {
            return this.failed == 0;
        }

        public String toString() {
            return this.status + " (removed " + this.removed + ", kept " + this.failed + ")";
        }
    }

    public static final class Scope<T> {
        final ArrayList<T> items = new ArrayList<>();
        final Scope<T> parent;

        Scope(Scope<T> scope) {
            this.parent = scope;
        }
    }

    public enum Status {
        NONE,
        COMPLETE,
        PARTIAL,
        FAILED
    }

    private static <T> boolean containsIdentity(List<T> list, T t) {
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i) == t) {
                return true;
            }
        }
        return false;
    }

    private Result removeEach(List<T> list, Remover<T> remover) {
        boolean z;
        int i = 0;
        int i2 = 0;
        for (T t : list) {
            synchronized (this) {
                try {
                    if (!this.claimed.containsKey(t) && containsIdentity(this.active, t)) {
                        this.claimed.put(t, Boolean.TRUE);
                        try {
                            remover.remove(t);
                            z = true;
                        } catch (Throwable unused) {
                            z = false;
                        }
                        synchronized (this) {
                            try {
                                this.claimed.remove(t);
                                if (z) {
                                    removeIdentity(this.active, t);
                                }
                            } catch (Throwable thp1) {
                                throw thp1;
                            }
                        }
                        if (z) {
                            i++;
                        } else {
                            i2++;
                        }
                    }
                } catch (Throwable th2) {
                    throw th2;
                }
            }
        }
        return new Result(i, i2);
    }

    private static <T> boolean removeIdentity(List<T> list, T t) {
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i) == t) {
                list.remove(i);
                return true;
            }
        }
        return false;
    }

    public synchronized void add(T t) {
        try {
            this.active.add(t);
            Scope<T> scope = this.current.get();
            if (scope != null) {
                scope.items.add(t);
            }
        } catch (Throwable thp2) {
            throw thp2;
        }
    }

    public Scope<T> begin() {
        Scope<T> scope = new Scope<>(this.current.get());
        this.current.set(scope);
        return scope;
    }

    public void end(Scope<T> scope) {
        this.current.set(scope.parent);
    }

    public Result removeAll(Remover<T> remover) {
        return removeEach(snapshot(), remover);
    }

    public Result rollback(Scope<T> scope, Remover<T> remover) {
        ArrayList arrayList;
        synchronized (this) {
            try {
                arrayList = new ArrayList(scope.items);
                scope.items.clear();
            } catch (Throwable thp3) {
                throw thp3;
            }
        }
        ArrayList arrayList2 = new ArrayList(arrayList.size());
        for (int size = arrayList.size() - 1; size >= 0; size--) {
            arrayList2.add(arrayList.get(size));
        }
        return removeEach(arrayList2, remover);
    }

    public synchronized int size() {
        try {
        } catch (Throwable thp4) {
            throw thp4;
        }
        return this.active.size();
    }

    public synchronized List<T> snapshot() {
        try {
        } catch (Throwable thp5) {
            throw thp5;
        }
        return new ArrayList(this.active);
    }

    public synchronized boolean untrack(T t) {
        try {
            Scope<T> scope = this.current.get();
            if (scope != null) {
                removeIdentity(scope.items, t);
            }
        } catch (Throwable thp6) {
            throw thp6;
        }
        return removeIdentity(this.active, t);
    }
}
