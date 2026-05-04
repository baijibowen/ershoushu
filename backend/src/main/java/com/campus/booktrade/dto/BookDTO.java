package com.campus.booktrade.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class BookDTO {
    private Long id;
    private String title;
    private String author;
    private String publisher;
    private String isbn;
    private BigDecimal originalPrice;
    private BigDecimal sellingPrice;
    private String conditionLevel;
    private String images;
    private String description;
    private String tradeMethod;
    private String contactInfo;
    private String pickupMethod;
    private String type;
    private String status;
    private BigDecimal donateRewardCredit;
    private Long userId;
    private String userName;
    private String userStudentId;
    private String userAvatar;
    private Date createdAt;
}
