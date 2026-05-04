package com.campus.booktrade.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class OrderDTO {
    private Long id;
    private String orderNo;
    private Long buyerId;
    private String buyerName;
    private Long sellerId;
    private String sellerName;
    private Long bookId;
    private String bookTitle;
    private String bookImage;
    private BigDecimal orderAmount;
    private BigDecimal platformFee;
    private String paymentMethod;
    private String status;
    private Date createdAt;
    private Date paidAt;
    private Date completedAt;
    private Date cancelledAt;
}
