package com.campus.booktrade.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class OrderRequest {
    @NotNull(message = "书籍ID不能为空")
    private Long bookId;

    @NotBlank(message = "支付方式不能为空")
    private String paymentMethod;
}
