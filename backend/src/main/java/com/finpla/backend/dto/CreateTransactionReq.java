package com.finpla.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

public class CreateTransactionReq {
    @NotNull
    public BigDecimal amount;
    @NotBlank
    public String type; // INCOME or EXPENSE
    @NotBlank
    public String category;
    @NotNull
    public LocalDate date;
    public String notes;
}
