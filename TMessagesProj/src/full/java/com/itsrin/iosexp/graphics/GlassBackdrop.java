package com.itsrin.iosexp.graphics;

import android.graphics.Canvas;
import android.graphics.RecordingCanvas;
import android.graphics.RenderNode;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.widget.TextView;
import com.itsrin.iosexp.core.Log;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
final class GlassBackdrop {

    interface Painter {
        void draw(Canvas canvas);
    }

    static final class Watch implements ViewTreeObserver.OnGlobalLayoutListener {
        private int last;
        private final View self;
        private ViewTreeObserver vto;

        Watch(View view) {
            this.self = view;
        }

        void attach() {
            detach();
            try {
                ViewTreeObserver viewTreeObserver = this.self.getViewTreeObserver();
                this.vto = viewTreeObserver;
                if (viewTreeObserver != null && viewTreeObserver.isAlive()) {
                    this.vto.addOnGlobalLayoutListener(this);
                }
                this.last = 0;
            } catch (Throwable thp1) {
                Log.w("glass watch", thp1);
            }
        }

        void detach() {
            try {
                ViewTreeObserver viewTreeObserver = this.vto;
                if (viewTreeObserver != null && viewTreeObserver.isAlive()) {
                    this.vto.removeOnGlobalLayoutListener(this);
                }
            } catch (Throwable unused) {
            }
            this.vto = null;
        }

        @Override // android.view.ViewTreeObserver.OnGlobalLayoutListener
        public void onGlobalLayout() {
            try {
                int iSignature = GlassBackdrop.signature(this.self);
                if (iSignature != this.last) {
                    this.last = iSignature;
                    this.self.invalidate();
                }
            } catch (Throwable unused) {
            }
        }
    }

    private GlassBackdrop() {
    }

    private static int fingerprint(View view, int i, int i2) {
        int iMix = mix(mix(mix(mix(mix(mix(mix(mix(i, view.getLeft()), view.getTop()), view.getRight()), view.getBottom()), Float.floatToIntBits(view.getTranslationX())), Float.floatToIntBits(view.getTranslationY())), Float.floatToIntBits(view.getAlpha())), view.getVisibility());
        if (view instanceof TextView) {
            CharSequence text = ((TextView) view).getText();
            iMix = mix(iMix, text == null ? 0 : text.toString().hashCode());
        }
        if (i2 > 0 && (view instanceof ViewGroup)) {
            ViewGroup viewGroup = (ViewGroup) view;
            for (int i3 = 0; i3 < viewGroup.getChildCount(); i3++) {
                iMix = fingerprint(viewGroup.getChildAt(i3), iMix, i2 - 1);
            }
        }
        return iMix;
    }

    private static int mix(int i, int i2) {
        return (i * 31) + i2;
    }

    private static boolean onPath(View view, View view2) {
        if (view == view2) {
            return true;
        }
        if (!(view instanceof ViewGroup)) {
            return false;
        }
        for (ViewParent parent = view2.getParent(); parent instanceof View; parent = parent.getParent()) {
            if (parent == view) {
                return true;
            }
        }
        return false;
    }

