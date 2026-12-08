package com.frauddetection.transaction.service.impl;

import com.frauddetection.transaction.dto.FraudAlertResponse;
import com.frauddetection.transaction.entity.FraudAlert;
import com.frauddetection.transaction.repository.FraudAlertRepository;
import com.frauddetection.transaction.service.FraudAlertService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FraudAlertServiceImpl implements FraudAlertService {

    private final FraudAlertRepository fraudAlertRepository;

    @Override
    public Page<FraudAlertResponse> getFraudAlerts(Pageable pageable) {
        return fraudAlertRepository.findAllByOrderByCreatedAtDesc(pageable)
                .map(this::toResponse);
    }

    private FraudAlertResponse toResponse(FraudAlert alert){
        return new FraudAlertResponse(
                alert.getId(),
                alert.getTransaction().getId(),
                alert.getTransaction().getAccountId(),
                alert.getTransaction().getAmount(),
                alert.getTransaction().getCurrency(),
                alert.getReason(),
                alert.getCreatedAt()
        );
    }

}
