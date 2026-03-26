package in.rbihub.loans.service;

import in.rbihub.loans.dto.LoanResponse;
import in.rbihub.loans.model.LoanRequest;

public interface LoanService {
    LoanResponse process(LoanRequest request);
}
