package com.campus.booktrade.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class MessageRequest {
    @NotNull(message = "书籍ID不能为空")
    private Long bookId;

    @NotBlank(message = "留言内容不能为空")
    private String content;

    private Long parentId;
    private Long replyToId;
}
