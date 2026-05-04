package com.campus.booktrade.controller;

import com.campus.booktrade.dto.ApiResponse;
import com.campus.booktrade.dto.TransactionDTO;
import com.campus.booktrade.dto.UserDTO;
import com.campus.booktrade.entity.PlatformBalance;
import com.campus.booktrade.service.TransactionService;
import com.campus.booktrade.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    @Autowired
    private TransactionService transactionService;

    @Autowired
    private UserService userService;

    @GetMapping("/my")
    public ApiResponse<Page<TransactionDTO>> getMyTransactions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal String studentId) {
        UserDTO user = userService.getUserByStudentId(studentId);
        return ApiResponse.success(transactionService.getTransactionsByUser(user.getId(),
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"))));
    }

    @PostMapping("/recharge")
    public ApiResponse<Void> recharge(@RequestParam BigDecimal amount,
                                       @AuthenticationPrincipal String studentId) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            return ApiResponse.error(400, "充值金额必须大于0");
        }
        UserDTO user = userService.getUserByStudentId(studentId);
        transactionService.recharge(user.getId(), amount);
        return ApiResponse.success("充值成功", null);
    }

    @GetMapping("/platform-balance")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<BigDecimal> getPlatformBalance() {
        return ApiResponse.success(transactionService.getPlatformBalance());
    }

    @GetMapping("/platform-records")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Page<PlatformBalance>> getPlatformRecords(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.success(transactionService.getPlatformBalanceRecords(
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"))));
    }
}
