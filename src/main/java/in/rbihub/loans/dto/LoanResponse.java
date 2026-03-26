package in.rbihub.loans.dto;

import java.util.List;
import java.util.UUID;

public class LoanResponse {
    public UUID applicationId;
    public String status;
    public String riskBand;
    public Offer offer;
    public List<String> rejectionReasons;
}
