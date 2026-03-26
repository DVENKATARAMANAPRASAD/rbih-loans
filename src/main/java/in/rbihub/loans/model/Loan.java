package in.rbihub.loans.model;

import java.math.BigDecimal;

import in.rbihub.loans.enums.Purpose;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class Loan {
	@NotNull
	@DecimalMin("10000")
	@DecimalMax("5000000")
	public BigDecimal amount;
	@Min(6)
	@Max(360)
	public int tenureMonths;
	@NotNull
	public Purpose purpose;
}
