package com.campus.booktrade.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class AuditRequest {
    @NotNull(message = "书籍ID不能为空")
    private Long bookId;

    @NotNull(message = "审核动作不能为空")
    private String action;

    private String remark;
}
