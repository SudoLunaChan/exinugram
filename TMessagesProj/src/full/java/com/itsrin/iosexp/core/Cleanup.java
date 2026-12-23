package com.itsrin.iosexp.core;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/* JADX INFO: loaded from: /tmp/opencode/ios_experience.dex */
public final class Cleanup {

    public enum Outcome {
        RESTORED,
        RETRYABLE,
        SKIPPED_STALE,
        NOT_APPLICABLE
    }

    public interface Step {
        Outcome run() throws Throwable;
    }

    public static final class Tally {
        private final int[] n = new int[Outcome.values().length];
        private final Set<Object> failedKeys = new LinkedHashSet();
        private final ArrayList<String> failedNames = new ArrayList<>();
        private final ArrayList<Throwable> errors = new ArrayList<>();

        public Outcome attempt(String str, Object obj, Step step) {
            Outcome outcomeRun;
            try {
                outcomeRun = step.run();
                if (outcomeRun == null) {
                    outcomeRun = Outcome.RESTORED;
                }
            } catch (Throwable thp1) {
                Outcome outcome = Outcome.RETRYABLE;
                if (this.errors.size() < 3) {
                    this.errors.add(thp1);
                }
                outcomeRun = outcome;
            }
            int[] iArr = this.n;
            int iOrdinal = outcomeRun.ordinal();
            iArr[iOrdinal] = iArr[iOrdinal] + 1;
            if (outcomeRun == Outcome.RETRYABLE) {
                this.failedNames.add(str);
                if (obj != null) {
                    this.failedKeys.add(obj);
                }
            }
            return outcomeRun;
        }

        public int count(Outcome outcome) {
            return this.n[outcome.ordinal()];
        }

        public List<Throwable> errors() {
            return this.errors;
        }

        public boolean failed(Object obj) {
            return this.failedKeys.contains(obj);
        }

        public Set<Object> failedKeys() {
            return this.failedKeys;
        }

        public List<String> failedNames() {
            return this.failedNames;
        }

        public boolean ok() {
            return this.n[Outcome.RETRYABLE.ordinal()] == 0;
        }

        public String summary() {
            return "restored " + this.n[0] + ", retryable " + this.n[1] + ", stale " + this.n[2] + ", n/a " + this.n[3];
        }
    }

    private Cleanup() {
    }
}
