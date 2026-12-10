package com.frauddetection.transaction.dto;

import java.time.Instant;
import java.util.List;

public record ApiErrorResponse(
        Instant timestamp,
        int status,
        List<String> message
) {
}
