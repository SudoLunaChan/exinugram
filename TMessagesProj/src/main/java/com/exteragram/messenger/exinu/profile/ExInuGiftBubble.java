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

final class ExInuGiftBubble {

    // Android adaptation of ProfileOrbit and ProfileGiftDropPlacement.
    // All positions are relative to the avatar, in pixels.
    static final int POINT_COUNT = 48;
    static final float HIT_RADIUS = 1.07f;
    private static final float ORBIT_SPEED = .35f;
    private static final float BASE = 402f * .086f;
    private static final float[] R = {138,96,176}, T = {26,30,22}, A = {-10,14,6}, S = {26,30,22};
    private static final float[] COS = new float[POINT_COUNT], SIN = new float[POINT_COUNT];
    static {
        for (int i = 0; i < POINT_COUNT; ++i) {
            COS[i] = (float)Math.cos(i * Math.PI * 2 / POINT_COUNT);
            SIN[i] = (float)Math.sin(i * Math.PI * 2 / POINT_COUNT);
        }
    }

    static float radius(float width, float density) {
        return clamp(width * .086f, 24f * density, 38f * density);
    }

    float musicScale(float presence, float level) {
        return 1f + presence * (.02f * level + (dragging ? 0f : .12f * ripple));
    }

    float distanceToEdge(float radius, float presence, float level) {
        return radius * orbitScale * scale * musicScale(presence, level);
    }

    static float orbitWidth(float width, float spacing, float radius, int count) {
        return Math.max(0f, Math.min(radius / BASE, Math.min(width / 402f, spacing / 201f))) * 138f;
    }

    private float orbitPhase, orbitRadius, orbitHeight, orbitTilt, orbitSize;
    private float slotPhase, slotRadius, slotHeight, slotTilt, slotSize;
    float orbitX, orbitY, orbitDepth, orbitScale, orbitZ;
    final float[] shapeX = new float[POINT_COUNT], shapeY = new float[POINT_COUNT];
    float x,y,vx,vy,scale=1f,focus,pull,stretch,stretchAngle,giftX,giftY,giftRotation,depth;
    float flow, wobble, glow, scatter, vanish;
    private float scaleVelocity, axialX, axialY, pullVX, pullVY, smoothVX, smoothVY;
    private float pointerX, pointerY, targetPull, interactionTime, interactionDepth;
    private float beatAge=5f, amplitude, ripple, jelly, jellyV, popAge=5f, spring, birth, scatterV;
    boolean dragging;
    private boolean initialized;
    private int ring;

    ExInuGiftBubble(long giftId, int slot, int count) {
        setSlot(giftId, slot, count);
        approachSlot(0f, true);
    }

    void setSlot(long giftId, int slot, int count) {
        ring = slot % 3;
        slotPhase = .6f + (float)(count <= 6 ? 2*Math.PI*ring/3 + (slot/3)*Math.PI : slot*2*Math.PI/count);
        slotRadius = R[ring];
        slotHeight = (float)Math.toRadians(T[ring]);
        slotTilt = (float)Math.toRadians(A[ring]);
        slotSize = S[ring] * (count <= 3 ? 1f : Math.max(.5f, .92f - .06f*(count-4)));
        spring = 170f - 35f * (ring == 0 ? 1 : ring == 1 ? 0 : 2);
    }

    void approachSlot(float dt, boolean snap) {
        final float k = snap ? 1f : 1f - (float)Math.exp(-dt/.4f);
        orbitPhase += (float)Math.atan2(Math.sin(slotPhase-orbitPhase), Math.cos(slotPhase-orbitPhase)) * k;
        orbitRadius += (slotRadius-orbitRadius)*k;
        orbitHeight += (slotHeight-orbitHeight)*k;
        orbitTilt += (slotTilt-orbitTilt)*k;
        orbitSize += (slotSize-orbitSize)*k;
    }

