package com.pennywise.common;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class MoneyUtils {
    private MoneyUtils() {}

    public static long toMinorUnits(String amountStr) {
        if (amountStr == null || amountStr.isBlank()) {
            throw new IllegalArgumentException("Amount is required");
        }
        BigDecimal bd = new BigDecimal(amountStr.trim());
        return bd.movePointRight(2).setScale(0, RoundingMode.HALF_UP).longValueExact();
    }

    public static String fromMinorUnits(long minorUnits) {
        return BigDecimal.valueOf(minorUnits).movePointLeft(2).setScale(2, RoundingMode.UNNECESSARY).toPlainString();
    }
}
