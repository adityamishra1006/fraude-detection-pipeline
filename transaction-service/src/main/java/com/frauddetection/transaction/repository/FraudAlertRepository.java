package com.frauddetection.transaction.repository;

import com.frauddetection.transaction.entity.FraudAlert;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface FraudAlertRepository extends JpaRepository<FraudAlert, UUID> {
    boolean existsByTransaction_Id(UUID transactionId);
}