    void sampleOrbit(float time, float spin, float radiusX, float radiusY) {
        float angle = orbitPhase + time * ORBIT_SPEED + spin;
        float s = (float)Math.sin(angle), c = (float)Math.cos(angle);
        float r = radiusX * orbitRadius / 138f;
        float u = r*c, v = r*s*(float)Math.sin(orbitHeight);
        float cr = (float)Math.cos(orbitTilt), sr = (float)Math.sin(orbitTilt);
        float nextX = u*cr - v*sr, nextY = u*sr + v*cr;
        // Translate the moving spring anchor and its offset together.
        if (initialized && !dragging) { x += nextX - orbitX; y += nextY - orbitY; }
        orbitX = nextX;
        orbitY = nextY;
        orbitDepth = s * (float)Math.cos(orbitHeight);
        orbitZ = orbitDepth * orbitRadius;
        orbitScale = orbitSize / BASE * (1f + .32f*orbitDepth*(1f-focus));
        final float lag = beatAge - (float)Math.hypot(orbitX, orbitY) * 138f / Math.max(1f, radiusX) / 650f;
        ripple = lag < 0f ? 0f : amplitude * (float)(Math.exp(-lag/.32f)*Math.sin(lag*13f));
        giftRotation = 5f*(float)Math.sin(time*.5f);
    }

    static float smooth(float value, float lo, float hi) {
        float t = clamp((value-lo)/(hi-lo),0,1);
        return t*t*(3-2*t);
    }

    float show(float dt, float expansion, boolean opening, boolean reduced) {
        birth += dt;
        if (reduced) { birth=2f; scatter=vanish=expansion; scatterV=0; return 1; }
        float target = opening ? smooth(expansion,.02f,.25f) : smooth(expansion,.05f,.6f);
        for (float left = dt; left > 0; left -= 1f/120) {
            float h = Math.min(left,1f/120);
            scatterV += ((target-scatter)*230 - scatterV*25)*h;
            scatter = clamp(scatter + scatterV*h,0,1);
        }
        vanish = Math.max(vanish - dt*6f, Math.max(opening ? smooth(expansion,.02f,.2f) : 0f,smooth(scatter,.25f,.7f)));
        if (birth>1.5f) return 1f;
        final double w = Math.sqrt(160 - 4.75*4.75);
        return (float)(1-Math.exp(-4.75*birth)*(Math.cos(w*birth)+4.75/w*Math.sin(w*birth)));
    }

    void updateShape(float time) { updateShape(time, 0f); }
    void updateShape(float time, float beat) {
        flow = .9f*time;
        wobble = 1.05f*(1f-.45f*focus)*Math.min(1.5f,1f+.4f*beat+.5f*Math.abs(jelly));
        glow = Math.min(1f,.25f*beat + .55f*amplitude*(float)Math.exp(-6*beatAge));
        for (int i=0; i<POINT_COUNT; i++) {
            final float a = (float)(i * Math.PI*2/POINT_COUNT);
            final float r = 1f + wobble*(float)(.050*Math.sin(2*a+.9*flow)
                    +.032*Math.sin(3*a-1.3*flow+1)+.008*Math.sin(4*a+1.7*flow+2));
            shapeX[i] = COS[i]*r;
            shapeY[i] = SIN[i]*r;
        }
    }
    float shapeRotation(float time) { return 0f; }

    // Invert the quadratic taper in the fragment equation at the silhouette.
    void deform(float direction, float amount) {
        float angle = stretchAngle - (float)Math.toRadians(direction);
        float c = (float)Math.cos(angle), s = (float)Math.sin(angle);
        for (int i=0;i<POINT_COUNT;i++) {
            float a = shapeX[i]*c+shapeY[i]*s;
            float b = (shapeY[i]*c-shapeX[i]*s)/(1+.3f*amount);
            a = 2*a*(1+.7f*amount)/(1+(float)Math.sqrt(1-.48f*amount*a))+.45f*amount;
            shapeX[i] = a*c - b*s;
            shapeY[i] = b*c + a*s;
        }
    }

