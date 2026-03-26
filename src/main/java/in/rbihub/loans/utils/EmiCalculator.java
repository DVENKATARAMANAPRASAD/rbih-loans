package in.rbihub.loans.utils;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class EmiCalculator {

    public static BigDecimal calculate(BigDecimal P, BigDecimal annualRate, int n) {
        BigDecimal r = annualRate.divide(BigDecimal.valueOf(12 * 100), 10, RoundingMode.HALF_UP);
        BigDecimal onePlusRPowerN = (r.add(BigDecimal.ONE)).pow(n);

        BigDecimal numerator = P.multiply(r).multiply(onePlusRPowerN);
        BigDecimal denominator = onePlusRPowerN.subtract(BigDecimal.ONE);

        return numerator.divide(denominator, 2, RoundingMode.HALF_UP);
    }
}
