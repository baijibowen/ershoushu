package com.campus.booktrade.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class TransactionDTO {
    private Long id;
    private Long userId;
    private String transactionType;
    private BigDecimal amount;
    private Long relatedId;
    private String description;
    private Date createdAt;
}
