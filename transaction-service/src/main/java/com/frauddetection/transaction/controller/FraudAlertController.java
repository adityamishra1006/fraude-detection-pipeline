package com.frauddetection.transaction.controller;

import com.frauddetection.transaction.dto.FraudAlertResponse;
import com.frauddetection.transaction.service.FraudAlertService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/fraud-alerts")
@RequiredArgsConstructor
public class FraudAlertController {

    private final FraudAlertService fraudAlertService;

    @GetMapping
    public ResponseEntity<Page<FraudAlertResponse>> getFraudAlerts(Pageable pageable){
        return ResponseEntity.ok(fraudAlertService.getFraudAlerts(pageable));
    }
}