    /* JADX WARN: Code duplicated, block: B:19:0x0066 A[Catch: all -> 0x00cf, TryCatch #2 {all -> 0x00cf, blocks: (B:8:0x000e, B:9:0x001d, B:11:0x0023, B:13:0x0029, B:15:0x002f, B:17:0x0035, B:19:0x0066, B:20:0x0074, B:22:0x0078, B:23:0x007b, B:25:0x0081, B:27:0x008b, B:30:0x0092, B:31:0x00b3, B:32:0x00b6, B:34:0x00bc), top: B:50:0x000e }] */
    /* JADX WARN: Code duplicated, block: B:22:0x0078 A[Catch: all -> 0x00cf, TryCatch #2 {all -> 0x00cf, blocks: (B:8:0x000e, B:9:0x001d, B:11:0x0023, B:13:0x0029, B:15:0x002f, B:17:0x0035, B:19:0x0066, B:20:0x0074, B:22:0x0078, B:23:0x007b, B:25:0x0081, B:27:0x008b, B:30:0x0092, B:31:0x00b3, B:32:0x00b6, B:34:0x00bc), top: B:50:0x000e }] */
    /* JADX WARN: Code duplicated, block: B:25:0x0081 A[Catch: all -> 0x00cf, TryCatch #2 {all -> 0x00cf, blocks: (B:8:0x000e, B:9:0x001d, B:11:0x0023, B:13:0x0029, B:15:0x002f, B:17:0x0035, B:19:0x0066, B:20:0x0074, B:22:0x0078, B:23:0x007b, B:25:0x0081, B:27:0x008b, B:30:0x0092, B:31:0x00b3, B:32:0x00b6, B:34:0x00bc), top: B:50:0x000e }] */
    /* JADX WARN: Code duplicated, block: B:34:0x00bc A[Catch: all -> 0x00cf, TRY_LEAVE, TryCatch #2 {all -> 0x00cf, blocks: (B:8:0x000e, B:9:0x001d, B:11:0x0023, B:13:0x0029, B:15:0x002f, B:17:0x0035, B:19:0x0066, B:20:0x0074, B:22:0x0078, B:23:0x007b, B:25:0x0081, B:27:0x008b, B:30:0x0092, B:31:0x00b3, B:32:0x00b6, B:34:0x00bc), top: B:50:0x000e }] */
    static boolean record(View view, RenderNode renderNode, float f, float f2, int i, int i2, Painter painter, Painter painter2) {
        View viewRowOf;
        Drawable background;
        ViewGroup viewGroup;
        int i3;
        View childAt;
        boolean z = false;
        if (i >= 2 && i2 >= 2) {
            try {
                RecordingCanvas recordingCanvasBeginRecording = renderNode.beginRecording(i, i2);
                if (painter != null) {
                    try {
                        int iSave = recordingCanvasBeginRecording.save();
                        recordingCanvasBeginRecording.translate(-f, -f2);
                        painter.draw(recordingCanvasBeginRecording);
                        recordingCanvasBeginRecording.restoreToCount(iSave);
                        viewRowOf = rowOf(view);
                        if (viewRowOf != null && viewRowOf.getWidth() > 0 && viewRowOf.getHeight() > 0 && view.isAttachedToWindow()) {
                            int[] iArr = new int[2];
                            int[] iArr2 = new int[2];
                            view.getLocationInWindow(iArr);
                            viewRowOf.getLocationInWindow(iArr2);
                            float f3 = iArr2[0] - iArr[0];
                            float f4 = iArr2[1] - iArr[1];
                            int iSave2 = recordingCanvasBeginRecording.save();
                            recordingCanvasBeginRecording.translate(f3 - f, f4 - f2);
                            recordingCanvasBeginRecording.clipRect(0, 0, viewRowOf.getWidth(), viewRowOf.getHeight());
                            background = viewRowOf.getBackground();
                            if (background != null) {
                                background.setBounds(0, 0, viewRowOf.getWidth(), viewRowOf.getHeight());
                                background.draw(recordingCanvasBeginRecording);
                            }
                            if (viewRowOf instanceof ViewGroup) {
                                viewGroup = (ViewGroup) viewRowOf;
                                for (i3 = 0; i3 < viewGroup.getChildCount(); i3++) {
                                    childAt = viewGroup.getChildAt(i3);
                                    if (childAt.getVisibility() == 0 && !onPath(childAt, view)) {
                                        int iSave3 = recordingCanvasBeginRecording.save();
                                        recordingCanvasBeginRecording.translate(childAt.getLeft() + childAt.getTranslationX(), childAt.getTop() + childAt.getTranslationY());
                                        childAt.draw(recordingCanvasBeginRecording);
                                        recordingCanvasBeginRecording.restoreToCount(iSave3);
                                    }
                                }
                            }
                            recordingCanvasBeginRecording.restoreToCount(iSave2);
                            z = true;
                        }
                        if (painter2 != null) {
                            int iSave4 = recordingCanvasBeginRecording.save();
                            recordingCanvasBeginRecording.translate(-f, -f2);
                            painter2.draw(recordingCanvasBeginRecording);
                            recordingCanvasBeginRecording.restoreToCount(iSave4);
                        }
                    } catch (Throwable thp2) {
                        try {
                            Log.w("glass row backdrop", thp2);
                        } catch (Throwable th2) {
                            renderNode.endRecording();
                            throw th2;
                        }
                    }
                } else {
                    viewRowOf = rowOf(view);
                    if (viewRowOf != null) {
                        int[] iArr3 = new int[2];
                        int[] iArr4 = new int[2];
                        view.getLocationInWindow(iArr3);
                        viewRowOf.getLocationInWindow(iArr4);
                        float f5 = iArr4[0] - iArr3[0];
                        float f6 = iArr4[1] - iArr3[1];
                        int iSave5 = recordingCanvasBeginRecording.save();
                        recordingCanvasBeginRecording.translate(f5 - f, f6 - f2);
                        recordingCanvasBeginRecording.clipRect(0, 0, viewRowOf.getWidth(), viewRowOf.getHeight());
                        background = viewRowOf.getBackground();
                        if (background != null) {
                            background.setBounds(0, 0, viewRowOf.getWidth(), viewRowOf.getHeight());
                            background.draw(recordingCanvasBeginRecording);
                        }
                        if (viewRowOf instanceof ViewGroup) {
                            viewGroup = (ViewGroup) viewRowOf;
                            i3 = 0;
                            while (i3 < viewGroup.getChildCount()) {
                                childAt = viewGroup.getChildAt(i3);
                                if (childAt.getVisibility() == 0) {
                                    int iSave6 = recordingCanvasBeginRecording.save();
                                    recordingCanvasBeginRecording.translate(childAt.getLeft() + childAt.getTranslationX(), childAt.getTop() + childAt.getTranslationY());
                                    childAt.draw(recordingCanvasBeginRecording);
                                    recordingCanvasBeginRecording.restoreToCount(iSave6);
                                }
                                i3++;
                            }
                        }
                        recordingCanvasBeginRecording.restoreToCount(iSave5);
                        z = true;
                    }
                    if (painter2 != null) {
                        int iSave7 = recordingCanvasBeginRecording.save();
                        recordingCanvasBeginRecording.translate(-f, -f2);
                        painter2.draw(recordingCanvasBeginRecording);
                        recordingCanvasBeginRecording.restoreToCount(iSave7);
                    }
                }
                renderNode.endRecording();
                return z;
            } catch (Throwable th3) {
                Log.w("glass record", th3);
            }
        }
        return false;
    }

