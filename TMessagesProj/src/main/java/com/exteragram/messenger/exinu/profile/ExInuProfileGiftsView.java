/**
 * This is the source code of Cherrygram for Android.
 *
 * We do not and cannot prevent the use of our code,
 * but be respectful and credit the original author.
 *
 * Copyright github.com/arsLan4k1390, 2022-2026.
 *
 * Licensed under the GNU GPL v. 3 or later, with the additional terms
 * in ADDITIONAL_TERMS.md at the root of the repository.
 */

package com.exteragram.messenger.exinu.profile;

import com.exteragram.messenger.exinu.ExInuConfig;

import static org.telegram.messenger.AndroidUtilities.dp;
import static org.telegram.messenger.AndroidUtilities.dpf2;
import static org.telegram.messenger.AndroidUtilities.lerp;
import static org.telegram.ui.Stars.StarsController.findAttribute;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.Rect;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewConfiguration;

import androidx.annotation.NonNull;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.Utilities;
import org.telegram.messenger.browser.Browser;
import org.telegram.tgnet.TLRPC;
import org.telegram.tgnet.tl.TL_stars;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.AnimatedEmojiDrawable;
import org.telegram.ui.Components.ButtonBounce;
import com.exteragram.messenger.exinu.glass.ExInuProfileControlGlass;
import org.telegram.ui.ProfileActivity;
import org.telegram.ui.Stars.ProfileGiftsView;
import org.telegram.ui.Stars.StarsController;

import java.util.ArrayList;

// ExInuGram, 2026-12-26. Use Telegram’s gift visibility setting without a separate preferences store.

public class ExInuProfileGiftsView extends ProfileGiftsView {

    // ExInuGram 2026-12-27. Light belongs behind the avatar at every depth.
    private ExInuProfileControlGlass.Scene profileScene;
    public void setProfileScene(ExInuProfileControlGlass.Scene scene) {
        profileScene = scene;
    }

    private float bubbleRadius, previousExpansion, groove;
    private boolean reduceMotion, refract = ExInuConfig.getAnimeGiftRefraction();
    private long lastMotionCheck, lastThrow;
    private boolean moved;
    private boolean animationReduced() {
        return ExInuConfig.getAnimeReducedMotion()
            || (android.os.Build.VERSION.SDK_INT >= 26 && !android.animation.ValueAnimator.areAnimatorsEnabled());
    }
    private final Paint caustic = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF oval = new RectF(-1f, -1f, 1f, 1f);
    private final Paint motifMask = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Rect motifBox = new Rect(-48, -48, 48, 48);
    private final Runnable holdGift = this::beginDrag;

    private final int currentAccount;
    private final long dialogId;
    private final View avatarContainer;
    private final ProfileActivity.AvatarImageView avatarImage;

    private final Path bubblePath = new Path();
    private final Paint glassPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint rimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint sparklePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF avatarBounds = new RectF();

    private final Path lightClipPath = new Path();
    private final RectF lightOval = new RectF();
    private final Paint lightPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Matrix lightMatrix = new Matrix();
    private final float[] lightTransform = {1f, 0f, 0f, 0f, 1f, 0f, 0f, 0f, 1f};

    private final ArrayList<GiftItem> gifts = new ArrayList<>();
    private final ArrayList<GiftItem> drawOrder = new ArrayList<>();

    private boolean active = true;
    private float actionBarProgress;
    private float expandY, maxExpandY;
    private long lastFrameTime;
    private float orbitTime;
    private float spinAngle, spinVelocity;
    private float carouselRadiusX, carouselRadiusY;
    private float carouselDownX, carouselDownY, carouselLastAngle;
    private long carouselLastTime;
    private boolean carouselDragging;
    private final int[] locationOnScreen = new int[2];
    private float musicLevel, musicPresence;
    private float drawCenterX, drawCenterY;

    private GiftItem pressedGift;
    private VelocityTracker velocityTracker;
    private int pointerId = -1;
    private float downX, downY, grabX, grabY;
    private boolean dragging;

    public ExInuProfileGiftsView(Context context, int currentAccount, long dialogId, @NonNull View avatarContainer, ProfileActivity.AvatarImageView avatarImage, Theme.ResourcesProvider resourcesProvider) {
        super(context, currentAccount, dialogId, avatarContainer, avatarImage, resourcesProvider);
        this.currentAccount = currentAccount;
        this.dialogId = dialogId;
        this.avatarContainer = avatarContainer;
        this.avatarImage = avatarImage;
        setBubbles(false);

        caustic.setShader(new RadialGradient(0, 0, 1,
                new int[]{0xbaffffff, 0x55ffffff, 0x15ffffff, 0x00ffffff},
                new float[]{0f, .26f, .62f, 1f}, Shader.TileMode.CLAMP));
        glassPaint.setShader(new RadialGradient(-0.38f, -0.55f, 1.65f,
                new int[]{0x29FFFFFF, 0x07FFFFFF, 0x00FFFFFF, 0x1affffff},
                new float[]{0f, 0.25f, 0.65f, 1f}, Shader.TileMode.CLAMP));
        rimPaint.setStyle(Paint.Style.STROKE);
        motifMask.setColorFilter(new PorterDuffColorFilter(Color.WHITE, PorterDuff.Mode.SRC_IN));
        rimPaint.setStrokeWidth(0.024f);
        rimPaint.setShader(new LinearGradient(-1f, -1f, 1f, 1f,
                new int[]{0xFFFFFFFF, 0x44FFFFFF, 0x26FFFFFF, 0xA0FFFFFF},
                new float[]{0.055f, 0.37f, 0.7f, 0.97f}, Shader.TileMode.CLAMP));
        sparklePaint.setColor(Color.WHITE);
        sparklePaint.setStrokeWidth(0.012f);
        lightPaint.setStyle(Paint.Style.STROKE);
        lightPaint.setStrokeCap(Paint.Cap.ROUND);
    }

