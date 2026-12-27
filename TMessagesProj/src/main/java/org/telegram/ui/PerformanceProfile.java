package org.telegram.ui;

import com.exteragram.messenger.config.PrefEnum;

public enum PerformanceProfile implements PrefEnum {
    BALANCED(0),
    PERFORMANCE(1),
    BATTERY_SAVER(2);

    private final int prefId;

    PerformanceProfile(int prefId) {
        this.prefId = prefId;
    }

    @Override
    public int getPrefId() {
        return prefId;
    }
}
