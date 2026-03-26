package in.rbihub.loans.model;

import java.math.BigDecimal;

import in.rbihub.loans.enums.EmploymentType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class Applicant {
	@NotBlank
	public String name;
	@Min(21)
	@Max(60)
	public int age;
	@NotNull
	@DecimalMin("0.0")
	public BigDecimal monthlyIncome;
	@NotNull
	public EmploymentType employmentType;
	@Min(300)
	@Max(900)
	public int creditScore;
}