    @Override
    public void setActive(boolean f) {
        super.setActive(f);
        active = f;
        reduceMotion = animationReduced();
        lastFrameTime = 0;
        if (!f) cancelTouch();
        invalidate();
    }

    @Override
    public void setActionBarActionMode(float progress) {
        actionBarProgress = progress;
        super.setActionBarActionMode(progress);
    }

    @Override
    public void setBounds(float left, float right, float cy, boolean animated, int maxExpandY) {
        this.maxExpandY = maxExpandY + cy;
        super.setBounds(left, right, cy, animated, maxExpandY);
    }

    @Override
    public void setExpandCoords(float y) {
        expandY = y;
        super.setExpandCoords(y);
    }

    @Override
    public void invalidate() {
        super.invalidate();
        if (getParent() instanceof View) ((View) getParent()).invalidate();
    }

    void setMusicLevel(float level, float presence) {
        if (!ExInuConfig.getAnimeMusicReactiveBubbles()) {
            level = 0f;
            presence = 0f;
        }
        if (musicLevel == level && musicPresence == presence) return;
        musicLevel = level;
        musicPresence = presence;
        invalidate();
    }

    void onMusicBeat(float strength) {
        if (!ExInuConfig.getAnimeMusicReactiveBubbles()) return;
        final float visibility = getMusicVisibility();
        if (visibility <= 0f || !isSettled() || reduceMotion) return;
        final float speed = dp(150) * strength * visibility;
        for (GiftItem gift : gifts) {
            final ExInuGiftBubble bubble = gift.bubble;
            if (bubble.dragging) continue;
            final float distance = (float) Math.hypot(bubble.x, bubble.y);
            bubble.kick(distance > 1f ? bubble.x / distance : 0f, distance > 1f ? bubble.y / distance : -1f, speed, strength);
        }
        invalidate();
    }

    float getMusicVisibility() {
        if (!active || !isShown()) return 0f;
        return Utilities.clamp01((collapseProgress - 0.5f) / 0.4f) * (1f - expandProgress) * (1f - actionBarProgress);
    }

    @Override
    protected void onAttachedToWindow() {
        reduceMotion = animationReduced();
        for (GiftItem gift : gifts) {
            gift.attach();
        }
        super.onAttachedToWindow();
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        if (profileScene != null) profileScene.clearLights();
        cancelTouch();
        lastFrameTime = 0;
        for (GiftItem gift : gifts) {
            gift.detach();
            gift.bubble.reset();
        }
    }

    @Override
    protected void onWindowVisibilityChanged(int visibility) {
        super.onWindowVisibilityChanged(visibility);
        lastFrameTime = 0;
        if (visibility != VISIBLE) cancelTouch();
        else invalidate();
    }

