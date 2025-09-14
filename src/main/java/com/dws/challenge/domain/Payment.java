package com.dws.challenge.domain;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class Payment {

    @NotBlank(message = "sender Account Number cannot be blank")
    private String senderAccountNumber;

    @NotBlank(message = "payee Account Number cannot be blank")
    private String payeeAccountNumber;

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "amount must be positive")
    private BigDecimal amount;
}