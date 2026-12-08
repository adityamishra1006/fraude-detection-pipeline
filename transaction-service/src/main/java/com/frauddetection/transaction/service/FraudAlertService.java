package com.frauddetection.transaction.service;

import com.frauddetection.transaction.dto.FraudAlertResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface FraudAlertService {
    Page<FraudAlertResponse> getFraudAlerts(Pageable pageable);
}
