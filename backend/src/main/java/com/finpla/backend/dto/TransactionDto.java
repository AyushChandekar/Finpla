package com.finpla.backend.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public class TransactionDto {
    public UUID id;
    public BigDecimal amount;
    public String type;
    public String category;
    public LocalDate date;
    public String notes;
}
