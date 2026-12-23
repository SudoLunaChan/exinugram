package com.itsrin.iosexp.utils;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public final class LensMath {
    public static final Curve MOVE = new Curve() { // from class: com.itsrin.iosexp.utils.LensMath.1
        @Override // com.itsrin.iosexp.utils.LensMath.Curve
        public double at(double d) {
            return LensMath.bezier(0.38d, 0.7d, 0.125d, 1.0d, d);
        }
    };
    public static final double MOVE_DURATION = 0.4d;

    public interface Curve {
        double at(double d);
    }

    public static final class Flex {
        public double sx = 1.0d;
        public double sy = 1.0d;
        public double dx = 0.0d;
        public double dy = 0.0d;
    }

    public static final class FlexAnimator {
        public double vdx;
        public double vdy;
        public double vsx;
        public double vsy;
        public double sx = 1.0d;
        public double sy = 1.0d;
        public double dx = 0.0d;
        public double dy = 0.0d;

        public boolean isSettled() {
            return Math.abs(this.sx - 1.0d) < 5.0E-4d && Math.abs(this.sy - 1.0d) < 5.0E-4d && Math.abs(this.dx) < 0.01d && Math.abs(this.dy) < 0.01d && Math.abs(this.vsx) < 0.005d && Math.abs(this.vsy) < 0.005d && Math.abs(this.vdx) < 0.1d && Math.abs(this.vdy) < 0.1d;
        }

        public void reset() {
            this.sx = 1.0d;
            this.sy = 1.0d;
            this.dx = 0.0d;
            this.dy = 0.0d;
            this.vsx = 0.0d;
            this.vsy = 0.0d;
            this.vdx = 0.0d;
            this.vdy = 0.0d;
        }

        public void step(Flex flex, double d, double d2, boolean z, double d3) {
            Spec spec = new Spec(d, d2);
            double d4 = z ? spec.trackingResponse : spec.response;
            double d5 = z ? spec.trackingDampingRatio : spec.dampingRatio;
            double dPow = Math.pow(6.283185307179586d / d4, 2.0d);
            double d6 = (d5 * 12.566370614359172d) / d4;
            double dMax = Math.max(0.0d, Math.min(d3, 0.1d));
            for (double d7 = 0.0d; dMax > d7; d7 = 0.0d) {
                double dMin = Math.min(dMax, 0.0020833333333333333d);
                double d8 = dMax - dMin;
                double d9 = -dPow;
                double d10 = (this.sx - flex.sx) * d9;
                double d11 = this.vsx;
                double d12 = d11 + ((d10 - (d6 * d11)) * dMin);
                this.vsx = d12;
                this.sx += d12 * dMin;
                double d13 = (this.sy - flex.sy) * d9;
                double d14 = this.vsy;
                double d15 = d14 + ((d13 - (d6 * d14)) * dMin);
                this.vsy = d15;
                this.sy += d15 * dMin;
                double d16 = (this.dx - flex.dx) * d9;
                double d17 = this.vdx;
                double d18 = d17 + ((d16 - (d6 * d17)) * dMin);
                this.vdx = d18;
                this.dx += d18 * dMin;
                double d19 = d9 * (this.dy - flex.dy);
                double d20 = this.vdy;
                double d21 = d20 + ((d19 - (d6 * d20)) * dMin);
                this.vdy = d21;
                this.dy += d21 * dMin;
                dMax = d8;
            }
        }
    }

    public static final class Motion {
        public double ax;
        public double ay;
        private boolean hasAcceleration;
        private boolean hasPosition;
        private boolean hasVelocity;
        private double px;
        private double py;
        private double timestamp;
        public double vx;
        public double vy;

        public void add(double d, double d2, double d3) {
            if (!this.hasPosition) {
                this.px = d;
                this.py = d2;
                this.timestamp = d3;
                this.hasPosition = true;
                return;
            }
            double d4 = d3 - this.timestamp;
            if (d4 <= 0.0d) {
                return;
            }
            double dPow = 1.0d - Math.pow(0.7d, 120.0d * d4);
            double dLerp = LensMath.lerp(dPow, this.px, d);
            double dLerp2 = LensMath.lerp(dPow, this.py, d2);
            double dLerp3 = (dLerp - this.px) / d4;
            double dLerp4 = (dLerp2 - this.py) / d4;
            if (this.hasVelocity) {
                dLerp3 = LensMath.lerp(dPow, this.vx, dLerp3);
            }
            double d5 = dLerp3;
            if (this.hasVelocity) {
                dLerp4 = LensMath.lerp(dPow, this.vy, dLerp4);
            }
            double dAbs = (Math.abs(d5) - Math.abs(this.vx)) / d4;
            double dAbs2 = (Math.abs(dLerp4) - Math.abs(this.vy)) / d4;
            if (this.hasAcceleration) {
                dAbs = LensMath.lerp(dPow, this.ax, dAbs);
            }
            double d6 = dAbs;
            if (this.hasAcceleration) {
                dAbs2 = LensMath.lerp(dPow, this.ay, dAbs2);
            }
            this.px = dLerp;
            this.py = dLerp2;
            this.timestamp = d3;
            this.vx = d5;
            this.vy = dLerp4;
            this.ax = d6;
            this.ay = dAbs2;
            this.hasVelocity = true;
            this.hasAcceleration = true;
        }
    }

    public static final class Seg {
        public static final double VELOCITY_DECAY_FACTOR = 7.0d;
        private final double carriedVelocity;
        public final double duration;
        public final double from;
        public final Curve progress;
        public final double startTime;
        public final double to;
        private final double velocityDecay;

        public Seg(double d, double d2, double d3, double d4, Curve curve, double d5) {
            this.from = d;
            this.to = d2;
            this.startTime = d3;
            double dMax = Math.max(0.0d, d4);
            this.duration = dMax;
            this.progress = curve;
            if (dMax > 0.0d) {
                this.carriedVelocity = d5 - ((d2 - d) * (((curve.at(1.0E-4d) - curve.at(0.0d)) / 1.0E-4d) / dMax));
                this.velocityDecay = 7.0d / dMax;
            } else {
                this.carriedVelocity = 0.0d;
                this.velocityDecay = 0.0d;
            }
        }

        private double carriedDisplacement(double d) {
            if (this.carriedVelocity == 0.0d) {
                return 0.0d;
            }
            double d2 = this.duration;
            double d3 = this.velocityDecay;
            double d4 = -d3;
            double d5 = d4 * d2;
            double dExp = Math.exp(d5) * d2;
            double dExp2 = Math.exp(d5) * (1.0d - (d3 * d2));
            double d6 = d2 * d2;
            return (Math.exp(d4 * d) * d) - ((((((3.0d * dExp) - (dExp2 * d2)) / d6) * d) * d) + (((((dExp2 - ((dExp * 2.0d) / d2)) / d6) * d) * d) * d));
        }

        public static Seg resting(double d, double d2) {
            return new Seg(d, d, d2, 0.0d, new Curve() { // from class: com.itsrin.iosexp.utils.LensMath.Seg.1
                @Override // com.itsrin.iosexp.utils.LensMath.Curve
                public double at(double d3) {
                    return 1.0d;
                }
            }, 0.0d);
        }

        public double endTime() {
            return this.startTime + this.duration;
        }

        public double position(double d) {
            if (this.duration <= 0.0d || d >= endTime()) {
                return this.to;
            }
            double d2 = this.startTime;
            if (d <= d2) {
                return this.from;
            }
            double d3 = d - d2;
            double dAt = this.progress.at(d3 / this.duration);
            double d4 = this.from;
            return d4 + ((this.to - d4) * dAt) + (this.carriedVelocity * carriedDisplacement(d3));
        }

        public double velocity(double d) {
            if (this.duration <= 0.0d || d >= endTime() || d < this.startTime) {
                return 0.0d;
            }
            double dMin = Math.min(1.0E-4d, this.duration * 0.25d);
            double dMax = Math.max(this.startTime, d - dMin);
            double dMin2 = Math.min(endTime(), d + dMin);
            if (dMin2 <= dMax) {
                return 0.0d;
            }
            return (position(dMin2) - position(dMax)) / (dMin2 - dMax);
        }
    }

    public static final class Spec {
        public final double dampingRatio;
        public final double movementMaxScale;
        public final double movementMinScale;
        public final double movementNormalizationFactor;
        public final double movementScalePoints;
        public final double response;
        public final double trackingDampingRatio;
        public final double trackingResponse;

        public Spec(double d, double d2) {
            double dMin = (Math.min(d, d2) - 37.0d) / 33.0d;
            double dMin2 = Math.min((Double.isNaN(dMin) || Double.isInfinite(dMin) || dMin < 0.0d) ? 0.0d : dMin, 1.0d);
            this.movementScalePoints = LensMath.lerp(dMin2, 10.0d, 100.0d);
            this.movementMinScale = LensMath.lerp(dMin2, 0.9d, 0.75d);
            this.movementMaxScale = LensMath.lerp(dMin2, 1.1d, 1.15d);
            this.movementNormalizationFactor = LensMath.lerp(dMin2, 2000.0d, 2500.0d);
            this.response = LensMath.lerp(dMin2, 0.444d, 0.5d);
            this.dampingRatio = LensMath.lerp(dMin2, 0.56d, 1.0d);
            this.trackingResponse = LensMath.lerp(dMin2, 0.444d, 0.5d);
            this.trackingDampingRatio = LensMath.lerp(dMin2, 0.56d, 0.9d);
        }

        public double[] scaleRange(double d) {
            return d <= 0.0d ? new double[]{1.0d, 1.0d} : new double[]{Math.max(this.movementMinScale, (d - this.movementScalePoints) / d), Math.min((this.movementScalePoints + d) / d, this.movementMaxScale)};
        }
    }

    public static final class Spring {
        public double v;
        public double x;

        public Spring(double d) {
            this.x = d;
        }

        public boolean settled(double d) {
            return Math.abs(this.x - d) < 0.002d && Math.abs(this.v) < 0.02d;
        }

        public void step(double d, double d2, double d3, double d4) {
            double dPow = Math.pow(6.283185307179586d / d2, 2.0d);
            double d5 = (12.566370614359172d * d3) / d2;
            double dMax = Math.max(0.0d, Math.min(d4, 0.1d));
            for (double d6 = 0.0d; dMax > d6; d6 = 0.0d) {
                double dMin = Math.min(dMax, 0.0020833333333333333d);
                dMax -= dMin;
                double d7 = this.v;
                double d8 = this.x;
                double d9 = d7 + ((((-dPow) * (d8 - d)) - (d5 * d7)) * dMin);
                this.v = d9;
                this.x = d8 + (d9 * dMin);
            }
        }
    }

    public static final class Tween {
        public Curve curve = LensMath.MOVE;
        public double dur;
        public double from;
        public double start;
        public double to;

        public Tween(double d) {
            this.from = d;
            this.to = d;
        }

        public boolean done(double d) {
            double d2 = this.dur;
            return d2 <= 0.0d || d >= this.start + d2;
        }

        public void go(double d, double d2, double d3, Curve curve) {
            this.from = value(d2);
            this.to = d;
            this.start = d2;
            this.dur = d3;
            this.curve = curve;
        }

        public void jump(double d) {
            this.from = d;
            this.to = d;
            this.dur = 0.0d;
        }

        public double value(double d) {
            double d2 = this.dur;
            if (d2 > 0.0d) {
                double d3 = this.start;
                if (d < d3 + d2) {
                    if (d <= d3) {
                        return this.from;
                    }
                    double d4 = this.from;
                    return d4 + ((this.to - d4) * this.curve.at((d - d3) / d2));
                }
            }
            return this.to;
        }
    }

    private LensMath() {
    }

    public static double bezier(double d, double d2, double d3, double d4, double d5) {
        if (d5 <= 0.0d) {
            return 0.0d;
        }
        if (d5 >= 1.0d) {
            return 1.0d;
        }
        double d9 = d5;
        for (int i = 0; i < 8; i++) {
            double dBz = bz(d, d3, d9) - d5;
            if (Math.abs(dBz) < 1.0E-7d) {
                return bz(d2, d4, d9);
            }
            double dBzSlope = bzSlope(d, d3, d9);
            if (Math.abs(dBzSlope) < 1.0E-6d) {
                break;
            }
            d9 -= dBz / dBzSlope;
        }
        double d7 = 0.0d;
        double d8 = 1.0d;
        double d10 = d5;
        for (int i2 = 0; i2 < 40; i2++) {
            double dBz2 = bz(d, d3, d10);
            if (Math.abs(dBz2 - d5) < 1.0E-7d) {
                break;
            }
            if (dBz2 < d5) {
                d7 = d10;
            } else {
                d8 = d10;
            }
            d10 = (d7 + d8) * 0.5d;
        }
        return bz(d2, d4, d10);
    }

    private static double bz(double d, double d2, double d3) {
        double d4 = 1.0d - d3;
        double d5 = 3.0d * d4;
        return (d4 * d5 * d3 * d) + (d5 * d3 * d3 * d2) + (d3 * d3 * d3);
    }

    private static double bzSlope(double d, double d2, double d3) {
        double d4 = 1.0d - d3;
        return (d4 * 3.0d * d4 * d) + (d4 * 6.0d * d3 * (d2 - d)) + (3.0d * d3 * d3 * (1.0d - d2));
    }

    public static double direction(double d) {
        if (d > 0.0d) {
            return 1.0d;
        }
        return d < 0.0d ? -1.0d : 0.0d;
    }

    public static double lerp(double d, double d2, double d3) {
        return ((1.0d - d) * d2) + (d * d3);
    }

    public static double softClamp(double d, double d2, double d3) {
        double d4 = (d3 - d2) / 3.0d;
        if (d4 <= 0.0d) {
            return Math.min(Math.max(d, d2), d3);
        }
        if (d < d2) {
            return d2 + (d4 * Math.tanh(((d - d2) * 0.55d) / d4));
        }
        return d > d3 ? d3 + (d4 * Math.tanh(((d - d3) * 0.55d) / d4)) : d;
    }

    public static Flex target(double d, double d2, double d3, double d4, double d5, double d6) {
        Spec spec = new Spec(d, d2);
        double[] dArrScaleRange = spec.scaleRange(d);
        double[] dArrScaleRange2 = spec.scaleRange(d2);
        double d7 = d5 / spec.movementNormalizationFactor;
        double d8 = d6 / spec.movementNormalizationFactor;
        Flex flex = new Flex();
        if (d7 != 0.0d && !Double.isNaN(d7)) {
            double dSoftClamp = softClamp(lerp(d7, 1.0d, dArrScaleRange[1]), dArrScaleRange[0], dArrScaleRange[1]);
            flex.sx += dSoftClamp - 1.0d;
            flex.dx += (1.0d - dSoftClamp) * 0.5d * d * direction(d3);
            flex.sy += softClamp(lerp(d7, 1.0d, dArrScaleRange2[0]), dArrScaleRange2[0], dArrScaleRange2[1]) - 1.0d;
        }
        if (d8 != 0.0d && !Double.isNaN(d8)) {
            double dSoftClamp2 = softClamp(lerp(d8, 1.0d, dArrScaleRange2[1]), dArrScaleRange2[0], dArrScaleRange2[1]);
            flex.sy += dSoftClamp2 - 1.0d;
            flex.dy += (1.0d - dSoftClamp2) * 0.5d * d2 * direction(d4);
            flex.sx += softClamp(lerp(d8, 1.0d, dArrScaleRange[0]), dArrScaleRange[0], dArrScaleRange[1]) - 1.0d;
        }
        return flex;
    }
}
