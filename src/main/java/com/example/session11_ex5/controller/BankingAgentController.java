package com.example.session11_ex5.controller;

import com.example.session11_ex5.dto.BankingApiResponse;
import com.example.session11_ex5.dto.BankingTransferRequest;
import com.example.session11_ex5.service.BankingAgentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/banking")
public class BankingAgentController {
    private final BankingAgentService bankingAgentService;

    public BankingAgentController(BankingAgentService bankingAgentService) {
        this.bankingAgentService = bankingAgentService;
    }

    @PostMapping("/process")
    public ResponseEntity<BankingApiResponse> process(@RequestBody BankingTransferRequest request) {
        return ResponseEntity.ok(bankingAgentService.process(request));
    }
}
