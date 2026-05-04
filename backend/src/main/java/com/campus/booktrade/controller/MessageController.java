package com.campus.booktrade.controller;

import com.campus.booktrade.dto.*;
import com.campus.booktrade.entity.User;
import com.campus.booktrade.service.MessageService;
import com.campus.booktrade.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/messages")
public class MessageController {

    @Autowired
    private MessageService messageService;

    @Autowired
    private UserService userService;

    @PostMapping
    public ApiResponse<MessageDTO> createMessage(@Valid @RequestBody MessageRequest request,
                                                  @AuthenticationPrincipal String studentId) {
        User user = userService.findEntityById(
                userService.getUserByStudentId(studentId).getId());
        return ApiResponse.success(messageService.createMessage(request, user));
    }

    @GetMapping("/book/{bookId}")
    public ApiResponse<Page<MessageDTO>> getBookMessages(
            @PathVariable Long bookId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ApiResponse.success(messageService.getMessagesByBookId(bookId,
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"))));
    }

    @GetMapping("/my")
    public ApiResponse<Page<MessageDTO>> getMyMessages(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal String studentId) {
        UserDTO user = userService.getUserByStudentId(studentId);
        return ApiResponse.success(messageService.getMessagesByUserId(user.getId(),
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"))));
    }
}
