package in.rbihub.loans.repository;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import in.rbihub.loans.entity.LoanApplication;

public interface LoanRepository extends JpaRepository<LoanApplication, UUID> {
}
