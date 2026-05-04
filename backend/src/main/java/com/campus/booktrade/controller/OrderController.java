package com.campus.booktrade.controller;

import com.campus.booktrade.dto.*;
import com.campus.booktrade.entity.User;
import com.campus.booktrade.service.OrderService;
import com.campus.booktrade.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private UserService userService;

    @PostMapping
    public ApiResponse<OrderDTO> createOrder(@Valid @RequestBody OrderRequest request,
                                              @AuthenticationPrincipal String studentId) {
        User user = userService.findEntityById(
                userService.getUserByStudentId(studentId).getId());
        return ApiResponse.success(orderService.createOrder(request, user));
    }

    @GetMapping("/{id}")
    public ApiResponse<OrderDTO> getOrder(@PathVariable Long id) {
        return ApiResponse.success(orderService.getOrderById(id));
    }

    @GetMapping("/buyer")
    public ApiResponse<Page<OrderDTO>> getBuyerOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal String studentId) {
        UserDTO user = userService.getUserByStudentId(studentId);
        return ApiResponse.success(orderService.getOrdersByBuyer(user.getId(),
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"))));
    }

    @GetMapping("/seller")
    public ApiResponse<Page<OrderDTO>> getSellerOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal String studentId) {
        UserDTO user = userService.getUserByStudentId(studentId);
        return ApiResponse.success(orderService.getOrdersBySeller(user.getId(),
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"))));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Page<OrderDTO>> getAllOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.success(orderService.getAllOrders(
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"))));
    }

    @PutMapping("/{id}/complete")
    public ApiResponse<OrderDTO> completeOrder(@PathVariable Long id) {
        return ApiResponse.success(orderService.completeOrder(id));
    }

    @PutMapping("/{id}/cancel")
    public ApiResponse<OrderDTO> cancelOrder(@PathVariable Long id,
                                              @AuthenticationPrincipal String studentId) {
        User user = userService.findEntityById(
                userService.getUserByStudentId(studentId).getId());
        return ApiResponse.success(orderService.cancelOrder(id, user));
    }

    @PutMapping("/{id}/force-refund")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<OrderDTO> forceRefund(@PathVariable Long id) {
        return ApiResponse.success(orderService.forceRefund(id));
    }
}
