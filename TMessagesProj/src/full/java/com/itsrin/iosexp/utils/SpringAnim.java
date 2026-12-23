package com.itsrin.iosexp.utils;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public final class SpringAnim {
    public static double testNow = Double.NaN;
    public double d;
    public double eps;
    public double f;
    public double t;
    public double t0;
    public double td;
    public double v;
    public double vel;
    public double vel0;
    public double w = omega();
    public double z;

    public SpringAnim(double d, double d2, double d3, double d4) {
        this.t = d;
        this.f = d;
        this.v = d;
        this.d = d2;
        this.td = Math.max(d2, 1.0d);
        this.z = d4;
        this.eps = d3;
    }

    public static double now() {
        return Double.isNaN(testNow) ? System.nanoTime() / 1000000.0d : testNow;
    }

    private double omega() {
        double d = this.z;
        return ((d >= 1.0d ? 10.5d : 8.1d / d) * 1000.0d) / this.td;
    }

    private void start(double d, double d2, double d3) {
        this.f = d;
        this.vel0 = d2;
        this.t = d3;
        this.t0 = now();
        this.td = Math.max(this.d, 1.0d);
        this.w = omega();
    }

    public double get() {
        double d = this.v;
        if (d == this.t) {
            return d;
        }
        double dNow = now() - this.t0;
        if (dNow >= this.td) {
            double d2 = this.t;
            this.v = d2;
            this.vel = 0.0d;
            return d2;
        }
        if (dNow <= 0.0d) {
            dNow = 0.0d;
        }
        double d3 = dNow / 1000.0d;
        double d4 = this.w;
        double d5 = this.f - this.t;
        double d6 = this.z;
        if (d6 >= 1.0d) {
            double d7 = this.vel0 + (d4 * d5);
            double dExp = Math.exp((-d4) * d3);
            double d8 = d5 + (d3 * d7);
            this.v = this.t + (d8 * dExp);
            this.vel = (d7 - (d4 * d8)) * dExp;
        } else {
            double d9 = d6 * d4;
            double dSqrt = d4 * Math.sqrt(1.0d - (d6 * d6));
            double d10 = d9 * d5;
            double d11 = (this.vel0 + d10) / dSqrt;
            double dExp2 = Math.exp((-d9) * d3);
            double d12 = d3 * dSqrt;
            double dCos = Math.cos(d12);
            double dSin = Math.sin(d12);
            this.v = this.t + (((d5 * dCos) + (d11 * dSin)) * dExp2);
            this.vel = dExp2 * ((((d11 * dSqrt) - d10) * dCos) - (((d5 * dSqrt) + (d9 * d11)) * dSin));
        }
        return this.v;
    }

    public void kick(double d, double d2) {
        double d3 = this.t;
        double d4 = d3 + d;
        this.v = d4;
        start(d4, d2, d3);
    }

    public boolean running() {
        return Math.abs(this.v - this.t) > 0.01d;
    }

    public void setZeta(double d) {
        this.z = d;
    }

    public void to(double d, boolean z) {
        to(d, z, Double.NaN);
    }

    public void to(double d, boolean z, double d2) {
        if (z) {
            if (Math.abs(d - this.t) < this.eps) {
                return;
            }
            if (!Double.isNaN(d2)) {
                this.d = d2;
            }
            start(get(), this.vel, d);
            return;
        }
        this.t = d;
        this.f = d;
        this.v = d;
        this.vel0 = 0.0d;
        this.vel = 0.0d;
    }
}
