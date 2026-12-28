/* ExInuGram. Android implementation based on Telegram-iOS ProfileGiftSparkles.
 * See ExInuGram/NOTICE.md. */
package com.exteragram.messenger.exinu.profile;

final class ExInuGiftParticles {
    static final int COUNT = 16;
    final float[] x = new float[COUNT], y = new float[COUNT], size = new float[COUNT],
        phase = new float[COUNT], tilt = new float[COUNT], spin = new float[COUNT], rate = new float[COUNT];
    private final float[] vx = new float[COUNT], vy = new float[COUNT],
        ax = new float[COUNT], ay = new float[COUNT];
    private float oldX,oldY,dx,dy,accX,accY,stir;
    private boolean ready;
    private long rng;

    private float next() {
        rng = rng*6364136223846793005L + 1442695040888963407L;
        return (rng >>> 40)/16777216f;
    }

    ExInuGiftParticles(long seed) {
        rng = seed;
        for (int i=0; i<COUNT; i++) {
            float theta=next()*6.283185f, r=.15f+.62f*(float)Math.sqrt(next());
            x[i]=r*(float)Math.cos(theta);
            y[i]=r*(float)Math.sin(theta);
            size[i]=next()<.3f ? .085f+next()*.03f : .055f+next()*.025f;
            phase[i]=next()*6.283185f;
            tilt[i]=(next()-.5f)*.9f;
            spin[i]=(next()-.5f)*.5f;
            rate[i]=.5f+.5f*next();
        }
    }

    void move(float cx,float cy,float radius,float hold,float pulse,float dt) {
        if (!ready || radius<=1 || dt<=0) {
            ready=true;
            oldX=cx; oldY=cy; dx=dy=accX=accY=0;
            return;
        }
        float kv=1-(float)Math.exp(-dt/.03), ka=1-(float)Math.exp(-dt/.05);
        float ddx=kv*((cx-oldX)/dt-dx), ddy=kv*((cy-oldY)/dt-dy);
        dx+=ddx; dy+=ddy; oldX=cx; oldY=cy;
        accX+=ka*(ddx/dt-accX); accY+=ka*(ddy/dt-accY);
        stir=(float)(Math.exp(-dt/1.6)*Math.max(.22*pulse, Math.min(1,stir+Math.hypot(accX,accY)/radius*dt*.08)));
        float flow=.08f+.9f*stir, drag=3-1.8f*stir;
        for (int i=0; i<COUNT; i++) {
            float w=size[i]>.08f ? 1.3f : .9f;
            float r=Math.max(.001f,(float)Math.hypot(x[i],y[i]));
            float wall=(6*Math.max(0,.36f+.06f*hold-r)-90*Math.max(0,r-.78f))/r;
            float whirl = 1.2f*stir;
            float u = (float)(Math.sin(x[i]*5+phase[i]*3)*Math.cos(y[i]*4-phase[i]));
            ax[i]=-.9f*accX*w/radius+drag*(-y[i]*flow+whirl*u-vx[i])+wall*x[i];
            ay[i]=-.9f*accY*w/radius+drag*(x[i]*flow+whirl*(float)Math.cos(x[i]*4+phase[i])-vy[i])+wall*y[i]+.03f*w*(1-stir);
        }
        int step=hold>.5f?2:1;
        float gap=.19f+.12f*hold;
        for (int i=0;i<COUNT;i+=step) {
            for (int j=i+step;j<COUNT;j+=step) {
                float a=x[i]-x[j], b=y[i]-y[j];
                if (a*a+b*b>=gap*gap) continue;
                float k=14*(gap/Math.max(.001f,(float)Math.sqrt(a*a+b*b))-1);
                ax[i]+=a*k; ax[j]-=a*k; ay[i]+=b*k; ay[j]-=b*k;
            }
        }
        for (int i=0; i<COUNT; i++) {
            vx[i]+=ax[i]*dt; vy[i]+=ay[i]*dt;
            float k=(float)Math.max(1,Math.hypot(vx[i],vy[i])/5);
            vx[i]/=k; vy[i]/=k;
            x[i]+=vx[i]*dt; y[i]+=vy[i]*dt;
            float f=(float)Math.max(1,Math.hypot(x[i],y[i])/.88);
            x[i]/=f; y[i]/=f;
        }
    }
}
