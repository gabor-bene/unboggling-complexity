package com.unboggling.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class CleaningFeeCalculator {

  private CleaningFeeCalculator() {
  }

  public static BigDecimal calculate(Integer sizeSqm) {
    int size = (sizeSqm != null && sizeSqm > 0) ? sizeSqm
        : 12; // default to 12 sqm if not provided or invalid
    BigDecimal units = BigDecimal.valueOf(0.05);

    BigDecimal fee = units.multiply(BigDecimal.valueOf(size)).multiply(BigDecimal.valueOf(1.27));
    return fee.setScale(2, RoundingMode.HALF_UP);
  }
}
