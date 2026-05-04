package com.campus.booktrade.controller;

import com.campus.booktrade.dto.*;
import com.campus.booktrade.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping("/profile")
    public ApiResponse<UserDTO> getProfile(@AuthenticationPrincipal String studentId) {
        UserDTO user = userService.getUserByStudentId(studentId);
        return ApiResponse.success(user);
    }

    @PutMapping("/profile")
    public ApiResponse<UserDTO> updateProfile(@AuthenticationPrincipal String studentId,
                                               @RequestBody UserDTO dto) {
        UserDTO currentUser = userService.getUserByStudentId(studentId);
        UserDTO updated = userService.updateUser(currentUser.getId(), dto);
        return ApiResponse.success(updated);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Page<UserDTO>> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<UserDTO> users = userService.getAllUsers(
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt")));
        return ApiResponse.success(users);
    }

    @PutMapping("/{id}/toggle-status")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> toggleUserStatus(@PathVariable Long id) {
        userService.toggleUserStatus(id);
        return ApiResponse.success("操作成功", null);
    }
}