    @Override
    public void update() {
        if (!MessagesController.getInstance(currentAccount).enableGiftsInProfile) {
            cancelTouch();
            for (GiftItem gift : gifts) {
                gift.detach();
            }
            gifts.clear();
            invalidate();
            return;
        }

        final int maxCount = Math.max(0, Math.min(12, MessagesController.getInstance(currentAccount).stargiftsPinnedToTopLimit));
        final ArrayList<GiftItem> oldGifts = new ArrayList<>(gifts);
        gifts.clear();

        final TLRPC.EmojiStatus emojiStatus;
        if (dialogId >= 0) {
            final TLRPC.User user = MessagesController.getInstance(currentAccount).getUser(dialogId);
            emojiStatus = user == null ? null : user.emoji_status;
        } else {
            final TLRPC.Chat chat = MessagesController.getInstance(currentAccount).getChat(-dialogId);
            emojiStatus = chat == null ? null : chat.emoji_status;
        }
        final long statusGiftId = emojiStatus instanceof TLRPC.TL_emojiStatusCollectible ? ((TLRPC.TL_emojiStatusCollectible) emojiStatus).collectible_id : 0;
        final StarsController.GiftsList list = StarsController.getInstance(currentAccount).getProfileGiftsList(dialogId);
        if (list != null) {
            for (int i = 0; i < list.gifts.size() && gifts.size() < maxCount; i++) {
                final TL_stars.SavedStarGift savedGift = list.gifts.get(i);
                if (!savedGift.unsaved && savedGift.pinned_to_top && savedGift.gift instanceof TL_stars.TL_starGiftUnique) {
                    final GiftItem gift = new GiftItem((TL_stars.TL_starGiftUnique) savedGift.gift);
                    if (gift.id != statusGiftId && findGift(gifts, gift.id) == null) {
                        gifts.add(gift);
                    }
                }
            }
        }

        for (int i = 0; i < gifts.size(); i++) {
            final GiftItem g = gifts.get(i);
            final GiftItem oldGift = findGift(oldGifts, g.id);
            if (oldGift != null) {
                g.copy(oldGift);
                g.bubble.setSlot(g.id, i, gifts.size());
                // A server refresh can replace a placeholder backdrop for the same id.
                if (g.palette.matches(oldGift.palette)) continue;
            } else {
                g.bubble = new ExInuGiftBubble(g.id, i, gifts.size());
            }
            g.gradientPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            g.gradientPaint.setShader(new RadialGradient(-0.025f, -0.035f, 1.10f,
                    g.palette.gradient(),
                    new float[]{0f, 0.38f, 0.65f, 0.86f, 1f}, Shader.TileMode.CLAMP));
            g.glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            g.glowPaint.setShader(new RadialGradient(0f, 0f, 1.45f,
                    new int[]{Theme.multAlpha(g.color, 0.35f), Theme.multAlpha(g.color, 0.12f), Theme.multAlpha(g.color, 0f)},
                    new float[]{0f, 0.65f, 1f}, Shader.TileMode.CLAMP));
            g.musicGlowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            g.musicGlowPaint.setShader(new RadialGradient(0f, 0f, 1f,
                    new int[]{Theme.multAlpha(g.color, 0.96f), Theme.multAlpha(g.color, 0.46f), Theme.multAlpha(g.color, 0f)},
                    new float[]{0f, 0.435f, 1f}, Shader.TileMode.CLAMP));
            final int bright = Color.rgb(
                    (Color.red(g.color) * 2 + 255) / 3,
                    (Color.green(g.color) * 2 + 255) / 3,
                    (Color.blue(g.color) * 2 + 255) / 3);
            g.lightGradient = new LinearGradient(0f, 0f, 1f, 0f,
                    new int[]{Theme.multAlpha(g.color, 0f), Theme.multAlpha(g.color, 0.8f), Theme.multAlpha(bright, 0.85f), Theme.multAlpha(g.color, 0f)},
                    new float[]{0f, 0.35f, 0.65f, 1f}, Shader.TileMode.CLAMP);
            if (oldGift != null) continue; // Keep the attached art, animation and touch state.
            if (g.document != null) {
                g.emojiDrawable = AnimatedEmojiDrawable.make(currentAccount, AnimatedEmojiDrawable.CACHE_TYPE_MESSAGES_LARGE, g.document);
            } else {
                g.emojiDrawable = AnimatedEmojiDrawable.make(currentAccount, AnimatedEmojiDrawable.CACHE_TYPE_MESSAGES_LARGE, g.documentId);
            }
            if (g.motifDocument != null) {
                g.motif = AnimatedEmojiDrawable.make(currentAccount,
                        AnimatedEmojiDrawable.CACHE_TYPE_ALERT_PREVIEW_STATIC, g.motifDocument);
            }
            if (isAttachedToWindow()) {
                g.attach();
            }
        }

        for (GiftItem g : oldGifts) {
            if (findGift(gifts, g.id) == null) {
                g.detach();
            }
        }
        if (pressedGift != null) {
            final GiftItem pressed = findGift(gifts, pressedGift.id);
            if (pressed == null) {
                cancelTouch();
            } else {
                pressed.bounce.setPressed(pressedGift.bounce.isPressed());
                pressedGift = pressed;
            }
        }
        invalidate();
    }

