package in.rbihub.loans.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import in.rbihub.loans.dto.LoanResponse;
import in.rbihub.loans.model.LoanRequest;
import in.rbihub.loans.service.LoanService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/applications")
public class LoanController {

    private final LoanService service;

    public LoanController(LoanService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<LoanResponse> apply(@Valid @RequestBody LoanRequest request) {
        return ResponseEntity.ok(service.process(request));
    }
}