    static float tether(float travelDp) {
        return travelDp > .01f ? 1f - 55f*(float)Math.tanh(travelDp/110f)/travelDp : 0f;
    }

    void update(float elapsed, float radius, boolean onOrbit) {
        if (!initialized) {
            x = orbitX;
            y = orbitY;
            vx = vy = giftX = giftY = 0f;
            scale = 1f;
            smoothVX = smoothVY = pullVX = pullVY = jelly = jellyV = 0f;
            pull = focus = axialX = axialY = scaleVelocity = stretch = giftRotation = 0f;
            if (!dragging) interactionTime = 0f;
            initialized = true;
            if (!dragging) return;
        }
        float remaining = Math.max(0f, Math.min(elapsed, 0.05f));
        while (remaining > 0f) {
            final float dt = Math.min(remaining, 1f / 120f);
            remaining -= dt;
            final float tx = dragging ? pointerX : orbitX;
            final float ty = dragging ? pointerY : orbitY;
            interactionTime = Math.max(0f, interactionTime - dt);
            float k = dragging ? 260 : 90, d = dragging ? 26 : 9;
            vx += ((tx-x)*k-vx*d)*dt;
            vy += ((ty-y)*k-vy*d)*dt;
            x += vx*dt; y += vy*dt;
            scaleVelocity += (200*((dragging?1f:0f)-focus)-15*scaleVelocity)*dt;
            focus = clamp(focus + scaleVelocity*dt,0,1);
            if (focus == 0 || focus == 1) scaleVelocity = 0f;
            popAge += dt;
            scale = (1+2*focus)*(1+.1f*(float)(Math.exp(-6*popAge)*Math.sin(16*popAge)));
            beatAge += dt;
            jellyV += (spring*(amplitude*(float)Math.exp(-6*beatAge)-jelly)-12*jellyV)*dt;
            jelly += jellyV*dt;
            float m = 1-(float)Math.exp(-dt/.05f);
            smoothVX += (vx-smoothVX)*m; smoothVY += (vy-smoothVY)*m;
            pull += ((dragging ? targetPull : 0f)-pull)*m;
            float dx=x-orbitX,dy=y-orbitY;
            float unit = Math.max(1, radius*scale*orbitScale);
            float tension = dragging ? .4f / Math.max(radius*220f/BASE,(float)Math.hypot(dx,dy)) : 0f;
            float lagX = -.03f*smoothVX/unit - dx*tension, lagY = -.03f*smoothVY/unit - dy*tension;
            pullVX += (170*(lagX-axialX)-9*pullVX)*dt;
            pullVY += (170*(lagY-axialY)-9*pullVY)*dt;
            axialX += pullVX*dt; axialY += pullVY*dt;
            stretch = .55f*(float)Math.tanh(Math.hypot(axialX,axialY)/.55);
            stretchAngle = (float)Math.atan2(axialY,axialX);
            giftX = .45f*radius*stretch*(float)Math.cos(stretchAngle);
            giftY = .45f*radius*stretch*(float)Math.sin(stretchAngle);
        }
    }

    void dragTo(float x, float y) {
        dragTo(x, y, 0f);
    }

    void dragTo(float x, float y, float amount) {
        targetPull = clamp(amount, 0f, 1f);
        if (!dragging) interactionTime = 0f;
        pointerX = x;
        pointerY = y;
        dragging = true;
    }

    void release(float velocityX, float velocityY, float maxVelocity) {
        dragging = false;
        popAge = 0f;
        vx = velocityX;
        vy = velocityY;
        limitVelocity(maxVelocity);
        interactionDepth = clamp(depth, -1f, 1f);
        retainImpulse(Math.min(1f, (float) Math.hypot(vx, vy) / Math.max(1f, maxVelocity)));
    }

    void kick(float nx, float ny, float speed, float strength) {
        beatAge = 0f;
        amplitude = clamp(strength,0f,1f);
    }

