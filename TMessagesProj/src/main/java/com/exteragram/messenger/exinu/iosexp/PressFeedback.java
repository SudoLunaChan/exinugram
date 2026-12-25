package com.exteragram.messenger.exinu.iosexp;

import android.view.MotionEvent;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

/** Small scale/opacity press feedback for list rows and buttons. */
public final class PressFeedback {
    private PressFeedback() {
    }

    public static void attach(final View view) {
        if (view == null) return;
        view.setOnTouchListener((v, event) -> {
            if (!IosExpSettings.press() || !IosExpSettings.liquidGlass()) {
                return false;
            }
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    v.animate().cancel();
                    v.animate().scaleX(0.94f).scaleY(0.94f).alpha(0.86f).setDuration(90).start();
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    v.animate().cancel();
                    v.animate().scaleX(1f).scaleY(1f).alpha(1f).setDuration(150).start();
                    break;
            }
            return false;
        });
    }

    public static void attachList(RecyclerView list) {
        if (list == null) return;
        list.addOnItemTouchListener(new RecyclerView.OnItemTouchListener() {
            private View pressed;

            private void release() {
                if (pressed != null) {
                    pressed.animate().cancel();
                    pressed.animate().scaleX(1f).scaleY(1f).alpha(1f).setDuration(140).start();
                    pressed = null;
                }
            }

            @Override
            public boolean onInterceptTouchEvent(@NonNull RecyclerView rv, @NonNull MotionEvent e) {
                if (!IosExpSettings.press() || !IosExpSettings.liquidGlass()) {
                    release();
                    return false;
                }
                switch (e.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN: {
                        release();
                        View child = rv.findChildViewUnder(e.getX(), e.getY());
                        if (child != null) {
                            pressed = child;
                            child.animate().cancel();
                            child.animate().scaleX(0.975f).scaleY(0.975f).alpha(0.88f).setDuration(90).start();
                        }
                        break;
                    }
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                    case MotionEvent.ACTION_MOVE:
                        if (e.getActionMasked() != MotionEvent.ACTION_MOVE) {
                            release();
                        }
                        break;
                }
                return false;
            }

            @Override
            public void onTouchEvent(@NonNull RecyclerView rv, @NonNull MotionEvent e) {
            }

            @Override
            public void onRequestDisallowInterceptTouchEvent(boolean disallowIntercept) {
            }
        });
    }
}
