package in.rbihub.loans.serviceimpl;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import in.rbihub.loans.dto.LoanResponse;
import in.rbihub.loans.dto.Offer;
import in.rbihub.loans.entity.LoanApplication;
import in.rbihub.loans.enums.EmploymentType;
import in.rbihub.loans.enums.RiskBand;
import in.rbihub.loans.enums.Status;
import in.rbihub.loans.model.LoanRequest;
import in.rbihub.loans.repository.LoanRepository;
import in.rbihub.loans.service.LoanService;
import in.rbihub.loans.utils.EmiCalculator;

@Service
public class LoanServiceImpl implements LoanService {

	private final LoanRepository repo;

	public LoanServiceImpl(LoanRepository repo) {
		this.repo = repo;
	}

	@Override
	public LoanResponse process(LoanRequest req) {

		UUID id = UUID.randomUUID();
		List<String> reasons = new ArrayList<>();

		int age = req.applicant.age;
		int tenure = req.loan.tenureMonths;
		int creditScore = req.applicant.creditScore;
		BigDecimal income = req.applicant.monthlyIncome;
		BigDecimal amount = req.loan.amount;

		RiskBand riskBand = null;

		// Rule 1: Credit Score
		if (creditScore < 600) {
			reasons.add("LOW_CREDIT_SCORE");
		} else {
			riskBand = getRiskBand(creditScore);
		}

		// Rule 2: Age + Tenure
		if (age + tenure / 12 > 65) {
			reasons.add("AGE_TENURE_LIMIT_EXCEEDED");
		}

		// Interest + EMI
		BigDecimal rate = calculateInterest(req, riskBand);
		BigDecimal emi = EmiCalculator.calculate(amount, rate, tenure);

		// Rule 3: EMI > 60%
		if (emi.compareTo(income.multiply(BigDecimal.valueOf(0.6))) > 0) {
			reasons.add("EMI_EXCEEDS_60_PERCENT");
		}

		LoanResponse res;

		// If rejected (initial rules)
		if (!reasons.isEmpty()) {
			res = rejected(id, reasons);
			saveToDb(req, res, rate, emi, id);
			return res;
		}

		// Final rule: EMI > 50%
		if (emi.compareTo(income.multiply(BigDecimal.valueOf(0.5))) > 0) {
			res = rejected(id, List.of("EMI_EXCEEDS_50_PERCENT"));
			saveToDb(req, res, rate, emi, id);
			return res;
		}

		// APPROVED FLOW
		res = new LoanResponse();
		res.applicationId = id;
		res.status = Status.APPROVED.name();
		res.riskBand = riskBand.name();

		Offer offer = new Offer();
		offer.interestRate = rate;
		offer.tenureMonths = tenure;
		offer.emi = emi;
		offer.totalPayable = emi.multiply(BigDecimal.valueOf(tenure));

		res.offer = offer;

		saveToDb(req, res, rate, emi, id);

		return res;
	}

	private LoanResponse rejected(UUID id, List<String> reasons) {
		LoanResponse res = new LoanResponse();
		res.applicationId = id;
		res.status = Status.REJECTED.name();
		res.rejectionReasons = reasons;
		return res;
	}

	private RiskBand getRiskBand(int score) {
		if (score >= 750)
			return RiskBand.LOW;
		if (score >= 650)
			return RiskBand.MEDIUM;
		return RiskBand.HIGH;
	}

	private BigDecimal calculateInterest(LoanRequest req, RiskBand riskBand) {
		BigDecimal rate = BigDecimal.valueOf(12);

		if (riskBand != null) {
			switch (riskBand) {
			case MEDIUM -> rate = rate.add(BigDecimal.valueOf(1.5));
			case HIGH -> rate = rate.add(BigDecimal.valueOf(3));
			}
		}

		if (req.applicant.employmentType == EmploymentType.SELF_EMPLOYED) {
			rate = rate.add(BigDecimal.ONE);
		}

		if (req.loan.amount.compareTo(BigDecimal.valueOf(1000000)) > 0) {
			rate = rate.add(BigDecimal.valueOf(0.5));
		}

		return rate;
	}

	private void saveToDb(LoanRequest req, LoanResponse res, BigDecimal rate, BigDecimal emi, UUID id) {

		LoanApplication entity = new LoanApplication();

		entity.setId(id);
		entity.setApplicantName(req.applicant.name);
		entity.setAge(req.applicant.age);
		entity.setMonthlyIncome(req.applicant.monthlyIncome);
		entity.setEmploymentType(req.applicant.employmentType.name());
		entity.setCreditScore(req.applicant.creditScore);

		entity.setLoanAmount(req.loan.amount);
		entity.setTenureMonths(req.loan.tenureMonths);
		entity.setPurpose(req.loan.purpose.name());

		entity.setStatus(res.status);
		entity.setRiskBand(res.riskBand);

		if (res.offer != null) {
			entity.setInterestRate(res.offer.interestRate);
			entity.setEmi(res.offer.emi);
			entity.setTotalPayable(res.offer.totalPayable);
		}

		entity.setRejectionReasons(res.rejectionReasons);

		repo.save(entity);
	}
}
