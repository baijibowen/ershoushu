package com.campus.booktrade.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class UserDTO {
    private Long id;
    private String studentId;
    private String name;
    private String email;
    private String phone;
    private String avatar;
    private BigDecimal balance;
    private String role;
    private String status;
    private Date createdAt;
}
