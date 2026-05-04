package com.campus.booktrade.dto;

import lombok.Data;

import java.util.Date;

@Data
public class MessageDTO {
    private Long id;
    private Long bookId;
    private Long userId;
    private String userName;
    private String userAvatar;
    private Long parentId;
    private Long replyToId;
    private String replyToName;
    private String content;
    private Date createdAt;
}