    void resolveDepth() {
        if (dragging || focus > 0.12f) {
            depth = 2f;
            return;
        }
        final float blend = Math.min(1f, interactionTime / 0.35f);
        depth = orbitDepth + (interactionDepth - orbitDepth) * blend;
    }

    private void retainImpulse(float strength) {
        if (interactionTime <= 0f || dragging) interactionDepth = clamp(depth, -1f, 1f);
        interactionTime = Math.max(interactionTime, 0.45f + strength * 0.95f);
    }

    void limitVelocity(float maxVelocity) {
        final float speed = (float) Math.hypot(vx, vy);
        if (speed > maxVelocity && speed > 0f) {
            final float k = maxVelocity / speed;
            vx *= k;
            vy *= k;
        }
    }

    void collideWith(ExInuGiftBubble other, float radius, float otherRadius, float maxVelocity) {
        if (radius <= 0f || otherRadius <= 0f || dragging && other.dragging) return;
        if (depth < -0.15f && other.depth > 0.15f || depth > 0.15f && other.depth < -0.15f) return;
        final float dx = other.x - x;
        final float dy = other.y - y;
        final float sum = radius + otherRadius;
        final float distanceSquared = dx * dx + dy * dy;
        if (distanceSquared >= sum * sum) return;
        final float distance = (float) Math.sqrt(distanceSquared);
        final float nx = distance > 0.001f ? dx / distance : 1f;
        final float ny = distance > 0.001f ? dy / distance : 0f;
        final float inverseMass = dragging ? 0f : 1f / (radius * radius);
        final float otherInverseMass = other.dragging ? 0f : 1f / (otherRadius * otherRadius);
        final float totalInverseMass = inverseMass + otherInverseMass;
        if (totalInverseMass <= 0f) return;

        final float correction = Math.max(0f, sum - distance - sum * 0.01f) * 0.85f / totalInverseMass;
        x -= nx * correction * inverseMass;
        y -= ny * correction * inverseMass;
        other.x += nx * correction * otherInverseMass;
        other.y += ny * correction * otherInverseMass;

        final float closingVelocity = (other.vx - vx) * nx + (other.vy - vy) * ny;
        if (closingVelocity >= 0f) return;
        final float impulse = -1.8f * closingVelocity / totalInverseMass;
        vx -= nx * impulse * inverseMass;
        vy -= ny * impulse * inverseMass;
        other.vx += nx * impulse * otherInverseMass;
        other.vy += ny * impulse * otherInverseMass;
        limitVelocity(maxVelocity);
        other.limitVelocity(maxVelocity);

        if (-closingVelocity > sum * 0.75f) {
            final float strength = Math.min(1f, -closingVelocity / Math.max(1f, maxVelocity * 0.65f));
            if (!dragging) retainImpulse(strength);
            if (!other.dragging) other.retainImpulse(strength);
            stretch = Math.max(stretch, 0.08f + strength * 0.16f);
            other.stretch = Math.max(other.stretch, 0.08f + strength * 0.16f);
            stretchAngle = (float) Math.atan2(ny, nx);
            other.stretchAngle = stretchAngle + (float) Math.PI;
        }
    }

    void constrain(float minX, float maxX, float minY, float maxY) {
        if (minX > maxX || minY > maxY) return;
        if (x < minX || x > maxX) {
            x = clamp(x, minX, maxX);
            vx *= -0.35f;
        }
        if (y < minY || y > maxY) {
            y = clamp(y, minY, maxY);
            vy *= -0.35f;
        }
        if (dragging) {
            pointerX = clamp(pointerX, minX, maxX);
            pointerY = clamp(pointerY, minY, maxY);
        }
    }

    void reset() {
        initialized = false;
        birth = scatter = scatterV = vanish = ripple = amplitude = 0f;
        popAge = beatAge = 5f;
        pull = targetPull = focus = 0f;
        scale = 1f;
        dragging = false;
        interactionTime = 0f;
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }

}