    static View rowOf(View view) {
        Object parent = view.getParent();
        View view2 = parent instanceof View ? (View) parent : null;
        for (int i = 0; i < 3 && (parent instanceof View); i++) {
            View view3 = (View) parent;
            if (view3.getBackground() != null) {
                return view3;
            }
            parent = view3.getParent();
        }
        return view2;
    }

    static int signature(View view) {
        View viewRowOf = rowOf(view);
        if (viewRowOf == null) {
            return 0;
        }
        int iMix = mix(mix(17, viewRowOf.getWidth()), viewRowOf.getHeight());
        if (view.isAttachedToWindow() && viewRowOf.isAttachedToWindow()) {
            int[] iArr = new int[2];
            int[] iArr2 = new int[2];
            view.getLocationInWindow(iArr);
            viewRowOf.getLocationInWindow(iArr2);
            iMix = mix(mix(iMix, iArr2[0] - iArr[0]), iArr2[1] - iArr[1]);
        }
        if (viewRowOf instanceof ViewGroup) {
            ViewGroup viewGroup = (ViewGroup) viewRowOf;
            for (int i = 0; i < viewGroup.getChildCount(); i++) {
                View childAt = viewGroup.getChildAt(i);
                if (!onPath(childAt, view)) {
                    iMix = fingerprint(childAt, iMix, 3);
                }
            }
        }
        return iMix;
    }
}
