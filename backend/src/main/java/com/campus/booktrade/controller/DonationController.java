package com.campus.booktrade.controller;

import com.campus.booktrade.dto.*;
import com.campus.booktrade.entity.User;
import com.campus.booktrade.service.DonationService;
import com.campus.booktrade.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/donations")
public class DonationController {

    @Autowired
    private DonationService donationService;

    @Autowired
    private UserService userService;

    @PostMapping("/audit")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<BookDTO> auditDonation(@Valid @RequestBody AuditRequest request,
                                               @AuthenticationPrincipal String studentId) {
        User auditor = userService.findEntityById(
                userService.getUserByStudentId(studentId).getId());
        return ApiResponse.success(donationService.auditDonation(request, auditor));
    }
}
