package com.exteragram.messenger.exinu.iosexp;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.view.View;

import androidx.annotation.NonNull;

import com.exteragram.messenger.utils.folders.FolderCounters;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.NotificationCenter;

/** Compact iOS-style unread counter pill shown next to the header title. */
public final class UnreadBadge extends View implements NotificationCenter.NotificationCenterDelegate {
    private int count;
    private final int account;
    private final Paint pillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();

    private final IosExpPrefs.Listener listener = key -> updateState();

    public UnreadBadge(Context context, int account) {
        super(context);
        this.account = account;
        setWillNotDraw(false);
        setClickable(false);
        setFocusable(false);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        pillPaint.setColor(0xFFFF3B30);
        textPaint.setColor(Color.WHITE);
        textPaint.setTypeface(Typeface.DEFAULT_BOLD);
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setTextSize(11f * context.getResources().getDisplayMetrics().scaledDensity);
    }

    public void setCount(int count) {
        this.count = Math.max(0, count);
        requestLayout();
        invalidate();
    }

    private boolean enabled() {
        return IosExpSettings.unreadBadge() && IosExpSettings.bubbleEnabled() && count > 0;
    }

    private void updateState() {
        setVisibility(enabled() ? VISIBLE : GONE);
        requestLayout();
        invalidate();
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        IosExpPrefs.init(getContext());
        IosExpPrefs.addListener(listener);
        NotificationCenter.getInstance(account).addObserver(this, NotificationCenter.dialogsNeedReload);
        NotificationCenter.getInstance(account).addObserver(this, NotificationCenter.updateInterfaces);
        NotificationCenter.getInstance(account).addObserver(this, NotificationCenter.dialogsUnreadCounterChanged);
        refreshCount();
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        IosExpPrefs.removeListener(listener);
        NotificationCenter.getInstance(account).removeObserver(this, NotificationCenter.dialogsNeedReload);
        NotificationCenter.getInstance(account).removeObserver(this, NotificationCenter.updateInterfaces);
        NotificationCenter.getInstance(account).removeObserver(this, NotificationCenter.dialogsUnreadCounterChanged);
    }

    @Override
    public void didReceivedNotification(int id, int account, Object... args) {
        refreshCount();
    }

    private void refreshCount() {
        try {
            setCount(FolderCounters.getInstance(account).getMainUnreadCount());
        } catch (Throwable ignore) {
        }
    }

    private String label() {
        return count > 99 ? "99+" : String.valueOf(count);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        if (!enabled()) {
            setMeasuredDimension(0, 0);
            return;
        }
        float dp = getResources().getDisplayMetrics().density;
        int textWidth = (int) Math.ceil(textPaint.measureText(label()));
        int w = Math.max((int) (18 * dp), textWidth + (int) (10 * dp));
        int h = (int) (20 * dp);
        setMeasuredDimension(resolveSize(w, widthMeasureSpec), resolveSize(h, heightMeasureSpec));
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        if (!enabled()) return;
        float h = getHeight();
        rect.set(0, 0, getWidth(), h);
        canvas.drawRoundRect(rect, h / 2f, h / 2f, pillPaint);
        Paint.FontMetrics fm = textPaint.getFontMetrics();
        float baseline = h / 2f - (fm.ascent + fm.descent) / 2f;
        canvas.drawText(label(), getWidth() / 2f, baseline, textPaint);
    }
}
