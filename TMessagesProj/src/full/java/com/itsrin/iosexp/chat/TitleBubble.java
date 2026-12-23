package com.itsrin.iosexp.chat;

import android.graphics.Canvas;
import android.graphics.Rect;
import android.view.View;
import com.itsrin.iosexp.core.CapsuleClamp;
import com.itsrin.iosexp.core.StateRegistry;
import com.itsrin.iosexp.graphics.GlassPill;
import com.itsrin.iosexp.utils.HeaderMath;
import com.itsrin.iosexp.utils.Reflect;
import com.itsrin.iosexp.utils.SpringAnim;
import com.itsrin.iosexp.utils.StateMap;
import com.itsrin.iosexp.utils.Util;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Map;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public final class TitleBubble {
    private static final Rect CLIP = new Rect();
    public static final double PO_DIP = 0.06d;
    public static final double PO_HOLD_MS = 760.0d;
    public static final double PR_HOLD_MS = 760.0d;

    private TitleBubble() {
    }

    /* JADX WARN: Code duplicated, block: B:100:0x024f A[DONT_INVERT] */
    /* JADX WARN: Code duplicated, block: B:101:0x0251  */
    /* JADX WARN: Code duplicated, block: B:103:0x0262  */
    /* JADX WARN: Code duplicated, block: B:106:0x026a  */
    /* JADX WARN: Code duplicated, block: B:109:0x027c  */
    /* JADX WARN: Code duplicated, block: B:112:0x0283  */
    /* JADX WARN: Code duplicated, block: B:117:0x02ab  */
    /* JADX WARN: Code duplicated, block: B:121:0x02c8  */
    /* JADX WARN: Code duplicated, block: B:124:0x02d4  */
    /* JADX WARN: Code duplicated, block: B:126:0x02d7  */
    /* JADX WARN: Code duplicated, block: B:127:0x02dd  */
    /* JADX WARN: Code duplicated, block: B:130:0x02e6  */
    /* JADX WARN: Code duplicated, block: B:131:0x02e9  */
    /* JADX WARN: Code duplicated, block: B:134:0x02fe  */
    /* JADX WARN: Code duplicated, block: B:136:0x0304  */
    /* JADX WARN: Code duplicated, block: B:139:0x030b  */
    /* JADX WARN: Code duplicated, block: B:140:0x030d  */
    /* JADX WARN: Code duplicated, block: B:144:0x031c A[ORIG_RETURN, RETURN] */
    /* JADX WARN: Code duplicated, block: B:145:0x031d  */
    /* JADX WARN: Code duplicated, block: B:148:0x033d  */
    /* JADX WARN: Code duplicated, block: B:150:0x0352  */
    /* JADX WARN: Code duplicated, block: B:152:0x035c  */
    /* JADX WARN: Code duplicated, block: B:156:0x03a6  */
    /* JADX WARN: Code duplicated, block: B:163:0x03c6 A[Catch: all -> 0x0478, TRY_LEAVE, TryCatch #18 {all -> 0x0478, blocks: (B:161:0x03be, B:163:0x03c6), top: B:392:0x03be }] */
    /* JADX WARN: Code duplicated, block: B:165:0x03d3  */
    /* JADX WARN: Code duplicated, block: B:167:0x03e4  */
    /* JADX WARN: Code duplicated, block: B:169:0x03ea A[Catch: all -> 0x03fa, TryCatch #20 {all -> 0x03fa, blocks: (B:166:0x03d7, B:169:0x03ea, B:173:0x03fe, B:176:0x0408, B:178:0x040e, B:180:0x0414), top: B:396:0x03d7 }] */
    /* JADX WARN: Code duplicated, block: B:172:0x03fd  */
    /* JADX WARN: Code duplicated, block: B:175:0x0406 A[DONT_INVERT] */
    /* JADX WARN: Code duplicated, block: B:176:0x0408 A[Catch: all -> 0x03fa, TryCatch #20 {all -> 0x03fa, blocks: (B:166:0x03d7, B:169:0x03ea, B:173:0x03fe, B:176:0x0408, B:178:0x040e, B:180:0x0414), top: B:396:0x03d7 }] */
    /* JADX WARN: Code duplicated, block: B:177:0x040d  */
    /* JADX WARN: Code duplicated, block: B:180:0x0414 A[Catch: all -> 0x03fa, TRY_LEAVE, TryCatch #20 {all -> 0x03fa, blocks: (B:166:0x03d7, B:169:0x03ea, B:173:0x03fe, B:176:0x0408, B:178:0x040e, B:180:0x0414), top: B:396:0x03d7 }] */
    /* JADX WARN: Code duplicated, block: B:186:0x042c A[Catch: all -> 0x0474, TRY_LEAVE, TryCatch #16 {all -> 0x0474, blocks: (B:184:0x0422, B:186:0x042c), top: B:388:0x0422 }] */
    /* JADX WARN: Code duplicated, block: B:206:0x0481  */
    /* JADX WARN: Code duplicated, block: B:216:0x04af  */
    /* JADX WARN: Code duplicated, block: B:219:0x04de A[Catch: all -> 0x04e2, TRY_LEAVE, TryCatch #2 {all -> 0x04e2, blocks: (B:217:0x04d2, B:219:0x04de), top: B:360:0x04d2 }] */
    /* JADX WARN: Code duplicated, block: B:223:0x04e9  */
    /* JADX WARN: Code duplicated, block: B:226:0x0508  */
    /* JADX WARN: Code duplicated, block: B:231:0x0526 A[Catch: all -> 0x0559, TryCatch #19 {all -> 0x0559, blocks: (B:229:0x051f, B:231:0x0526, B:233:0x0549, B:235:0x0555, B:232:0x0538), top: B:394:0x051f }] */
    /* JADX WARN: Code duplicated, block: B:232:0x0538 A[Catch: all -> 0x0559, TryCatch #19 {all -> 0x0559, blocks: (B:229:0x051f, B:231:0x0526, B:233:0x0549, B:235:0x0555, B:232:0x0538), top: B:394:0x051f }] */
    /* JADX WARN: Code duplicated, block: B:235:0x0555 A[Catch: all -> 0x0559, TRY_LEAVE, TryCatch #19 {all -> 0x0559, blocks: (B:229:0x051f, B:231:0x0526, B:233:0x0549, B:235:0x0555, B:232:0x0538), top: B:394:0x051f }] */
    /* JADX WARN: Code duplicated, block: B:243:0x057b A[Catch: all -> 0x05a7, TryCatch #6 {all -> 0x05a7, blocks: (B:241:0x0569, B:243:0x057b, B:245:0x0588), top: B:368:0x0569 }] */
    /* JADX WARN: Code duplicated, block: B:251:0x05b5  */
    /* JADX WARN: Code duplicated, block: B:254:0x05d2  */
    /* JADX WARN: Code duplicated, block: B:257:0x05fe  */
    /* JADX WARN: Code duplicated, block: B:261:0x0607  */
    /* JADX WARN: Code duplicated, block: B:264:0x0618  */
    /* JADX WARN: Code duplicated, block: B:268:0x0621  */
    /* JADX WARN: Code duplicated, block: B:270:0x0625 A[ADDED_TO_REGION] */
    /* JADX WARN: Code duplicated, block: B:272:0x062c  */
    /* JADX WARN: Code duplicated, block: B:275:0x0636  */
    /* JADX WARN: Code duplicated, block: B:279:0x0644  */
    /* JADX WARN: Code duplicated, block: B:282:0x064f  */
    /* JADX WARN: Code duplicated, block: B:284:0x0679  */
    /* JADX WARN: Code duplicated, block: B:287:0x068e A[ADDED_TO_REGION] */
    /* JADX WARN: Code duplicated, block: B:289:0x06ab  */
    /* JADX WARN: Code duplicated, block: B:291:0x06c3  */
    /* JADX WARN: Code duplicated, block: B:293:0x0706 A[RETURN] */
    /* JADX WARN: Code duplicated, block: B:294:0x0707  */
    /* JADX WARN: Code duplicated, block: B:295:0x070a  */
    /* JADX WARN: Code duplicated, block: B:298:0x072c A[ADDED_TO_REGION] */
    /* JADX WARN: Code duplicated, block: B:313:0x0775  */
    /* JADX WARN: Code duplicated, block: B:317:0x0796  */
    /* JADX WARN: Code duplicated, block: B:318:0x0799  */
    /* JADX WARN: Code duplicated, block: B:322:0x07b7  */
    /* JADX WARN: Code duplicated, block: B:325:0x07c1  */
    /* JADX WARN: Code duplicated, block: B:334:0x07ea  */
    /* JADX WARN: Code duplicated, block: B:337:0x07f8  */
    /* JADX WARN: Code duplicated, block: B:339:0x07ff A[ADDED_TO_REGION] */
    /* JADX WARN: Code duplicated, block: B:343:0x0830  */
    /* JADX WARN: Code duplicated, block: B:368:0x0569 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:388:0x0422 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:392:0x03be A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:394:0x051f A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:405:0x02b9 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:406:? A[LOOP:0: B:115:0x02a5->B:406:?, LOOP_END, SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:48:0x010b A[Catch: all -> 0x0148, TryCatch #7 {all -> 0x0148, blocks: (B:45:0x00fb, B:47:0x0102, B:49:0x011e, B:51:0x0124, B:52:0x0136, B:48:0x010b), top: B:370:0x00fb }] */
    /* JADX WARN: Code duplicated, block: B:51:0x0124 A[Catch: all -> 0x0148, TryCatch #7 {all -> 0x0148, blocks: (B:45:0x00fb, B:47:0x0102, B:49:0x011e, B:51:0x0124, B:52:0x0136, B:48:0x010b), top: B:370:0x00fb }] */
    /* JADX WARN: Code duplicated, block: B:70:0x017b A[Catch: all -> 0x01f2, TryCatch #15 {all -> 0x01f2, blocks: (B:68:0x016d, B:70:0x017b, B:72:0x0197, B:73:0x01b1, B:75:0x01c9, B:78:0x01d2, B:77:0x01cf, B:66:0x0166), top: B:386:0x0166 }] */
    /* JADX WARN: Code duplicated, block: B:72:0x0197 A[Catch: all -> 0x01f2, TryCatch #15 {all -> 0x01f2, blocks: (B:68:0x016d, B:70:0x017b, B:72:0x0197, B:73:0x01b1, B:75:0x01c9, B:78:0x01d2, B:77:0x01cf, B:66:0x0166), top: B:386:0x0166 }] */
    /* JADX WARN: Code duplicated, block: B:75:0x01c9 A[Catch: all -> 0x01f2, TryCatch #15 {all -> 0x01f2, blocks: (B:68:0x016d, B:70:0x017b, B:72:0x0197, B:73:0x01b1, B:75:0x01c9, B:78:0x01d2, B:77:0x01cf, B:66:0x0166), top: B:386:0x0166 }] */
    /* JADX WARN: Code duplicated, block: B:77:0x01cf A[Catch: all -> 0x01f2, TryCatch #15 {all -> 0x01f2, blocks: (B:68:0x016d, B:70:0x017b, B:72:0x0197, B:73:0x01b1, B:75:0x01c9, B:78:0x01d2, B:77:0x01cf, B:66:0x0166), top: B:386:0x0166 }] */
    /* JADX WARN: Code duplicated, block: B:81:0x01df  */
    /* JADX WARN: Code duplicated, block: B:82:0x01ed  */
    /* JADX WARN: Code duplicated, block: B:91:0x020f  */
    /* JADX WARN: Code duplicated, block: B:95:0x0227 A[RETURN] */
    /* JADX WARN: Code duplicated, block: B:96:0x0228  */
    /* JADX WARN: Code duplicated, block: B:98:0x0240 A[ADDED_TO_REGION] */
    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r0v130 */
    /* JADX WARN: Type inference failed for: r0v86 */
    /* JADX WARN: Type inference failed for: r0v87 */
    /* JADX WARN: Type inference failed for: r11v10, types: [boolean] */
    /* JADX WARN: Type inference failed for: r11v15 */
    /* JADX WARN: Type inference failed for: r11v9 */
    /* JADX WARN: Type inference failed for: r24v0 */
    /* JADX WARN: Type inference failed for: r24v1, types: [boolean] */
    /* JADX WARN: Type inference failed for: r24v2 */
    /* JADX WARN: Type inference failed for: r35v14 */
    /* JADX WARN: Type inference failed for: r35v15 */
    /* JADX WARN: Type inference failed for: r35v21 */
    /* JADX WARN: Type inference failed for: r35v22 */
    /* JADX WARN: Type inference failed for: r35v23 */
    /* JADX WARN: Type inference failed for: r36v20 */
    /* JADX WARN: Type inference failed for: r36v21 */
    /* JADX WARN: Type inference failed for: r36v45 */
    /* JADX WARN: Unreachable blocks removed: 2, instructions: 2 */
    public static void drawBubbleBar(StateMap stateMap, View view, Canvas canvas, double d) throws Throwable {
        Throwable th = null;
        String str = null;
        String str2 = null;
        String str3 = null;
        String str4 = null;
        String str5 = null;
        int iExactW = 0;
        double dMax = 0.0d;
        double dMax2 = 0.0d;
        SpringAnim springAnimAnim = null;
        SpringAnim springAnimAnim2 = null;
        double d2 = 0.0d;
        double d3 = 0.0d;
        double dDp = 0.0d;
        double d4 = 0.0d;
        double d5 = 0.0d;
        double dMin = 0.0d;
        Double dPoState = null;
        SpringAnim springAnimAnim3 = null;
        String str6 = null;
        String str7 = null;
        boolean z = false;
        double d6 = 0.0d;
        boolean z2 = false;
        double d7 = 0.0d;
        double d8 = 0.0d;
        double d9 = 0.0d;
        boolean z3 = false;
        double dDoubleValue = 0.0d;
        double d10 = 0.0d;
        Iterator it = null;
        double left = 0.0d;
        double d11 = 0.0d;
        double height = 0.0d;
        double d12 = 0.0d;
        double d13 = 0.0d;
        String str8 = null;
        double d14 = 0.0d;
        String str9 = null;
        String str10 = null;
        boolean z4 = false;
        boolean z5 = false;
        char c = 0;
        double d15 = 0.0d;
        double dDp2 = 0.0d;
        double dActionFactor = 0.0d;
        int r35 = 0;
        double d16 = 0.0d;
        Double d17 = null;
        String str11 = null;
        String str12 = null;
        String str13 = null;
        View view2 = null;
        String str14 = null;
        String str15 = null;
        double d18 = 0.0d;
        boolean z6 = false;
        String str16 = null;
        double d19 = 0.0d;
        double d20 = 0.0d;
        double d21 = 0.0d;
        boolean zTruthy = false;
        int iDp = 0;
        double d22 = 0.0d;
        double width = 0.0d;
        double d23 = 0.0d;
        double d24 = 0.0d;
        double dRint = 0.0d;
        double dRint2 = 0.0d;
        double dRint3 = 0.0d;
        double dRint4 = 0.0d;
        boolean r24 = false;
        boolean r0 = false;
        boolean r11 = false;
        double d25 = 0.0d;
        double d26 = 0.0d;
        double dIntValue = 0.0d;
        double dIntValue2 = 0.0d;
        Double d27 = null;
        double d28 = 0.0d;
        int iRint = 0;
        int iRint2 = 0;
        int iRint3 = 0;
        int iRint4 = 0;
        double d29 = 0.0d;
        int i = 0;
        int i2 = 0;
        int iSaveLayerAlpha = 0;
        boolean r36 = false;
        int i3 = 0;
        double d30 = 0.0d;
        int i4 = 0;
        int i5 = 0;
        int i6 = 0;
        int i7 = 0;
        Double d31 = null;
        double dSqrt = 0.0d;
        boolean z7 = false;
        boolean z8 = false;
        double width2 = 0.0d;
        String str17 = null;
        Object obj = null;
        int iSavedMenuPx = 0;
        int iMenuItemsW = 0;
        double dPillBoundsW = 0.0d;
        String str18 = "menu";
        StateMap stateMapInfo = stateMap.info("cst");
        if (stateMapInfo.b("ready") && stateMapInfo.info("cfg").b("bubble")) {
            View view3 = (View) stateMap.get("cont");
            double d32 = stateMapInfo.anim("al").get();
            double dDp3 = stateMapInfo.anim("ar").get();
            if (stateMapInfo.b("lone")) {
                try {
                    View view4 = (View) stateMapInfo.get("title");
                    if (view4 == null || view4.getVisibility() != 0 || (iExactW = TextFit.exactW(view4)) <= 0) {
                        str18 = "menu";
                        view3 = view3;
                        str = "al";
                        str2 = "preview";
                        str3 = "sfe";
                        str4 = "cfg";
                        str5 = "lone";
                        d4 = d32;
                    } else {
                        int width3 = view4.getWidth();
                        if (width3 > 0) {
                            iExactW = Math.min(iExactW, width3);
                        }
                        str = "al";
                        str2 = "preview";
                        double left2 = ((double) view4.getLeft()) + ((double) view4.getPaddingLeft());
                        try {
                            double dDp4 = Util.dp(22.0d);
                            double d33 = left2 - dDp4;
                            view3 = view3;
                            double d34 = left2 + ((double) iExactW) + dDp4;
                            try {
                                View view5 = (View) stateMapInfo.get("subtitle");
                                if (view5 != null && view5.getVisibility() == 0 && view5.getAlpha() > 0.05f && !HeaderLayout.subEmptyText(view5, view5.getVisibility())) {
                                    int iExactW2 = TextFit.exactW(view5);
                                    int[] iArrGeoCols = TextFit.geoCols(view5);
                                    if (iArrGeoCols != null) {
                                        int i8 = iArrGeoCols[1];
                                        int i9 = iArrGeoCols[0];
                                        if ((i8 - i9) + 1 > iExactW2) {
                                            iExactW2 = (i8 - i9) + 1;
                                        }
                                    }
                                    if (view5.getWidth() > 0) {
                                        iExactW2 = Math.min(iExactW2, view5.getWidth());
                                    }
                                    if (iExactW2 > 0) {
                                        str5 = "lone";
                                        str18 = "menu";
                                        try {
                                            str3 = "sfe";
                                            str4 = "cfg";
                                            double left3 = ((double) view5.getLeft()) + ((double) view5.getTranslationX());
                                            if (iArrGeoCols != null) {
                                                try {
                                                    int i10 = iArrGeoCols[1];
                                                    int i11 = iArrGeoCols[0];
                                                    if (i10 >= i11) {
                                                        d5 = ((double) i11) + left3;
                                                        dMin = ((double) i10) + left3 + 1.0d;
                                                    } else {
                                                        double d35 = iExactW2;
                                                        double width4 = ((((double) view5.getWidth()) / 2.0d) + left3) - (d35 / 2.0d);
                                                        double d36 = d35 + width4;
                                                        d5 = width4;
                                                        dMin = d36;
                                                    }
                                                    if (view5.getWidth() > 0) {
                                                        double dMax3 = Math.max(d5, left3);
                                                        dMin = Math.min(dMin, left3 + ((double) view5.getWidth()));
                                                        d5 = dMax3;
                                                    }
                                                    dMax = Math.max(0.0d, d33 - (d5 - dDp4));
                                                    try {
                                                        dMax2 = Math.max(0.0d, (dMin + dDp4) - d34);
                                                    } catch (Throwable thp1) {
                                                        thp1 = thp1;
                                                        try {
                                                            Util.err("thread_capsule_sub", thp1);
                                                            dMax2 = 0.0d;
                                                        } catch (Throwable th2) {
                                                            thp1 = th2;
                                                            Util.err("thread_capsule", thp1);
                                                            d4 = d32;
                                                        }
                                                    }
                                                } catch (Throwable th3) {
                                                    th = th3;
                                                    dMax = 0.0d;
                                                    Util.err("thread_capsule_sub", th);
                                                    dMax2 = 0.0d;
                                                    springAnimAnim = stateMapInfo.anim("lone_el");
                                                    springAnimAnim2 = stateMapInfo.anim("lone_er");
                                                    if (springAnimAnim == null) {
                                                        springAnimAnim = new SpringAnim(dMax, 260.0d, 0.4d, 1.0d);
                                                        stateMapInfo.put("lone_el", springAnimAnim);
                                                    }
                                                    if (springAnimAnim2 == null) {
                                                        springAnimAnim2 = new SpringAnim(dMax2, 260.0d, 0.4d, 1.0d);
                                                        stateMapInfo.put("lone_er", springAnimAnim2);
                                                    }
                                                    springAnimAnim.to(dMax, true);
                                                    springAnimAnim2.to(dMax2, true);
                                                    d2 = d33 - springAnimAnim.get();
                                                    d3 = d34 + springAnimAnim2.get();
                                                    if (springAnimAnim.running()) {
                                                        view.postInvalidateOnAnimation();
                                                    } else {
                                                        view.postInvalidateOnAnimation();
                                                    }
                                                    dDp = Util.dp(96.0d);
                                                    if (d3 - d2 < dDp) {
                                                        double d37 = (d2 + d3) / 2.0d;
                                                        double d38 = dDp / 2.0d;
                                                        d4 = d37 - d38;
                                                        dDp3 = d37 + d38;
                                                    } else {
                                                        dDp3 = d3;
                                                        d4 = d2;
                                                    }
                                                    if (dDp3 - d4 < 1.0d) {
                                                        return;
                                                    }
                                                    dPoState = poState(stateMap, d);
                                                    springAnimAnim3 = stateMap.anim("fade");
                                                    if (springAnimAnim3 != null) {
                                                        if (springAnimAnim3 != null) {
                                                            str6 = str4;
                                                            str7 = str5;
                                                            if (stateMapInfo.info(str6).b("pfade", true)) {
                                                                z = false;
                                                            } else {
                                                                z = false;
                                                            }
                                                            d6 = stateMap.d("last_draw", 0.0d);
                                                            stateMap.put("last_draw", Double.valueOf(d));
                                                            if (d6 == 0.0d) {
                                                                LiquidPress.pulse(stateMap);
                                                            }
                                                            if (z) {
                                                                d10 = stateMap.d("reg_t", 0.0d);
                                                                it = new ArrayList<Double>(StateRegistry.PROFILES.values()).iterator();
                                                                while (it.hasNext()) {
                                                                    if (((Double) it.next()).doubleValue() > d10) {
                                                                        stateMap.put("hide_until", Double.valueOf(110.0d + d));
                                                                        break;
                                                                    }
                                                                }
                                                            }
                                                            if (z) {
                                                                z2 = false;
                                                            } else {
                                                                z2 = false;
                                                            }
                                                            if (z2) {
                                                                d7 = 170.0d;
                                                            } else {
                                                                d7 = 380.0d;
                                                            }
                                                            springAnimAnim3.d = d7;
                                                            if (z2) {
                                                                d8 = 0.0d;
                                                            } else {
                                                                d8 = 255.0d;
                                                            }
                                                            springAnimAnim3.to(d8, true);
                                                            d9 = springAnimAnim3.get() / 255.0d;
                                                            if (z2) {
                                                                view.postInvalidateOnAnimation();
                                                            } else {
                                                                view.postInvalidateOnAnimation();
                                                            }
                                                            if (d9 < 0.01d) {
                                                                return;
                                                            }
                                                            if (!z2) {
                                                            }
                                                            z3 = z2;
                                                            dDoubleValue = d9;
                                                        } else {
                                                            str7 = str5;
                                                            str6 = str4;
                                                            dDoubleValue = 1.0d;
                                                            z3 = false;
                                                        }
                                                    } else if (springAnimAnim3 != null) {
                                                        str6 = str4;
                                                        str7 = str5;
                                                        if (stateMapInfo.info(str6).b("pfade", true)) {
                                                            z = false;
                                                        } else {
                                                            z = false;
                                                        }
                                                        d6 = stateMap.d("last_draw", 0.0d);
                                                        stateMap.put("last_draw", Double.valueOf(d));
                                                        if (d6 == 0.0d) {
                                                            LiquidPress.pulse(stateMap);
                                                        }
                                                        if (z) {
                                                            d10 = stateMap.d("reg_t", 0.0d);
                                                            it = new ArrayList<Double>(StateRegistry.PROFILES.values()).iterator();
                                                            while (it.hasNext()) {
                                                                if (((Double) it.next()).doubleValue() > d10) {
                                                                    stateMap.put("hide_until", Double.valueOf(110.0d + d));
                                                                    break;
                                                                }
                                                            }
                                                        }
                                                        if (z) {
                                                            z2 = false;
                                                        } else {
                                                            z2 = false;
                                                        }
                                                        if (z2) {
                                                            d7 = 170.0d;
                                                        } else {
                                                            d7 = 380.0d;
                                                        }
                                                        springAnimAnim3.d = d7;
                                                        if (z2) {
                                                            d8 = 0.0d;
                                                        } else {
                                                            d8 = 255.0d;
                                                        }
                                                        springAnimAnim3.to(d8, true);
                                                        d9 = springAnimAnim3.get() / 255.0d;
                                                        if (z2) {
                                                            view.postInvalidateOnAnimation();
                                                        } else {
                                                            view.postInvalidateOnAnimation();
                                                        }
                                                        if (d9 < 0.01d) {
                                                            return;
                                                        }
                                                        if (!z2) {
                                                        }
                                                        z3 = z2;
                                                        dDoubleValue = d9;
                                                    } else {
                                                        str7 = str5;
                                                        str6 = str4;
                                                        dDoubleValue = 1.0d;
                                                        z3 = false;
                                                    }
                                                    left = ((double) view3.getLeft()) + ((double) view3.getTranslationX());
                                                    if (stateMapInfo.b("has_back")) {
                                                        dPillBoundsW = ((double) ((BackChip.pillBoundsW(stateMap) - Util.dp(6.0d)) + Util.dp(6.0d))) - left;
                                                        if (d4 < dPillBoundsW) {
                                                            if (dDp3 < ((double) Util.dp(46.0d)) + dPillBoundsW) {
                                                                dDp3 = dPillBoundsW + ((double) Util.dp(46.0d));
                                                            }
                                                            d4 = dPillBoundsW;
                                                        }
                                                    }
                                                    int iSafeInt = Util.safeInt(Reflect.callStatic(Reflect.cls(HeaderLayout.AB_NAME), "getCurrentActionBarHeight", new Object[0]), 0);
                                                    int iDp2 = Util.dp(46.0d);
                                                    d11 = iDp2;
                                                    double d39 = d11 / 2.0d;
                                                    height = ((double) (view.getHeight() - Math.floorDiv(iSafeInt + iDp2, 2))) + d39;
                                                    double d40 = (0.16d * dDoubleValue) + 0.84d;
                                                    if (stateMap.anim("pulse").running()) {
                                                        view.postInvalidateOnAnimation();
                                                    }
                                                    d12 = d4 + left;
                                                    d13 = dDp3 + left;
                                                    str8 = str3;
                                                    try {
                                                        if (stateMap.d(str8, 0.0d) <= 0.002d) {
                                                            try {
                                                                if (HeaderAvatar.actionFactor(view) <= 0.002d) {
                                                                    width2 = view.getWidth();
                                                                    str17 = str18;
                                                                    obj = stateMapInfo.get(str17);
                                                                    if (obj == null) {
                                                                        str9 = str8;
                                                                        try {
                                                                            Object obj2 = Reflect.get(view, str17);
                                                                            stateMapInfo.put(str17, obj2);
                                                                            obj = obj2;
                                                                        } catch (Throwable th4) {
                                                                            th = th4;
                                                                            str10 = str2;
                                                                            z4 = true;
                                                                            d14 = 0.0d;
                                                                            z5 = false;
                                                                            c = 2;
                                                                            Util.err("capsule_clamp", th);
                                                                            d15 = d13;
                                                                            dDp2 = d12;
                                                                            dActionFactor = HeaderAvatar.actionFactor(view);
                                                                            if (dActionFactor > 0.002d) {
                                                                                z7 = z4;
                                                                                d16 = height;
                                                                                d17 = dPoState;
                                                                                str11 = str6;
                                                                                str12 = "ar";
                                                                                str14 = str9;
                                                                                str15 = str10;
                                                                                z8 = z5;
                                                                                str16 = str7;
                                                                                d19 = d14;
                                                                                d18 = d11;
                                                                                str13 = str;
                                                                                view2 = view3;
                                                                                try {
                                                                                    double[] dArrActionBounds = HeaderAvatar.actionBounds(stateMap, view, dDp2, d15, dActionFactor);
                                                                                    dDp2 = dArrActionBounds[z8 ? 1 : 0];
                                                                                    d15 = dArrActionBounds[z7 ? 1 : 0];
                                                                                    r35 = z7 ? 1 : 0;
                                                                                    z6 = z8;
                                                                                    if (dActionFactor < 0.999d) {
                                                                                        view.postInvalidateOnAnimation();
                                                                                        r35 = z7 ? 1 : 0;
                                                                                        z6 = z8;
                                                                                    }
                                                                                } catch (Throwable th5) {
                                                                                    Util.err("action_bounds", th5);
                                                                                    r35 = z7 ? 1 : 0;
                                                                                    z6 = z8;
                                                                                }
                                                                            } else {
                                                                                r35 = z4 ? 1 : 0;
                                                                                d16 = height;
                                                                                d17 = dPoState;
                                                                                str11 = str6;
                                                                                str12 = "ar";
                                                                                str13 = str;
                                                                                view2 = view3;
                                                                                str14 = str9;
                                                                                str15 = str10;
                                                                                d18 = d11;
                                                                                z6 = z5;
                                                                                str16 = str7;
                                                                                d19 = d14;
                                                                            }
                                                                            d20 = stateMap.d(str14, d19);
                                                                            if (dActionFactor > 0.002d) {
                                                                                d20 *= 1.0d - dActionFactor;
                                                                            }
                                                                            d21 = d20;
                                                                            zTruthy = StateMap.truthy(Boolean.valueOf(ChatSearch.srchOn()));
                                                                            if (d21 > 0.002d) {
                                                                                try {
                                                                                    double width5 = view.getWidth();
                                                                                    if (zTruthy) {
                                                                                        dDp2 += (((double) Util.dp(6.0d)) - dDp2) * d21;
                                                                                        iDp = Util.dp(60.0d);
                                                                                    } else {
                                                                                        dDp2 += (((double) Util.dp(58.0d)) - dDp2) * d21;
                                                                                        iDp = Util.dp(6.0d);
                                                                                    }
                                                                                    d15 += ((width5 - ((double) iDp)) - d15) * d21;
                                                                                    if (d21 < 0.999d) {
                                                                                        view.postInvalidateOnAnimation();
                                                                                    }
                                                                                } catch (Throwable th6) {
                                                                                    Util.err("search_bounds", th6);
                                                                                }
                                                                            }
                                                                            d22 = (dDp2 + d15) / 2.0d;
                                                                            if (stateMap.b(str15)) {
                                                                                try {
                                                                                    width = (((double) view.getWidth()) / 2.0d) - d22;
                                                                                    if (Math.abs(width) > 1.5d) {
                                                                                        view2.setTranslationX(view2.getTranslationX() + ((float) width));
                                                                                        stateMap.put("pv_tx", Double.valueOf(stateMap.d("pv_tx", d19) + width));
                                                                                        d22 += width;
                                                                                        dDp2 += width;
                                                                                        d15 += width;
                                                                                    }
                                                                                } catch (Throwable th7) {
                                                                                    Util.err("preview_center", th7);
                                                                                }
                                                                            }
                                                                            if (stateMap.b("ent_f")) {
                                                                                try {
                                                                                    double[] dArrEntAxes = LiquidPress.entAxes(stateMap, (d15 - dDp2) / ((double) Util.dp(1.0d)), d18 / ((double) Util.dp(1.0d)));
                                                                                    double d41 = dArrEntAxes[z6 ? 1 : 0];
                                                                                    d24 = dArrEntAxes[r35];
                                                                                    d23 = d41;
                                                                                } catch (Throwable unused) {
                                                                                    d23 = 1.0d;
                                                                                    d24 = 1.0d;
                                                                                }
                                                                            } else {
                                                                                d23 = 1.0d;
                                                                                d24 = 1.0d;
                                                                            }
                                                                            double d42 = ((d15 - dDp2) / 2.0d) * d40 * d23;
                                                                            double d43 = d39 * d40 * d24;
                                                                            dRint = Math.rint(d22 - d42);
                                                                            dRint2 = Math.rint(d16 - d43);
                                                                            dRint3 = Math.rint(d22 + d42);
                                                                            dRint4 = Math.rint(d16 + d43);
                                                                            if (dActionFactor <= 0.002d) {
                                                                                r24 = z6;
                                                                            } else {
                                                                                r24 = z6;
                                                                            }
                                                                            threadClip(stateMapInfo, view2, left, dRint, dRint3, r24);
                                                                            if (dActionFactor <= 0.002d) {
                                                                                r0 = z6;
                                                                            } else {
                                                                                r0 = z6;
                                                                            }
                                                                            if (!r0) {
                                                                                r11 = z6;
                                                                            } else {
                                                                                r11 = z6;
                                                                            }
                                                                            if (stateMapInfo.b(str16)) {
                                                                                d25 = d16;
                                                                                HeaderAvatar.centerBarTitle(stateMap, view, d25, r11);
                                                                            } else {
                                                                                d25 = d16;
                                                                                HeaderAvatar.centerBarTitle(stateMap, view, d25, r11);
                                                                            }
                                                                            if (r0) {
                                                                                d26 = 255.0d;
                                                                                double[] dArrLqRect = LiquidPress.lqRect(stateMap, view, "title", dRint, dRint2, dRint3, dRint4);
                                                                                double d44 = dArrLqRect[z6 ? 1 : 0];
                                                                                double d45 = dArrLqRect[r35];
                                                                                double d46 = dArrLqRect[c];
                                                                                double d47 = dArrLqRect[3];
                                                                                dSqrt = Math.sqrt(d23 * d24);
                                                                                if (d17 != null) {
                                                                                    dSqrt = (d17.doubleValue() * 0.5d) + 1.0d;
                                                                                }
                                                                                double[] dArr = new double[4];
                                                                                dArr[z6 ? 1 : 0] = d44;
                                                                                dArr[r35] = d45;
                                                                                dArr[c] = d46;
                                                                                dArr[3] = d47;
                                                                                LiquidPress.lqText(stateMap, view, stateMapInfo, dArr, dSqrt);
                                                                                dRint = d44;
                                                                                dRint2 = d45;
                                                                                dIntValue2 = d46;
                                                                                dIntValue = d47;
                                                                            } else {
                                                                                d26 = 255.0d;
                                                                                LiquidPress.lqReleaseInfo(stateMap);
                                                                                LiquidPress.lqTextReset(stateMap, stateMapInfo);
                                                                                dIntValue = dRint4;
                                                                                dIntValue2 = dRint3;
                                                                            }
                                                                            if (d17 != null) {
                                                                                Object[] objArrPoBlob = poBlob(view, d17.doubleValue(), dRint, dRint2, dIntValue2, dIntValue);
                                                                                dRint = ((Integer) objArrPoBlob[z6 ? 1 : 0]).intValue();
                                                                                dRint2 = ((Integer) objArrPoBlob[r35]).intValue();
                                                                                dIntValue2 = ((Integer) objArrPoBlob[c]).intValue();
                                                                                dIntValue = ((Integer) objArrPoBlob[3]).intValue();
                                                                                d31 = (Double) objArrPoBlob[4];
                                                                                dDoubleValue = ((Double) objArrPoBlob[5]).doubleValue();
                                                                                view.postInvalidateOnAnimation();
                                                                                if (dDoubleValue < 0.01d) {
                                                                                    return;
                                                                                } else {
                                                                                    d27 = d31;
                                                                                }
                                                                            } else {
                                                                                d27 = null;
                                                                            }
                                                                            d28 = dDoubleValue;
                                                                            iRint = (int) Math.rint(dRint);
                                                                            iRint2 = (int) Math.rint(dRint2);
                                                                            iRint3 = (int) Math.rint(dIntValue2);
                                                                            iRint4 = (int) Math.rint(dIntValue);
                                                                            if (d28 >= 0.99d) {
                                                                                d29 = d28;
                                                                                i = iRint;
                                                                                i2 = iRint3;
                                                                                iSaveLayerAlpha = HeaderLayout.AT_MOST;
                                                                                r36 = z6;
                                                                            } else {
                                                                                d29 = d28;
                                                                                i = iRint;
                                                                                i2 = iRint3;
                                                                                iSaveLayerAlpha = HeaderLayout.AT_MOST;
                                                                                r36 = z6;
                                                                            }
                                                                            StateMap stateMapInfo2 = stateMap.info("bub");
                                                                            Object obj3 = stateMap.get("parent");
                                                                            boolean zB = stateMapInfo.info(str11).b("glass");
                                                                            if (r36) {
                                                                                d30 = 1.0d;
                                                                            } else {
                                                                                d30 = d29;
                                                                            }
                                                                            i4 = i2;
                                                                            i5 = iSaveLayerAlpha;
                                                                            try {
                                                                                GlassPill.drawPill(stateMapInfo2, view, obj3, canvas, i, iRint2, i2, iRint4, zB, d30, d27);
                                                                                if (r11) {
                                                                                    double d48 = i;
                                                                                    double d49 = iRint2;
                                                                                    double d50 = i4;
                                                                                    double d51 = iRint4;
                                                                                    if (r36) {
                                                                                        d29 = 1.0d;
                                                                                    }
                                                                                    i7 = iRint4;
                                                                                    i6 = i5;
                                                                                    try {
                                                                                        LiquidPress.lqHighlight(stateMap, view, canvas, "title", d48, d49, d50, d51, d29, false);
                                                                                    } catch (Throwable th8) {
                                                                                        th = th8;
                                                                                        i3 = i6;
                                                                                        if (r36) {
                                                                                            canvas.restoreToCount(i3);
                                                                                        }
                                                                                        throw th;
                                                                                    }
                                                                                } else {
                                                                                    i6 = i5;
                                                                                    i7 = iRint4;
                                                                                }
                                                                                if (r36) {
                                                                                    canvas.restoreToCount(i6);
                                                                                }
                                                                                if (zTruthy) {
                                                                                    stateMap.put("srch_pr", Double.valueOf(i4));
                                                                                    ChatSearch.srchDraw(stateMap, view, canvas, i, iRint2, i4, i7, d25, d21);
                                                                                }
                                                                                if (stateMapInfo.anim(str13).running()) {
                                                                                }
                                                                                view.postInvalidateOnAnimation();
                                                                            } catch (Throwable th9) {
                                                                                th = th9;
                                                                                i3 = i5;
                                                                            }
                                                                        }
                                                                    } else {
                                                                        str9 = str8;
                                                                    }
                                                                    if (obj != null) {
                                                                        iSavedMenuPx = Math.max(0, HeaderLayout.menuItemsW(stateMapInfo, obj) - Util.dp(2.0d));
                                                                    } else {
                                                                        iSavedMenuPx = 0;
                                                                    }
                                                                    if (stateMapInfo.b("saved")) {
                                                                        if (obj != null) {
                                                                            iMenuItemsW = HeaderLayout.menuItemsW(stateMapInfo, obj);
                                                                        } else {
                                                                            iMenuItemsW = 0;
                                                                        }
                                                                        iSavedMenuPx = LiquidPress.savedMenuPx(iMenuItemsW);
                                                                    }
                                                                    if (iSavedMenuPx <= 0) {
                                                                    }
                                                                    d14 = 0.0d;
                                                                    str10 = str2;
                                                                    if (width2 > 0.0d) {
                                                                        try {
                                                                            if (CapsuleClamp.applies(stateMap.b(str10))) {
                                                                                c = 2;
                                                                                try {
                                                                                    double[] dArrSides = CapsuleClamp.sides(d12, d13, Util.dp(46.0d) + (Util.dp(6.0d) * 2), (width2 - ((double) Math.max(Util.dp(46.0d), iSavedMenuPx))) - ((double) (Util.dp(6.0d) * 2)), Util.dp(46.0d));
                                                                                    z5 = false;
                                                                                    try {
                                                                                        d12 = dArrSides[0];
                                                                                        z4 = true;
                                                                                        try {
                                                                                            d13 = dArrSides[1];
                                                                                        } catch (Throwable th10) {
                                                                                            th = th10;
                                                                                            Util.err("capsule_clamp", th);
                                                                                        }
                                                                                    } catch (Throwable th11) {
                                                                                        th = th11;
                                                                                        z4 = true;
                                                                                    }
                                                                                } catch (Throwable th12) {
                                                                                    th = th12;
                                                                                    z4 = true;
                                                                                    z5 = false;
                                                                                }
                                                                            }
                                                                        } catch (Throwable th13) {
                                                                            th = th13;
                                                                            z4 = true;
                                                                            z5 = false;
                                                                            c = 2;
                                                                            Util.err("capsule_clamp", th);
                                                                            d15 = d13;
                                                                            dDp2 = d12;
                                                                            dActionFactor = HeaderAvatar.actionFactor(view);
                                                                            if (dActionFactor > 0.002d) {
                                                                                z7 = z4;
                                                                                d16 = height;
                                                                                d17 = dPoState;
                                                                                str11 = str6;
                                                                                str12 = "ar";
                                                                                str14 = str9;
                                                                                str15 = str10;
                                                                                z8 = z5;
                                                                                str16 = str7;
                                                                                d19 = d14;
                                                                                d18 = d11;
                                                                                str13 = str;
                                                                                view2 = view3;
                                                                                double[] dArrActionBounds2 = HeaderAvatar.actionBounds(stateMap, view, dDp2, d15, dActionFactor);
                                                                                dDp2 = dArrActionBounds2[z8 ? 1 : 0];
                                                                                d15 = dArrActionBounds2[z7 ? 1 : 0];
                                                                                r35 = z7 ? 1 : 0;
                                                                                z6 = z8;
                                                                                if (dActionFactor < 0.999d) {
                                                                                    view.postInvalidateOnAnimation();
                                                                                    r35 = z7 ? 1 : 0;
                                                                                    z6 = z8;
                                                                                }
                                                                            } else {
                                                                                r35 = z4 ? 1 : 0;
                                                                                d16 = height;
                                                                                d17 = dPoState;
                                                                                str11 = str6;
                                                                                str12 = "ar";
                                                                                str13 = str;
                                                                                view2 = view3;
                                                                                str14 = str9;
                                                                                str15 = str10;
                                                                                d18 = d11;
                                                                                z6 = z5;
                                                                                str16 = str7;
                                                                                d19 = d14;
                                                                            }
                                                                            d20 = stateMap.d(str14, d19);
                                                                            if (dActionFactor > 0.002d) {
                                                                                d20 *= 1.0d - dActionFactor;
                                                                            }
                                                                            d21 = d20;
                                                                            zTruthy = StateMap.truthy(Boolean.valueOf(ChatSearch.srchOn()));
                                                                            if (d21 > 0.002d) {
                                                                                double width6 = view.getWidth();
                                                                                if (zTruthy) {
                                                                                    dDp2 += (((double) Util.dp(6.0d)) - dDp2) * d21;
                                                                                    iDp = Util.dp(60.0d);
                                                                                } else {
                                                                                    dDp2 += (((double) Util.dp(58.0d)) - dDp2) * d21;
                                                                                    iDp = Util.dp(6.0d);
                                                                                }
                                                                                d15 += ((width6 - ((double) iDp)) - d15) * d21;
                                                                                if (d21 < 0.999d) {
                                                                                    view.postInvalidateOnAnimation();
                                                                                }
                                                                            }
                                                                            d22 = (dDp2 + d15) / 2.0d;
                                                                            if (stateMap.b(str15)) {
                                                                                width = (((double) view.getWidth()) / 2.0d) - d22;
                                                                                if (Math.abs(width) > 1.5d) {
                                                                                    view2.setTranslationX(view2.getTranslationX() + ((float) width));
                                                                                    stateMap.put("pv_tx", Double.valueOf(stateMap.d("pv_tx", d19) + width));
                                                                                    d22 += width;
                                                                                    dDp2 += width;
                                                                                    d15 += width;
                                                                                }
                                                                            }
                                                                            if (stateMap.b("ent_f")) {
                                                                                double[] dArrEntAxes2 = LiquidPress.entAxes(stateMap, (d15 - dDp2) / ((double) Util.dp(1.0d)), d18 / ((double) Util.dp(1.0d)));
                                                                                double d410 = dArrEntAxes2[z6 ? 1 : 0];
                                                                                d24 = dArrEntAxes2[r35];
                                                                                d23 = d410;
                                                                            } else {
                                                                                d23 = 1.0d;
                                                                                d24 = 1.0d;
                                                                            }
                                                                            double d411 = ((d15 - dDp2) / 2.0d) * d40 * d23;
                                                                            double d412 = d39 * d40 * d24;
                                                                            dRint = Math.rint(d22 - d411);
                                                                            dRint2 = Math.rint(d16 - d412);
                                                                            dRint3 = Math.rint(d22 + d411);
                                                                            dRint4 = Math.rint(d16 + d412);
                                                                            if (dActionFactor <= 0.002d) {
                                                                                r24 = z6;
                                                                            } else {
                                                                                r24 = z6;
                                                                            }
                                                                            threadClip(stateMapInfo, view2, left, dRint, dRint3, r24);
                                                                            if (dActionFactor <= 0.002d) {
                                                                                r0 = z6;
                                                                            } else {
                                                                                r0 = z6;
                                                                            }
                                                                            if (!r0) {
                                                                                r11 = z6;
                                                                            } else {
                                                                                r11 = z6;
                                                                            }
                                                                            if (stateMapInfo.b(str16)) {
                                                                                d25 = d16;
                                                                                HeaderAvatar.centerBarTitle(stateMap, view, d25, r11);
                                                                            } else {
                                                                                d25 = d16;
                                                                                HeaderAvatar.centerBarTitle(stateMap, view, d25, r11);
                                                                            }
                                                                            if (r0) {
                                                                                d26 = 255.0d;
                                                                                double[] dArrLqRect2 = LiquidPress.lqRect(stateMap, view, "title", dRint, dRint2, dRint3, dRint4);
                                                                                double d413 = dArrLqRect2[z6 ? 1 : 0];
                                                                                double d414 = dArrLqRect2[r35];
                                                                                double d415 = dArrLqRect2[c];
                                                                                double d416 = dArrLqRect2[3];
                                                                                dSqrt = Math.sqrt(d23 * d24);
                                                                                if (d17 != null) {
                                                                                    dSqrt = (d17.doubleValue() * 0.5d) + 1.0d;
                                                                                }
                                                                                double[] dArr2 = new double[4];
                                                                                dArr2[z6 ? 1 : 0] = d413;
                                                                                dArr2[r35] = d414;
                                                                                dArr2[c] = d415;
                                                                                dArr2[3] = d416;
                                                                                LiquidPress.lqText(stateMap, view, stateMapInfo, dArr2, dSqrt);
                                                                                dRint = d413;
                                                                                dRint2 = d414;
                                                                                dIntValue2 = d415;
                                                                                dIntValue = d416;
                                                                            } else {
                                                                                d26 = 255.0d;
                                                                                LiquidPress.lqReleaseInfo(stateMap);
                                                                                LiquidPress.lqTextReset(stateMap, stateMapInfo);
                                                                                dIntValue = dRint4;
                                                                                dIntValue2 = dRint3;
                                                                            }
                                                                            if (d17 != null) {
                                                                                Object[] objArrPoBlob2 = poBlob(view, d17.doubleValue(), dRint, dRint2, dIntValue2, dIntValue);
                                                                                dRint = ((Integer) objArrPoBlob2[z6 ? 1 : 0]).intValue();
                                                                                dRint2 = ((Integer) objArrPoBlob2[r35]).intValue();
                                                                                dIntValue2 = ((Integer) objArrPoBlob2[c]).intValue();
                                                                                dIntValue = ((Integer) objArrPoBlob2[3]).intValue();
                                                                                d31 = (Double) objArrPoBlob2[4];
                                                                                dDoubleValue = ((Double) objArrPoBlob2[5]).doubleValue();
                                                                                view.postInvalidateOnAnimation();
                                                                                if (dDoubleValue < 0.01d) {
                                                                                    return;
                                                                                } else {
                                                                                    d27 = d31;
                                                                                }
                                                                            } else {
                                                                                d27 = null;
                                                                            }
                                                                            d28 = dDoubleValue;
                                                                            iRint = (int) Math.rint(dRint);
                                                                            iRint2 = (int) Math.rint(dRint2);
                                                                            iRint3 = (int) Math.rint(dIntValue2);
                                                                            iRint4 = (int) Math.rint(dIntValue);
                                                                            if (d28 >= 0.99d) {
                                                                                d29 = d28;
                                                                                i = iRint;
                                                                                i2 = iRint3;
                                                                                iSaveLayerAlpha = HeaderLayout.AT_MOST;
                                                                                r36 = z6;
                                                                            } else {
                                                                                d29 = d28;
                                                                                i = iRint;
                                                                                i2 = iRint3;
                                                                                iSaveLayerAlpha = HeaderLayout.AT_MOST;
                                                                                r36 = z6;
                                                                            }
                                                                            StateMap stateMapInfo3 = stateMap.info("bub");
                                                                            Object obj4 = stateMap.get("parent");
                                                                            boolean zB2 = stateMapInfo.info(str11).b("glass");
                                                                            if (r36) {
                                                                                d30 = 1.0d;
                                                                            } else {
                                                                                d30 = d29;
                                                                            }
                                                                            i4 = i2;
                                                                            i5 = iSaveLayerAlpha;
                                                                            GlassPill.drawPill(stateMapInfo3, view, obj4, canvas, i, iRint2, i2, iRint4, zB2, d30, d27);
                                                                            if (r11) {
                                                                                double d417 = i;
                                                                                double d418 = iRint2;
                                                                                double d52 = i4;
                                                                                double d53 = iRint4;
                                                                                if (r36) {
                                                                                    d29 = 1.0d;
                                                                                }
                                                                                i7 = iRint4;
                                                                                i6 = i5;
                                                                                LiquidPress.lqHighlight(stateMap, view, canvas, "title", d417, d418, d52, d53, d29, false);
                                                                            } else {
                                                                                i6 = i5;
                                                                                i7 = iRint4;
                                                                            }
                                                                            if (r36) {
                                                                                canvas.restoreToCount(i6);
                                                                            }
                                                                            if (zTruthy) {
                                                                                stateMap.put("srch_pr", Double.valueOf(i4));
                                                                                ChatSearch.srchDraw(stateMap, view, canvas, i, iRint2, i4, i7, d25, d21);
                                                                            }
                                                                            if (stateMapInfo.anim(str13).running()) {
                                                                            }
                                                                            view.postInvalidateOnAnimation();
                                                                        }
                                                                    }
                                                                    z4 = true;
                                                                    z5 = false;
                                                                    c = 2;
                                                                } else {
                                                                    str9 = str8;
                                                                }
                                                                str10 = str2;
                                                                z4 = true;
                                                                d14 = 0.0d;
                                                                z5 = false;
                                                                c = 2;
                                                            } catch (Throwable th14) {
                                                                th = th14;
                                                                str9 = str8;
                                                            }
                                                        } else {
                                                            str9 = str8;
                                                            str10 = str2;
                                                            z4 = true;
                                                            d14 = 0.0d;
                                                            z5 = false;
                                                            c = 2;
                                                        }
                                                    } catch (Throwable th15) {
                                                        th = th15;
                                                        d14 = 0.0d;
                                                        str9 = str8;
                                                        str10 = str2;
                                                    }
                                                    d15 = d13;
                                                    dDp2 = d12;
                                                    dActionFactor = HeaderAvatar.actionFactor(view);
                                                    if (dActionFactor > 0.002d) {
                                                        z7 = z4;
                                                        d16 = height;
                                                        d17 = dPoState;
                                                        str11 = str6;
                                                        str12 = "ar";
                                                        str14 = str9;
                                                        str15 = str10;
                                                        z8 = z5;
                                                        str16 = str7;
                                                        d19 = d14;
                                                        d18 = d11;
                                                        str13 = str;
                                                        view2 = view3;
                                                        double[] dArrActionBounds3 = HeaderAvatar.actionBounds(stateMap, view, dDp2, d15, dActionFactor);
                                                        dDp2 = dArrActionBounds3[z8 ? 1 : 0];
                                                        d15 = dArrActionBounds3[z7 ? 1 : 0];
                                                        r35 = z7 ? 1 : 0;
                                                        z6 = z8;
                                                        if (dActionFactor < 0.999d) {
                                                            view.postInvalidateOnAnimation();
                                                            r35 = z7 ? 1 : 0;
                                                            z6 = z8;
                                                        }
                                                    } else {
                                                        r35 = z4 ? 1 : 0;
                                                        d16 = height;
                                                        d17 = dPoState;
                                                        str11 = str6;
                                                        str12 = "ar";
                                                        str13 = str;
                                                        view2 = view3;
                                                        str14 = str9;
                                                        str15 = str10;
                                                        d18 = d11;
                                                        z6 = z5;
                                                        str16 = str7;
                                                        d19 = d14;
                                                    }
                                                    d20 = stateMap.d(str14, d19);
                                                    if (dActionFactor > 0.002d) {
                                                        d20 *= 1.0d - dActionFactor;
                                                    }
                                                    d21 = d20;
                                                    zTruthy = StateMap.truthy(Boolean.valueOf(ChatSearch.srchOn()));
                                                    if (d21 > 0.002d) {
                                                        double width7 = view.getWidth();
                                                        if (zTruthy) {
                                                            dDp2 += (((double) Util.dp(6.0d)) - dDp2) * d21;
                                                            iDp = Util.dp(60.0d);
                                                        } else {
                                                            dDp2 += (((double) Util.dp(58.0d)) - dDp2) * d21;
                                                            iDp = Util.dp(6.0d);
                                                        }
                                                        d15 += ((width7 - ((double) iDp)) - d15) * d21;
                                                        if (d21 < 0.999d) {
                                                            view.postInvalidateOnAnimation();
                                                        }
                                                    }
                                                    d22 = (dDp2 + d15) / 2.0d;
                                                    if (stateMap.b(str15)) {
                                                        width = (((double) view.getWidth()) / 2.0d) - d22;
                                                        if (Math.abs(width) > 1.5d) {
                                                            view2.setTranslationX(view2.getTranslationX() + ((float) width));
                                                            stateMap.put("pv_tx", Double.valueOf(stateMap.d("pv_tx", d19) + width));
                                                            d22 += width;
                                                            dDp2 += width;
                                                            d15 += width;
                                                        }
                                                    }
                                                    if (stateMap.b("ent_f")) {
                                                        double[] dArrEntAxes3 = LiquidPress.entAxes(stateMap, (d15 - dDp2) / ((double) Util.dp(1.0d)), d18 / ((double) Util.dp(1.0d)));
                                                        double d419 = dArrEntAxes3[z6 ? 1 : 0];
                                                        d24 = dArrEntAxes3[r35];
                                                        d23 = d419;
                                                    } else {
                                                        d23 = 1.0d;
                                                        d24 = 1.0d;
                                                    }
                                                    double d4110 = ((d15 - dDp2) / 2.0d) * d40 * d23;
                                                    double d4111 = d39 * d40 * d24;
                                                    dRint = Math.rint(d22 - d4110);
                                                    dRint2 = Math.rint(d16 - d4111);
                                                    dRint3 = Math.rint(d22 + d4110);
                                                    dRint4 = Math.rint(d16 + d4111);
                                                    if (dActionFactor <= 0.002d) {
                                                        r24 = z6;
                                                    } else {
                                                        r24 = z6;
                                                    }
                                                    threadClip(stateMapInfo, view2, left, dRint, dRint3, r24);
                                                    if (dActionFactor <= 0.002d) {
                                                        r0 = z6;
                                                    } else {
                                                        r0 = z6;
                                                    }
                                                    if (!r0) {
                                                        r11 = z6;
                                                    } else {
                                                        r11 = z6;
                                                    }
                                                    if (stateMapInfo.b(str16)) {
                                                        d25 = d16;
                                                        HeaderAvatar.centerBarTitle(stateMap, view, d25, r11);
                                                    } else {
                                                        d25 = d16;
                                                        HeaderAvatar.centerBarTitle(stateMap, view, d25, r11);
                                                    }
                                                    if (r0) {
                                                        d26 = 255.0d;
                                                        double[] dArrLqRect3 = LiquidPress.lqRect(stateMap, view, "title", dRint, dRint2, dRint3, dRint4);
                                                        double d4112 = dArrLqRect3[z6 ? 1 : 0];
                                                        double d4113 = dArrLqRect3[r35];
                                                        double d4114 = dArrLqRect3[c];
                                                        double d4115 = dArrLqRect3[3];
                                                        dSqrt = Math.sqrt(d23 * d24);
                                                        if (d17 != null) {
                                                            dSqrt = (d17.doubleValue() * 0.5d) + 1.0d;
                                                        }
                                                        double[] dArr3 = new double[4];
                                                        dArr3[z6 ? 1 : 0] = d4112;
                                                        dArr3[r35] = d4113;
                                                        dArr3[c] = d4114;
                                                        dArr3[3] = d4115;
                                                        LiquidPress.lqText(stateMap, view, stateMapInfo, dArr3, dSqrt);
                                                        dRint = d4112;
                                                        dRint2 = d4113;
                                                        dIntValue2 = d4114;
                                                        dIntValue = d4115;
                                                    } else {
                                                        d26 = 255.0d;
                                                        LiquidPress.lqReleaseInfo(stateMap);
                                                        LiquidPress.lqTextReset(stateMap, stateMapInfo);
                                                        dIntValue = dRint4;
                                                        dIntValue2 = dRint3;
                                                    }
                                                    if (d17 != null) {
                                                        Object[] objArrPoBlob3 = poBlob(view, d17.doubleValue(), dRint, dRint2, dIntValue2, dIntValue);
                                                        dRint = ((Integer) objArrPoBlob3[z6 ? 1 : 0]).intValue();
                                                        dRint2 = ((Integer) objArrPoBlob3[r35]).intValue();
                                                        dIntValue2 = ((Integer) objArrPoBlob3[c]).intValue();
                                                        dIntValue = ((Integer) objArrPoBlob3[3]).intValue();
                                                        d31 = (Double) objArrPoBlob3[4];
                                                        dDoubleValue = ((Double) objArrPoBlob3[5]).doubleValue();
                                                        view.postInvalidateOnAnimation();
                                                        if (dDoubleValue < 0.01d) {
                                                            return;
                                                        } else {
                                                            d27 = d31;
                                                        }
                                                    } else {
                                                        d27 = null;
                                                    }
                                                    d28 = dDoubleValue;
                                                    iRint = (int) Math.rint(dRint);
                                                    iRint2 = (int) Math.rint(dRint2);
                                                    iRint3 = (int) Math.rint(dIntValue2);
                                                    iRint4 = (int) Math.rint(dIntValue);
                                                    if (d28 >= 0.99d) {
                                                        d29 = d28;
                                                        i = iRint;
                                                        i2 = iRint3;
                                                        iSaveLayerAlpha = HeaderLayout.AT_MOST;
                                                        r36 = z6;
                                                    } else {
                                                        d29 = d28;
                                                        i = iRint;
                                                        i2 = iRint3;
                                                        iSaveLayerAlpha = HeaderLayout.AT_MOST;
                                                        r36 = z6;
                                                    }
                                                    try {
                                                        StateMap stateMapInfo4 = stateMap.info("bub");
                                                        Object obj5 = stateMap.get("parent");
                                                        boolean zB3 = stateMapInfo.info(str11).b("glass");
                                                        if (r36) {
                                                            d30 = 1.0d;
                                                        } else {
                                                            d30 = d29;
                                                        }
                                                        i4 = i2;
                                                        i5 = iSaveLayerAlpha;
                                                        GlassPill.drawPill(stateMapInfo4, view, obj5, canvas, i, iRint2, i2, iRint4, zB3, d30, d27);
                                                        if (r11) {
                                                            double d4116 = i;
                                                            double d4117 = iRint2;
                                                            double d54 = i4;
                                                            double d55 = iRint4;
                                                            if (r36) {
                                                                d29 = 1.0d;
                                                            }
                                                            i7 = iRint4;
                                                            i6 = i5;
                                                            LiquidPress.lqHighlight(stateMap, view, canvas, "title", d4116, d4117, d54, d55, d29, false);
                                                        } else {
                                                            i6 = i5;
                                                            i7 = iRint4;
                                                        }
                                                        if (r36) {
                                                            canvas.restoreToCount(i6);
                                                        }
                                                        if (zTruthy) {
                                                            stateMap.put("srch_pr", Double.valueOf(i4));
                                                            ChatSearch.srchDraw(stateMap, view, canvas, i, iRint2, i4, i7, d25, d21);
                                                        }
                                                        if (stateMapInfo.anim(str13).running()) {
                                                        }
                                                        view.postInvalidateOnAnimation();
                                                    } catch (Throwable th16) {
                                                        th = th16;
                                                        i3 = iSaveLayerAlpha;
                                                    }
                                                }
                                            } else {
                                                double d310 = iExactW2;
                                                double width8 = ((((double) view5.getWidth()) / 2.0d) + left3) - (d310 / 2.0d);
                                                double d311 = d310 + width8;
                                                d5 = width8;
                                                dMin = d311;
                                                if (view5.getWidth() > 0) {
                                                    double dMax4 = Math.max(d5, left3);
                                                    dMin = Math.min(dMin, left3 + ((double) view5.getWidth()));
                                                    d5 = dMax4;
                                                }
                                                dMax = Math.max(0.0d, d33 - (d5 - dDp4));
                                                dMax2 = Math.max(0.0d, (dMin + dDp4) - d34);
                                            }
                                        } catch (Throwable th17) {
                                            th = th17;
                                            str3 = "sfe";
                                            str4 = "cfg";
                                        }
                                    }
                                    springAnimAnim = stateMapInfo.anim("lone_el");
                                    springAnimAnim2 = stateMapInfo.anim("lone_er");
                                    if (springAnimAnim == null) {
                                        springAnimAnim = new SpringAnim(dMax, 260.0d, 0.4d, 1.0d);
                                        stateMapInfo.put("lone_el", springAnimAnim);
                                    }
                                    if (springAnimAnim2 == null) {
                                        springAnimAnim2 = new SpringAnim(dMax2, 260.0d, 0.4d, 1.0d);
                                        stateMapInfo.put("lone_er", springAnimAnim2);
                                    }
                                    springAnimAnim.to(dMax, true);
                                    springAnimAnim2.to(dMax2, true);
                                    d2 = d33 - springAnimAnim.get();
                                    d3 = d34 + springAnimAnim2.get();
                                    if (springAnimAnim.running() || springAnimAnim2.running()) {
                                        view.postInvalidateOnAnimation();
                                    }
                                    dDp = Util.dp(96.0d);
                                    if (d3 - d2 < dDp) {
                                        double d312 = (d2 + d3) / 2.0d;
                                        double d313 = dDp / 2.0d;
                                        d4 = d312 - d313;
                                        dDp3 = d312 + d313;
                                    } else {
                                        dDp3 = d3;
                                        d4 = d2;
                                    }
                                }
                                str18 = "menu";
                                str3 = "sfe";
                                str4 = "cfg";
                                str5 = "lone";
                                dMax = 0.0d;
                            } catch (Throwable th18) {
                                th = th18;
                                str18 = "menu";
                                str3 = "sfe";
                                str4 = "cfg";
                                str5 = "lone";
                            }
                            dMax2 = 0.0d;
                            springAnimAnim = stateMapInfo.anim("lone_el");
                            springAnimAnim2 = stateMapInfo.anim("lone_er");
                            if (springAnimAnim == null) {
                                springAnimAnim = new SpringAnim(dMax, 260.0d, 0.4d, 1.0d);
                                stateMapInfo.put("lone_el", springAnimAnim);
                            }
                            if (springAnimAnim2 == null) {
                                springAnimAnim2 = new SpringAnim(dMax2, 260.0d, 0.4d, 1.0d);
                                stateMapInfo.put("lone_er", springAnimAnim2);
                            }
                            springAnimAnim.to(dMax, true);
                            springAnimAnim2.to(dMax2, true);
                            d2 = d33 - springAnimAnim.get();
                            d3 = d34 + springAnimAnim2.get();
                            if (springAnimAnim.running()) {
                                view.postInvalidateOnAnimation();
                            } else {
                                view.postInvalidateOnAnimation();
                            }
                            dDp = Util.dp(96.0d);
                            if (d3 - d2 < dDp) {
                                double d314 = (d2 + d3) / 2.0d;
                                double d315 = dDp / 2.0d;
                                d4 = d314 - d315;
                                dDp3 = d314 + d315;
                            } else {
                                dDp3 = d3;
                                d4 = d2;
                            }
                        } catch (Throwable th19) {
                            th = th19;
                            str3 = "sfe";
                            str4 = "cfg";
                            str5 = "lone";
                            Util.err("thread_capsule", th);
                            d4 = d32;
                            if (dDp3 - d4 < 1.0d) {
                                return;
                            }
                            dPoState = poState(stateMap, d);
                            springAnimAnim3 = stateMap.anim("fade");
                            if (springAnimAnim3 != null) {
                                if (springAnimAnim3 != null) {
                                    str6 = str4;
                                    str7 = str5;
                                    if (stateMapInfo.info(str6).b("pfade", true)) {
                                        z = false;
                                    } else {
                                        z = false;
                                    }
                                    d6 = stateMap.d("last_draw", 0.0d);
                                    stateMap.put("last_draw", Double.valueOf(d));
                                    if (d6 == 0.0d) {
                                        LiquidPress.pulse(stateMap);
                                    }
                                    if (z) {
                                        d10 = stateMap.d("reg_t", 0.0d);
                                        it = new ArrayList<Double>(StateRegistry.PROFILES.values()).iterator();
                                        while (it.hasNext()) {
                                            if (((Double) it.next()).doubleValue() > d10) {
                                                stateMap.put("hide_until", Double.valueOf(110.0d + d));
                                                break;
                                            }
                                        }
                                    }
                                    if (z) {
                                        z2 = false;
                                    } else {
                                        z2 = false;
                                    }
                                    if (z2) {
                                        d7 = 170.0d;
                                    } else {
                                        d7 = 380.0d;
                                    }
                                    springAnimAnim3.d = d7;
                                    if (z2) {
                                        d8 = 0.0d;
                                    } else {
                                        d8 = 255.0d;
                                    }
                                    springAnimAnim3.to(d8, true);
                                    d9 = springAnimAnim3.get() / 255.0d;
                                    if (z2) {
                                        view.postInvalidateOnAnimation();
                                    } else {
                                        view.postInvalidateOnAnimation();
                                    }
                                    if (d9 < 0.01d) {
                                        return;
                                    }
                                    if (!z2) {
                                    }
                                    z3 = z2;
                                    dDoubleValue = d9;
                                } else {
                                    str7 = str5;
                                    str6 = str4;
                                    dDoubleValue = 1.0d;
                                    z3 = false;
                                }
                            } else if (springAnimAnim3 != null) {
                                str6 = str4;
                                str7 = str5;
                                if (stateMapInfo.info(str6).b("pfade", true)) {
                                    z = false;
                                } else {
                                    z = false;
                                }
                                d6 = stateMap.d("last_draw", 0.0d);
                                stateMap.put("last_draw", Double.valueOf(d));
                                if (d6 == 0.0d) {
                                    LiquidPress.pulse(stateMap);
                                }
                                if (z) {
                                    d10 = stateMap.d("reg_t", 0.0d);
                                    it = new ArrayList<Double>(StateRegistry.PROFILES.values()).iterator();
                                    while (it.hasNext()) {
                                        if (((Double) it.next()).doubleValue() > d10) {
                                            stateMap.put("hide_until", Double.valueOf(110.0d + d));
                                            break;
                                        }
                                    }
                                }
                                if (z) {
                                    z2 = false;
                                } else {
                                    z2 = false;
                                }
                                if (z2) {
                                    d7 = 170.0d;
                                } else {
                                    d7 = 380.0d;
                                }
                                springAnimAnim3.d = d7;
                                if (z2) {
                                    d8 = 0.0d;
                                } else {
                                    d8 = 255.0d;
                                }
                                springAnimAnim3.to(d8, true);
                                d9 = springAnimAnim3.get() / 255.0d;
                                if (z2) {
                                    view.postInvalidateOnAnimation();
                                } else {
                                    view.postInvalidateOnAnimation();
                                }
                                if (d9 < 0.01d) {
                                    return;
                                }
                                if (!z2) {
                                }
                                z3 = z2;
                                dDoubleValue = d9;
                            } else {
                                str7 = str5;
                                str6 = str4;
                                dDoubleValue = 1.0d;
                                z3 = false;
                            }
                            left = ((double) view3.getLeft()) + ((double) view3.getTranslationX());
                            if (stateMapInfo.b("has_back")) {
                                dPillBoundsW = ((double) ((BackChip.pillBoundsW(stateMap) - Util.dp(6.0d)) + Util.dp(6.0d))) - left;
                                if (d4 < dPillBoundsW) {
                                    if (dDp3 < ((double) Util.dp(46.0d)) + dPillBoundsW) {
                                        dDp3 = dPillBoundsW + ((double) Util.dp(46.0d));
                                    }
                                    d4 = dPillBoundsW;
                                }
                            }
                            int iSafeInt2 = Util.safeInt(Reflect.callStatic(Reflect.cls(HeaderLayout.AB_NAME), "getCurrentActionBarHeight", new Object[0]), 0);
                            int iDp3 = Util.dp(46.0d);
                            d11 = iDp3;
                            double d316 = d11 / 2.0d;
                            height = ((double) (view.getHeight() - Math.floorDiv(iSafeInt2 + iDp3, 2))) + d316;
                            double d420 = (0.16d * dDoubleValue) + 0.84d;
                            if (stateMap.anim("pulse").running()) {
                                view.postInvalidateOnAnimation();
                            }
                            d12 = d4 + left;
                            d13 = dDp3 + left;
                            str8 = str3;
                            if (stateMap.d(str8, 0.0d) <= 0.002d) {
                                if (HeaderAvatar.actionFactor(view) <= 0.002d) {
                                    width2 = view.getWidth();
                                    str17 = str18;
                                    obj = stateMapInfo.get(str17);
                                    if (obj == null) {
                                        str9 = str8;
                                        Object obj6 = Reflect.get(view, str17);
                                        stateMapInfo.put(str17, obj6);
                                        obj = obj6;
                                    } else {
                                        str9 = str8;
                                    }
                                    if (obj != null) {
                                        iSavedMenuPx = Math.max(0, HeaderLayout.menuItemsW(stateMapInfo, obj) - Util.dp(2.0d));
                                    } else {
                                        iSavedMenuPx = 0;
                                    }
                                    if (stateMapInfo.b("saved")) {
                                        if (obj != null) {
                                            iMenuItemsW = HeaderLayout.menuItemsW(stateMapInfo, obj);
                                        } else {
                                            iMenuItemsW = 0;
                                        }
                                        iSavedMenuPx = LiquidPress.savedMenuPx(iMenuItemsW);
                                    }
                                    if (iSavedMenuPx <= 0) {
                                    }
                                    d14 = 0.0d;
                                    str10 = str2;
                                    if (width2 > 0.0d) {
                                        if (CapsuleClamp.applies(stateMap.b(str10))) {
                                            c = 2;
                                            double[] dArrSides2 = CapsuleClamp.sides(d12, d13, Util.dp(46.0d) + (Util.dp(6.0d) * 2), (width2 - ((double) Math.max(Util.dp(46.0d), iSavedMenuPx))) - ((double) (Util.dp(6.0d) * 2)), Util.dp(46.0d));
                                            z5 = false;
                                            d12 = dArrSides2[0];
                                            z4 = true;
                                            d13 = dArrSides2[1];
                                        }
                                    }
                                    z4 = true;
                                    z5 = false;
                                    c = 2;
                                } else {
                                    str9 = str8;
                                }
                                str10 = str2;
                                z4 = true;
                                d14 = 0.0d;
                                z5 = false;
                                c = 2;
                            } else {
                                str9 = str8;
                                str10 = str2;
                                z4 = true;
                                d14 = 0.0d;
                                z5 = false;
                                c = 2;
                            }
                            d15 = d13;
                            dDp2 = d12;
                            dActionFactor = HeaderAvatar.actionFactor(view);
                            if (dActionFactor > 0.002d) {
                                z7 = z4;
                                d16 = height;
                                d17 = dPoState;
                                str11 = str6;
                                str12 = "ar";
                                str14 = str9;
                                str15 = str10;
                                z8 = z5;
                                str16 = str7;
                                d19 = d14;
                                d18 = d11;
                                str13 = str;
                                view2 = view3;
                                double[] dArrActionBounds4 = HeaderAvatar.actionBounds(stateMap, view, dDp2, d15, dActionFactor);
                                dDp2 = dArrActionBounds4[z8 ? 1 : 0];
                                d15 = dArrActionBounds4[z7 ? 1 : 0];
                                r35 = z7 ? 1 : 0;
                                z6 = z8;
                                if (dActionFactor < 0.999d) {
                                    view.postInvalidateOnAnimation();
                                    r35 = z7 ? 1 : 0;
                                    z6 = z8;
                                }
                            } else {
                                r35 = z4 ? 1 : 0;
                                d16 = height;
                                d17 = dPoState;
                                str11 = str6;
                                str12 = "ar";
                                str13 = str;
                                view2 = view3;
                                str14 = str9;
                                str15 = str10;
                                d18 = d11;
                                z6 = z5;
                                str16 = str7;
                                d19 = d14;
                            }
                            d20 = stateMap.d(str14, d19);
                            if (dActionFactor > 0.002d) {
                                d20 *= 1.0d - dActionFactor;
                            }
                            d21 = d20;
                            zTruthy = StateMap.truthy(Boolean.valueOf(ChatSearch.srchOn()));
                            if (d21 > 0.002d) {
                                double width9 = view.getWidth();
                                if (zTruthy) {
                                    dDp2 += (((double) Util.dp(6.0d)) - dDp2) * d21;
                                    iDp = Util.dp(60.0d);
                                } else {
                                    dDp2 += (((double) Util.dp(58.0d)) - dDp2) * d21;
                                    iDp = Util.dp(6.0d);
                                }
                                d15 += ((width9 - ((double) iDp)) - d15) * d21;
                                if (d21 < 0.999d) {
                                    view.postInvalidateOnAnimation();
                                }
                            }
                            d22 = (dDp2 + d15) / 2.0d;
                            if (stateMap.b(str15)) {
                                width = (((double) view.getWidth()) / 2.0d) - d22;
                                if (Math.abs(width) > 1.5d) {
                                    view2.setTranslationX(view2.getTranslationX() + ((float) width));
                                    stateMap.put("pv_tx", Double.valueOf(stateMap.d("pv_tx", d19) + width));
                                    d22 += width;
                                    dDp2 += width;
                                    d15 += width;
                                }
                            }
                            if (stateMap.b("ent_f")) {
                                double[] dArrEntAxes4 = LiquidPress.entAxes(stateMap, (d15 - dDp2) / ((double) Util.dp(1.0d)), d18 / ((double) Util.dp(1.0d)));
                                double d4118 = dArrEntAxes4[z6 ? 1 : 0];
                                d24 = dArrEntAxes4[r35];
                                d23 = d4118;
                            } else {
                                d23 = 1.0d;
                                d24 = 1.0d;
                            }
                            double d4119 = ((d15 - dDp2) / 2.0d) * d420 * d23;
                            double d41110 = d316 * d420 * d24;
                            dRint = Math.rint(d22 - d4119);
                            dRint2 = Math.rint(d16 - d41110);
                            dRint3 = Math.rint(d22 + d4119);
                            dRint4 = Math.rint(d16 + d41110);
                            if (dActionFactor <= 0.002d) {
                                r24 = z6;
                            } else {
                                r24 = z6;
                            }
                            threadClip(stateMapInfo, view2, left, dRint, dRint3, r24);
                            if (dActionFactor <= 0.002d) {
                                r0 = z6;
                            } else {
                                r0 = z6;
                            }
                            if (!r0) {
                                r11 = z6;
                            } else {
                                r11 = z6;
                            }
                            if (stateMapInfo.b(str16)) {
                                d25 = d16;
                                HeaderAvatar.centerBarTitle(stateMap, view, d25, r11);
                            } else {
                                d25 = d16;
                                HeaderAvatar.centerBarTitle(stateMap, view, d25, r11);
                            }
                            if (r0) {
                                d26 = 255.0d;
                                double[] dArrLqRect4 = LiquidPress.lqRect(stateMap, view, "title", dRint, dRint2, dRint3, dRint4);
                                double d41111 = dArrLqRect4[z6 ? 1 : 0];
                                double d41112 = dArrLqRect4[r35];
                                double d41113 = dArrLqRect4[c];
                                double d41114 = dArrLqRect4[3];
                                dSqrt = Math.sqrt(d23 * d24);
                                if (d17 != null) {
                                    dSqrt = (d17.doubleValue() * 0.5d) + 1.0d;
                                }
                                double[] dArr4 = new double[4];
                                dArr4[z6 ? 1 : 0] = d41111;
                                dArr4[r35] = d41112;
                                dArr4[c] = d41113;
                                dArr4[3] = d41114;
                                LiquidPress.lqText(stateMap, view, stateMapInfo, dArr4, dSqrt);
                                dRint = d41111;
                                dRint2 = d41112;
                                dIntValue2 = d41113;
                                dIntValue = d41114;
                            } else {
                                d26 = 255.0d;
                                LiquidPress.lqReleaseInfo(stateMap);
                                LiquidPress.lqTextReset(stateMap, stateMapInfo);
                                dIntValue = dRint4;
                                dIntValue2 = dRint3;
                            }
                            if (d17 != null) {
                                Object[] objArrPoBlob4 = poBlob(view, d17.doubleValue(), dRint, dRint2, dIntValue2, dIntValue);
                                dRint = ((Integer) objArrPoBlob4[z6 ? 1 : 0]).intValue();
                                dRint2 = ((Integer) objArrPoBlob4[r35]).intValue();
                                dIntValue2 = ((Integer) objArrPoBlob4[c]).intValue();
                                dIntValue = ((Integer) objArrPoBlob4[3]).intValue();
                                d31 = (Double) objArrPoBlob4[4];
                                dDoubleValue = ((Double) objArrPoBlob4[5]).doubleValue();
                                view.postInvalidateOnAnimation();
                                if (dDoubleValue < 0.01d) {
                                    return;
                                } else {
                                    d27 = d31;
                                }
                            } else {
                                d27 = null;
                            }
                            d28 = dDoubleValue;
                            iRint = (int) Math.rint(dRint);
                            iRint2 = (int) Math.rint(dRint2);
                            iRint3 = (int) Math.rint(dIntValue2);
                            iRint4 = (int) Math.rint(dIntValue);
                            if (d28 >= 0.99d) {
                                d29 = d28;
                                i = iRint;
                                i2 = iRint3;
                                iSaveLayerAlpha = HeaderLayout.AT_MOST;
                                r36 = z6;
                            } else {
                                d29 = d28;
                                i = iRint;
                                i2 = iRint3;
                                iSaveLayerAlpha = HeaderLayout.AT_MOST;
                                r36 = z6;
                            }
                            StateMap stateMapInfo5 = stateMap.info("bub");
                            Object obj7 = stateMap.get("parent");
                            boolean zB4 = stateMapInfo.info(str11).b("glass");
                            if (r36) {
                                d30 = 1.0d;
                            } else {
                                d30 = d29;
                            }
                            i4 = i2;
                            i5 = iSaveLayerAlpha;
                            GlassPill.drawPill(stateMapInfo5, view, obj7, canvas, i, iRint2, i2, iRint4, zB4, d30, d27);
                            if (r11) {
                                double d41115 = i;
                                double d41116 = iRint2;
                                double d56 = i4;
                                double d57 = iRint4;
                                if (r36) {
                                    d29 = 1.0d;
                                }
                                i7 = iRint4;
                                i6 = i5;
                                LiquidPress.lqHighlight(stateMap, view, canvas, "title", d41115, d41116, d56, d57, d29, false);
                            } else {
                                i6 = i5;
                                i7 = iRint4;
                            }
                            if (r36) {
                                canvas.restoreToCount(i6);
                            }
                            if (zTruthy) {
                                stateMap.put("srch_pr", Double.valueOf(i4));
                                ChatSearch.srchDraw(stateMap, view, canvas, i, iRint2, i4, i7, d25, d21);
                            }
                            if (stateMapInfo.anim(str13).running()) {
                            }
                            view.postInvalidateOnAnimation();
                        }
                    }
                } catch (Throwable th20) {
                    th = th20;
                    str = "al";
                    str2 = "preview";
                }
            } else {
                str18 = "menu";
                view3 = view3;
                str = "al";
                str2 = "preview";
                str3 = "sfe";
                str4 = "cfg";
                str5 = "lone";
                d4 = d32;
            }
            if (dDp3 - d4 < 1.0d) {
                return;
            }
            dPoState = poState(stateMap, d);
            springAnimAnim3 = stateMap.anim("fade");
            if (springAnimAnim3 != null || dPoState == null) {
                if (springAnimAnim3 != null) {
                    str6 = str4;
                    str7 = str5;
                    if (stateMapInfo.info(str6).b("pfade", true) || stateMapInfo.b(str7)) {
                        z = false;
                    } else {
                        z = true;
                    }
                    d6 = stateMap.d("last_draw", 0.0d);
                    stateMap.put("last_draw", Double.valueOf(d));
                    if (d6 == 0.0d) {
                        LiquidPress.pulse(stateMap);
                    }
                    if (z && d - d6 > 600.0d) {
                        d10 = stateMap.d("reg_t", 0.0d);
                        it = new ArrayList<Double>(StateRegistry.PROFILES.values()).iterator();
                        while (it.hasNext()) {
                            if (((Double) it.next()).doubleValue() > d10) {
                                stateMap.put("hide_until", Double.valueOf(110.0d + d));
                                break;
                            }
                        }
                    }
                    if (z || d >= stateMap.d("hide_until", 0.0d)) {
                        z2 = false;
                    } else {
                        z2 = true;
                    }
                    if (z2) {
                        d7 = 170.0d;
                    } else {
                        d7 = 380.0d;
                    }
                    springAnimAnim3.d = d7;
                    if (z2) {
                        d8 = 0.0d;
                    } else {
                        d8 = 255.0d;
                    }
                    springAnimAnim3.to(d8, true);
                    d9 = springAnimAnim3.get() / 255.0d;
                    if (z2 || springAnimAnim3.running()) {
                        view.postInvalidateOnAnimation();
                    }
                    if (d9 < 0.01d) {
                        return;
                    }
                    if (!z2 && d9 < 0.22d) {
                        return;
                    }
                    z3 = z2;
                    dDoubleValue = d9;
                }
                left = ((double) view3.getLeft()) + ((double) view3.getTranslationX());
                if (stateMapInfo.b("has_back")) {
                    dPillBoundsW = ((double) ((BackChip.pillBoundsW(stateMap) - Util.dp(6.0d)) + Util.dp(6.0d))) - left;
                    if (d4 < dPillBoundsW) {
                        if (dDp3 < ((double) Util.dp(46.0d)) + dPillBoundsW) {
                            dDp3 = dPillBoundsW + ((double) Util.dp(46.0d));
                        }
                        d4 = dPillBoundsW;
                    }
                }
                int iSafeInt3 = Util.safeInt(Reflect.callStatic(Reflect.cls(HeaderLayout.AB_NAME), "getCurrentActionBarHeight", new Object[0]), 0);
                int iDp4 = Util.dp(46.0d);
                d11 = iDp4;
                double d317 = d11 / 2.0d;
                height = ((double) (view.getHeight() - Math.floorDiv(iSafeInt3 + iDp4, 2))) + d317;
                double d421 = (0.16d * dDoubleValue) + 0.84d;
                if (stateMap.anim("pulse").running()) {
                    view.postInvalidateOnAnimation();
                }
                d12 = d4 + left;
                d13 = dDp3 + left;
                str8 = str3;
                if (stateMap.d(str8, 0.0d) <= 0.002d) {
                    if (HeaderAvatar.actionFactor(view) <= 0.002d) {
                        width2 = view.getWidth();
                        str17 = str18;
                        obj = stateMapInfo.get(str17);
                        if (obj == null) {
                            str9 = str8;
                            Object obj8 = Reflect.get(view, str17);
                            stateMapInfo.put(str17, obj8);
                            obj = obj8;
                        } else {
                            str9 = str8;
                        }
                        if (obj != null) {
                            iSavedMenuPx = Math.max(0, HeaderLayout.menuItemsW(stateMapInfo, obj) - Util.dp(2.0d));
                        } else {
                            iSavedMenuPx = 0;
                        }
                        if (stateMapInfo.b("saved")) {
                            if (obj != null) {
                                iMenuItemsW = HeaderLayout.menuItemsW(stateMapInfo, obj);
                            } else {
                                iMenuItemsW = 0;
                            }
                            iSavedMenuPx = LiquidPress.savedMenuPx(iMenuItemsW);
                        }
                        if (iSavedMenuPx <= 0 || stateMapInfo.b(str7)) {
                            d14 = 0.0d;
                            str10 = str2;
                            if (width2 > 0.0d) {
                                if (CapsuleClamp.applies(stateMap.b(str10))) {
                                    c = 2;
                                    double[] dArrSides3 = CapsuleClamp.sides(d12, d13, Util.dp(46.0d) + (Util.dp(6.0d) * 2), (width2 - ((double) Math.max(Util.dp(46.0d), iSavedMenuPx))) - ((double) (Util.dp(6.0d) * 2)), Util.dp(46.0d));
                                    z5 = false;
                                    d12 = dArrSides3[0];
                                    z4 = true;
                                    d13 = dArrSides3[1];
                                }
                            }
                            z4 = true;
                        }
                        z5 = false;
                        c = 2;
                    } else {
                        str9 = str8;
                    }
                    str10 = str2;
                    z4 = true;
                    d14 = 0.0d;
                    z5 = false;
                    c = 2;
                } else {
                    str9 = str8;
                    str10 = str2;
                    z4 = true;
                    d14 = 0.0d;
                    z5 = false;
                    c = 2;
                }
                d15 = d13;
                dDp2 = d12;
                dActionFactor = HeaderAvatar.actionFactor(view);
                if (dActionFactor > 0.002d) {
                    z7 = z4;
                    d16 = height;
                    d17 = dPoState;
                    str11 = str6;
                    str12 = "ar";
                    str14 = str9;
                    str15 = str10;
                    z8 = z5;
                    str16 = str7;
                    d19 = d14;
                    d18 = d11;
                    str13 = str;
                    view2 = view3;
                    double[] dArrActionBounds5 = HeaderAvatar.actionBounds(stateMap, view, dDp2, d15, dActionFactor);
                    dDp2 = dArrActionBounds5[z8 ? 1 : 0];
                    d15 = dArrActionBounds5[z7 ? 1 : 0];
                    r35 = z7 ? 1 : 0;
                    z6 = z8;
                    if (dActionFactor < 0.999d) {
                        view.postInvalidateOnAnimation();
                        r35 = z7 ? 1 : 0;
                        z6 = z8;
                    }
                } else {
                    r35 = z4 ? 1 : 0;
                    d16 = height;
                    d17 = dPoState;
                    str11 = str6;
                    str12 = "ar";
                    str13 = str;
                    view2 = view3;
                    str14 = str9;
                    str15 = str10;
                    d18 = d11;
                    z6 = z5;
                    str16 = str7;
                    d19 = d14;
                }
                d20 = stateMap.d(str14, d19);
                if (dActionFactor > 0.002d) {
                    d20 *= 1.0d - dActionFactor;
                }
                d21 = d20;
                zTruthy = StateMap.truthy(Boolean.valueOf(ChatSearch.srchOn()));
                if (d21 > 0.002d) {
                    double width10 = view.getWidth();
                    if (zTruthy) {
                        dDp2 += (((double) Util.dp(6.0d)) - dDp2) * d21;
                        iDp = Util.dp(60.0d);
                    } else {
                        dDp2 += (((double) Util.dp(58.0d)) - dDp2) * d21;
                        iDp = Util.dp(6.0d);
                    }
                    d15 += ((width10 - ((double) iDp)) - d15) * d21;
                    if (d21 < 0.999d) {
                        view.postInvalidateOnAnimation();
                    }
                }
                d22 = (dDp2 + d15) / 2.0d;
                if (stateMap.b(str15)) {
                    width = (((double) view.getWidth()) / 2.0d) - d22;
                    if (Math.abs(width) > 1.5d && Math.abs(width) < view.getWidth()) {
                        view2.setTranslationX(view2.getTranslationX() + ((float) width));
                        stateMap.put("pv_tx", Double.valueOf(stateMap.d("pv_tx", d19) + width));
                        d22 += width;
                        dDp2 += width;
                        d15 += width;
                    }
                }
                if (stateMap.b("ent_f")) {
                    double[] dArrEntAxes5 = LiquidPress.entAxes(stateMap, (d15 - dDp2) / ((double) Util.dp(1.0d)), d18 / ((double) Util.dp(1.0d)));
                    double d41117 = dArrEntAxes5[z6 ? 1 : 0];
                    d24 = dArrEntAxes5[r35];
                    d23 = d41117;
                } else {
                    d23 = 1.0d;
                    d24 = 1.0d;
                }
                double d41118 = ((d15 - dDp2) / 2.0d) * d421 * d23;
                double d41119 = d317 * d421 * d24;
                dRint = Math.rint(d22 - d41118);
                dRint2 = Math.rint(d16 - d41119);
                dRint3 = Math.rint(d22 + d41118);
                dRint4 = Math.rint(d16 + d41119);
                if (dActionFactor <= 0.002d || d21 > 0.002d || z3) {
                    r24 = z6;
                } else {
                    r24 = (r35 != 0);
                }
                threadClip(stateMapInfo, view2, left, dRint, dRint3, r24);
                if (dActionFactor <= 0.002d || d21 > 0.002d || z3) {
                    r0 = z6;
                } else {
                    r0 = (r35 != 0);
                }
                if (!r0 && d17 == null) {
                    r11 = (r35 != 0);
                } else {
                    r11 = z6;
                }
                if (stateMapInfo.b(str16) || stateMapInfo.b("ab_title")) {
                    d25 = d16;
                    HeaderAvatar.centerBarTitle(stateMap, view, d25, r11);
                } else {
                    d25 = d16;
                }
                if (r0) {
                    d26 = 255.0d;
                    double[] dArrLqRect5 = LiquidPress.lqRect(stateMap, view, "title", dRint, dRint2, dRint3, dRint4);
                    double d411110 = dArrLqRect5[z6 ? 1 : 0];
                    double d411111 = dArrLqRect5[r35];
                    double d411112 = dArrLqRect5[c];
                    double d411113 = dArrLqRect5[3];
                    dSqrt = Math.sqrt(d23 * d24);
                    if (d17 != null && d17.doubleValue() < 0.0d) {
                        dSqrt = (d17.doubleValue() * 0.5d) + 1.0d;
                    }
                    double[] dArr5 = new double[4];
                    dArr5[z6 ? 1 : 0] = d411110;
                    dArr5[r35] = d411111;
                    dArr5[c] = d411112;
                    dArr5[3] = d411113;
                    LiquidPress.lqText(stateMap, view, stateMapInfo, dArr5, dSqrt);
                    dRint = d411110;
                    dRint2 = d411111;
                    dIntValue2 = d411112;
                    dIntValue = d411113;
                } else {
                    d26 = 255.0d;
                    LiquidPress.lqReleaseInfo(stateMap);
                    LiquidPress.lqTextReset(stateMap, stateMapInfo);
                    dIntValue = dRint4;
                    dIntValue2 = dRint3;
                }
                if (d17 != null) {
                    Object[] objArrPoBlob5 = poBlob(view, d17.doubleValue(), dRint, dRint2, dIntValue2, dIntValue);
                    dRint = ((Integer) objArrPoBlob5[z6 ? 1 : 0]).intValue();
                    dRint2 = ((Integer) objArrPoBlob5[r35]).intValue();
                    dIntValue2 = ((Integer) objArrPoBlob5[c]).intValue();
                    dIntValue = ((Integer) objArrPoBlob5[3]).intValue();
                    d31 = (Double) objArrPoBlob5[4];
                    dDoubleValue = ((Double) objArrPoBlob5[5]).doubleValue();
                    view.postInvalidateOnAnimation();
                    if (dDoubleValue < 0.01d) {
                        return;
                    } else {
                        d27 = d31;
                    }
                } else {
                    d27 = null;
                }
                d28 = dDoubleValue;
                iRint = (int) Math.rint(dRint);
                iRint2 = (int) Math.rint(dRint2);
                iRint3 = (int) Math.rint(dIntValue2);
                iRint4 = (int) Math.rint(dIntValue);
                if (d28 >= 0.99d && !z3) {
                    try {
                        int iDp5 = Util.dp(14.0d);
                        i2 = iRint3;
                        try {
                            d29 = d28;
                            i = iRint;
                            try {
                                iSaveLayerAlpha = canvas.saveLayerAlpha(iRint - iDp5, iRint2 - iDp5, iRint3 + iDp5, iDp5 + iRint4, (int) (Math.max(0.0d, Math.min(1.0d, d28)) * d26));
                                r36 = (r35 != 0);
                            } catch (Throwable th21) {
                                th = th21;
                                Util.err("layer", th);
                                iSaveLayerAlpha = HeaderLayout.AT_MOST;
                                r36 = z6;
                            }
                        } catch (Throwable th22) {
                            th = th22;
                            d29 = d28;
                            i = iRint;
                        }
                    } catch (Throwable th23) {
                        th = th23;
                        d29 = d28;
                        i = iRint;
                        i2 = iRint3;
                    }
                    StateMap stateMapInfo6 = stateMap.info("bub");
                    Object obj9 = stateMap.get("parent");
                    boolean zB5 = stateMapInfo.info(str11).b("glass");
                    if (r36) {
                        d30 = 1.0d;
                    } else {
                        d30 = d29;
                    }
                    i4 = i2;
                    i5 = iSaveLayerAlpha;
                    GlassPill.drawPill(stateMapInfo6, view, obj9, canvas, i, iRint2, i2, iRint4, zB5, d30, d27);
                    if (r11) {
                        double d411114 = i;
                        double d411115 = iRint2;
                        double d58 = i4;
                        double d59 = iRint4;
                        if (r36) {
                            d29 = 1.0d;
                        }
                        i7 = iRint4;
                        i6 = i5;
                        LiquidPress.lqHighlight(stateMap, view, canvas, "title", d411114, d411115, d58, d59, d29, false);
                    } else {
                        i6 = i5;
                        i7 = iRint4;
                    }
                    if (r36) {
                        canvas.restoreToCount(i6);
                    }
                    if (zTruthy && d21 > 0.002d) {
                        stateMap.put("srch_pr", Double.valueOf(i4));
                        ChatSearch.srchDraw(stateMap, view, canvas, i, iRint2, i4, i7, d25, d21);
                    }
                    if (!stateMapInfo.anim(str13).running() || stateMapInfo.anim(str12).running()) {
                        view.postInvalidateOnAnimation();
                    }
                    return;
                }
                d29 = d28;
                i = iRint;
                i2 = iRint3;
                iSaveLayerAlpha = HeaderLayout.AT_MOST;
                r36 = z6;
                StateMap stateMapInfo7 = stateMap.info("bub");
                Object obj10 = stateMap.get("parent");
                boolean zB6 = stateMapInfo.info(str11).b("glass");
                if (r36) {
                    d30 = 1.0d;
                } else {
                    d30 = d29;
                }
                i4 = i2;
                i5 = iSaveLayerAlpha;
                GlassPill.drawPill(stateMapInfo7, view, obj10, canvas, i, iRint2, i2, iRint4, zB6, d30, d27);
                if (r11) {
                    double d411116 = i;
                    double d411117 = iRint2;
                    double d510 = i4;
                    double d511 = iRint4;
                    if (r36) {
                        d29 = 1.0d;
                    }
                    i7 = iRint4;
                    i6 = i5;
                    LiquidPress.lqHighlight(stateMap, view, canvas, "title", d411116, d411117, d510, d511, d29, false);
                } else {
                    i6 = i5;
                    i7 = iRint4;
                }
                if (r36) {
                    canvas.restoreToCount(i6);
                }
                if (zTruthy) {
                    stateMap.put("srch_pr", Double.valueOf(i4));
                    ChatSearch.srchDraw(stateMap, view, canvas, i, iRint2, i4, i7, d25, d21);
                }
                if (stateMapInfo.anim(str13).running()) {
                }
                view.postInvalidateOnAnimation();
            }
            springAnimAnim3.to(255.0d, false);
            stateMap.put("last_draw", Double.valueOf(d));
            str7 = str5;
            str6 = str4;
            dDoubleValue = 1.0d;
            z3 = false;
            left = ((double) view3.getLeft()) + ((double) view3.getTranslationX());
            if (stateMapInfo.b("has_back")) {
                dPillBoundsW = ((double) ((BackChip.pillBoundsW(stateMap) - Util.dp(6.0d)) + Util.dp(6.0d))) - left;
                if (d4 < dPillBoundsW) {
                    if (dDp3 < ((double) Util.dp(46.0d)) + dPillBoundsW) {
                        dDp3 = dPillBoundsW + ((double) Util.dp(46.0d));
                    }
                    d4 = dPillBoundsW;
                }
            }
            int iSafeInt4 = Util.safeInt(Reflect.callStatic(Reflect.cls(HeaderLayout.AB_NAME), "getCurrentActionBarHeight", new Object[0]), 0);
            int iDp6 = Util.dp(46.0d);
            d11 = iDp6;
            double d318 = d11 / 2.0d;
            height = ((double) (view.getHeight() - Math.floorDiv(iSafeInt4 + iDp6, 2))) + d318;
            double d422 = (0.16d * dDoubleValue) + 0.84d;
            if (stateMap.anim("pulse").running()) {
                view.postInvalidateOnAnimation();
            }
            d12 = d4 + left;
            d13 = dDp3 + left;
            str8 = str3;
            if (stateMap.d(str8, 0.0d) <= 0.002d) {
                if (HeaderAvatar.actionFactor(view) <= 0.002d) {
                    width2 = view.getWidth();
                    str17 = str18;
                    obj = stateMapInfo.get(str17);
                    if (obj == null) {
                        str9 = str8;
                        Object obj11 = Reflect.get(view, str17);
                        stateMapInfo.put(str17, obj11);
                        obj = obj11;
                    } else {
                        str9 = str8;
                    }
                    if (obj != null) {
                        iSavedMenuPx = Math.max(0, HeaderLayout.menuItemsW(stateMapInfo, obj) - Util.dp(2.0d));
                    } else {
                        iSavedMenuPx = 0;
                    }
                    if (stateMapInfo.b("saved")) {
                        if (obj != null) {
                            iMenuItemsW = HeaderLayout.menuItemsW(stateMapInfo, obj);
                        } else {
                            iMenuItemsW = 0;
                        }
                        iSavedMenuPx = LiquidPress.savedMenuPx(iMenuItemsW);
                    }
                    if (iSavedMenuPx <= 0) {
                    }
                    d14 = 0.0d;
                    str10 = str2;
                    if (width2 > 0.0d) {
                        if (CapsuleClamp.applies(stateMap.b(str10))) {
                            c = 2;
                            double[] dArrSides4 = CapsuleClamp.sides(d12, d13, Util.dp(46.0d) + (Util.dp(6.0d) * 2), (width2 - ((double) Math.max(Util.dp(46.0d), iSavedMenuPx))) - ((double) (Util.dp(6.0d) * 2)), Util.dp(46.0d));
                            z5 = false;
                            d12 = dArrSides4[0];
                            z4 = true;
                            d13 = dArrSides4[1];
                        }
                    }
                    z4 = true;
                    z5 = false;
                    c = 2;
                } else {
                    str9 = str8;
                }
                str10 = str2;
                z4 = true;
                d14 = 0.0d;
                z5 = false;
                c = 2;
            } else {
                str9 = str8;
                str10 = str2;
                z4 = true;
                d14 = 0.0d;
                z5 = false;
                c = 2;
            }
            d15 = d13;
            dDp2 = d12;
            dActionFactor = HeaderAvatar.actionFactor(view);
            if (dActionFactor > 0.002d) {
                z7 = z4;
                d16 = height;
                d17 = dPoState;
                str11 = str6;
                str12 = "ar";
                str14 = str9;
                str15 = str10;
                z8 = z5;
                str16 = str7;
                d19 = d14;
                d18 = d11;
                str13 = str;
                view2 = view3;
                double[] dArrActionBounds6 = HeaderAvatar.actionBounds(stateMap, view, dDp2, d15, dActionFactor);
                dDp2 = dArrActionBounds6[z8 ? 1 : 0];
                d15 = dArrActionBounds6[z7 ? 1 : 0];
                r35 = z7 ? 1 : 0;
                z6 = z8;
                if (dActionFactor < 0.999d) {
                    view.postInvalidateOnAnimation();
                    r35 = z7 ? 1 : 0;
                    z6 = z8;
                }
            } else {
                r35 = z4 ? 1 : 0;
                d16 = height;
                d17 = dPoState;
                str11 = str6;
                str12 = "ar";
                str13 = str;
                view2 = view3;
                str14 = str9;
                str15 = str10;
                d18 = d11;
                z6 = z5;
                str16 = str7;
                d19 = d14;
            }
            d20 = stateMap.d(str14, d19);
            if (dActionFactor > 0.002d) {
                d20 *= 1.0d - dActionFactor;
            }
            d21 = d20;
            zTruthy = StateMap.truthy(Boolean.valueOf(ChatSearch.srchOn()));
            if (d21 > 0.002d) {
                double width11 = view.getWidth();
                if (zTruthy) {
                    dDp2 += (((double) Util.dp(6.0d)) - dDp2) * d21;
                    iDp = Util.dp(60.0d);
                } else {
                    dDp2 += (((double) Util.dp(58.0d)) - dDp2) * d21;
                    iDp = Util.dp(6.0d);
                }
                d15 += ((width11 - ((double) iDp)) - d15) * d21;
                if (d21 < 0.999d) {
                    view.postInvalidateOnAnimation();
                }
            }
            d22 = (dDp2 + d15) / 2.0d;
            if (stateMap.b(str15)) {
                width = (((double) view.getWidth()) / 2.0d) - d22;
                if (Math.abs(width) > 1.5d) {
                    view2.setTranslationX(view2.getTranslationX() + ((float) width));
                    stateMap.put("pv_tx", Double.valueOf(stateMap.d("pv_tx", d19) + width));
                    d22 += width;
                    dDp2 += width;
                    d15 += width;
                }
            }
            if (stateMap.b("ent_f")) {
                double[] dArrEntAxes6 = LiquidPress.entAxes(stateMap, (d15 - dDp2) / ((double) Util.dp(1.0d)), d18 / ((double) Util.dp(1.0d)));
                double d411118 = dArrEntAxes6[z6 ? 1 : 0];
                d24 = dArrEntAxes6[r35];
                d23 = d411118;
            } else {
                d23 = 1.0d;
                d24 = 1.0d;
            }
            double d411119 = ((d15 - dDp2) / 2.0d) * d422 * d23;
            double d411120 = d318 * d422 * d24;
            dRint = Math.rint(d22 - d411119);
            dRint2 = Math.rint(d16 - d411120);
            dRint3 = Math.rint(d22 + d411119);
            dRint4 = Math.rint(d16 + d411120);
            if (dActionFactor <= 0.002d) {
                r24 = z6;
            } else {
                r24 = z6;
            }
            threadClip(stateMapInfo, view2, left, dRint, dRint3, r24);
            if (dActionFactor <= 0.002d) {
                r0 = z6;
            } else {
                r0 = z6;
            }
            if (!r0) {
                r11 = z6;
            } else {
                r11 = z6;
            }
            if (stateMapInfo.b(str16)) {
                d25 = d16;
                HeaderAvatar.centerBarTitle(stateMap, view, d25, r11);
            } else {
                d25 = d16;
                HeaderAvatar.centerBarTitle(stateMap, view, d25, r11);
            }
            if (r0) {
                d26 = 255.0d;
                double[] dArrLqRect6 = LiquidPress.lqRect(stateMap, view, "title", dRint, dRint2, dRint3, dRint4);
                double d4111110 = dArrLqRect6[z6 ? 1 : 0];
                double d4111111 = dArrLqRect6[r35];
                double d4111112 = dArrLqRect6[c];
                double d4111113 = dArrLqRect6[3];
                dSqrt = Math.sqrt(d23 * d24);
                if (d17 != null) {
                    dSqrt = (d17.doubleValue() * 0.5d) + 1.0d;
                }
                double[] dArr6 = new double[4];
                dArr6[z6 ? 1 : 0] = d4111110;
                dArr6[r35] = d4111111;
                dArr6[c] = d4111112;
                dArr6[3] = d4111113;
                LiquidPress.lqText(stateMap, view, stateMapInfo, dArr6, dSqrt);
                dRint = d4111110;
                dRint2 = d4111111;
                dIntValue2 = d4111112;
                dIntValue = d4111113;
            } else {
                d26 = 255.0d;
                LiquidPress.lqReleaseInfo(stateMap);
                LiquidPress.lqTextReset(stateMap, stateMapInfo);
                dIntValue = dRint4;
                dIntValue2 = dRint3;
            }
            if (d17 != null) {
                Object[] objArrPoBlob6 = poBlob(view, d17.doubleValue(), dRint, dRint2, dIntValue2, dIntValue);
                dRint = ((Integer) objArrPoBlob6[z6 ? 1 : 0]).intValue();
                dRint2 = ((Integer) objArrPoBlob6[r35]).intValue();
                dIntValue2 = ((Integer) objArrPoBlob6[c]).intValue();
                dIntValue = ((Integer) objArrPoBlob6[3]).intValue();
                d31 = (Double) objArrPoBlob6[4];
                dDoubleValue = ((Double) objArrPoBlob6[5]).doubleValue();
                view.postInvalidateOnAnimation();
                if (dDoubleValue < 0.01d) {
                    return;
                } else {
                    d27 = d31;
                }
            } else {
                d27 = null;
            }
            d28 = dDoubleValue;
            iRint = (int) Math.rint(dRint);
            iRint2 = (int) Math.rint(dRint2);
            iRint3 = (int) Math.rint(dIntValue2);
            iRint4 = (int) Math.rint(dIntValue);
            if (d28 >= 0.99d) {
                d29 = d28;
                i = iRint;
                i2 = iRint3;
                iSaveLayerAlpha = HeaderLayout.AT_MOST;
                r36 = z6;
            } else {
                d29 = d28;
                i = iRint;
                i2 = iRint3;
                iSaveLayerAlpha = HeaderLayout.AT_MOST;
                r36 = z6;
            }
            StateMap stateMapInfo8 = stateMap.info("bub");
            Object obj12 = stateMap.get("parent");
            boolean zB7 = stateMapInfo.info(str11).b("glass");
            if (r36) {
                d30 = 1.0d;
            } else {
                d30 = d29;
            }
            i4 = i2;
            i5 = iSaveLayerAlpha;
            GlassPill.drawPill(stateMapInfo8, view, obj12, canvas, i, iRint2, i2, iRint4, zB7, d30, d27);
            if (r11) {
                double d4111114 = i;
                double d4111115 = iRint2;
                double d512 = i4;
                double d513 = iRint4;
                if (r36) {
                    d29 = 1.0d;
                }
                i7 = iRint4;
                i6 = i5;
                LiquidPress.lqHighlight(stateMap, view, canvas, "title", d4111114, d4111115, d512, d513, d29, false);
            } else {
                i6 = i5;
                i7 = iRint4;
            }
            if (r36) {
                canvas.restoreToCount(i6);
            }
            if (zTruthy) {
                stateMap.put("srch_pr", Double.valueOf(i4));
                ChatSearch.srchDraw(stateMap, view, canvas, i, iRint2, i4, i7, d25, d21);
            }
            if (stateMapInfo.anim(str13).running()) {
            }
            view.postInvalidateOnAnimation();
        }
    }
    public static Object[] poBlob(View view, double d, double d2, double d3, double d4, double d5) {
        double d6 = (d2 + d4) / 2.0d;
        double d7 = (d3 + d5) / 2.0d;
        if (d <= 0.0d) {
            double d8 = (0.5d * d) + 1.0d;
            double d9 = ((d4 - d2) / 2.0d) * d8;
            double d10 = ((d5 - d3) / 2.0d) * d8;
            return new Object[]{Integer.valueOf((int) (d6 - d9)), Integer.valueOf((int) (d7 - d10)), Integer.valueOf((int) (d6 + d9)), Integer.valueOf((int) (d7 + d10)), null, Double.valueOf(1.0d)};
        }
        double width = view.getWidth();
        double height = view.getHeight();
        double d11 = d - 1.0d;
        double dPoSmooth = poSmooth(d) + (Math.max(0.0d, d11) * 0.8d);
        double d12 = 1.15d * d;
        double dPoSmooth2 = poSmooth(d12) + (Math.max(0.0d, d12 - 1.0d) * 0.8d);
        double dDp = d2 + ((((double) Util.dp(6.0d)) - d2) * dPoSmooth * 0.92d);
        double dDp2 = d4 + (((width - ((double) Util.dp(6.0d))) - d4) * (poSmooth(Math.min(1.0d, d * 2.2d)) + (Math.max(0.0d, d11) * 0.8d)) * 0.92d);
        double dDp3 = d3 - (((double) Util.dp(4.0d)) * dPoSmooth);
        double dDp4 = d5 + (((height + ((double) Util.dp(18.0d))) - d5) * dPoSmooth2);
        return new Object[]{Integer.valueOf((int) Math.rint(Math.max(0.0d, dDp))), Integer.valueOf((int) Math.rint(dDp3)), Integer.valueOf((int) Math.rint(Math.min(width, dDp2))), Integer.valueOf((int) Math.rint(dDp4)), Double.valueOf(((double) Util.dp(23.0d)) + (((double) Util.dp(15.0d)) * Math.min(1.0d, dPoSmooth))), Double.valueOf(1.0d - poSmooth((d - 0.6d) / 0.35d))};
    }

    public static void poEnd(StateMap stateMap, boolean z) {
        stateMap.put("po", null);
        try {
            SpringAnim springAnimAnim = stateMap.anim("fade");
            if (springAnimAnim != null) {
                springAnimAnim.to(z ? 0.0d : 255.0d, false);
            }
        } catch (Throwable unused) {
        }
    }

    public static double poSmooth(double d) {
        return HeaderMath.smoothstep(d);
    }

    public static void poStart(StateMap stateMap) {
        SpringAnim springAnim = new SpringAnim(0.0d, 529.0d, 0.002d, 0.78d);
        stateMap.put("pr", null);
        stateMap.put("po", springAnim);
        stateMap.put("po_arm", Double.valueOf(Util.now()));
        stateMap.put("po_t0", null);
        try {
            View view = (View) stateMap.get("bar");
            if (view != null) {
                view.invalidate();
            }
        } catch (Throwable unused) {
        }
    }

    public static Double poState(StateMap stateMap, double d) {
        double d2;
        SpringAnim springAnimAnim = stateMap.anim("pr");
        if (springAnimAnim != null) {
            double d3 = 0.0d;
            double d4 = d - stateMap.d("pr_t0", 0.0d);
            double d5 = springAnimAnim.get();
            Object obj = stateMap.get("ret_prog");
            if (obj == null) {
                if (d4 <= 760.0d) {
                    return Double.valueOf(d5);
                }
                prEnd(stateMap);
                return null;
            }
            double dDoubleValue = ((Number) obj).doubleValue();
            if (dDoubleValue >= 0.0d) {
                d3 = dDoubleValue > 1.0d ? 1.0d : dDoubleValue;
            }
            double dDoubleValue2 = 1.0d - Double.valueOf(ProfileOpen.poDec(d3)).doubleValue();
            if (d4 <= 1600.0d) {
                return Double.valueOf(dDoubleValue2);
            }
            prEnd(stateMap);
            return null;
        }
        SpringAnim springAnimAnim2 = stateMap.anim("po");
        if (springAnimAnim2 == null) {
            return null;
        }
        Object obj2 = stateMap.get("po_t0");
        if (obj2 != null) {
            double dDoubleValue3 = d - ((Number) obj2).doubleValue();
            boolean zProfileOver = ProfileTextTransition.profileOver(stateMap.info("cst").get("bar_key"));
            if (dDoubleValue3 > 760.0d || (dDoubleValue3 > 540.0d && !zProfileOver)) {
                poEnd(stateMap, zProfileOver);
                return null;
            }
            d2 = springAnimAnim2.get();
        } else {
            if (d - stateMap.d("po_arm", d) > 1500.0d) {
                stateMap.put("po", null);
                return null;
            }
            d2 = -0.06d;
        }
        return Double.valueOf(d2);
    }

    public static void prEnd(StateMap stateMap) {
        if (stateMap.get("pr") == null) {
            return;
        }
        stateMap.put("pr", null);
        stateMap.put("hide_until", Double.valueOf(0.0d));
        MarqueeControl.marqRelease(stateMap, true);
        try {
            SpringAnim springAnimAnim = stateMap.anim("fade");
            if (springAnimAnim != null) {
                springAnimAnim.to(255.0d, false);
            }
        } catch (Throwable unused) {
        }
        try {
            ((View) stateMap.get("bar")).postInvalidateOnAnimation();
        } catch (Throwable unused2) {
        }
    }

    public static void prStart(StateMap stateMap) {
        SpringAnim springAnim = new SpringAnim(1.0d, 560.0d, 0.002d, 0.74d);
        Double dValueOf = Double.valueOf(0.0d);
        springAnim.to(0.0d, true);
        stateMap.put("pr_pulsed", Boolean.FALSE);
        stateMap.put("pr", springAnim);
        stateMap.put("pr_t0", Double.valueOf(Util.now()));
        stateMap.put("po", null);
        stateMap.put("hide_until", dValueOf);
        double dNow = Util.now();
        stateMap.put("ret_t0", Double.valueOf(dNow));
        stateMap.put("ret_hold", null);
        try {
            double d = stateMap.d("reg_t", 0.0d);
            for (Map.Entry entry : new ArrayList<Map.Entry>(StateRegistry.PROFILES.entrySet())) {
                if (((Double) entry.getValue()).doubleValue() > d) {
                    StateRegistry.PROFILES.remove(entry.getKey());
                }
            }
        } catch (Throwable unused) {
        }
        try {
            int i = stateMap.i("last", 0);
            if (i <= 0 || !stateMap.b("enabled")) {
                stateMap.put("t_count", dValueOf);
            } else {
                stateMap.put("raw", Integer.valueOf(i));
                stateMap.put("count", Integer.valueOf(i));
                stateMap.put("t_count", Double.valueOf(dNow));
                stateMap.anim("extra").to(Util.dp(35.0d), false);
                View view = (View) stateMap.get("chip");
                if (view != null) {
                    view.animate().cancel();
                    view.setScaleX(1.0f);
                    view.setScaleY(1.0f);
                }
                stateMap.put("chip_on", Boolean.TRUE);
                stateMap.put("arrow_at", dValueOf);
                StateMap stateMap2 = BackChip.ARROWS.get(stateMap.get("bd_h"));
                if (stateMap2 != null) {
                    stateMap2.put("want", Boolean.TRUE);
                    ((SpringAnim) stateMap2.get("mb")).to(1.0d, false);
                }
            }
            if (i > 0 && stateMap.b("enabled")) {
                ProfileTextTransition.retRelayout(stateMap);
            }
        } catch (Throwable thp2) {
            Util.err("pr_prime", thp2);
        }
        try {
            View view2 = (View) stateMap.get("bar");
            if (view2 != null) {
                view2.invalidate();
            }
        } catch (Throwable unused2) {
        }
    }

    static void threadClip(StateMap stateMap, View view, double d, double d2, double d3, boolean z) {
        try {
            View view2 = (View) stateMap.get("subtitle");
            if (view2 == null) {
                return;
            }
            if (z && stateMap.b("lone") && view2.getHeight() > 0) {
                int iDp = Util.dp(12.0d);
                double left = ((double) (view2.getLeft() + view2.getTranslationX())) + d;
                Rect rect = CLIP;
                double d4 = iDp;
                rect.set((int) Math.floor((d2 + d4) - left), 0, (int) Math.ceil((d3 - d4) - left), view2.getHeight());
                if (rect.right > rect.left) {
                    view2.setClipBounds(rect);
                    stateMap.put("clip_on", Boolean.TRUE);
                    return;
                }
            }
            if (stateMap.b("clip_on")) {
                view2.setClipBounds(null);
                stateMap.put("clip_on", Boolean.FALSE);
            }
        } catch (Throwable thp3) {
            Util.err("thread_clip", thp3);
        }
    }
}
