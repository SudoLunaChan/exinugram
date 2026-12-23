package com.itsrin.iosexp.ui;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.text.TextUtils;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.LinearInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import com.itsrin.iosexp.core.Log;
import com.itsrin.iosexp.graphics.EdgeBlur;
import java.util.ArrayList;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.MediaDataController;
import org.telegram.messenger.UserConfig;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.BackupImageView;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public final class FrontPage {
    private static final int CARD_HEIGHT_DP = 104;
    private static final int CARD_RADIUS_DP = 16;
    private static final int GRADIENT_RADIAL = 1;
    private static final int HERO_BOX_DP = 126;
    private static final int HOLD_COPY_MS = 700;
    private static final int ICON_DP = 112;
    private static final int ICON_TINT = -6317111;
    private static final int TILE_RADIUS_DP = 12;
    private static final int WIDE_HEIGHT_DP = 64;
    private static volatile String lastError;

    private FrontPage() {
    }

    private static RippleDrawable background(Context context) {
        int iDp = AndroidUtilities.dp(16.0f);
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(Theme.getColor(Theme.key_windowBackgroundWhite));
        float f = iDp;
        gradientDrawable.setCornerRadius(f);
        GradientDrawable gradientDrawable2 = new GradientDrawable();
        gradientDrawable2.setColor(-1);
        gradientDrawable2.setCornerRadius(f);
        return new RippleDrawable(ColorStateList.valueOf(Theme.getColor(Theme.key_listSelector)), gradientDrawable, gradientDrawable2);
    }

    private static View card(Context context, String str, String str2, String str3, View.OnClickListener onClickListener, boolean z) {
        LinearLayout linearLayout = new LinearLayout(context);
        linearLayout.setOrientation(!z ? 1 : 0);
        linearLayout.setGravity(z ? CARD_RADIUS_DP : 48);
        int iDp = AndroidUtilities.dp(z ? 16.0f : 14.0f);
        float f = EdgeBlur.EDGE_EXTRA_DP;
        int iDp2 = AndroidUtilities.dp(z ? 0.0f : 14.0f);
        int iDp3 = AndroidUtilities.dp(16.0f);
        if (!z) {
            f = 14.0f;
        }
        linearLayout.setPadding(iDp, iDp2, iDp3, AndroidUtilities.dp(f));
        linearLayout.setMinimumHeight(AndroidUtilities.dp(z ? 64.0f : 104.0f));
        linearLayout.setBackground(background(context));
        linearLayout.setClickable(true);
        linearLayout.setTag(str3);
        linearLayout.setOnClickListener(onClickListener);
        FrameLayout frameLayout = new FrameLayout(context);
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setCornerRadius(AndroidUtilities.dp(12.0f));
        gradientDrawable.setColor(Theme.getColor(Theme.key_windowBackgroundGray));
        frameLayout.setBackground(gradientDrawable);
        ImageView imageView = new ImageView(context);
        int identifier = context.getResources().getIdentifier(str2, "drawable", context.getPackageName());
        if (identifier != 0) {
            imageView.setImageResource(identifier);
            imageView.setColorFilter(ICON_TINT);
        }
        frameLayout.addView(imageView, frame(22, 22, 17, 0, 0));
        linearLayout.addView(frameLayout, new LinearLayout.LayoutParams(AndroidUtilities.dp(40.0f), AndroidUtilities.dp(40.0f)));
        TextView textView = new TextView(context);
        textView.setText(str);
        textView.setTextSize(1, 15.0f);
        textView.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        textView.setMaxLines(2);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, -2);
        if (z) {
            layoutParams.leftMargin = AndroidUtilities.dp(14.0f);
        } else {
            layoutParams.topMargin = AndroidUtilities.dp(12.0f);
        }
        linearLayout.addView(textView, layoutParams);
        return linearLayout;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static boolean copyToClipboard(Context context, String str) {
        if (context != null && str != null && str.length() != 0) {
            try {
                Object systemService = context.getSystemService("clipboard");
                if (systemService instanceof ClipboardManager) {
                    ((ClipboardManager) systemService).setPrimaryClip(ClipData.newPlainText("iOS Experience log", str));
                    return true;
                }
                Log.w("copy log", "no ClipboardManager behind the view context");
                try {
                    AndroidUtilities.addToClipboard(str);
                    return true;
                } catch (Throwable thp1) {
                    Log.w("copy log", "AndroidUtilities.addToClipboard failed", thp1);
                }
            } catch (Throwable th2) {
                Log.w("copy log", "setPrimaryClip failed", th2);
            }
        }
        return false;
    }

    public static View create(Context context, String str, View.OnClickListener onClickListener) {
        Throwable th = null;
        char c;
        LinearLayout linearLayout;
        if (context == null || str == null || onClickListener == null) {
            lastError = "arguments: context, spec or listener is null";
            return null;
        }
        String[] strArrSplit = str.split("\u001f", -1);
        if (strArrSplit.length < 9) {
            lastError = "spec: " + strArrSplit.length + " fields, 9 are the minimum";
            return null;
        }
        String str2 = "start";
        try {
            LinearLayout linearLayout2 = new LinearLayout(context);
            linearLayout2.setOrientation(1);
            linearLayout2.setPadding(AndroidUtilities.dp(16.0f), AndroidUtilities.dp(10.0f), AndroidUtilities.dp(16.0f), AndroidUtilities.dp(6.0f));
            try {
                linearLayout2.addView(hero(context, strArrSplit[0], strArrSplit[1], strArrSplit[2], number(strArrSplit[3]), strArrSplit[4], strArrSplit[5]), linear(-1, -2, EdgeBlur.EDGE_EXTRA_DP, 0, 0, 0, CARD_RADIUS_DP));
                int i = 6;
                int i2 = 0;
                LinearLayout linearLayout3 = null;
                while (true) {
                    int i3 = i + 2;
                    try {
                        if (i3 >= strArrSplit.length) {
                            break;
                        }
                        int i4 = i2;
                        View viewCard = card(context, strArrSplit[i + 1], strArrSplit[i3], strArrSplit[i], onClickListener, i2 >= 4);
                        if (i4 < 4) {
                            if (i4 % 2 == 0) {
                                linearLayout = new LinearLayout(context);
                                linearLayout.setOrientation(0);
                                linearLayout2.addView(linearLayout, linear(-1, -2, EdgeBlur.EDGE_EXTRA_DP, 0, i4 == 0 ? 0 : 10, 0, 0));
                            } else {
                                linearLayout = linearLayout3;
                            }
                            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, -1, 1.0f);
                            if (i4 % 2 == 1) {
                                c = 0;
                                layoutParams.leftMargin = AndroidUtilities.dp(10.0f);
                            } else {
                                c = 0;
                            }
                            linearLayout.addView(viewCard, layoutParams);
                            linearLayout3 = linearLayout;
                        } else {
                            c = 0;
                            linearLayout2.addView(viewCard, linear(-1, -2, EdgeBlur.EDGE_EXTRA_DP, 0, 10, 0, 0));
                        }
                        i2 = i4 + 1;
                        i += 3;
                    } catch (Throwable thp2) {
                        thp2 = thp2;
                    }
                    str2 = "cards";
                    lastError = str2 + ": " + th;
                    return null;
                }
                if (i2 != 0) {
                    lastError = null;
                    return linearLayout2;
                }
                try {
                    lastError = "cards: none placed";
                    return null;
                } catch (Throwable th2) {
                    th = th2;
                }
                str2 = "cards";
            } catch (Throwable th3) {
                th = th3;
                str2 = "hero";
            }
        } catch (Throwable th4) {
            th = th4;
        }
        lastError = str2 + ": " + th;
        return null;
    }

    private static FrameLayout.LayoutParams frame(int i, int i2, int i3, int i4, int i5) {
        FrameLayout.LayoutParams layoutParams = new FrameLayout.LayoutParams(AndroidUtilities.dp(i), AndroidUtilities.dp(i2), i3);
        layoutParams.setMargins(AndroidUtilities.dp(i4), AndroidUtilities.dp(i5), 0, 0);
        return layoutParams;
    }

    private static GradientDrawable glow(int i) {
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setShape(1);
        gradientDrawable.setGradientType(1);
        gradientDrawable.setGradientRadius(AndroidUtilities.dp(63.0f));
        gradientDrawable.setGradientCenter(0.5f, 0.5f);
        int i2 = i & 16777215;
        gradientDrawable.setColors(new int[]{520093696 | i2, i2 & 16777215});
        return gradientDrawable;
    }

    private static View hero(Context context, String str, String str2, String str3, int i, String str4, String str5) {
        LinearLayout linearLayout = new LinearLayout(context);
        linearLayout.setOrientation(1);
        linearLayout.setGravity(1);
        FrameLayout frameLayout = new FrameLayout(context);
        linearLayout.addView(frameLayout, linear(-1, HERO_BOX_DP, EdgeBlur.EDGE_EXTRA_DP, 0, 0, 0, 0));
        View view = new View(context);
        view.setBackground(glow(Theme.getColor(Theme.key_windowBackgroundWhiteBlueHeader)));
        frameLayout.addView(view, frame(HERO_BOX_DP, HERO_BOX_DP, 49, 0, 0));
        try {
            BackupImageView backupImageView = new BackupImageView(context);
            frameLayout.addView((View) backupImageView, (ViewGroup.LayoutParams) frame(ICON_DP, ICON_DP, 49, 0, 12));
            holdToCopy(backupImageView, str4, str5);
            MediaDataController.getInstance(UserConfig.selectedAccount).setPlaceholderImageByIndex(backupImageView, str3, i, "240_240");
        } catch (Throwable unused) {
        }
        if (str2 != null && str2.length() > 0) {
            TextView textView = new TextView(context);
            textView.setText(str2);
            textView.setTextSize(1, 13.0f);
            textView.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText));
            textView.setGravity(17);
            textView.setSingleLine(true);
            linearLayout.addView(textView, linear(-1, -2, EdgeBlur.EDGE_EXTRA_DP, 0, 3, 0, 0));
        }
        TextView textView2 = new TextView(context);
        textView2.setText(str);
        textView2.setTextSize(1, 22.0f);
        textView2.setTypeface(Typeface.create("sans-serif-medium", 0));
        textView2.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        textView2.setGravity(17);
        textView2.setSingleLine(false);
        textView2.setMaxLines(2);
        linearLayout.addView(textView2, linear(-1, -2, EdgeBlur.EDGE_EXTRA_DP, 0, 0, 0, 0));
        return linearLayout;
    }

    private static void holdToCopy(final View view, final String str, final String str2) {
        final Runnable runnable = new Runnable() { // from class: com.itsrin.iosexp.ui.FrontPage.1
            @Override // java.lang.Runnable
            public void run() {
                String strReport;
                try {
                    strReport = Log.report();
                } catch (Throwable thp3) {
                    Log.w("copy log", "report failed", thp3);
                    strReport = null;
                }
                if (strReport == null || strReport.trim().isEmpty()) {
                    strReport = Log.sessionLine() + "\n";
                }
                int length = strReport.length();
                boolean zCopyToClipboard = FrontPage.copyToClipboard(view.getContext(), strReport);
                StringBuilder sb = new StringBuilder("copy log: clipboard ");
                sb.append(zCopyToClipboard ? "set, " : "failed, ");
                sb.append(length);
                sb.append(" chars");
                Log.i(sb.toString());
                try {
                    Toast.makeText(view.getContext(), zCopyToClipboard ? str : str2, 0).show();
                } catch (Throwable unused) {
                }
            }
        };
        view.setOnTouchListener(new View.OnTouchListener() { // from class: com.itsrin.iosexp.ui.FrontPage.2
            @Override // android.view.View.OnTouchListener
            public boolean onTouch(View view2, MotionEvent motionEvent) {
                int actionMasked = motionEvent.getActionMasked();
                if (actionMasked == 0) {
                    view2.animate().scaleX(0.93f).scaleY(0.93f).setDuration(700L).setInterpolator(new LinearInterpolator()).start();
                    view2.postDelayed(runnable, 700L);
                    return true;
                }
                if (actionMasked != 1 && actionMasked != 3) {
                    return true;
                }
                view2.removeCallbacks(runnable);
                view2.animate().scaleX(1.0f).scaleY(1.0f).setDuration(160L).start();
                return true;
            }
        });
    }

    public static String lastError() {
        return lastError;
    }

    private static LinearLayout.LayoutParams linear(int i, int i2, float f, int i3, int i4, int i5, int i6) {
        if (i2 >= 0) {
            i2 = AndroidUtilities.dp(i2);
        }
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(i, i2, f);
        layoutParams.setMargins(AndroidUtilities.dp(i3), AndroidUtilities.dp(i4), AndroidUtilities.dp(i5), AndroidUtilities.dp(i6));
        return layoutParams;
    }

    private static View linkCard(Context context, String[] strArr, View.OnClickListener onClickListener) {
        LinearLayout linearLayout = new LinearLayout(context);
        linearLayout.setOrientation(0);
        linearLayout.setGravity(CARD_RADIUS_DP);
        linearLayout.setMinimumHeight(AndroidUtilities.dp(64.0f));
        linearLayout.setPadding(AndroidUtilities.dp(16.0f), AndroidUtilities.dp(10.0f), AndroidUtilities.dp(16.0f), AndroidUtilities.dp(10.0f));
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(Theme.getColor(Theme.key_windowBackgroundWhite));
        gradientDrawable.setCornerRadius(AndroidUtilities.dp(16.0f));
        linearLayout.setBackground(gradientDrawable);
        linearLayout.setClickable(true);
        linearLayout.setTag(strArr[0]);
        linearLayout.setOnClickListener(onClickListener);
        if (strArr.length > 3 && strArr[3].length() > 0) {
            ImageView imageView = new ImageView(context);
            String[] strArrSplit = strArr[3].split("\\|");
            int identifier = 0;
            for (int i = 0; i < strArrSplit.length && identifier == 0; i++) {
                identifier = context.getResources().getIdentifier(strArrSplit[i].trim(), "drawable", context.getPackageName());
            }
            if (identifier != 0) {
                imageView.setImageResource(identifier);
                imageView.setColorFilter(ICON_TINT);
            }
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(AndroidUtilities.dp(24.0f), AndroidUtilities.dp(24.0f));
            layoutParams.rightMargin = AndroidUtilities.dp(12.0f);
            linearLayout.addView(imageView, layoutParams);
        }
        LinearLayout linearLayout2 = new LinearLayout(context);
        linearLayout2.setOrientation(1);
        TextView textView = new TextView(context);
        textView.setText(strArr[1]);
        textView.setTextSize(1, 16.0f);
        textView.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        textView.setMaxLines(1);
        textView.setEllipsize(TextUtils.TruncateAt.END);
        linearLayout2.addView(textView, new LinearLayout.LayoutParams(-1, -2));
        if (strArr.length > 2 && strArr[2].length() > 0) {
            TextView textView2 = new TextView(context);
            textView2.setText(strArr[2]);
            textView2.setTextSize(1, 13.0f);
            textView2.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText));
            textView2.setMaxLines(1);
            textView2.setEllipsize(TextUtils.TruncateAt.END);
            linearLayout2.addView(textView2, new LinearLayout.LayoutParams(-1, -2));
        }
        linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(0, -2, 1.0f));
        return linearLayout;
    }

    public static View links(Context context, String str, View.OnClickListener onClickListener) {
        String str2;
        if (context == null || str == null || onClickListener == null) {
            str2 = "links arguments: context, spec or listener is null";
        } else {
            try {
                String[] strArrSplit = str.split("\u001f", -1);
                if (strArrSplit.length < 2) {
                    lastError = "links: no rows";
                    return null;
                }
                LinearLayout linearLayout = new LinearLayout(context);
                linearLayout.setOrientation(1);
                linearLayout.setPadding(AndroidUtilities.dp(16.0f), AndroidUtilities.dp(4.0f), AndroidUtilities.dp(16.0f), AndroidUtilities.dp(6.0f));
                TextView textView = new TextView(context);
                textView.setText(strArrSplit[0]);
                textView.setTextSize(1, 13.0f);
                textView.setTypeface(Typeface.create("sans-serif-medium", 0));
                textView.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlueHeader));
                linearLayout.addView(textView, linear(-1, -2, EdgeBlur.EDGE_EXTRA_DP, 6, 4, 0, 6));
                ArrayList arrayList = new ArrayList();
                for (int i = 1; i < strArrSplit.length; i++) {
                    String[] strArrSplit2 = strArrSplit[i].split("\u001d", -1);
                    if (strArrSplit2.length >= 2) {
                        arrayList.add(linkCard(context, strArrSplit2, onClickListener));
                    }
                }
                if (arrayList.size() >= 3) {
                    LinearLayout linearLayout2 = new LinearLayout(context);
                    linearLayout2.setOrientation(0);
                    LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, -1, 1.0f);
                    LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(0, -1, 1.0f);
                    layoutParams2.leftMargin = AndroidUtilities.dp(10.0f);
                    linearLayout2.addView((View) arrayList.get(0), layoutParams);
                    linearLayout2.addView((View) arrayList.get(1), layoutParams2);
                    linearLayout.addView(linearLayout2, linear(-1, -2, EdgeBlur.EDGE_EXTRA_DP, 0, 0, 0, 0));
                    for (int i2 = 2; i2 < arrayList.size(); i2++) {
                        linearLayout.addView((View) arrayList.get(i2), linear(-1, -2, EdgeBlur.EDGE_EXTRA_DP, 0, 10, 0, 0));
                    }
                } else {
                    int i3 = 0;
                    while (i3 < arrayList.size()) {
                        linearLayout.addView((View) arrayList.get(i3), linear(-1, -2, EdgeBlur.EDGE_EXTRA_DP, 0, i3 == 0 ? 0 : 10, 0, 0));
                        i3++;
                    }
                }
                lastError = null;
                return linearLayout;
            } catch (Throwable thp4) {
                str2 = "links: " + thp4;
            }
        }
        lastError = str2;
        return null;
    }

    private static int number(String str) {
        try {
            return Integer.parseInt(str.trim());
        } catch (Throwable unused) {
            return -1;
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    public static View prefs(Context context, String str, View.OnClickListener onClickListener) {
        Throwable th = null;
        String str2;
        LinearLayout.LayoutParams layoutParamsLinear;
        View view;
        LinearLayout linearLayout;
        int i;
        if (context == null || str == null || onClickListener == null) {
            str2 = "prefs arguments: context, spec or listener is null";
        } else {
            String str3 = "start";
            try {
                LinearLayout linearLayout2 = new LinearLayout(context);
                int i2 = 1;
                linearLayout2.setOrientation(1);
                float f = 16.0f;
                linearLayout2.setPadding(AndroidUtilities.dp(16.0f), AndroidUtilities.dp(8.0f), AndroidUtilities.dp(16.0f), AndroidUtilities.dp(8.0f));
                int i3 = -1;
                String[] strArrSplit = str.split("\u001e", -1);
                int i4 = 0;
                int i5 = 0;
                int i6 = 0;
                while (i5 < strArrSplit.length) {
                    if (strArrSplit[i5].length() != 0) {
                        String str4 = "section " + i5;
                        try {
                            String[] strArrSplit2 = strArrSplit[i5].split("\u001f", i3);
                            int i7 = 2;
                            if (strArrSplit2.length >= 2) {
                                int i8 = 4;
                                if (strArrSplit2[i4].length() > 0) {
                                    TextView textView = new TextView(context);
                                    textView.setText(strArrSplit2[i4]);
                                    textView.setTextSize(i2, 13.0f);
                                    textView.setTypeface(Typeface.create("sans-serif-medium", i4));
                                    textView.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlueHeader));
                                    if (i6 != 0) {
                                        i8 = CARD_RADIUS_DP;
                                    }
                                    layoutParamsLinear = linear(-1, -2, EdgeBlur.EDGE_EXTRA_DP, 6, i8, 0, 6);
                                    view = textView;
                                } else {
                                    View view2 = new View(context);
                                    if (i6 != 0) {
                                        i8 = 10;
                                    }
                                    layoutParamsLinear = linear(-1, -2, EdgeBlur.EDGE_EXTRA_DP, 0, i8, 0, 0);
                                    view = view2;
                                }
                                linearLayout2.addView(view, layoutParamsLinear);
                                LinearLayout linearLayout3 = new LinearLayout(context);
                                linearLayout3.setOrientation(i2);
                                GradientDrawable gradientDrawable = new GradientDrawable();
                                gradientDrawable.setColor(Theme.getColor(Theme.key_windowBackgroundWhite));
                                gradientDrawable.setCornerRadius(AndroidUtilities.dp(f));
                                linearLayout3.setBackground(gradientDrawable);
                                int i9 = i2;
                                while (i9 < strArrSplit2.length) {
                                    String[] strArrSplit3 = strArrSplit2[i9].split("\u001d", i3);
                                    if (strArrSplit3.length < i7) {
                                        linearLayout = linearLayout3;
                                        i = i7;
                                    } else {
                                        if (i9 > i2) {
                                            View view3 = new View(context);
                                            view3.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundGray));
                                            linearLayout3.addView(view3, linear(-1, -2, EdgeBlur.EDGE_EXTRA_DP, CARD_RADIUS_DP, 0, 0, 0));
                                            ((LinearLayout.LayoutParams) view3.getLayoutParams()).height = AndroidUtilities.dp(1.0f);
                                        }
                                        String str5 = strArrSplit3[i4];
                                        String str6 = strArrSplit3[i2];
                                        linearLayout = linearLayout3;
                                        i = 2;
                                        linearLayout.addView(row(context, str5, str6, !(strArrSplit3.length > i7 && "1".equals(strArrSplit3[i7])), strArrSplit3.length > 3 && "1".equals(strArrSplit3[3]), onClickListener), linear(-1, -2, EdgeBlur.EDGE_EXTRA_DP, 0, 0, 0, 0));
                                    }
                                    i9++;
                                    i7 = i;
                                    linearLayout3 = linearLayout;
                                    strArrSplit2 = strArrSplit2;
                                    i2 = 1;
                                    i3 = -1;
                                    i4 = 0;
                                }
                                linearLayout2.addView(linearLayout3, linear(-1, -2, EdgeBlur.EDGE_EXTRA_DP, 0, 0, 0, 0));
                                i6++;
                            }
                        } catch (Throwable thp5) {
                            thp5 = thp5;
                            str3 = str4;
                            str2 = "prefs " + str3 + ": " + thp5;
                            lastError = str2;
                            return null;
                        }
                    }
                    i5++;
                    i2 = 1;
                    f = 16.0f;
                    i3 = -1;
                    i4 = 0;
                }
                if (i6 == 0) {
                    lastError = "prefs: no sections";
                    return null;
                }
                lastError = null;
                return linearLayout2;
            } catch (Throwable th2) {
                th = th2;
                str2 = "prefs " + str3 + ": " + th;
            }
        }
        lastError = str2;
        return null;
    }

    private static View row(Context context, String str, String str2, boolean z, boolean z2, View.OnClickListener onClickListener) {
        int i;
        LinearLayout linearLayout = new LinearLayout(context);
        linearLayout.setOrientation(0);
        linearLayout.setGravity(CARD_RADIUS_DP);
        linearLayout.setMinimumHeight(AndroidUtilities.dp(52.0f));
        linearLayout.setPadding(AndroidUtilities.dp(16.0f), 0, AndroidUtilities.dp(16.0f), 0);
        linearLayout.setClickable(true);
        linearLayout.setTag(str);
        linearLayout.setOnClickListener(onClickListener);
        TextView textView = new TextView(context);
        textView.setText(str2);
        textView.setTextSize(1, 16.0f);
        if (z) {
            i = Theme.key_windowBackgroundWhiteBlueHeader;
        } else {
            i = z2 ? Theme.key_text_RedRegular : Theme.key_windowBackgroundWhiteBlackText;
        }
        textView.setTextColor(Theme.getColor(i));
        textView.setMaxLines(1);
        textView.setEllipsize(TextUtils.TruncateAt.END);
        linearLayout.addView(textView, new LinearLayout.LayoutParams(0, -2, 1.0f));
        if (z) {
            View view = new View(context);
            GradientDrawable gradientDrawable = new GradientDrawable();
            gradientDrawable.setShape(1);
            gradientDrawable.setColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlueHeader));
            view.setBackground(gradientDrawable);
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(AndroidUtilities.dp(9.0f), AndroidUtilities.dp(9.0f));
            layoutParams.leftMargin = AndroidUtilities.dp(12.0f);
            linearLayout.addView(view, layoutParams);
        }
        return linearLayout;
    }
}
