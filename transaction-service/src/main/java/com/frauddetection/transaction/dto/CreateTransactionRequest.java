package com.frauddetection.transaction.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.math.BigDecimal;
import java.time.Instant;

public record CreateTransactionRequest(@NotBlank String accountId,

                                       @NotNull @DecimalMin(value = "0.0", inclusive = false)
                                       BigDecimal amount,

                                       @NotBlank
                                       @Pattern(
                                               regexp = "^[A-Z]{3}$",
                                               message = "Currency must be a 3-letter uppercase code"
                                       )
                                       String currency,

                                       @NotNull
                                       Instant transactionTime
                                       ) {

}
