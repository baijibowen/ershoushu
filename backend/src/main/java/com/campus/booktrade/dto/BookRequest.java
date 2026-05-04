package com.campus.booktrade.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
public class BookRequest {
    @NotBlank(message = "书名不能为空")
    private String title;

    private String author;
    private String publisher;
    private String isbn;
    private BigDecimal originalPrice;

    @NotNull(message = "售价不能为空")
    private BigDecimal sellingPrice;

    private String conditionLevel;
    private String images;
    private String description;
    private String tradeMethod;
    private String contactInfo;
    private String pickupMethod;

    @NotBlank(message = "类型不能为空")
    private String type;
}
