package com.itsrin.iosexp.core;

import de.robv.android.xposed.XC_MethodHook;
import java.util.ArrayList;
import java.util.Iterator;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public final class TrackedList extends ArrayList<Object> {
    @Override // java.util.ArrayList, java.util.AbstractList, java.util.AbstractCollection, java.util.Collection, java.util.List
    public boolean add(Object obj) {
        boolean zAdd = super.add(obj);
        if (obj instanceof XC_MethodHook.Unhook) {
            Hooks.track((XC_MethodHook.Unhook) obj);
        }
        return zAdd;
    }

    @Override // java.util.ArrayList, java.util.AbstractList, java.util.AbstractCollection, java.util.Collection, java.util.List
    public void clear() {
        Iterator<Object> it = iterator();
        while (it.hasNext()) {
            Hooks.untrack(it.next());
        }
        super.clear();
    }
}
