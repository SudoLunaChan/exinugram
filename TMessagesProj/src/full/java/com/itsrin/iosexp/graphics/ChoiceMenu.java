package com.itsrin.iosexp.graphics;

import android.R;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;
import com.itsrin.iosexp.core.Log;
import com.itsrin.iosexp.utils.Reflect;
import com.itsrin.iosexp.utils.Util;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public final class ChoiceMenu {
    private static PopupWindow open;

    private static final class Dot extends View {
        private final int accent;
        private final int bg;
        private boolean checked;
        private final Paint paint;
        private final int ring;

        Dot(Context context, int i, int i2, int i3) {
            super(context);
            this.paint = new Paint(1);
            this.accent = i;
            this.ring = i2;
            this.bg = i3;
        }

        @Override // android.view.View
        protected void onDraw(Canvas canvas) {
            float strokeWidth;
            float width = getWidth() / 2.0f;
            float height = getHeight() / 2.0f;
            float fMin = Math.min(width, height) - Util.dp(1.0d);
            if (fMin <= EdgeBlur.EDGE_EXTRA_DP) {
                return;
            }
            if (this.checked) {
                this.paint.setStyle(Paint.Style.FILL);
                this.paint.setColor(this.accent);
                canvas.drawCircle(width, height, fMin, this.paint);
                this.paint.setColor(this.bg);
                canvas.drawCircle(width, height, 0.6f * fMin, this.paint);
                this.paint.setColor(this.accent);
                strokeWidth = fMin * 0.38f;
            } else {
                this.paint.setStyle(Paint.Style.STROKE);
                this.paint.setStrokeWidth(Math.max(1.0f, Util.dp(1.5d)));
                this.paint.setColor(this.ring);
                strokeWidth = fMin - (this.paint.getStrokeWidth() / 2.0f);
            }
            canvas.drawCircle(width, height, strokeWidth, this.paint);
        }

        void setChecked(boolean z) {
            if (this.checked == z) {
                return;
            }
            this.checked = z;
            invalidate();
        }
    }

    public interface OnPick {
        void onPick(int i);
    }

    private static final class RadioList extends LinearLayout {
        private final int accent;
        private final int bg;
        private final Dot[] dots;
        private final int ink;
        private OnRow onRow;
        private final int ring;

        interface OnRow {
            void onRow(int i);
        }

        RadioList(Context context, String[] strArr, int i) {
            super(context);
            setOrientation(1);
            setMinimumWidth(Util.dp(280.0d));
            this.ring = Util.themeColor("key_dialogRadioBackground", Util.themeColor("key_radioBackground", -5000269));
            this.accent = Util.themeColor("key_dialogRadioBackgroundChecked", Util.themeColor("key_radioBackgroundChecked", -13129232));
            this.ink = Util.themeColor("key_dialogTextBlack", Util.themeColor("key_windowBackgroundWhiteBlackText", -16777216));
            this.bg = Util.themeColor("key_dialogBackground", Util.themeColor("key_windowBackgroundWhite", -14737633));
            this.dots = new Dot[strArr.length];
            int i2 = 0;
            while (i2 < strArr.length) {
                LinearLayout linearLayout = new LinearLayout(context);
                linearLayout.setOrientation(0);
                linearLayout.setGravity(16);
                linearLayout.setMinimumHeight(Util.dp(54.0d));
                int iDp = Util.dp(22.0d);
                linearLayout.setPadding(iDp, 0, iDp, 0);
                linearLayout.setBackground(pressed());
                Dot dot = new Dot(context, this.accent, this.ring, this.bg);
                dot.setChecked(i2 == i);
                this.dots[i2] = dot;
                linearLayout.addView(dot, new LinearLayout.LayoutParams(Util.dp(22.0d), Util.dp(22.0d)));
                TextView textView = new TextView(context);
                textView.setText(strArr[i2]);
                textView.setTextSize(17.0f);
                textView.setTextColor(this.ink);
                textView.setSingleLine(true);
                LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, -2, 1.0f);
                layoutParams.leftMargin = Util.dp(18.0d);
                linearLayout.addView(textView, layoutParams);
                final int pos = i2;
                linearLayout.setOnClickListener(new View.OnClickListener() { // from class: com.itsrin.iosexp.graphics.ChoiceMenu.RadioList.1
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view) {
                        RadioList.this.choose(pos);
                    }
                });
                addView(linearLayout);
                i2++;
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public void choose(int i) {
            int i2 = 0;
            while (true) {
                Dot[] dotArr = this.dots;
                if (i2 >= dotArr.length) {
                    break;
                }
                dotArr[i2].setChecked(i2 == i);
                i2++;
            }
            OnRow onRow = this.onRow;
            if (onRow != null) {
                onRow.onRow(i);
            }
        }

        private Drawable pressed() {
            GradientDrawable gradientDrawable = new GradientDrawable();
            gradientDrawable.setColor(529041544);
            StateListDrawable stateListDrawable = new StateListDrawable();
            stateListDrawable.addState(new int[]{R.attr.state_pressed}, gradientDrawable);
            stateListDrawable.addState(new int[0], new ColorDrawable(0));
            return stateListDrawable;
        }

        void onRow(OnRow onRow) {
            this.onRow = onRow;
        }
    }

    private static final class Tick extends View {
        private final Paint paint;
        private final Path path;

        Tick(Context context, int i) {
            super(context);
            Paint paint = new Paint(1);
            this.paint = paint;
            this.path = new Path();
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(Math.max(1.0f, Util.dp(2.0d)));
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
            paint.setColor(i);
        }

        @Override // android.view.View
        protected void onDraw(Canvas canvas) {
            float width = getWidth();
            float height = getHeight();
            this.path.reset();
            this.path.moveTo(0.18f * width, 0.52f * height);
            this.path.lineTo(0.42f * width, 0.76f * height);
            this.path.lineTo(width * 0.84f, height * 0.26f);
            canvas.drawPath(this.path, this.paint);
        }
    }

    private ChoiceMenu() {
    }

    private static String cancelText() {
        try {
            Class<?> cls = Reflect.cls("org.telegram.messenger.LocaleController");
            Object objCallStatic = cls == null ? null : Reflect.callStatic(cls, "getString", "Cancel");
            if ((objCallStatic instanceof String) && ((String) objCallStatic).length() > 0) {
                return (String) objCallStatic;
            }
        } catch (Throwable unused) {
        }
        return "Cancel";
    }

    private static void card(Context context, View view, String[] strArr, int i, final OnPick onPick) {
        int iThemeColor = Util.themeColor("key_dialogBackground", Util.themeColor("key_actionBarDefaultSubmenuBackground", -14737633));
        int iThemeColor2 = Util.themeColor("key_dialogTextBlack", -1);
        int iThemeColor3 = Util.themeColor("key_dialogTextBlue", Util.themeColor("key_windowBackgroundWhiteBlueText", iThemeColor2));
        LinearLayout linearLayout = new LinearLayout(context);
        linearLayout.setOrientation(1);
        int iDp = Util.dp(6.0d);
        linearLayout.setPadding(iDp, iDp, iDp, iDp);
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(iThemeColor);
        gradientDrawable.setCornerRadius(Util.dp(16.0d));
        linearLayout.setBackground(gradientDrawable);
        linearLayout.setMinimumWidth(Util.dp(220.0d));
        final PopupWindow popupWindow = new PopupWindow((View) linearLayout, -2, -2, true);
        int i2 = 0;
        while (i2 < strArr.length) {
            LinearLayout linearLayout2 = new LinearLayout(context);
            linearLayout2.setOrientation(0);
            linearLayout2.setGravity(16);
            linearLayout2.setMinimumHeight(Util.dp(48.0d));
            int iDp2 = Util.dp(14.0d);
            linearLayout2.setPadding(iDp2, 0, iDp2, 0);
            Tick tick = new Tick(context, iThemeColor3);
            linearLayout2.addView(tick, new LinearLayout.LayoutParams(Util.dp(18.0d), Util.dp(18.0d)));
            tick.setAlpha(i2 == i ? 1.0f : EdgeBlur.EDGE_EXTRA_DP);
            TextView textView = new TextView(context);
            textView.setText(strArr[i2]);
            textView.setTextSize(16.0f);
            textView.setTextColor(iThemeColor2);
            textView.setSingleLine(true);
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, -2, 1.0f);
            layoutParams.leftMargin = Util.dp(12.0d);
            linearLayout2.addView(textView, layoutParams);
            final int pos = i2;
            linearLayout2.setOnClickListener(new View.OnClickListener() { // from class: com.itsrin.iosexp.graphics.ChoiceMenu.3
                @Override // android.view.View.OnClickListener
                public void onClick(View view2) {
                    ChoiceMenu.dismiss();
                    onPick.onPick(pos);
                }
            });
            linearLayout.addView(linearLayout2);
            i2++;
        }
        popupWindow.setBackgroundDrawable(new ColorDrawable(0));
        popupWindow.setOutsideTouchable(true);
        popupWindow.setFocusable(true);
        popupWindow.setInputMethodMode(2);
        popupWindow.setElevation(Util.dp(8.0d));
        open = popupWindow;
        popupWindow.setOnDismissListener(new PopupWindow.OnDismissListener() { // from class: com.itsrin.iosexp.graphics.ChoiceMenu.4
            @Override // android.widget.PopupWindow.OnDismissListener
            public void onDismiss() {
                if (ChoiceMenu.open == popupWindow) {
                    PopupWindow unused = ChoiceMenu.open = null;
                }
            }
        });
        if (view != null) {
            popupWindow.showAsDropDown(view, Util.dp(8.0d), Util.dp(4.0d));
        } else {
            popupWindow.showAtLocation(linearLayout, 17, 0, 0);
        }
    }

    private static Object closeProxy(Object obj, final Dialog[] dialogArr) {
        try {
            Method method = Reflect.method(obj.getClass(), "setNegativeButton", 2);
            if (method == null) {
                return null;
            }
            Class<?> cls = method.getParameterTypes()[1];
            if (cls.isInterface()) {
                return Proxy.newProxyInstance(cls.getClassLoader(), new Class[]{cls}, new InvocationHandler() { // from class: com.itsrin.iosexp.graphics.ChoiceMenu.2
                    @Override // java.lang.reflect.InvocationHandler
                    public Object invoke(Object obj2, Method method2, Object[] objArr) {
                        Dialog dialog;
                        if ("onClick".equals(method2.getName()) && (dialog = dialogArr[0]) != null) {
                            try {
                                dialog.dismiss();
                            } catch (Throwable unused) {
                            }
                        }
                        Class<?> returnType = method2.getReturnType();
                        if (returnType == Boolean.TYPE) {
                            return Boolean.FALSE;
                        }
                        return returnType == Integer.TYPE ? 0 : null;
                    }
                });
            }
            return null;
        } catch (Throwable unused) {
            return null;
        }
    }

    private static boolean dialog(Context context, View view, String str, String[] strArr, int i, final OnPick onPick) {
        Class<?> cls = Reflect.cls("org.telegram.ui.ActionBar.AlertDialog$Builder");
        if (cls == null) {
            return false;
        }
        Context contextUiContext = uiContext(context, view);
        Object objNewObj = Reflect.newObj(cls, contextUiContext);
        if (objNewObj == null) {
            objNewObj = Reflect.newObj(cls, contextUiContext, null);
        }
        if (objNewObj == null) {
            return false;
        }
        RadioList radioList = new RadioList(contextUiContext, strArr, i);
        if (Reflect.has(objNewObj, "setView", 2)) {
            Reflect.call(objNewObj, "setView", radioList, -2);
        } else {
            if (!Reflect.has(objNewObj, "setView", 1)) {
                return false;
            }
            Reflect.call(objNewObj, "setView", radioList);
        }
        if (str != null && str.length() > 0 && Reflect.has(objNewObj, "setTitle", 1)) {
            Reflect.call(objNewObj, "setTitle", str);
        }
        Dialog[] dialogArr = new Dialog[1];
        if (Reflect.has(objNewObj, "setNegativeButton", 2)) {
            Reflect.call(objNewObj, "setNegativeButton", cancelText(), closeProxy(objNewObj, dialogArr));
        }
        Object objCall = Reflect.call(objNewObj, "show", new Object[0]);
        if (!(objCall instanceof Dialog)) {
            return false;
        }
        final Dialog dialog = (Dialog) objCall;
        dialogArr[0] = dialog;
        radioList.onRow(new RadioList.OnRow() { // from class: com.itsrin.iosexp.graphics.ChoiceMenu.1
            @Override // com.itsrin.iosexp.graphics.ChoiceMenu.RadioList.OnRow
            public void onRow(int i2) {
                try {
                    dialog.dismiss();
                } catch (Throwable unused) {
                }
                onPick.onPick(i2);
            }
        });
        return true;
    }

    public static void dismiss() {
        PopupWindow popupWindow = open;
        open = null;
        if (popupWindow == null) {
            return;
        }
        try {
            popupWindow.dismiss();
        } catch (Throwable unused) {
        }
    }

    public static void show(Context context, View view, String str, String[] strArr, int i, OnPick onPick) {
        if (strArr == null || strArr.length == 0 || onPick == null) {
            return;
        }
        dismiss();
        int iMax = Math.max(0, Math.min(strArr.length - 1, i));
        try {
            if (dialog(context, view, str, strArr, iMax, onPick)) {
                return;
            }
        } catch (Throwable thp1) {
            Log.w("choice menu: the client's dialog failed, showing the card", thp1);
        }
        try {
            card(context, view, strArr, iMax, onPick);
        } catch (Throwable th2) {
            Log.w("choice menu: no menu", th2);
        }
    }

    private static Context uiContext(Context context, View view) {
        View rootView;
        if (view == null) {
            rootView = null;
        } else {
            try {
                rootView = view.getRootView();
            } catch (Throwable unused) {
                return context;
            }
        }
        return (rootView == null || rootView.getContext() == null) ? context : rootView.getContext();
    }
}
