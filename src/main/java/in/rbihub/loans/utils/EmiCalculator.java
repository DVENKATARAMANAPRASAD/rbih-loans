package in.rbihub.loans.utils;

import java.math.BigDecimal;
import java.math.RoundingMode;

import in.rbihub.loans.enums.RiskBand;

public class EmiCalculator {

    public static BigDecimal calculateEmi(BigDecimal principal, BigDecimal annualRate, int months) {

        BigDecimal monthlyRate = annualRate.divide(BigDecimal.valueOf(12 * 100), 10, RoundingMode.HALF_UP);

        BigDecimal onePlusRPowerN = (monthlyRate.add(BigDecimal.ONE)).pow(months);

        BigDecimal numerator = principal.multiply(monthlyRate).multiply(onePlusRPowerN);

        BigDecimal denominator = onePlusRPowerN.subtract(BigDecimal.ONE);

        return numerator.divide(denominator, 2, RoundingMode.HALF_UP);
    }
    public RiskBand getRiskBand(int creditScore) {
        if (creditScore >= 750) return RiskBand.LOW;
        if (creditScore >= 650) return RiskBand.MEDIUM;
        return RiskBand.HIGH;
    }
}
