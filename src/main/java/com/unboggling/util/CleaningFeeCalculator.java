package com.unboggling.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Utility to compute cleaning fee based solely on room size.
 * Formula (educational):
 *   baseRatePerSqmPer30Min = 0.50 (currency units per sqm per 30 minutes)
 *   feeFor30min = baseRatePerSqmPer30Min * sizeSqm
 * For arbitrary duration we previously allowed fractional units; per new requirement cleaning fee is based only on size,
 * so we return the 30-minute base fee (for the course's defined cleaning unit).
 * If size is null or <= 0, a default size of 10 sqm is used.
 */
public final class CleaningFeeCalculator {
    private CleaningFeeCalculator() {}

    public static BigDecimal calculate(Integer sizeSqm) {
        int size = (sizeSqm != null && sizeSqm > 0) ? sizeSqm : 10;
        BigDecimal baseRatePerSqmPer30Min = BigDecimal.valueOf(0.50); // educational constant
        BigDecimal fee = baseRatePerSqmPer30Min.multiply(BigDecimal.valueOf(size));
        return fee.setScale(2, RoundingMode.HALF_UP);
    }
}