    private static GiftItem findGift(ArrayList<GiftItem> items, long id) {
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).id == id) return items.get(i);
        }
        return null;
    }

    private boolean canDrawBubbles() {
        return ExInuConfig.getAnimeNftGiftBubbles()
                && active && isShown() && getAlpha() > 0f && !gifts.isEmpty()
                && expandProgress < 1f && collapseProgress > 0f && expandY > 0f;
    }

    boolean needsGlass() {
        return canDrawBubbles() && isSettled() && refract;
    }

    private boolean isSettled() {
        return collapseProgress >= 0.8f && expandProgress <= 0.1f && actionBarProgress <= 0.1f;
    }

    @Override
    protected void dispatchDraw(@NonNull Canvas canvas) {
        if (!canDrawBubbles()) {
            if (profileScene != null) profileScene.clearLights();
            lastFrameTime = 0;
            for (GiftItem gift : gifts) {
                gift.drawAlpha = 0f;
                gift.bounds.setEmpty();
            }
            return;
        }

        final float realX = avatarContainer.getX();
        final float realY = avatarContainer.getY();
        final float realW = avatarContainer.getWidth() * avatarContainer.getScaleX();
        final float realH = avatarContainer.getHeight() * avatarContainer.getScaleY();

        final float sz = dpf2(96);
        final float ax = Math.min(realX, (getWidth() - sz) / 2f);
        final float ay = Math.max(realY, (maxExpandY - sz) / 2f);
        final float aw = Math.max(realW, sz);
        final float ah = Math.max(realH, sz);

        final float realCX = realX + realW / 2.0f;
        final float realCY = realY + realH / 2.0f;
        final float centerProgress = Utilities.clamp01((collapseProgress - 0.35f) / 0.55f);
        final float acx = lerp(ax + aw / 2f, realCX, centerProgress);
        final float acy = lerp(ay + ah / 2f, realCY, centerProgress);
        avatarBounds.set(realX, realY, realX + realW, realY + realH);
        drawCenterX = acx;
        drawCenterY = acy;

        final float closedAlpha = Utilities.clamp01((expandY - (AndroidUtilities.statusBarHeight + ActionBar.getCurrentActionBarHeight())) / dp(50));
        final long now = SystemClock.uptimeMillis();
        final float dt = lastFrameTime == 0 ? 0f : Math.min(0.05f, (now - lastFrameTime) / 1000f);
        lastFrameTime = now;
        if (lastMotionCheck + 500 < now) {
            lastMotionCheck = now;
            refract=ExInuConfig.getAnimeGiftRefraction();
            reduceMotion = animationReduced();
        }
        groove += (.35f * musicLevel * musicPresence - groove) * (1f - (float)Math.exp(-dt/.18f));
        if (!reduceMotion) orbitTime += dt * (1f+groove);
        if (!carouselDragging) {
            spinAngle += spinVelocity * dt;
            spinVelocity *= (float) Math.exp(-dt / 0.7f);
            if (Math.abs(spinVelocity) < 0.01f) spinVelocity = 0f;
        }
        bubbleRadius = ExInuGiftBubble.radius(getWidth(), AndroidUtilities.density);
        final float radius = bubbleRadius;
        final float orbitX = ExInuGiftBubble.orbitWidth(getWidth(), Math.min(acx, getWidth() - acx), radius, gifts.size());
        final float orbitY = Math.min(dpf2(66), Math.min(radius * 1.82f, ah * .52f + dpf2(6)));
        final float playing = reduceMotion ? 0f : musicPresence * getMusicVisibility();
        carouselRadiusX = orbitX;
        carouselRadiusY = orbitY;
        final float maxVelocity = dp(1800);

        for (GiftItem gift : gifts) {
            gift.bubble.approachSlot(dt, false);
            gift.bubble.sampleOrbit(orbitTime, spinAngle, orbitX, orbitY);
            gift.bubble.resolveDepth();
            gift.bubble.update(0f, radius, false);
        }
        final boolean spinning = carouselDragging || spinVelocity != 0f;
        final boolean collide = isSettled() && !spinning && (dragging || now - lastThrow < 950);
        float remaining = dt;
        while (remaining > 0.000001f) {
            final float step = Math.min(remaining, 1f / 240f);
            remaining -= step;
            for (GiftItem gift : gifts) {
                gift.bubble.update(step, radius, spinning);
                gift.bubble.resolveDepth();
                gift.bubble.limitVelocity(maxVelocity);
            }
            if (collide) {
                for (int i = 0; i < gifts.size(); i++) {
                    final ExInuGiftBubble a = gifts.get(i).bubble;
                    for (int j = i + 1; j < gifts.size(); j++) {
                        final ExInuGiftBubble b = gifts.get(j).bubble;
                        a.collideWith(b, a.distanceToEdge(radius, playing, musicLevel),
                                b.distanceToEdge(radius, playing, musicLevel), maxVelocity);
                    }
                }
            }
            for (GiftItem gift : gifts) {
                final ExInuGiftBubble body = gift.bubble;
                final float edge = body.distanceToEdge(radius, playing, musicLevel) * (body.dragging ? .45f : .88f);
                final float ext = body.stretch * .88f;
                final float edgeX = Math.min(getWidth() / 2f, (1.07f + ext * Math.abs((float) Math.cos(body.stretchAngle))) * edge);
                final float edgeY = Math.min(expandY / 2f, (1.06f + ext * Math.abs((float) Math.sin(body.stretchAngle))) * edge);
                body.constrain(edgeX - acx, getWidth() - edgeX - acx, edgeY - acy, expandY - edgeY - acy);
            }
        }

        final float frontness = Utilities.clamp01((collapseProgress - 0.25f) / 0.25f) * (1f - expandProgress);
        final boolean rising = expandProgress > previousExpansion;
        previousExpansion = expandProgress;
        final float suction = ExInuGiftBubble.smooth(1f-collapseProgress,0f,.7f);
        drawOrder.clear();
        for (GiftItem gift : gifts) {
            final ExInuGiftBubble bubble = gift.bubble;

            float enter = bubble.show(dt,expandProgress,rising,reduceMotion);
            float len = Math.max(1f,(float)Math.hypot(bubble.x,bubble.y));
            float push = reduceMotion ? 0f : dpf2(300)*bubble.scatter;
            float delay = .3f*Math.min(1f,(len+push)/dpf2(250));
            float f = Utilities.clamp01((suction-delay)/(1-delay));
            float ease = f*f;
            float theta = reduceMotion ? 0f : Math.copySign(1.3f*ease,bubble.x);
            float c = (float)Math.cos(theta), sn = (float)Math.sin(theta);
            float factor = (1f+push/len)*(1-ease);
            gift.drawX = lerp(acx,realCX,ease)+(bubble.x*c-bubble.y*sn)*factor;
            gift.drawY = lerp(acy,realCY,ease)+(bubble.x*sn+bubble.y*c)*factor;
            gift.drawScale = enter*(1-.2f*bubble.scatter)*(1-.7f*f)*bubble.orbitScale*bubble.musicScale(playing,musicLevel);
            gift.drawAlpha = Math.min(1f,enter)*(1-bubble.vanish)*(1-ExInuGiftBubble.smooth(f,.8f,1f))*(1-actionBarProgress)*closedAlpha;
            gift.particles.move(gift.drawX,gift.drawY,radius*gift.drawScale*bubble.scale,bubble.focus,
                    playing*musicLevel,reduceMotion ? 0f : dt);
            gift.front = bubble.dragging ? 1f : (bubble.depth >= 0f ? frontness : 0f);
            final float hitRadius = radius * gift.drawScale * bubble.scale * (1f + bubble.stretch) * ExInuGiftBubble.HIT_RADIUS;
            gift.bounds.set(gift.drawX - hitRadius, gift.drawY - hitRadius, gift.drawX + hitRadius, gift.drawY + hitRadius);
            int index = 0;
            while (index < drawOrder.size() && drawOrder.get(index).bubble.depth < bubble.depth) index++;
            drawOrder.add(index, gift);
        }

        if (profileScene != null) {
            profileScene.paintLights(canvas, this, this::drawBehindAvatar);
        } else {
            drawBehindAvatar(canvas);
        }
        if (closedAlpha > 0f && (!reduceMotion || dragging || spinning || now - lastThrow < 1600)) {
            postInvalidateOnAnimation();
        }
    }

    // Illuminate the header once for all depths. Only the lens and a narrow
    // edge highlight can cross a photo, never the broad music glow.
    private void drawBehindAvatar(Canvas canvas) {
        final int restore = canvas.save();
        canvas.clipRect(0f, 0f, getWidth(), expandY);
        final float energy = reduceMotion ? 0f : getMusicVisibility() * musicPresence * (.25f + .75f * musicLevel);
        for (GiftItem gift : drawOrder) {
            gift.drawLight(canvas, energy);
        }
        canvas.restoreToCount(restore);
        drawLayer(canvas, false, null);
    }

    void drawForeground(Canvas canvas, Object source) {
        if (!canDrawBubbles()) return;
        drawLayer(canvas, true, source);
    }

    void reflectOnPhoto(Canvas canvas, float avatarScale) {
        if (!canDrawBubbles()) return;
        final int save = canvas.save();
        canvas.scale(avatarScale, avatarScale, avatarBounds.centerX(), avatarBounds.centerY());
        drawAvatarLight(canvas);
        canvas.restoreToCount(save);
    }

    private void drawAvatarLight(Canvas canvas) {
        if (expandProgress > 0.1f || collapseProgress < 0.8f) return;
        final float scale = avatarContainer.getScaleX();
        final float width = avatarContainer.getWidth() * scale;
        final float height = avatarContainer.getHeight() * avatarContainer.getScaleY();
        if (width <= 0f || height <= 0f) return;
        final float cx = avatarContainer.getX() + width / 2f;
        final float cy = avatarContainer.getY() + height / 2f;
        final boolean hasStories = avatarImage.hasStories;
        final float photoRadius = width / 2f - (hasStories ? dpf2(3.5f) * scale : 0f);
        final float ringRadius = width / 2f - dpf2(4f) * scale + dpf2(2.66f + 2.23f / 2);

        final int save = canvas.save();
        canvas.clipRect(0f, 0f, getWidth(), expandY);
        lightClipPath.rewind();
        lightClipPath.addCircle(cx, cy, photoRadius, Path.Direction.CW);
        canvas.save();
        canvas.clipPath(lightClipPath);
        drawRimLight(canvas, cx, cy, photoRadius, false);
        canvas.restore();
        if (hasStories) {
            drawRimLight(canvas, cx, cy, ringRadius, true);
        }
        lightPaint.setShader(null);
        canvas.restoreToCount(save);
    }

    private void drawRimLight(Canvas canvas, float cx, float cy, float radius, boolean ring) {
        final float reach = dp(45);
        final float baseAlpha = getAlpha() * avatarContainer.getAlpha();
        lightOval.set(cx - radius, cy - radius, cx + radius, cy + radius);
        for (GiftItem gift : drawOrder) {
            final float dx = gift.drawX - cx;
            final float dy = gift.drawY - cy;
            final float bubbleRadius = this.bubbleRadius * gift.drawScale * gift.bubble.scale;
            final float edgeDistance = (float) Math.hypot(dx, dy) - radius - bubbleRadius;
            if (edgeDistance > reach) continue;
            float proximity = 1f - Math.max(0f, edgeDistance) / reach;
            proximity *= proximity;
            final float opacity = gift.drawAlpha * baseAlpha * proximity;
            if (opacity <= 0.01f) continue;

            final float angle = (float) Math.atan2(dy, dx);
            final float halfSweep = 36f + 8f * proximity;
            final float radians = (float) Math.toRadians(halfSweep);
            final float start = (float) Math.toDegrees(angle) - halfSweep;
            final float x1 = cx + radius * (float) Math.cos(angle - radians);
            final float y1 = cy + radius * (float) Math.sin(angle - radians);
            final float x2 = cx + radius * (float) Math.cos(angle + radians);
            final float y2 = cy + radius * (float) Math.sin(angle + radians);
            lightTransform[0] = x2 - x1;
            lightTransform[1] = y1 - y2;
            lightTransform[2] = x1;
            lightTransform[3] = y2 - y1;
            lightTransform[4] = x2 - x1;
            lightTransform[5] = y1;
            lightMatrix.setValues(lightTransform);
            gift.lightGradient.setLocalMatrix(lightMatrix);
            lightPaint.setShader(gift.lightGradient);

            if (ring) {
                lightPaint.setStrokeWidth(dpf2(6f));
                lightPaint.setAlpha((int) (255 * 0.3f * opacity));
                canvas.drawArc(lightOval, start, halfSweep * 2f, false, lightPaint);
                lightPaint.setStrokeWidth(dpf2(2.5f));
                lightPaint.setAlpha((int) (255 * 0.9f * opacity));
                canvas.drawArc(lightOval, start, halfSweep * 2f, false, lightPaint);
                lightPaint.setStrokeWidth(dpf2(1f));
                lightPaint.setAlpha((int) (255 * 0.6f * opacity));
                canvas.drawArc(lightOval, start, halfSweep * 2f, false, lightPaint);
            } else {
                lightPaint.setStrokeWidth(dpf2(2.75f));
                lightPaint.setAlpha((int) (255 * 0.35f * opacity));
                canvas.drawArc(lightOval, start, halfSweep * 2f, false, lightPaint);
                lightPaint.setStrokeWidth(dpf2(1.65f));
                lightPaint.setAlpha((int) (255 * 0.7f * opacity));
                canvas.drawArc(lightOval, start, halfSweep * 2f, false, lightPaint);
                lightPaint.setStrokeWidth(dpf2(1f));
                lightPaint.setAlpha((int) (255 * 0.5f * opacity));
                canvas.drawArc(lightOval, start, halfSweep * 2f, false, lightPaint);
            }
        }
    }

    private void drawLayer(Canvas canvas, boolean foreground, Object source) {
        canvas.save();
        canvas.clipRect(0, 0, getWidth(), expandY);
        for (GiftItem gift : drawOrder) {
            final float share = foreground ? gift.front : 1f - gift.front;
            if (share > 0f) {
                gift.draw(canvas, gift.drawAlpha * share * (foreground ? getAlpha() : 1f), source);
            }
        }
        canvas.restore();
    }

    private GiftItem findGiftUnder(float x, float y) {
        if (!canDrawBubbles() || !isSettled() || y > expandY) return null;
        for (int i = drawOrder.size() - 1; i >= 0; --i) {
            final GiftItem gift = drawOrder.get(i);
            if (gift.drawAlpha < 0.1f || !gift.bounds.contains(x, y)) continue;
            if (gift.front < 0.5f && avatarBounds.contains(x, y)) continue;
            if (Math.hypot(x - gift.drawX, y - gift.drawY) <= gift.bounds.width() / 2f) return gift;
        }
        return null;
    }

    private void beginDrag() {
        if (pressedGift == null || dragging || !canDrawBubbles() || !isSettled()) return;
        removeCallbacks(holdGift);
        dragging = true;
        pressedGift.bounce.setPressed(false);
        if (pressedGift.emojiDrawable.getImageReceiver() != null) {
            pressedGift.emojiDrawable.getImageReceiver().startAnimation();
        }
        moveGift(downX, downY);
        invalidate();
    }

    private void moveGift(float x, float y) {
        final float travel = (float) Math.hypot(x - downX, y - downY);
        final float k = ExInuGiftBubble.tether(travel / AndroidUtilities.density);
        pressedGift.bubble.dragTo(downX-grabX-drawCenterX+(x-downX)*k+(LocaleController.isRTL?dp(34):-dp(34)),
                downY-grabY-drawCenterY+(y-downY)*k-dp(46),Math.min(1f,travel/dpf2(220)));
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        final int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            cancelTouch();
            pressedGift = findGiftUnder(event.getX(), event.getY());
            if (pressedGift == null) return false;
            pointerId = event.getPointerId(0);
            moved = false;
            downX = event.getX();
            downY = event.getY();
            grabX = downX - pressedGift.drawX;
            grabY = downY - pressedGift.drawY;
            pressedGift.bounce.setPressed(true);
            postDelayed(holdGift, 95);
            velocityTracker = VelocityTracker.obtain();
            velocityTracker.addMovement(event);
            getParent().requestDisallowInterceptTouchEvent(true);
            invalidate();
            return true;
        }
        if (pressedGift == null) return false;
        if (!canDrawBubbles() || expandProgress > 0.1f || collapseProgress < 0.8f) {
            cancelTouch();
            return true;
        }
        velocityTracker.addMovement(event);
        final int pointerIndex = event.findPointerIndex(pointerId);
        if (action == MotionEvent.ACTION_CANCEL || pointerIndex < 0 ||
                action == MotionEvent.ACTION_POINTER_UP && event.getPointerId(event.getActionIndex()) == pointerId) {
            cancelTouch();
        } else if (action == MotionEvent.ACTION_MOVE) {
            final float x = event.getX(pointerIndex);
            final float y = event.getY(pointerIndex);
            if (Math.hypot(x - downX, y - downY) > ViewConfiguration.get(getContext()).getScaledTouchSlop()) {
                moved = true;
                if (!dragging) beginDrag();
            }
            if (dragging) moveGift(x, y);
            invalidate();
        } else if (action == MotionEvent.ACTION_UP) {
            final GiftItem gift = pressedGift;
            final boolean clicked = !moved && event.getEventTime()-event.getDownTime()<300;
            lastThrow = SystemClock.uptimeMillis();
            if (dragging) {
                velocityTracker.computeCurrentVelocity(1000, dp(1400));
                gift.bubble.release(velocityTracker.getXVelocity(pointerId), velocityTracker.getYVelocity(pointerId), dp(620));
            }
            cancelTouch();
            if (clicked) {
                performClick();
                Browser.openUrl(getContext(), "https://t.me/nft/" + gift.slug);
            }
            invalidate();
        }
        return true;
    }

    private boolean isInCarouselZone(float x, float y) {
        if (!canDrawBubbles() || !isSettled() || y > expandY || carouselRadiusX <= 0f || carouselRadiusY <= 0f) return false;
        if (findGiftUnder(x, y) != null) return true;
        if (avatarBounds.contains(x, y)) return false;
        final float r = (float) Math.hypot((x - drawCenterX) / carouselRadiusX, (y - drawCenterY) / carouselRadiusY);
        return r < 2.6f;
    }

    public boolean isInCarouselZoneOnScreen(float rawX, float rawY) {
        getLocationOnScreen(locationOnScreen);
        return isInCarouselZone(rawX - locationOnScreen[0], rawY - locationOnScreen[1]);
    }

    private float carouselTouchAngle(float x, float y) {
        return (float) Math.atan2((y - drawCenterY) / carouselRadiusY, (x - drawCenterX) / carouselRadiusX);
    }

    boolean onCarouselDown(MotionEvent event) {
        if (!isInCarouselZone(event.getX(), event.getY())) return false;
        carouselDownX = event.getX();
        carouselDownY = event.getY();
        return true;
    }

    int checkCarouselStart(MotionEvent event) {
        final float dx = event.getX() - carouselDownX;
        final float dy = event.getY() - carouselDownY;
        if (Math.hypot(dx, dy) < ViewConfiguration.get(getContext()).getScaledTouchSlop()) return 0;
        if (Math.abs(dx) <= Math.abs(dy)) return -1;
        carouselDragging = true;
        spinVelocity = 0f;
        carouselLastAngle = carouselTouchAngle(carouselDownX, carouselDownY);
        carouselLastTime = event.getEventTime();
        getParent().requestDisallowInterceptTouchEvent(true);
        return 1;
    }

    void onCarouselTouch(MotionEvent event) {
        final int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_MOVE) {
            final float angle = carouselTouchAngle(event.getX(), event.getY());
            final float delta = (float) Math.atan2(Math.sin(angle - carouselLastAngle), Math.cos(angle - carouselLastAngle));
            spinAngle += delta;
            final float dt = (event.getEventTime() - carouselLastTime) / 1000f;
            if (dt > 0f) {
                spinVelocity = lerp(spinVelocity, delta / dt, 0.5f);
            }
            carouselLastAngle = angle;
            carouselLastTime = event.getEventTime();
            invalidate();
        } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
            carouselDragging = false;
            if (event.getEventTime() - carouselLastTime > 80) spinVelocity = 0f;
            spinVelocity = Math.max(-12f, Math.min(12f, spinVelocity));
            getParent().requestDisallowInterceptTouchEvent(false);
            invalidate();
        }
    }

    private void cancelTouch() {
        removeCallbacks(holdGift);
        if (pressedGift != null) {
            pressedGift.bounce.setPressed(false);
            if (pressedGift.bubble.dragging) pressedGift.bubble.release(0f, 0f, dp(620));
            pressedGift = null;
        }
        if (velocityTracker != null) {
            velocityTracker.recycle();
            velocityTracker = null;
        }
        pointerId = -1;
        dragging = false;
        carouselDragging = false;
        if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(false);
    }

    private final class GiftItem {
        final long id;
        final TLRPC.Document document;
        final TLRPC.Document motifDocument;
        AnimatedEmojiDrawable motif;
        ExInuGiftLens lens = new ExInuGiftLens();
        final long documentId;
        final ExInuGiftGlassPalette palette;
        final int color;
        final String slug;

        Paint gradientPaint, glowPaint, musicGlowPaint;
        LinearGradient lightGradient;
        AnimatedEmojiDrawable emojiDrawable;
        ExInuGiftBubble bubble;
        ExInuGiftParticles particles;

        final RectF bounds = new RectF();
        final ButtonBounce bounce = new ButtonBounce(ExInuProfileGiftsView.this);
        float drawX, drawY, drawScale, drawAlpha;
        float front;

        GiftItem(TL_stars.TL_starGiftUnique gift) {
            id = gift.id;
            particles = new ExInuGiftParticles(id);
            document = gift.getDocument();
            documentId = document == null ? 0 : document.id;
            final TL_stars.starGiftAttributeBackdrop backdrop = findAttribute(gift.attributes, TL_stars.starGiftAttributeBackdrop.class);
            final TL_stars.starGiftAttributePattern pattern = findAttribute(gift.attributes, TL_stars.starGiftAttributePattern.class);
            motifDocument = pattern == null ? null : pattern.document;
            palette = backdrop == null ? new ExInuGiftGlassPalette(0x8E7BCE, 0x8E7BCE)
                    : new ExInuGiftGlassPalette(backdrop.center_color, backdrop.edge_color, backdrop.name);
            color = palette.center;
            slug = gift.slug;
        }

        GiftItem(TLRPC.TL_emojiStatusCollectible status) {
            id = status.collectible_id;
            particles = new ExInuGiftParticles(id);
            document = null;
            documentId = status.document_id;
            motifDocument = null;
            palette = new ExInuGiftGlassPalette(status.center_color, status.edge_color);
            color = palette.center;
            slug = status.slug;
        }

        void copy(GiftItem b) {
            motif = b.motif;
            lens = b.lens;
            gradientPaint = b.gradientPaint;
            glowPaint = b.glowPaint;
            musicGlowPaint = b.musicGlowPaint;
            lightGradient = b.lightGradient;
            emojiDrawable = b.emojiDrawable;
            bubble = b.bubble;
            particles = b.particles;
        }

        void attach() {
            emojiDrawable.addView(ExInuProfileGiftsView.this);
            if (motif != null) motif.addView(ExInuProfileGiftsView.this);
        }

        void detach() {
            emojiDrawable.removeView(ExInuProfileGiftsView.this);
            if (motif != null) motif.removeView(ExInuProfileGiftsView.this);
            lens.clear();
        }

        private void drawMotifs(Canvas canvas, float alpha) {
            final float t = orbitTime;
            final boolean ready = motif != null && motif.getImageReceiver() != null
                    && motif.getImageReceiver().hasImageLoaded();
            final int layer = ready ? canvas.saveLayer(-1.4f, -1.4f, 1.4f, 1.4f, motifMask) : canvas.save();
            for (int i = 0; i < ExInuGiftParticles.COUNT; ++i) {
                final boolean keep = i%2 == 0;
                float presence = keep ? 1 : 1-bubble.focus;
                if (presence < .02f) continue;
                float x = particles.x[i], y = particles.y[i];
                float twinkle = (float)(.5+.5*Math.sin(t*particles.rate[i]+particles.phase[i]));
                float r = particles.size[i]*(.8f+.2f*twinkle)*(keep?1f+2f*bubble.focus:1f)*(1f+.45f*bubble.glow);
                float opacity = alpha*presence*(.35f+.55f*twinkle);
                if (ready) {
                    canvas.save();
                    canvas.translate(x, y);
                    canvas.rotate((float)Math.toDegrees(particles.tilt[i]+t*particles.spin[i]));
                    canvas.scale(r / 48f, r / 48f);
                    motif.draw(canvas, motifBox, opacity);
                    canvas.restore();
                } else {
                    sparklePaint.setAlpha((int) (255 * opacity));
                    canvas.drawCircle(x, y, r * 0.28f, sparklePaint);
                    if (i % 3 == 0) {
                        canvas.drawLine(x - r, y, x + r, y, sparklePaint);
                        canvas.drawLine(x, y - r, x, y + r, sparklePaint);
                    }
                }
            }
            canvas.restoreToCount(layer);
        }

        void drawLight(Canvas canvas, float energy) {
            if (drawAlpha <= 0f) return;
            final float size = bubbleRadius * drawScale * bubble.scale * bounce.getScale(.06f);
            final int save = canvas.save();
            canvas.translate(drawX, drawY);
            canvas.scale(size, size);
            glowPaint.setAlpha(Math.round((104f + bubble.focus * 65f) * drawAlpha));
            canvas.drawCircle(0f, 0f, 1.45f, glowPaint);
            final float light = Math.max(energy, .47f * bubble.focus);
            if (light > 0f) {
                final float reach = lerp(1.62f + .39f * musicLevel, 1.35f, bubble.focus);
                canvas.scale(reach, reach);
                musicGlowPaint.setAlpha(Math.round(135f * drawAlpha * light));
                canvas.drawCircle(0f, 0f, 1f, musicGlowPaint);
            }
            canvas.restoreToCount(save);
        }

        void draw(Canvas canvas, float alpha, Object source) {
            if (alpha <= 0.0f) return;
            final float radius = bubbleRadius;
            canvas.save();
            canvas.translate(drawX, drawY);
            final float scale = drawScale * bubble.scale * bounce.getScale(0.06f);
            canvas.scale(scale, scale);

            canvas.save();
            bubble.updateShape(orbitTime, reduceMotion ? 0f : musicLevel * musicPresence);
            final float rotation = bubble.shapeRotation(orbitTime);
            final float axis = (float) Math.toDegrees(bubble.stretchAngle) - rotation;
            final float ratio = 1f + bubble.stretch * .88f;
            bubble.deform(rotation, bubble.stretch);
            canvas.rotate(rotation);
            canvas.scale(radius, radius);

            final float[] px = bubble.shapeX, py = bubble.shapeY;
            final int n = ExInuGiftBubble.POINT_COUNT;
            bubblePath.rewind();
            bubblePath.moveTo(px[0], py[0]);
            for (int i = 0; i < n; i++) {
                final int previous = (i + n - 1) % n, next = (i + 1) % n, after = (i + 2) % n;
                bubblePath.cubicTo(
                        px[i] + (px[next] - px[previous]) / 6f, py[i] + (py[next] - py[previous]) / 6f,
                        px[next] - (px[after] - px[i]) / 6f, py[next] - (py[after] - py[i]) / 6f,
                        px[next], py[next]);
            }
            bubblePath.close();
            final boolean shaded = refract && lens.draw(canvas, bubblePath, source, drawX, drawY, radius*scale,
                    alpha,bubble,palette,AndroidUtilities.density);
            if (!shaded) {
                canvas.save();
                canvas.clipPath(bubblePath);
                ExInuGiftLens.warp(canvas, axis, ratio);
                gradientPaint.setAlpha(Math.round(255f * alpha));
                canvas.drawRect(-1.3f, -1.3f, 1.3f, 1.3f, gradientPaint);
                glassPaint.setAlpha(Math.round(255f * alpha * palette.highlight()));
                canvas.drawRect(-1.3f, -1.3f, 1.3f, 1.3f, glassPaint);
                // A moving reflection on the upper shoulder, plus a much
                // shorter counter-reflection near the lower edge.
                canvas.rotate(-rotation + 8f * (float) Math.sin(orbitTime * 1.41f + (id & 63)));
                canvas.save();
                canvas.translate(-.47f, -.61f);
                canvas.rotate(-41f);
                canvas.scale(.34f, .115f);
                caustic.setAlpha(Math.round(125f * alpha * palette.highlight()));
                canvas.drawOval(oval, caustic);
                canvas.restore();
                canvas.translate(.48f, .68f);
                canvas.rotate(-34f);
                canvas.scale(.22f, .072f);
                caustic.setAlpha(Math.round(77f * alpha * palette.highlight()));
                canvas.drawOval(oval, caustic);
                canvas.restore();

                rimPaint.setStrokeWidth(.035f - bubble.focus * .019f);
                rimPaint.setAlpha(Math.round((210f + 45f * musicLevel) * alpha * palette.outline()));
                canvas.drawPath(bubblePath, rimPaint);
            }
            canvas.save();
            canvas.clipPath(bubblePath);
            canvas.translate(bubble.giftX/radius,bubble.giftY/radius);
            drawMotifs(canvas,alpha);
            canvas.restore();
            canvas.restore();

            if (emojiDrawable != null) {
                canvas.translate(bubble.giftX+radius*.07f*(float)Math.sin(orbitTime*.43f),
                        bubble.giftY+radius*(float)(.06*Math.sin(orbitTime*.61+1)+.03*Math.sin(orbitTime*1.1)));
                canvas.rotate(bubble.giftRotation);
                final int sz = Math.round(radius*.95f*(1f+.2f*bubble.focus));
                emojiDrawable.setBounds(-sz / 2, -sz / 2, sz / 2, sz / 2);
                emojiDrawable.setAlpha((int) (0xFF * alpha));
                emojiDrawable.draw(canvas);
            }
            canvas.restore();
        }
    }

}
